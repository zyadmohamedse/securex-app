// Render supplemental reference PNGs with the installed Chromium browser and existing board assets.
const fs = require('node:fs/promises');
const os = require('node:os');
const path = require('node:path');
const { spawn } = require('node:child_process');
const { pathToFileURL } = require('node:url');

const root = __dirname;
const read = file => fs.readFile(path.resolve(root, file), 'utf8');
const executable = process.env.CHROMIUM_PATH ||
  'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe';
const wait = ms => new Promise(resolve => setTimeout(resolve, ms));

async function makeBoard() {
  const folder = path.resolve(root, '../../core/designsystem/src/main/res/drawable');
  const icons = {};
  for (const name of (await fs.readdir(folder)).filter(name => name.startsWith('sx_ic_'))) {
    icons[name.slice(6, -4)] = [...(await fs.readFile(path.join(folder, name), 'utf8'))
      .matchAll(/android:pathData="([^"]+)"/g)].map(match => '<path d="' + match[1] + '"/>').join('');
  }
  icons.bell = (await read('../assets/icons/bell.svg')).match(/<g.*<\/g>/)[0];
  const code = await Promise.all(
    ['components.js', 'visuals.js', 'home.js', 'check-progress.js', 'journeys.js',
      'content-settings.js', 'device-addendum.js'].map(read)
  );
  const styles = await Promise.all(['board.css', 'review.css', 'home-checks.css'].map(read));
  const base = pathToFileURL(root + path.sep).href;
  return `<!doctype html><html lang="ar"><head><meta charset="utf-8"><base href="${base}">
  <style>${styles.join('\n')} body{padding:12px}body.dark{background:#313630}
  header:has(.header-icon){justify-content:flex-end}
  [data-screen="device-before-check"] header{position:relative;isolation:isolate}
  [data-screen="device-before-check"] header::before{content:'';position:absolute;inset:0;z-index:-1;
    background:color-mix(in srgb,var(--bg) 62%,var(--warnbg));
    clip-path:path('M0 0 H218 C171 22 172 46 135 46 H0 Z')}
  [data-screen="device-before-check"] header h1{font-size:19px;margin:0;direction:rtl}
  [data-screen="device-before-check"] header .word{width:92px}
  [data-screen="device-before-check"] main{gap:8px}
  [data-screen="device-before-check"] .row{padding-block:5px;min-height:45px}
  [data-screen="device-before-check"] .row .muted{line-height:1.4;margin-top:2px}
  .unlock-feedback{display:flex;align-items:center;justify-content:center;gap:7px;
    color:var(--red);font-size:13px;text-align:center;line-height:1.5}
  .protected-app{text-align:center;font-size:13px}
  [data-screen="pattern-unlock"] .buttons,[data-screen="pattern-wrong"] .buttons,
  [data-screen="pattern-empty"] .buttons{margin-top:auto}
  [data-screen="pin-wrong"] .result{padding-block:4px;gap:5px}
  [data-screen="pin-wrong"] .seal{width:57px;height:57px}
  [data-screen="pin-wrong"] .digits{margin-block:7px}
  </style></head><body><script>const nativeIcons=${JSON.stringify(icons)};\n${code.join('\n')}</script></body></html>`;
}

async function render() {
  const temp = await fs.mkdtemp(path.join(os.tmpdir(), 'securex-device-boards-'));
  const pagePath = path.join(temp, 'device-addendum.html');
  const browser = spawn(executable, [
    '--headless=new', '--disable-gpu', '--disable-background-networking', '--disable-extensions',
    '--no-first-run', '--remote-debugging-address=127.0.0.1', '--remote-debugging-port=0',
    '--user-data-dir=' + temp, 'about:blank'
  ], { windowsHide: true, stdio: 'ignore' });
  let socket;
  try {
    await fs.writeFile(pagePath, await makeBoard());
    const activePort = path.join(temp, 'DevToolsActivePort');
    for (let i = 0; i < 80; i++) {
      if (await fs.access(activePort).then(() => true, () => false)) break;
      await wait(200);
    }
    const [port] = (await fs.readFile(activePort, 'utf8')).split(/\r?\n/);
    let target;
    for (let i = 0; i < 20 && !target; i++) {
      const pages = await fetch(`http://127.0.0.1:${port}/json/list`)
        .then(response => response.json()).catch(() => []);
      target = pages.find(item => item.type === 'page');
      if (!target) await wait(200);
    }
    if (!target) throw new Error('The reference browser did not expose a page.');
    socket = new WebSocket(target.webSocketDebuggerUrl);
    await new Promise((resolve, reject) => {
      socket.addEventListener('open', resolve, { once: true });
      socket.addEventListener('error', reject, { once: true });
    });
    let id = 0;
    const pending = new Map();
    socket.addEventListener('message', ({ data }) => {
      const reply = JSON.parse(data);
      const request = pending.get(reply.id);
      if (request) {
        pending.delete(reply.id);
        if (reply.error) request.reject(new Error(reply.error.message));
        else request.resolve(reply.result);
      }
    });
    const call = (method, params = {}) => new Promise((resolve, reject) => {
      const request = ++id;
      pending.set(request, { resolve, reject });
      socket.send(JSON.stringify({ id: request, method, params }));
    });
    const evaluate = async expression => {
      const result = await call('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
      if (result.exceptionDetails) throw new Error(result.exceptionDetails.exception.description);
      return result.result.value;
    };
    await call('Emulation.setDeviceMetricsOverride', {
      width: 414, height: 868, deviceScaleFactor: 2, mobile: false
    });
    await call('Page.navigate', { url: pathToFileURL(pagePath).href });
    let names;
    for (let i = 0; i < 80 && !names; i++) {
      await wait(100);
      names = await evaluate('typeof deviceAddendum === "undefined" ? null : deviceAddendum');
    }
    if (!names) throw new Error('Device reference scripts did not load.');
    for (const theme of ['light', 'dark']) {
      const directory = path.join(root, 'device-addendum', theme);
      await fs.mkdir(directory, { recursive: true });
      for (const name of names) {
        const dark = theme === 'dark';
        const clip = await evaluate(`(async () => {
          document.body.className = ${JSON.stringify(theme)};
          renderDeviceAddendum(${JSON.stringify(name)}, ${dark});
          await document.fonts.ready;
          await Promise.all([...document.images].map(image => image.decode()));
          const panel = document.querySelector('.phone');
          const main = panel.querySelector('main');
          if (main.scrollHeight > main.clientHeight + 2) {
            throw Error('Content clipped in ${name} by ' + (main.scrollHeight - main.clientHeight) + 'px');
          }
          const { x, y, width, height } = panel.getBoundingClientRect();
          return { x, y, width, height, scale: 1 };
        })()`);
        const screenshot = await call('Page.captureScreenshot', { format: 'png', clip });
        await fs.writeFile(path.join(directory, name + '.png'), Buffer.from(screenshot.data, 'base64'));
      }
    }
    console.log(`Rendered ${names.length * 2} Device reference images.`);
  } finally {
    socket?.close();
    browser.kill();
    const resolved = await fs.realpath(temp);
    const parent = await fs.realpath(os.tmpdir());
    if (path.dirname(resolved) !== parent || !path.basename(resolved).startsWith('securex-device-boards-')) {
      throw new Error('Unexpected temporary browser directory.');
    }
    await fs.rm(resolved, { recursive: true, force: true, maxRetries: 5, retryDelay: 200 });
  }
}

render().catch(error => { console.error(error.message); process.exitCode = 1; });
