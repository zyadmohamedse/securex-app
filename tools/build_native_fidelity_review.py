"""Package verified native/reference review evidence without asserting pixel equality."""
from pathlib import Path
from collections import Counter
import hashlib
import json
import shutil
import struct
import xml.etree.ElementTree as ET
import zipfile

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'output/consumer-fidelity'


def build():
    gate = json.loads((OUT / 'complete/Focused.json').read_text(encoding='utf-8-sig'))
    if gate['ExitCode'] != 0:
        raise ValueError('Final native verification did not pass')
    privacy = json.loads((OUT / 'privacy.json').read_text(encoding='utf-8-sig'))
    if privacy['exitCode'] != 0:
        raise ValueError('Static privacy check did not pass')
    audit = json.loads((OUT / 'reference-audit.json').read_text(encoding='utf-8'))
    totals = Counter()
    suites = 0
    modules = [ROOT / 'app', ROOT / 'build-logic/convention']
    for area in ['core', 'feature']:
        modules.extend(folder for folder in (ROOT / area).iterdir() if folder.is_dir())
    for module in modules:
        for file in (module / 'build/test-results').glob('*/TEST-*.xml'):
            report = ET.parse(file).getroot()
            suites += 1
            totals.update({key: int(report.get(key, 0)) for key in ['tests', 'failures', 'errors', 'skipped']})
    if totals['failures'] or totals['errors']:
        raise ValueError('Current XML reports contain failures')
    # Network's own render suite is content-only; do not mislabel it as a full-shell capture.
    for locale in ['ar', 'en']:
        for theme in ['light', 'dark']:
            source = ROOT / f'output/consumer-native-renders/{locale}-{theme}-wifianalyzer.png'
            shutil.copy2(source, OUT / f'native/{locale}-{theme}-network.png')
    apks = {}
    for name, relative in [('debug', 'app/build/outputs/apk/debug/app-debug.apk'),
                           ('release', 'app/build/outputs/apk/release/app-release-unsigned.apk')]:
        file = ROOT / relative
        with zipfile.ZipFile(file) as archive:
            for license_name in ['OFL-Almarai.txt', 'OFL-IBMPlexSansArabic.txt']:
                original = ROOT / 'core/designsystem/src/main/assets/licenses' / license_name
                if archive.read('assets/licenses/' + license_name) != original.read_bytes():
                    raise ValueError('Packaged font license mismatch: ' + license_name)
        apks[name] = {'path': relative, 'bytes': file.stat().st_size,
                      'sha256': hashlib.sha256(file.read_bytes()).hexdigest()}
    shutil.copy2(ROOT / apks['debug']['path'], OUT / 'SecureX-design-fidelity-2026-10-22-debug.apk')
    images = sorted((OUT / 'native').glob('*.png'))
    for file in images:
        header = file.read_bytes()[:24]
        if header[:8] != b'\x89PNG\r\n\x1a\n' or struct.unpack('>II', header[16:24]) != (390, 844):
            raise ValueError('Unexpected native render dimensions: ' + file.name)
    native_ids = {file.stem.split('-', 2)[2] for file in images}
    if len(images) != 64 or len(native_ids) != 16:
        raise ValueError(f'Expected 64 native renders / 16 representative states, found {len(images)} / {len(native_ids)}')
    for screen in native_ids:
        for locale in ['ar', 'en']:
            for theme in ['light', 'dark']:
                for area in ['reference', 'native']:
                    if not (OUT / area / f'{locale}-{theme}-{screen}.png').is_file():
                        raise ValueError('Missing locale/theme counterpart: ' + screen)
    inventory = [dict(item, nativeCaptured=item['id'] in native_ids) for item in audit['inventory']]
    summary = dict(gate=gate, tests=dict(totals), suites=suites, privacy=privacy, apks=apks,
                   referenceStates=len(inventory), referenceCaptures=len(audit['measurements']),
                   pairedStates=len(native_ids), nativeCaptures=len(images), inventory=inventory,
                   scope='Host Compose fixtures, not device screenshots or universal pixel equality. Full shell except Network content-only and fullscreen App Lock. Source includes illustrative bars/demo controls and synthetic observations. Native wordmark remains physical-left by repository contract. Device acceptance pending.')
    (OUT / 'summary.json').write_text(json.dumps(summary, indent=2), encoding='utf-8')
    payload = json.dumps(inventory, ensure_ascii=True).replace('<', '\\u003c')
    page = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX · Reference versus native</title>
<style>
*{box-sizing:border-box}body{margin:0;background:#f5f4ef;color:#262a2e;font:15px/1.65 system-ui,sans-serif}header{padding:30px max(22px,5vw);background:#111719;color:#f0f0eb}header nav{display:flex;gap:20px;flex-wrap:wrap}a{color:inherit;text-underline-offset:4px}header a{color:#ffc629}h1{font-size:clamp(26px,4vw,42px);line-height:1.15;margin:28px 0 14px}header p{max-width:900px;color:#b2babb}.metrics{display:flex;gap:24px;flex-wrap:wrap;margin-top:22px}.metrics strong{color:#ffc629;font-size:24px;display:block}.controls{display:flex;gap:14px;flex-wrap:wrap;align-items:end;padding:22px max(22px,5vw);position:sticky;top:0;background:#f5f4eff5;z-index:2;border-bottom:1px solid #dedfd7}label{display:grid;gap:5px;font-size:12px;font-weight:650}select,button{font:inherit;min-height:44px;border:1px solid #c4cbc6;background:#fffefa;border-radius:11px;padding:9px 12px;color:#262a2e}button{cursor:pointer}select:focus-visible,button:focus-visible,a:focus-visible{outline:3px solid #96334d;outline-offset:3px}main{padding:24px max(22px,5vw)}.pair{display:grid;grid-template-columns:repeat(2,minmax(0,390px));gap:26px;justify-content:center}.pair figure{margin:0}.pair figcaption{font-weight:650;margin-bottom:10px;display:flex;justify-content:space-between;gap:12px}.pair figcaption small{font-weight:400;color:#5b6468}.pair img{display:block;width:100%;height:auto;border:1px solid #dedfd7;border-radius:15px;background:#fffefa}.note{max-width:900px;margin:0 auto 24px;color:#5b6468}.empty{padding:32px;border:1px dashed #aab4ae;border-radius:15px}details{margin:32px auto;max-width:1000px;border-top:1px solid #d5d9d4;padding-top:18px}summary{cursor:pointer;font-weight:650}table{border-collapse:collapse;width:100%;margin-top:16px}th,td{text-align:left;padding:10px;border-bottom:1px solid #dedfd7}td:last-child{font-size:12px;color:#5b6468}footer{padding:20px 5vw;color:#5b6468}.check{display:flex;align-items:center;gap:8px;min-height:44px}input{width:18px;height:18px}@media(max-width:650px){.pair{grid-template-columns:1fr}.controls{position:static}select{max-width:100%}}
</style><header><nav><a href="SecureX-design-fidelity-2026-10-22-debug.apk">Install revised debug APK</a><a href="../../docs/engineering/phase-9-consumer-fidelity-correction.md">What changed</a><a href="summary.json">Build and render evidence</a><a href="../../new%20designs/consumer-journey-full-2026-10-20/index.html?screen=app-lock-pattern&amp;revision=icon-lock-7">Approved interactive reference</a></nav><h1>Check the reference against the native app.</h1><p>The first port was approximate. This review exposes the corrected layouts alongside the actual approved HTML. Native images are host-rendered Compose fixtures, with the real navigation shell where applicable. They are not physical-device captures.</p><div class="metrics"><span><strong>61</strong>reference states</span><span><strong>244</strong>reference variants</span><span><strong>16</strong>paired native states</span><span><strong>64</strong>native variants</span></div></header>
<section class="controls" aria-label="Review controls"><label>State<select id="screen"></select></label><label>Language<select id="locale"><option value="ar">العربية</option><option value="en">English</option></select></label><label>Theme<select id="theme"><option value="light">Light</option><option value="dark">Dark</option></select></label><button id="previous" aria-label="Previous state">←</button><button id="next" aria-label="Next state">→</button><label class="check"><input type="checkbox" id="all">Include states without native captures</label></section>
<main><p class="note" id="note" aria-live="polite"></p><div class="pair"><figure><figcaption>Approved HTML<small>390 × 844 reference</small></figcaption><img id="reference" width="390" height="844" alt=""></figure><figure><figcaption>Corrected Android UI<small id="native-scope">Host Compose render</small></figcaption><img id="native" width="390" height="844" alt=""><p id="empty" class="empty" hidden>No paired native capture was recorded for this state. Its presence in the HTML inventory is not evidence of native visual acceptance.</p></figure></div><details><summary>All reference states and capture coverage</summary><p>States share layouts and represent alternate results, errors or OS boundaries. Uncaptured states remain an explicit evidence gap.</p><table><thead><tr><th>State</th><th>Native render evidence</th></tr></thead><tbody id="inventory"></tbody></table></details><details><summary>Why some visible details deliberately differ</summary><p>Real observations replace example inventories, VPN claims and findings. Production omits browser-preview/simulation buttons and uses real credential entry, native Android authentication and explicit Settings handoffs. The wordmark stays physical-left in both languages as required by the repository. HTML system bars are illustrative; host renders have no real system bars. Network's native captures exclude the app shell. These differences must not be mistaken for measured pixel equality.</p><p>Device validation is still pending: insets, large text, landscape, TalkBack, keyboard, camera, App Lock and OEM behavior. No FPS, detection accuracy or usability winner is inferred from these images.</p></details></main><footer id="validation"></footer>
<script>const inventory=__INVENTORY__;const $=id=>document.getElementById(id);let current='app-lock-pattern';function options(){const items=inventory.filter(s=>$('all').checked||s.nativeCaptured);$('screen').replaceChildren(...items.map(s=>{const o=document.createElement('option');o.value=s.id;o.textContent=s.title+(s.nativeCaptured?'':' · reference only');return o;}));if(!items.some(s=>s.id===current))current=items[0].id;$('screen').value=current;render();}function render(){current=$('screen').value;const item=inventory.find(s=>s.id===current),prefix=$('locale').value+'-'+$('theme').value+'-';$('reference').src='reference/'+prefix+current+'.png';$('reference').alt=item.title+' approved HTML';$('native').hidden=!item.nativeCaptured;$('empty').hidden=item.nativeCaptured;if(item.nativeCaptured){$('native').src='native/'+prefix+current+'.png';$('native').alt=item.title+' native Compose fixture';}$('native-scope').textContent=current==='network'?'Content-only host render':current.startsWith('app-lock-')?'Fullscreen host render':'Shared native shell';$('note').textContent=item.title+' · Compare hierarchy, spacing, controls and icon placement. Fixture observations and Android system UI can differ; this is visual evidence, not a parity score.';}for(const id of ['screen','locale','theme'])$(id).addEventListener('change',render);$('all').addEventListener('change',options);for(const [id,direction] of [['previous',-1],['next',1]])$(id).addEventListener('click',()=>{const select=$('screen');select.selectedIndex=(select.selectedIndex+direction+select.options.length)%select.options.length;render();});$('inventory').replaceChildren(...inventory.map(item=>{const tr=document.createElement('tr');for(const text of [item.title,item.nativeCaptured?'AR/EN · light/dark host captures':'No paired host capture']){const td=document.createElement('td');td.textContent=text;tr.append(td);}return tr;}));$('validation').textContent=__VALIDATION__;options();</script></html>'''
    validation = f"Debug/release, tests, lint, style and static privacy gate passed. Current XML: {totals['tests']} tests / {suites} suites / zero failures. Includes up-to-date reports. Device acceptance remains pending."
    page = page.replace('__INVENTORY__', payload).replace('__VALIDATION__', json.dumps(validation))
    (OUT / 'index.html').write_text(page, encoding='utf-8')
    print(json.dumps({'tests': dict(totals), 'suites': suites, 'pairedStates': len(native_ids),
                      'nativeCaptures': len(images), 'debugApk': apks['debug'], 'review': str(OUT / 'index.html')}))


if __name__ == '__main__':
    build()
