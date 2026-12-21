import fs from 'node:fs';
import path from 'node:path';
import {pathToFileURL} from 'node:url';
import {createRequire} from 'node:module';
const require = createRequire(import.meta.url);
const {chromium} = require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const root = path.resolve('.');
const output = path.join(root, 'output/consumer-fidelity');
fs.mkdirSync(path.join(output, 'reference'), {recursive: true});
const browser = await chromium.launchPersistentContext(path.join(output, 'browser'), {headless: true, executablePath: 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe', args: ['--disable-gpu']});
try {
  const page = await browser.newPage({viewport: {width: 1400, height: 1100}, deviceScaleFactor: 1});
  await page.route(/^https?:/, request => request.abort());
  await page.goto(pathToFileURL(path.join(root, 'new designs/consumer-journey-full-2026-10-20/index.html')).href);
  const inventory = await page.evaluate(() => {
    stopPlaying(); stopPhases();
    return screens.map(s => ({id: s.id, title: s.en, chapter: s.chapter, purpose: s.purpose}));
  });
  const targets = inventory.map(screen => screen.id);
  const measurements = [];
  for (const lang of ['ar', 'en']) for (const theme of ['light', 'dark']) for (const screen of targets) {
    await page.evaluate(({lang, theme, screen}) => {
      stopPhases();
      document.body.className = 'render-stage export-mode';
      document.body.innerHTML = '<div id="stage">' + renderPhone(screenState(screen, {lang, theme, width: 390, height: 844, font: 1})) + '</div>';
    }, {lang, theme, screen});
    await page.evaluate(async () => {
      await document.fonts.ready;
      await Promise.all([...document.images].map(img => img.decode().catch(() => {})));
    });
    measurements.push(await page.evaluate(({lang, theme, screen}) => {
      const phone = document.querySelector('.phone'), origin = phone.getBoundingClientRect();
      const nodes = [...phone.querySelectorAll('.masthead,.phone-main,.scan-launch,.tool-launcher,.area-card,.flat-fold,.workspace-tabs,.lock-halo,.pattern-preview,.language-inline')];
      return {lang, theme, screen, nodes: nodes.map(el => {
        const rect = el.getBoundingClientRect(), css = getComputedStyle(el);
        return {selector: el.className, x: rect.x-origin.x, y: rect.y-origin.y, width: rect.width, height: rect.height, radius: css.borderRadius, font: css.fontSize};
      })};
    }, {lang, theme, screen}));
    await page.locator('.phone').screenshot({path: path.join(output, 'reference', `${lang}-${theme}-${screen}.png`)});
  }
  fs.writeFileSync(path.join(output, 'reference-audit.json'), JSON.stringify({reference: 'icon-lock-7 current local HTML', inventory, measurements, scope: 'Reference measurements only; not proof of Android equality.'}, null, 2));
  console.log(JSON.stringify({referenceStates: inventory.length, screenshots: measurements.length, output}));
} finally { await browser.close(); }
