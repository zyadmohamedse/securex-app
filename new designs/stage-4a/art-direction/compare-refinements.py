"""Compare two offline 4A galleries. Uses embedded WebPs so earlier captures stay reproducible."""
import base64
import hashlib
import io
import json
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont, ImageOps

root = Path(__file__).resolve().parents[3]
base = root / "output/graduation-stage-4a"
out = base / "polish"
fonts = root / "core/designsystem/src/main/res/font"
candidates = [
    "url-phishing-result", "url-offline", "url-no-risk-result", "sms-link", "qr-decoded",
    "apk-unreadable", "running", "unassessed", "results", "proof", "changes",
    "camera", "requested", "device-guide-example", "pattern", "disconnected", "1", "13",
    "certificate-review", "setup", "language", "history-list", "history", "privacy",
]


def font(size, weight=700):
    return ImageFont.truetype(str(fonts / f"manrope_{weight}.ttf"), size)


def load(folder):
    index = json.loads((folder / "captures.json").read_text(encoding="utf8"))
    rows = {(x["group"], x["name"], x["variant"]): x for x in index}
    assert len(rows) == len(index)
    contents = (folder / "SecureX-4A.html").read_text(encoding="utf8")
    data = json.loads(contents.split(",images=", 1)[1].split(",find=q=>", 1)[0])
    return rows, data


old, before = load(base / "final")
new, after = load(out)
assert not old.keys() - new.keys()
selected = []
changed = 0
for key, row in new.items():
    path = root / row["png"]
    assert hashlib.sha256(path.read_bytes()).hexdigest() == row["sha256"], path
    if key not in old or row["sha256"] == old[key]["sha256"]:
        continue
    changed += 1
    if key[1] in candidates and key[2] == "en-dark-phone":
        selected.append([key[1], row["title"], before[old[key]["sha256"]], after[row["sha256"]]])
selected.sort(key=lambda entry: candidates.index(entry[0]))
assert len(selected) == len(candidates), set(candidates) - {x[0] for x in selected}
print(len(old), "prior renders,", changed, "updated files,", len(new) - len(old), "additional renders")
print("Changed hashes include data, time, fixture and rendering differences.")
template = """<!doctype html><html lang="en"><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX · Refinements</title>
<style>
*{box-sizing:border-box}body{margin:auto;padding:18px;max-width:910px;background:#0b1328;color:white;font:16px system-ui}
header,nav,main{display:flex;gap:12px;align-items:center}header{justify-content:space-between;flex-wrap:wrap}
strong{font-size:25px;letter-spacing:-1px}b{color:#ffc629}select,button{font:inherit;cursor:pointer}
select{padding:10px;max-width:65vw;background:#17253d;color:white;border:1px solid #637397;border-radius:10px}
button{border:none;background:#ffc629;color:#10172b;padding:10px 15px;border-radius:10px}
main{align-items:start;justify-content:center}figure{width:min(43vw,35vh);margin:14px 0 0}
img{width:100%;display:block;border-radius:15px}figcaption{font-weight:700;margin:0 0 8px}p{color:#c3d3ec;font-size:14px}
nav{justify-content:center}button:focus-visible,select:focus-visible{outline:3px solid white;outline-offset:3px}
</style><header><strong>Secure<b>X</b></strong><select aria-label="Example"></select></header>
<main><figure><figcaption>Stage 4A</figcaption><img id="a"></figure>
<figure><figcaption><b>Refined</b></figcaption><img id="b"></figure></main>
<p>Native Compose captures with synthetic data. Some examples differ in timestamp, content or scroll position.</p>
<nav><button id="prev">Previous</button><span aria-live="polite"></span><button id="next">Next</button></nav>
<script>
const rows=__PAIRS__,el=s=>document.querySelector(s),picker=el('select');
rows.forEach(([key,title],i)=>picker.add(new Option(title,i)));
function show(n){
 const i=(n+rows.length)%rows.length;picker.selectedIndex=i;
 const [,title,a,b]=rows[i];el('#a').src=a;el('#b').src=b;
 el('#a').alt=title+' before';el('#b').alt=title+' after';
 el('span').textContent=(i+1)+' / '+rows.length;
}
picker.onchange=()=>show(picker.selectedIndex);
el('#prev').onclick=()=>show(picker.selectedIndex-1);
el('#next').onclick=()=>show(picker.selectedIndex+1);
show(0);
</script></html>"""
(out / "side-by-side.html").write_text(template.replace("__PAIRS__", json.dumps(selected)), encoding="utf8")


def board(name, title, screens, variant):
    width, height = 1376, 1100
    canvas = Image.new("RGB", (width, height), "#101a32")
    draw = ImageDraw.Draw(canvas)
    logo = Image.open(root / "core/designsystem/src/main/res/drawable-nodpi/sx_wordmark_on_dark.png").convert("RGBA")
    logo.thumbnail((204, 60), Image.Resampling.LANCZOS)
    canvas.paste(logo, (48, 40), logo)
    draw.text((width - 48, 65), "STAGE 4A    /    ANDROID", font=font(20), anchor="rm", fill="#ffda67")
    draw.text((48, 123), title, font=font(42, 800), fill="white")
    for i, (screen, label) in enumerate(screens):
        item = next(row for (_, key, ver), row in new.items() if key == screen and ver == variant)
        data = after[item["sha256"]].split(",")[1]
        img = Image.open(io.BytesIO(base64.b64decode(data))).convert("RGB")
        img = ImageOps.contain(img, (402, 796), Image.Resampling.LANCZOS)
        x = 256 + 432 * i
        draw.text((x, 213), label, anchor="mm", font=font(24), fill="#cbdcf7")
        corner = Image.new("L", img.size, 0)
        ImageDraw.Draw(corner).rounded_rectangle((0, 0, img.width-1, img.height-1), radius=23, fill=255)
        canvas.paste(img, (x - img.width//2, 248), corner)
    draw.text((48, 1063), "Native Compose renders   /   Synthetic examples", font=font(17, 500), fill="#cbdcf7")
    canvas.save(out / name)


board("decisions.png", "Link results", [
    ("url-phishing-result", "High risk"), ("url-offline", "Inconclusive"), ("url-no-risk-result", "No significant risk")
], "en-dark-phone")
board("follow-up.png", "Review and follow-up", [
    ("results", "All results"), ("camera", "App permissions"), ("proof", "After a recheck")
], "ar-light-phone")
board("details.png", "Inside the app", [
    ("device-guide-example", "Reading a link"), ("pattern", "App Lock"), ("1", "App internet rules")
], "en-dark-phone")
