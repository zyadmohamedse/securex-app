"""Build the full visual proposal, preserving the original six-screen preview."""
from pathlib import Path
import importlib.util
import json
import hashlib

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'new designs/consumer-journey-full-2026-10-20'
spec = importlib.util.spec_from_file_location('consumer_report', ROOT / 'tools/build_consumer_security_report.py')
report = importlib.util.module_from_spec(spec)
spec.loader.exec_module(report)

def build():
    prior = ROOT / 'new designs/redesign-v3-2026-10-12/assets'
    assets = BASE / 'assets'
    data = {
        'art': {n: report.uri(assets / f'{n}.png') for n in ['welcome', 'permissions', 'qr']},
        'icons': {p.stem: p.read_text(encoding='utf-8') for p in (ROOT / 'new designs/assets/icons').glob('*.svg')},
        'brands': {p.stem: p.read_text(encoding='utf-8') for p in (assets / 'brands').glob('*.svg')},
        'logoLight': report.uri(prior / 'wordmark-light.svg'),
        'logoDark': report.uri(prior / 'wordmark-dark.svg'),
        'appIcon': report.uri(ROOT / 'new designs/assets/logo/app-icon.svg'),
        'researchSources': [s for s in report.DATA['sources'] if s['id'] in {'S24', 'S56', 'S61', 'S62', 'S65'}],
    }
    js = (BASE / 'src/journey.js').read_text(encoding='utf-8').split('let playing=null;')[0]
    js += '\n' + (BASE / 'src/full-journey.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/flat-journey.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/native-refinement.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/content-workspace.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/final-polish.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/lock-complete.js').read_text(encoding='utf-8')
    js += '\n' + (BASE / 'src/viewer.js').read_text(encoding='utf-8')
    html = (BASE / 'src/viewer.html').read_text(encoding='utf-8')
    replacements = {'REGULAR': report.uri(prior / 'regular.ttf'), 'SEMIBOLD': report.uri(prior / 'semibold.ttf'),
        'CSS': '\n'.join((BASE / 'src' / name).read_text(encoding='utf-8') for name in ['journey.css', 'motion.css', 'flat.css', 'native.css', 'native-density.css', 'native-polish.css', 'freestanding-scan.css', 'final-polish.css']),
        'DATA': json.dumps(data, ensure_ascii=False).replace('</', '<\\/'), 'JS': js}
    for k, v in replacements.items():
        html = html.replace('{{' + k + '}}', v)
    arabic_range='U+0600-06FF,U+0750-077F,U+08A0-08FF,U+FB50-FDFF,U+FE70-FEFF'
    font_css=''.join('@font-face{font-family:Almarai;font-style:normal;font-weight:'+weight+';src:url('+report.uri(assets/'fonts'/filename)+');unicode-range:'+arabic_range+'}' for filename,weight in [('Almarai-Regular.ttf','400'),('Almarai-Bold.ttf','600 700')])
    html=html.replace('</style>',font_css+'</style>',1)
    (BASE / 'index.html').write_text(html, encoding='utf-8')
    hashes = {str(p.relative_to(BASE)).replace('\\', '/'): hashlib.sha256(p.read_bytes()).hexdigest() for p in assets.rglob('*') if p.is_file()}
    (BASE / 'asset-hashes.json').write_text(json.dumps(hashes, indent=2), encoding='utf-8')
    print(json.dumps({'file': str(BASE / 'index.html'), 'bytes': len(html.encode('utf-8'))}))

if __name__ == '__main__':
    build()
