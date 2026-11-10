"""Build a local-only viewer for synthetic Compose screenshots and their element bounds.

Usage: python tools/build_ui_audit_gallery.py <directory containing ui-audit>
No network, private app data, or third-party assets are used.
"""

import argparse
import json
from pathlib import Path


def build(directory: Path) -> dict:
    records = []
    for path in sorted(directory.glob("ui-audit/*/*.json")):
        png = path.with_suffix(".png")
        if not png.exists():
            continue
        record = json.loads(path.read_text(encoding="utf-8-sig"))
        record["image"] = png.relative_to(directory).as_posix()
        record["filename"] = path.stem
        records.append(record)
    if not records:
        raise ValueError("No matching synthetic screenshot/semantics pairs")
    payload = json.dumps(records, ensure_ascii=False).replace("</", "<\\/")
    page = '''<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>SecureX UI inspection</title>
<style>
body{font:16px system-ui;margin:0;background:#eef1f3;color:#15202b}header{position:sticky;top:0;background:white;padding:16px;z-index:2;border-bottom:1px solid #bac4ce}h1{font-size:22px;margin:0 0 8px}select,input,button{font:inherit;padding:8px;margin:4px}#grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(220px,1fr));gap:16px;padding:16px}article{background:white;padding:12px;border-radius:12px}article button{display:block;width:100%;margin:0;border:0;background:white;cursor:pointer}article img{width:100%;max-height:450px;object-fit:contain}article p{font-size:13px;overflow-wrap:anywhere}dialog{width:94vw;max-width:1400px;height:90vh;padding:16px;border:0;border-radius:12px}dialog::backdrop{background:#0009}.inspect{display:grid;grid-template-columns:minmax(250px,1fr) minmax(300px,1fr);gap:16px}.picture{position:relative;align-self:start}.picture img{width:100%;display:block}.picture svg{position:absolute;inset:0;width:100%;height:100%;pointer-events:none}table{border-collapse:collapse;width:100%;font-size:13px}td,th{border-bottom:1px solid #ddd;padding:8px;text-align:left;overflow-wrap:anywhere}.details{max-height:75vh;overflow:auto}@media(max-width:700px){.inspect{display:block}}
</style><header><h1>SecureX UI inspection · synthetic fixtures</h1>
<div>Real-device captures of existing screens. Inert callbacks; no owner data or camera frames. Bounds are pixels, not a TalkBack or touch-target verdict.</div>
<select id="config" aria-label="Configuration"><option value="">All configurations</option></select>
<select id="screen" aria-label="Screen"><option value="">All screens</option></select>
<input id="search" placeholder="Find visible text" aria-label="Find visible text"><span id="count"></span></header>
<main id="grid"></main><dialog id="dialog"><button id="close">Close</button><label><input id="bounds" type="checkbox" checked> Show clickable element bounds</label><h2 id="title"></h2><div class="inspect"><div class="picture"><img id="large" alt="Selected synthetic screen"><svg id="overlay"></svg></div><div class="details"><table><thead><tr><th>Label / text</th><th>Role / state</th><th>Bounds (px)</th></tr></thead><tbody id="nodes"></tbody></table></div></div></dialog>
<script id="records" type="application/json">PAYLOAD</script><script>
const records=JSON.parse(document.querySelector('#records').textContent);
const el=id=>document.getElementById(id);let selected;
for(const [key,id] of [['configuration','config'],['screen','screen']])for(const v of [...new Set(records.map(r=>r[key]))].sort()){const o=document.createElement('option');o.value=v;o.textContent=v;el(id).append(o)}
function text(n){return [...(Array.isArray(n.text)?n.text:[n.text||'']),...(Array.isArray(n.description)?n.description:[n.description||''])].filter(Boolean).join(' · ')}
function overlay(){el('overlay').replaceChildren();if(!selected||!el('bounds').checked)return;el('overlay').setAttribute('viewBox',`0 0 ${selected.widthPx} ${selected.heightPx}`);for(const n of selected.nodes.filter(n=>n.clickable)){const b=n.boundsPx;if(!b)continue;const rect=document.createElementNS('http://www.w3.org/2000/svg','rect');for(const [k,v] of Object.entries({x:b[0],y:b[1],width:b[2]-b[0],height:b[3]-b[1],fill:'none',stroke:'#e60076','stroke-width':3}))rect.setAttribute(k,v);el('overlay').append(rect)}}
function open(r){selected=r;el('title').textContent=`${r.configuration} / ${r.filename}`;el('large').src=r.image;el('nodes').replaceChildren();for(const n of r.nodes.filter(n=>text(n)||n.clickable||n.role)){const tr=document.createElement('tr');const state=['role','selected','toggleState','disabled','clickable'].filter(k=>n[k]!==undefined).map(k=>`${k}: ${n[k]}`).join(', ');for(const value of [text(n),state,JSON.stringify(n.boundsPx)]){const td=document.createElement('td');td.textContent=value;tr.append(td)}el('nodes').append(tr)}overlay();el('dialog').showModal()}
function render(){el('grid').replaceChildren();const q=el('search').value.toLowerCase();const shown=records.filter(r=>(!el('config').value||r.configuration===el('config').value)&&(!el('screen').value||r.screen===el('screen').value)&&(!q||r.nodes.some(n=>text(n).toLowerCase().includes(q))));el('count').textContent=`${shown.length} captures`;for(const r of shown){const card=document.createElement('article'),button=document.createElement('button'),img=document.createElement('img'),p=document.createElement('p');img.src=r.image;img.loading='lazy';img.alt=`${r.configuration} ${r.filename}`;p.textContent=`${r.configuration} / ${r.filename}`;button.append(img,p);button.onclick=()=>open(r);card.append(button);el('grid').append(card)}}
for(const id of ['config','screen','search'])el(id).oninput=render;el('close').onclick=()=>el('dialog').close();el('bounds').onchange=overlay;render();
</script></html>'''.replace("PAYLOAD", payload)
    (directory / "gallery.html").write_text(page, encoding="utf-8")
    summary = {
        "capturePairs": len(records),
        "screens": sorted({r["screen"] for r in records}),
        "configurations": sorted({r["configuration"] for r in records}),
        "byConfiguration": {c: sum(r["configuration"] == c for r in records)
                            for c in sorted({r["configuration"] for r in records})},
        "limits": "Synthetic fixtures, inert callbacks; expanded/scroll/dialog roots separate. No real app inventory, camera frames or TalkBack result."
    }
    (directory / "catalogue.json").write_text(json.dumps(summary, indent=2), encoding="utf-8")
    return summary


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("directory", type=Path)
    args = parser.parse_args()
    print(json.dumps(build(args.directory), indent=2))

