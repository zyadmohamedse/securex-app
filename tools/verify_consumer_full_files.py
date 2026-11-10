"""Verify local review links, rendered dimensions and motion files."""
from pathlib import Path
from PIL import Image, ImageChops
from urllib.parse import unquote
import json
from html.parser import HTMLParser

ROOT=Path(__file__).resolve().parents[1]
BASE=ROOT/'new designs/consumer-journey-full-2026-10-20'
evidence=json.loads((BASE/'verification.json').read_text(encoding='utf-8'))
manifest=json.loads((BASE/'screen-manifest.json').read_text(encoding='utf-8'))
missing=[]
class Links(HTMLParser):
    def __init__(self):
        super().__init__()
        self.targets=[]
    def handle_starttag(self, tag, attrs):
        self.targets.extend(value for key,value in attrs if key in ('href','src') and value)
for html in [BASE/'index.html',*BASE.glob('gallery-*.html')]:
    parser=Links()
    parser.feed(html.read_text(encoding='utf-8'))
    for target in parser.targets:
        if target.startswith(('data:','http:','https:','#')):
            continue
        relative=unquote(target.split('?')[0])
        if relative and not (BASE/relative).exists():
            missing.append({'file':html.name,'target':target})
dimensions=[]
for variant in ['ar-light','ar-dark','en-light','en-dark']:
    for item in manifest['screens']:
        filename=f"{item['number']:02}-{item['id']}.png"
        with Image.open(BASE/'screens'/variant/filename) as image:
            if image.size!=(780,1688):
                dimensions.append({'file':f'{variant}/{filename}','size':image.size})
motion=[]
for file in (BASE/'motion').glob('*.gif'):
    with Image.open(file) as image:
        first=image.convert('RGB')
        image.seek(20)
        changed=ImageChops.difference(first,image.convert('RGB')).getbbox() is not None
        motion.append({'file':file.name,'frames':image.n_frames,'size':image.size,'visibleChange':changed})
result={'designs':len(manifest['screens']),'missingLocalLinks':missing,'badDimensions':dimensions,'motion':motion,'browserSummary':evidence['summary']}
(BASE/'file-verification.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
print(json.dumps({'designs':result['designs'],'missingLocalLinks':len(missing),'badDimensions':len(dimensions),'motion':motion}))
if missing or dimensions or len(motion)!=2 or any(m['frames']!=40 or not m['visibleChange'] for m in motion):
    raise SystemExit(1)
