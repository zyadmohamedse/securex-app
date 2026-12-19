"""Package native Stage 4A.6 test captures for offline review. Requires Pillow."""
import base64
import json
import zipfile
from pathlib import Path

from PIL import Image

root = Path(__file__).resolve().parents[3]
out = root / "output/graduation-stage-4a/device"
reference = out.parent / "art-direction/device-review.png"
pages = {
    "device-root-finding": "Device · review screen lock",
    "device-root": "Device · first check",
    "device-root-tools": "Device · tools",
    "device-root-error": "Device · retry",
    "uninspected": "By app · before inspection",
    "access": "Visible apps",
    "groups": "By permission",
    "app": "App details",
    "camera": "Camera access",
    "steps": "Settings unavailable · manual steps",
    "requested": "Microphone · requested only",
    "unknown": "Location · grant unknown",
    "declarations": "Declared and reported access",
    "source": "Installation source",
    "special": "Special access",
    "empty": "No visible apps",
    "no-match": "No search matches",
    "no-access": "No observed special access",
    "failed": "Inspection failed",
    "device-guidance": "Additional protection",
    "device-steps": "Manual developer steps",
    "device-safety-guide": "Safety guide",
    "device-guide-example": "Safety guide · camera example",
    "consent": "App Lock · consent",
    "consent-actions": "Consent · choices",
    "privacy": "App Lock · privacy",
    "activation": "Accessibility · activation",
    "denied": "Accessibility · settings unavailable",
    "pin": "Create a PIN",
    "confirm": "Confirm a PIN",
    "pattern": "Create a pattern",
    "challenge": "App challenge",
    "wrong": "Incorrect PIN",
    "cooldown": "Retry countdown",
    "manage": "Selected apps",
    "manage-filter": "App choices · unselected filter",
    "disconnected": "Service disconnected",
    "blocked": "Challenge blocked",
    "methods": "Unlock method and biometrics",
    "options": "Protection and recovery",
    "code": "One-time code · synthetic",
    "reset": "Reset methods",
    "unreadable": "Unreadable lock settings",
    "disable": "Disable and delete lock data",
    "disable-actions": "Disable · confirmation"
}
compact = ["access", "app", "camera", "groups", "consent", "pin", "pattern", "challenge",
           "manage", "reset", "disable", "consent-actions", "disable-actions",
           "manage-filter"]
sizes = {
    "ar": ("Arabic · 390 × 844", (390, 844)),
    "en": ("English · 390 × 844", (390, 844)),
    "large-ar": ("Arabic · 320 × 640 · 2× type", (320, 640)),
    "narrow-en": ("English · 320 × 640 · 1.6× type", (320, 640)),
    "wide-ar": ("Arabic · 800 × 360", (800, 360)),
}
def encoded(path):
    return "data:image/png;base64," + base64.b64encode(path.read_bytes()).decode("ascii")

images = {}
with zipfile.ZipFile(out / "SecureX-Device.zip", "w", zipfile.ZIP_DEFLATED) as bundle:
    for prefix, (_, expected) in sizes.items():
        for page in pages if prefix in ("ar", "en") else compact:
            for theme in ("dark", "light"):
                name = f"{prefix}-{theme}-{page}"
                path = out / f"{name}.png"
                with Image.open(path) as im:
                    assert im.size == expected, (path, im.size)
                    assert len(im.convert("RGB").getcolors(1 << 20)) > 100
                    im.load()
                images[name] = encoded(path)
                bundle.write(path, path.name)

assert len(images) == len(pages)*4 + len(compact)*6
images["reference"] = encoded(reference)
for locale in ("ar", "en"):
    for theme in ("dark", "light"):
        frames = [Image.open(out / f"{locale}-{theme}-{page}.png").convert("RGB")
                  for page in ("device-root-finding", "camera", "manage", "reset")]
        w, h = frames[0].size
        gap = w // 26
        sheet = Image.new("RGB", (w * 4 + gap * 5, h + 2 * gap),
                          "#202a40" if theme == "dark" else "#d5dfed")
        for i, frame in enumerate(frames):
            sheet.paste(frame, (gap + (gap + w)*i, gap))
        sheet.save(out / f"SecureX-Device-{locale}-{theme}.png")

template = """<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX · Device and app protection</title>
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
<header><h1>Secure<b>X</b> &nbsp; / &nbsp; 4A.6</h1><small>Android Compose · Sample observations</small></header>
<nav><select id="size" aria-label="Language and window size"></select>
<select id="page" aria-label="Screen"></select><button id="prev" aria-label="Previous screen">←</button>
<button id="next" aria-label="Next screen">→</button><button id="ref">Compare B2</button></nav>
<main id="view" aria-live="polite"></main>
<footer>Each image opens at full resolution. The first two sizes include the complete journey. Smaller windows show selected flows. PIN and recovery examples are synthetic. Only the concept includes simulated system bars. No live device or detector data.</footer>
<script>
const pages=__PAGES__, sizes=__SIZES__, images=__IMAGES__;
const control=id=>document.getElementById(id), size=control('size'), page=control('page'), view=control('view');
for(const [id,label] of Object.entries(sizes))size.add(new Option(label,id));
function display(compare=false){
 for(const a of view.querySelectorAll('a')) URL.revokeObjectURL(a.href);
 view.replaceChildren(); view.className=size.value==='wide-ar'?'wide':'';
 const panels=compare?[['reference','Approved B2'],['ar-dark-device-root-finding','Native Android']]:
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
control('ref').onclick=()=>{size.value='ar';choose();page.value='device-root-finding';display(true)};
choose();
</script></html>"""
template = template.replace("__PAGES__", json.dumps(pages)).replace(
    "__SIZES__", json.dumps({k: v[0] for k, v in sizes.items()}))
(out / "SecureX-Device.html").write_text(template.replace("__IMAGES__", json.dumps(images)), encoding="utf-8")
print("Verified and packaged", len(images)-1, "Android captures.")
