"""Package recorded native UI evidence only after the required gates pass."""
from pathlib import Path
from collections import defaultdict
import hashlib
import html
import json
import struct
import zipfile
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / 'output/consumer-native-renders'


def build():
    gates = {}
    for name, relative in {
        'native': 'output/consumer-native-complete/Focused.json',
        'locks': 'output/consumer-native-port-locks/LockState.json',
        'packaging': 'output/consumer-native-packaged/Focused.json',
    }.items():
        gate = json.loads((ROOT / relative).read_text(encoding='utf-8-sig'))
        if gate['ExitCode'] != 0:
            raise ValueError('Required gate did not pass: ' + name)
        gates[name] = gate
    totals = dict(tests=0, failures=0, errors=0, skipped=0)
    suites = 0
    for area in ['app', 'core', 'feature', 'build-logic/convention']:
        for file in (ROOT / area).glob('**/build/test-results/*/TEST-*.xml'):
            suite = ET.parse(file).getroot()
            suites += 1
            for key in totals:
                totals[key] += int(suite.get(key, 0))
    if totals['failures'] or totals['errors']:
        raise ValueError('Current native reports contain failures')
    resources = defaultdict(list)
    for folder in [ROOT / 'app', *(ROOT / 'feature').iterdir()]:
        file = folder / 'src/main/res/values-en/consumer_strings.xml'
        if file.is_file():
            for item in ET.parse(file).getroot():
                resources[item.get('name')].append(str(folder.relative_to(ROOT)))
    collisions = {key: owners for key, owners in resources.items() if len(owners) > 1}
    if collisions:
        raise ValueError('Consumer resource names collide across Android modules')
    apks = {}
    for name, relative in {
        'debug': 'app/build/outputs/apk/debug/app-debug.apk',
        'release': 'app/build/outputs/apk/release/app-release-unsigned.apk',
    }.items():
        file = ROOT / relative
        with zipfile.ZipFile(file) as archive:
            for license_name in ['OFL-Almarai.txt', 'OFL-IBMPlexSansArabic.txt']:
                packaged = archive.read('assets/licenses/' + license_name)
                source = ROOT / 'core/designsystem/src/main/assets/licenses' / license_name
                if packaged != source.read_bytes():
                    raise ValueError('Packaged font license differs: ' + name)
        apks[name] = dict(path=relative, bytes=file.stat().st_size,
                          sha256=hashlib.sha256(file.read_bytes()).hexdigest())
    images = sorted(OUTPUT.glob('*.png'))
    if len(images) != 20:
        raise ValueError('Expected 20 AR/EN light/dark host renders')
    for file in images:
        header = file.read_bytes()[:24]
        if header[:8] != b'\x89PNG\r\n\x1a\n' or struct.unpack('>II', header[16:24]) != (390, 844):
            raise ValueError('Unexpected host render dimensions: ' + file.name)
    evidence = dict(gates=gates, reports=totals, suites=suites, apks=apks,
                    consumerResourceNameCollisions=collisions, hostRenders=len(images),
                    limits='Host-rendered Compose fixtures, not physical-device evidence. No connected Android device; OEM, insets, camera, TalkBack and App Lock runtime acceptance remain pending.')
    (ROOT / 'output/consumer-native-summary.json').write_text(json.dumps(evidence, indent=2), encoding='utf-8')
    titles = {'home': 'Overview', 'settings': 'Settings', 'permissioninspector': 'App access',
              'wifianalyzer': 'Connection', 'welcome': 'First launch'}
    cards = []
    for file in images:
        locale, theme, screen = file.stem.split('-', 2)
        title = titles[screen] + ' · ' + locale.upper() + ' · ' + theme
        cards.append(f'<figure><figcaption>{html.escape(title)}</figcaption><img src="{file.name}" alt="{html.escape(title)}" loading="lazy" width="390" height="844"></figure>')
    page = '''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX · Native consumer UI</title><style>
    *{box-sizing:border-box}body{margin:0;background:#f5f4ef;color:#262a2e;font:16px/1.6 system-ui,sans-serif}header{padding:40px max(24px,6vw);background:#111719;color:#f0f0eb}h1{font-size:clamp(28px,4vw,46px);line-height:1.2;max-width:850px}header p{max-width:820px;color:#b2babb}a{color:inherit}nav{display:flex;flex-wrap:wrap;gap:20px}nav a{color:#ffc629}main{padding:30px max(20px,4vw);display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,320px),1fr));gap:28px}figure{margin:0;max-width:390px;justify-self:center;width:100%}figcaption{font-weight:600;padding:8px 0 14px}img{width:100%;height:auto;display:block;border:1px solid #dedfd7;border-radius:18px}footer{padding:24px 6vw;color:#5b6468}
    </style><header><nav><a href="../../app/build/outputs/apk/debug/app-debug.apk">Debug APK</a><a href="../../docs/engineering/phase-9-consumer-native-port.md">Implementation guide</a><a href="../consumer-native-summary.json">Verification evidence</a></nav><h1>The consumer design, rendered by native Compose.</h1><p>20 host renders across Arabic/English and light/dark. These use synthetic or unassessed fixtures and exclude the real app shell/system bars. They are not phone screenshots. Camera, OEM behavior, TalkBack and actual App Lock still need device acceptance.</p></header><main>''' + ''.join(cards) + f'''</main><footer>{totals['tests']} tests in current XML reports; {totals['failures']} failures, {totals['errors']} errors. Some tasks were up-to-date; the gate log records execution. Debug/release, lint/style and dependency locks passed. No overall safety score, detection-accuracy or usability winner is claimed.</footer></html>'''
    (OUTPUT / 'index.html').write_text(page, encoding='utf-8')
    print(json.dumps(dict(reports=totals, suites=suites, renders=len(images),
                          review=str(OUTPUT / 'index.html'), apks=apks)))


if __name__ == '__main__':
    build()
