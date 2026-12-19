"""Package native Stage 4A.5 test captures for offline review. Requires Pillow."""
import base64
import json
import zipfile
from pathlib import Path

from PIL import Image

root = Path(__file__).resolve().parents[3]
out = root / "output/graduation-stage-4a/results"
reference = out.parent / "art-direction/results-review.png"
pages = {
    "results": "All results",
    "detail": "Finding details",
    "detail-steps": "Manual steps",
    "proof": "Confirmed recheck",
    "changes": "Device changes",
    "findings": "Findings",
    "protection": "Device protection",
    "scan": "Phone scan result",
    "results-evidence": "Expanded evidence",
    "results-rules": "Assessment rules",
    "context": "Additional information",
    "filters": "Device filter",
    "optional": "Optional review and connection help",
    "usb": "USB debugging",
    "network": "Wi-Fi review",
    "unknown": "Unconfirmed recheck",
    "wifi-proof": "New Wi-Fi reading",
    "unchanged": "Unchanged screen lock",
    "previous": "Earlier concern",
    "manual": "Settings unavailable",
    "failed": "Save failed",
    "empty": "No changes yet",
}
sizes = {
    "ar": ("Arabic · 412 × 892", (824, 1784)),
    "en": ("English · 360 × 800", (360, 800)),
    "large-ar": ("Arabic · 320 × 640 · 2× type", (320, 640)),
    "narrow-en": ("English · 320 × 640 · 1.6× type", (320, 640)),
    "wide-ar": ("Arabic · 800 × 360", (800, 360)),
}
def encoded(path):
    return "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode("ascii")

images = {}
with zipfile.ZipFile(out / "SecureX-Results.zip", "w", zipfile.ZIP_DEFLATED) as bundle:
    for prefix, (_, expected) in sizes.items():
        for page in list(pages)[:22 if prefix in ("ar", "en") else 9]:
            for theme in ("dark", "light"):
                name = f"{prefix}-{theme}-{page}"
                path = out / f"{name}.png"
                with Image.open(path) as im:
                    assert im.size == expected, (path, im.size)
                    assert len(im.convert("RGB").getcolors(1 << 20)) > 100
                    im.load()
                images[name] = encoded(path)
                bundle.write(path, path.name)

assert len(images) == 142
images["reference"] = encoded(reference)
for locale in ("ar", "en"):
    for theme in ("dark", "light"):
        frames = [Image.open(out / f"{locale}-{theme}-{page}.png").convert("RGB")
                  for page in ("results", "detail", "proof", "changes")]
        w, h = frames[0].size
        gap = w // 26
        sheet = Image.new("RGB", (w * 4 + gap * 5, h + 2 * gap),
                          "#202a40" if theme == "dark" else "#d5dfed")
        for i, frame in enumerate(frames):
            sheet.paste(frame, (gap + (gap + w)*i, gap))
        sheet.save(out / f"SecureX-Results-{locale}-{theme}.png")

template = """<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX · Results and verification</title>
<style>
*{box-sizing:border-box}body{background:#080e1e;color:#fff;font:16px/1.5 system-ui;margin:0 auto;max-width:1020px;padding:20px}
header,nav,main{display:flex;gap:12px;flex-wrap:wrap;align-items:center}header{justify-content:space-between}
h1{margin:0;font-size:24px;letter-spacing:-1px}b{color:#ffc629}small,footer{color:#b7c6e1}nav{margin:22px 0 10px}
button,select{font:600 14px system-ui;color:inherit;background:#18243e;min-height:46px;border:1px solid #344462;border-radius:11px;padding:9px 13px;cursor:pointer}
select{flex:1 0 220px;max-width:100%}button:focus-visible,select:focus-visible,a:focus-visible{outline:3px solid #ffc629}
button:hover{background:#293952}main{justify-content:center;align-items:flex-start;gap:24px}
figure{flex:1 1 300px;max-width:432px;margin:0}figcaption{font-weight:600;margin:8px 0}
img{width:100%;display:block;border-radius:16px;border:1px solid #293952}main.wide figure{flex-basis:100%;max-width:800px}
footer{font-size:14px;margin:20px auto;max-width:880px}
</style>
<header><h1>Secure<b>X</b> &nbsp; / &nbsp; 4A.5</h1><small>Android Compose · Sample observations</small></header>
<nav><select id="size" aria-label="Language and window size"></select>
<select id="page" aria-label="Screen"></select><button id="prev" aria-label="Previous screen">←</button>
<button id="next" aria-label="Next screen">→</button><button id="ref">Compare B2</button></nav>
<main id="view" aria-live="polite"></main>
<footer>Each image opens at full resolution. The first two sizes include the complete journey. Smaller windows show the core screens and expanded details. Only the concept includes simulated system bars. No live device or detector data.</footer>
<script>
const pages=__PAGES__, sizes=__SIZES__, images=__IMAGES__;
const control=id=>document.getElementById(id), size=control('size'), page=control('page'), view=control('view');
for(const [id,label] of Object.entries(sizes))size.add(new Option(label,id));
function display(compare=false){
 for(const a of view.querySelectorAll('a')) URL.revokeObjectURL(a.href);
 view.replaceChildren(); view.className=size.value==='wide-ar'?'wide':'';
 const panels=compare?[['reference','Approved B2'],['ar-dark-results','Native Android']]:
 ['dark','light'].map(t=>[size.value+'-'+t+'-'+page.value,pages[page.value]+' · '+t]);
 for(const [key,title] of panels){
  const f=document.createElement('figure'),cap=document.createElement('figcaption'),a=document.createElement('a'),im=new Image();
  cap.textContent=title;im.alt=title;im.src=images[key];a.href=URL.createObjectURL(new Blob([Uint8Array.from(atob(images[key].split(',')[1]),c=>c.charCodeAt(0))],{type:'image/png'}));
  a.target='_blank';a.rel='noopener';a.append(im);f.append(cap,a);view.append(f);
 }
}
function choose(){
 const last=page.value;page.replaceChildren();
 for(const [id,label] of Object.entries(pages))if(images[size.value+'-dark-'+id])page.add(new Option(label,id));
 if([...page.options].some(o=>o.value===last))page.value=last;
 display();
}
size.onchange=choose;page.onchange=()=>display();
for(const [id,step] of [['prev',-1],['next',1]])control(id).onclick=()=>{page.selectedIndex=(page.selectedIndex+step+page.length)%page.length;display()};
control('ref').onclick=()=>{size.value='ar';choose();page.value='results';display(true)};
choose();
</script></html>"""
template = template.replace("__PAGES__", json.dumps(pages)).replace(
    "__SIZES__", json.dumps({k: v[0] for k, v in sizes.items()}))
(out / "SecureX-Results.html").write_text(template.replace("__IMAGES__", json.dumps(images)), encoding="utf-8")
print("Verified and packaged", len(images)-1, "Android captures.")
