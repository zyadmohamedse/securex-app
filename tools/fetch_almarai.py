"""Fetch the owner-requested typeface and its license from Google Fonts."""
from pathlib import Path
from urllib.request import urlopen
import hashlib
import json

base=Path(__file__).resolve().parents[1]/'new designs/consumer-journey-full-2026-10-20/assets/fonts'
base.mkdir(exist_ok=True)
records=[]
for filename in ['Almarai-Regular.ttf','Almarai-Bold.ttf','OFL.txt']:
    url='https://raw.githubusercontent.com/google/fonts/main/ofl/almarai/'+filename
    with urlopen(url,timeout=30) as response:
        content=response.read()
    (base/filename).write_bytes(content)
    records.append({'file':filename,'url':url,'sha256':hashlib.sha256(content).hexdigest()})
(base/'sources.json').write_text(json.dumps(records,indent=2),encoding='utf-8')
print(json.dumps({'fonts':str(base),'files':len(records)}))
