"""Build an offline Stage 4A review from host-rendered Compose PNGs. Requires Pillow."""
import ast
import base64
import hashlib
import io
import json
import re
import sys
from pathlib import Path

from PIL import Image

here = Path(__file__).resolve().parent
root = here.parents[2]
base = root / "output/graduation-stage-4a"
finish = "--finish" in sys.argv
daylight = finish or "--daylight" in sys.argv
refined = daylight or "--refined" in sys.argv
cache = Path(sys.argv[sys.argv.index("--cache") + 1]) if "--cache" in sys.argv else None
out = base / ("finish" if finish else "daylight" if daylight else "polish" if refined else "final")
out.mkdir(exist_ok=True)
groups = {}
images = {}
index = []
paths = {}


def earlier(name):
    # Reuse the precise ordering and captions of the two earlier evidence sets.
    tree = ast.parse((here / (name + "-gallery.py")).read_text(encoding="utf8"))
    return next(ast.literal_eval(line.value) for line in tree.body if isinstance(line, ast.Assign)
                and getattr(line.targets[0], "id", None) == "pages")


def encode(path):
    data = path.read_bytes()
    digest = hashlib.sha256(data).hexdigest()
    if digest not in images:
        with Image.open(io.BytesIO(data)) as image:
            image.load()
            assert image.width > 250 and image.height > 250, path
            assert image.convert("L").getextrema()[1] - image.convert("L").getextrema()[0] > 50
            cached = cache / (digest + ".webp") if cache else None
            if cached and cached.exists():
                encoded = cached.read_bytes()
                with Image.open(io.BytesIO(encoded)) as previous:
                    assert previous.format == "WEBP" and previous.size == image.size
                    assert previous.convert("RGBA").tobytes() == image.convert("RGBA").tobytes(), path
            else:
                buf = io.BytesIO()
                image.save(buf, "WEBP", lossless=True, method=2)
                encoded = buf.getvalue()
        images[digest] = "data:image/webp;base64," + base64.b64encode(encoded).decode()
    return digest


def add(group, folder, pages):
    for name, title in pages.items():
        variants = {}
        for path in sorted(folder.glob("*-" + name + ".png")):
            match = re.fullmatch(r"(.+?)-(dark|light)-" + re.escape(name), path.stem)
            if not match:
                continue
            layout, mode = match.groups()
            lang = "ar" if "ar" in layout.split("-") else "en"
            if layout in ("ar", "en"):
                variant = "phone"
            elif layout == "ar-360":
                variant = "360"
            elif "wide" in layout or "landscape" in layout:
                variant = "wide"
            else:
                variant = "large"
            key = lang + "-" + mode + "-" + variant
            assert key not in variants
            variants[key] = encode(path)
            paths[group, name, key] = path
            index.append(dict(group=group, name=name, title=title, variant=key,
                              png=path.relative_to(root).as_posix(), sha256=variants[key]))
        assert "ar-dark-phone" in variants, (name, folder)
        if name not in ("9-blocked", "2-interval", "2-expanded", "2-blocked-count"):
            assert all(l + "-" + m + "-phone" in variants for l in ("ar", "en")
                       for m in ("dark", "light")), name
        groups.setdefault(group, []).append([name, title, variants])


current = base / "final/native"
add("First use", current, dict(welcome="Welcome", setup="Optional access",
                               **{"setup-error": "Save failed", "setup-continue": "Continue to Home"}))
add("Home", base / "native", dict(
    first="First visit", urgent="Review screen lock", two="Two actions", running="Refresh in progress",
    failed="Save failed", read="Cannot read saved check", partial="Limited evidence",
    unassessed="Unassessed", previous="Earlier concern", network="Network finding",
    complete="Completed checks", **({"wep": "Outdated Wi-Fi encryption"} if finish else {})))
add("Results", base / "results", earlier("results"))
devices = earlier("device")
split = list(devices).index("consent")
add("Device", base / "device", dict(list(devices.items())[:split]))
add("App Lock", base / "device", dict(list(devices.items())[split:]))
network = root / "output/network-fidelity/native"
add("Network", current, {"network-overview": "Before a check"})
add("Network", network, {"0": "Connected now", "7": "Test options", "5": "Checking",
                         "4": "Saved result", "19": "VPN access declined"})
add("Network", root / "output/network-action/native", {
    "review": "Open Wi-Fi", "limited": "Strength unknown", "offline": "Offline",
    "error": "Save failed", "retained": "Earlier concern", "proxy": "Proxy detected",
    "details": "Connection facts", "router-progress": "Router test",
    "https-progress": "HTTPS test", "active-results": "Optional results",
    "certificate-review": "Certificate review",
    **({"measure-consent": "Speed test confirmation"} if finish else {}),
    **({"inconclusive": "Optional test inconclusive"} if refined else {})})
add("App internet", network, {
    "1": "Edit rules", "1-off": "Blocking stopped", "2": "Activity", "2-interval": "Selected interval",
    "2-expanded": "History", "2-blocked-count": "Blocked packets", "9": "App usage",
    "9-blocked": "Blocked attempts"})
add("Diagnostics", network, {
    "6": "Tools", "8": "Visible devices", "10": "Speed test", "11": "Public IP",
    "17": "Speed service unavailable", "18": "Local addresses", "12": "DNS lookup",
    "12-consent": "Lookup consent", "13": "Waiting for DNS", "14": "DNS result",
    "14-details": "Answer details", "3": "Private DNS", "16": "Router settings"})
add("Links", current, {
    "content": "Content", "content-tools": "Other tools", "url": "Link input",
    "url-filled": "Review destination", "url-shared": "Shared draft", "url-loading": "Checking",
    "url-phishing-result": "Phishing signal", "url-result": "Inconclusive",
    "url-no-risk-result": "No match", "url-offline": "Online check unavailable",
    "url-error": "Check failed"})
add("QR", current, {
    "qr-permission": "Camera access", "qr-denied": "Permission declined", "qr-error": "Camera error",
    "qr-decoded": "Destination", "qr-decoded-long": "Long URL", "qr-decoded-long-disclosure": "Disclosure",
    "qr-decoded-long-action": "Submit action", "qr-unsupported": "Unsupported code"})
add("Messages", current, {
    "sms": "Message input", "sms-result": "Message result", "sms-link": "Embedded link",
    "sms-link-long": "Exact link", "sms-draft": "Separate draft · local configuration",
    "sms-error": "Invalid share"})
add("App files", current, {
    "apk": "Choose APK", "apk-publisher": "Publisher selection",
    **({"apk-reading": "Reading the file"} if finish else {}),
    "apk-working": "Fingerprint comparison",
    **({"apk-declarations": "Reading declarations"} if finish else {}),
    "apk-match": "Known match", "apk-result": "No match", "apk-too-large": "Size limit",
    **({"apk-result-fingerprints": "Fingerprint details",
        "apk-result-access": "Declared access"} if finish else {}),
    "apk-unavailable": "Comparison unavailable", "apk-unreadable": "Unreadable file",
    "apk-picker-error": "File picker unavailable"})
add("Settings", current, {
    "settings": "Settings", "appearance": "Theme previews", "language": "Language",
    "capabilities": "Access setup", "settings-error": "Read failed",
    "settings-save-error": "Write failed", "settings-help": "Help expanded",
    "privacy": "Privacy", "privacy-policy": "Full policy", "about": "About SecureX"})
add("Data", current, {
    "history": "Saving off", "history-empty": "Empty history", "history-list": "Saved links",
    "history-list-expanded": "Link details", "history-paused": "Retained entries",
    "history-error": "History unavailable", "data": "Data controls", "data-on": "Saving enabled",
    "data-error": "Consent unavailable", "health-confirm": "Delete phone checks",
    "health-confirm-actions": "Phone check choices", "data-confirm": "Clear link history",
    "data-confirm-actions": "History choices"})

# Same task comparisons. Sample dates, devices and findings can differ.
comparisons = [
    ("Failed save", "B3", "native/en-light-failed"),
    ("Refresh in progress", "B2", "native/en-light-running"),
    ("Unknown checks", "B4", "native/en-narrow-true"),
    ("Finding and All results", "B1", "native/en-light-urgent"),
    ("Device action", "11", "device/en-light-device-root-finding"),
    ("QR disclosure", "40", "final/native/ar-double-dark-qr-decoded-long-disclosure"),
    ("Delete or cancel", "48", "final/native/ar-double-light-health-confirm-actions"),
]
if not daylight:
    pairs = []
    for title, old, new in comparisons:
        def sample(label, path):
            src = images[encode(path)]
            return f'<figure><figcaption>{label}</figcaption><img alt="{title} · {label}" src="{src}"></figure>'
        pairs.append(f"<section><h2>{title}</h2>" + sample("Before", base / "before" / (old + ".png"))
                     + sample("Stage 4A", base / (new + ".png")) + "</section>")
    (out / "comparisons.html").write_text(
        """<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
    <title>SecureX · Design review</title><style>
    body{background:#10172b;color:#e8efff;font:16px system-ui;max-width:860px;margin:auto;padding:16px}
    section{display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-bottom:32px}
    h2{grid-column:1/-1}figure{margin:0}img{width:100%;border-radius:14px}figcaption{margin-bottom:9px;color:#ffda67}
    </style><h1>SecureX · Design review</h1>
    <p>Same task, different synthetic examples. Dates, exact evidence, viewport and text size can vary.
    QR and deletion show the scrolled position. These comparisons cannot measure participant performance.</p>"""
        + "".join(pairs) + "</html>", encoding="utf8")
images = {k: images[k] for k in dict.fromkeys(item["sha256"] for item in index)}
template = (here / "review-template.html").read_text(encoding="utf8")
if refined:
    template = template.replace("STAGE 4A", "STAGE 4A · REFINED").replace("4A review", "4A refinements")
if daylight:
    template = (template.replace("STAGE 4A · REFINED", "STAGE 4A · DAYLIGHT")
                .replace('value="light"', 'value="light" selected')
                .replace('let group="Network"', 'let group="Home"')
                .replace("</style>", """
body{background:#f1f5fc;color:#14203f}
small,p,footer{color:#45577b}
nav{border-color:#ced9ec}
button,select,input,dialog{background:white;color:#172444;border-color:#c1cee6}
input::placeholder{color:#51648c}
</style>"""))
if finish:
    template = template.replace("STAGE 4A · DAYLIGHT", "STAGE 4A · INTERACTION REVIEW")
template = template.replace("__GROUPS__", json.dumps(groups, ensure_ascii=False))
gallery = out / "SecureX-4A.html"
# Stream the encoded image map. Combining it with Arabic labels in one Python
# string previously needed several full-gallery copies in memory at once.
head, tail = template.split("__IMAGES__")
with gallery.open("w", encoding="utf8") as stream:
    stream.write(head)
    json.dump(images, stream, separators=(",", ":"))
    stream.write(tail)
(out / "captures.json").write_text(json.dumps(index, indent=2, ensure_ascii=False), encoding="utf8")
print(len(groups), "sections", sum(map(len, groups.values())), "states", len(index), "captures")

# The inline version references only the images it shows.
sets = {
    **({
        "Home": [("Home", i) for i in ("urgent", "network", "wep")],
        "Inspection": [("App files", i) for i in ("apk", "apk-working", "apk-match")],
        "After a tap": [("App files", "apk-result-access"), ("Network", "measure-consent"),
                        ("QR", "qr-permission")],
    } if finish else {}),
    **({
        "Decisions": [("Links", i) for i in ("url-phishing-result", "url-offline", "url-no-risk-result")],
        "Follow-up": [("Results", i) for i in ("results", "proof", "changes")],
        "Access": [("Device", "camera"), ("App Lock", "pattern"), ("App internet", "1")],
    } if refined else {}),
    "Network": [("Diagnostics", i) for i in ("6", "10", "11")],
    "Content": [("Links", "content"), ("QR", "qr-permission"), ("Messages", "sms-result")],
    "Files": [("App files", i) for i in ("apk-publisher", "apk-match", "apk-result")],
    "Privacy": [("Settings", "settings"), ("Data", "history-list"), ("Data", "health-confirm")],
    "First use": [("First use", "welcome"), ("First use", "setup"), ("Home", "urgent")],
}
previews = []
for key in ("ar-dark-phone", "en-dark-phone", "ar-light-phone", "en-light-phone"):
    for label, pages in sets.items():
        cards = []
        for category, page in pages:
            title = next(item[1] for item in groups[category] if item[0] == page)
            path = paths[category, page, key]
            cards.append(f'<figure><figcaption>{title}</figcaption><img src="{path.as_posix()}" alt="{title}"></figure>')
        previews.append("<section hidden>" + "".join(cards) + "</section>")
(out / "inline.html").write_text((here / "inline-template.html").read_text(encoding="utf8")
    .replace("__BUTTONS__", "".join("<button>" + k + "</button>" for k in sets))
    .replace("__PREVIEWS__", "".join(previews)), encoding="utf8")
