"""Make the focused Stage 4A review from the two offline galleries, without loading them into RAM."""
import json
import mmap
from pathlib import Path

base = Path(__file__).resolve().parents[3] / "output/graduation-stage-4a"
out = base / "finish"
examples = [
    ("urgent", "Home · Screen lock"),
    ("two", "Home · Two findings"),
    ("network", "Home · Open Wi-Fi"),
    ("wep", "Home · WEP"),
    ("running", "Home · Checking"),
    ("partial", "Home · Limited evidence"),
    ("failed", "Home · Save failed"),
    ("complete", "Home · Completed checks"),
    ("apk", "APK · Choose file"),
    ("apk-reading", "APK · Read file"),
    ("apk-working", "APK · Compare fingerprint"),
    ("apk-declarations", "APK · Read declarations"),
    ("apk-match", "APK · Known match"),
    ("apk-result", "APK · No match"),
    ("apk-result-fingerprints", "APK · Expand fingerprints"),
    ("apk-result-access", "APK · Expand declarations"),
    ("apk-unavailable", "APK · Comparison unavailable"),
    ("qr-permission", "QR · Camera permission"),
    ("camera", "Device · Camera access"),
    ("url-result", "Link · Inconclusive result"),
    ("measure-consent", "Network · Confirm test"),
]


def frames(folder):
    index = json.loads((folder / "captures.json").read_text(encoding="utf8"))
    wanted = {name: title.split(" · ")[0] for name, title in examples}
    sections = {"APK": "App files", "Link": "Links"}
    result = {}
    with (folder / "SecureX-4A.html").open("rb") as file, mmap.mmap(
        file.fileno(), 0, access=mmap.ACCESS_READ
    ) as html:
        for row in index:
            section = wanted.get(row["name"])
            if row["group"] != sections.get(section, section) or not row["variant"].endswith("-phone"):
                continue
            key = row["name"] + "-" + row["variant"]
            assert key not in result, key
            prefix = ('"' + row["sha256"] + '":"').encode()
            pos = html.find(prefix)
            assert pos >= 0, key
            start = pos + len(prefix)
            result[key] = html[start:html.find(b'"', start)].decode("ascii")
            assert result[key].startswith("data:image/webp;base64,UklGR")
    return result


previous = frames(base / "daylight")
current = frames(out)
assert len(current) == len(examples) * 4
template = """<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX · Home and inner screens</title>
<style>
*{box-sizing:border-box}body{margin:auto;max-width:980px;padding:16px;background:#edf3fc;color:#162342;font:15px system-ui}
header,nav{display:flex;gap:8px;align-items:center;flex-wrap:wrap}strong{font-size:24px;letter-spacing:-1px;margin-right:auto}
b{color:#ffc629}select,button{font:600 14px system-ui;border:1px solid #bbcce6;background:white;color:inherit;padding:10px;border-radius:11px;cursor:pointer}
button[aria-pressed=true]{color:white;background:#17264a}select{max-width:100%}
main{display:flex;align-items:start;justify-content:center;gap:12px;margin:16px 0}
figure{margin:0;width:min(44vw,34vh,380px)}figcaption{margin:0 0 7px;font-weight:700}
img{width:100%;border-radius:17px;display:block}nav{justify-content:center}p{text-align:center;font-size:13px;color:#47597c}
@media(max-width:640px){select{order:2;width:100%}body{padding:10px}main{gap:8px}}
</style><header><strong>Secure<b>X</b></strong><select aria-label="Screen"></select>
<button id="lang" lang="ar">العربية</button><button id="dark">Dark</button></header>
<main><figure><figcaption>Previous</figcaption><img></figure><figure><figcaption>Updated</figcaption><img></figure></main>
<nav><button id="back">Previous screen</button><span aria-live="polite"></span><button id="next">Next screen</button></nav>
<p>Native Compose captures with sample data. A single view means this state was newly captured.</p>
<script>
const pages=__PAGES__,before=__BEFORE__,after=__AFTER__,el=s=>document.querySelector(s),picker=el('select');
let arabic=false,dark=false;
pages.forEach(([id,title])=>picker.add(new Option(title,id)));
function show(n){
 const i=(n+pages.length)%pages.length;picker.selectedIndex=i;
 const [name,title]=pages[i],key=name+(arabic?'-ar':'-en')+(dark?'-dark':'-light')+'-phone';
 el('#lang').setAttribute('aria-pressed',arabic);el('#dark').setAttribute('aria-pressed',dark);
 document.querySelectorAll('img').forEach((img,k)=>{
  const src=(k?after:before)[key];img.parentElement.hidden=!src;
  if(src){img.alt=title+' · '+img.previousElementSibling.textContent;img.src=src}
 });
 el('span').textContent=(i+1)+' / '+pages.length;
}
picker.onchange=()=>show(picker.selectedIndex);
el('#back').onclick=()=>show(picker.selectedIndex-1);el('#next').onclick=()=>show(picker.selectedIndex+1);
el('#lang').onclick=()=>{arabic=!arabic;show(picker.selectedIndex)};
el('#dark').onclick=()=>{dark=!dark;show(picker.selectedIndex)};
show(0);
</script></html>"""
head, rest = template.replace("__PAGES__", json.dumps(examples)).split("__BEFORE__")
middle, tail = rest.split("__AFTER__")
with (out / "review.html").open("w", encoding="utf8") as target:
    target.write(head)
    json.dump(previous, target)
    target.write(middle)
    json.dump(current, target)
    target.write(tail)
print(len(current), "current frames and", len(previous), "earlier frames")
