"""Build the offline HTML learning guide from its Markdown source using only the stdlib."""
from pathlib import Path
import base64
import html
import re

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "docs/learning/phase-9-ui-redesign.md"
TARGET = SOURCE.with_suffix(".html")


def inline(value):
    value = html.escape(value)
    value = re.sub(r"`([^`]+)`", r"<code>\1</code>", value)
    value = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r'<a href="\2">\1</a>', value)
    return value


def data(path, mime):
    return "data:" + mime + ";base64," + base64.b64encode(path.read_bytes()).decode()


lines = SOURCE.read_text(encoding="utf-8").splitlines()
blocks, navigation = [], []
i = 0
while i < len(lines):
    line = lines[i]
    if not line.strip():
        i += 1
        continue
    if line.startswith("```"):
        code = []
        i += 1
        while i < len(lines) and not lines[i].startswith("```"):
            code.append(lines[i])
            i += 1
        blocks.append("<pre><code>" + html.escape("\n".join(code)) + "</code></pre>")
    elif line.startswith("#"):
        level = len(line) - len(line.lstrip("#"))
        label = line[level:].strip()
        slug = re.sub(r"[^a-z0-9]+", "-", label.lower()).strip("-")
        if level == 2:
            navigation.append(f'<a href="#{slug}">{inline(label)}</a>')
        blocks.append(f'<h{level} id="{slug}">{inline(label)}</h{level}>')
    elif line.startswith("|"):
        rows = []
        while i < len(lines) and lines[i].startswith("|"):
            row = [cell.strip() for cell in lines[i].strip("|").split("|")]
            if not all(re.fullmatch(r"[\s:-]+", cell) for cell in row):
                rows.append(row)
            i += 1
        table = '<div class="table-scroll"><table><thead><tr>'
        table += "".join("<th>" + inline(c) + "</th>" for c in rows[0])
        table += "</tr></thead><tbody>"
        table += "".join("<tr>" + "".join("<td>" + inline(c) + "</td>" for c in row) + "</tr>" for row in rows[1:])
        blocks.append(table + "</tbody></table></div>")
        continue
    elif re.match(r"\d+\. ", line):
        items = []
        while i < len(lines) and (re.match(r"\d+\. ", lines[i]) or lines[i].startswith("   ")):
            if re.match(r"\d+\. ", lines[i]):
                items.append(re.sub(r"^\d+\. ", "", lines[i]))
            else:
                items[-1] += " " + lines[i].strip()
            i += 1
        blocks.append("<ol>" + "".join("<li>" + inline(x) + "</li>" for x in items) + "</ol>")
        continue
    else:
        paragraph = [line]
        i += 1
        while i < len(lines) and lines[i].strip() and not lines[i].startswith(("#", "|", "```")):
            paragraph.append(lines[i])
            i += 1
        blocks.append("<p>" + inline(" ".join(paragraph)) + "</p>")
        continue
    i += 1

logo = data(ROOT / "core/designsystem/src/main/res/drawable-nodpi/sx_wordmark_on_light.png", "image/png")
font = data(ROOT / "new designs/assets/fonts/IBMPlexSansArabic-Regular.ttf", "font/ttf")
overview = data(ROOT / "new designs/redesign-v3-2026-10-12/overview-en.png", "image/png")
css = """
*{box-sizing:border-box}html{scroll-behavior:smooth}body{margin:0;background:#f5f4f0;color:#262a2e;
font:16px/1.65 Plex,Arial,sans-serif}header{background:white;border-bottom:1px solid #dfe3e2;padding:22px 5vw;
display:flex;align-items:center;gap:24px}header img{width:140px;height:auto}header span{font-size:14px}
.layout{display:grid;grid-template-columns:260px minmax(0,940px);gap:32px;max-width:1300px;margin:auto;padding:32px 24px}
nav{align-self:start;position:sticky;top:20px;background:white;border:1px solid #dfe3e2;border-radius:17px;padding:16px}
nav a{display:block;font-size:14px;padding:7px 0;text-decoration:none;color:#262a2e}nav a:hover{text-decoration:underline}
main{min-width:0;background:white;border:1px solid #dfe3e2;border-radius:17px;padding:32px}
h1{font-size:32px;line-height:1.3;margin-top:0}h2{font-size:24px;line-height:1.35;margin-top:48px;padding-top:16px;border-top:2px solid #ffc629;
scroll-margin-top:24px}h3{font-size:19px}p{margin:16px 0}a{color:#8a293e;overflow-wrap:anywhere}
code{font:14px/1.6 Consolas,monospace;background:#f5f4f0;border-radius:4px;padding:2px 4px;overflow-wrap:anywhere}
pre{padding:20px;border-radius:11px;background:#17191c;color:#f5f4f0;overflow:auto}pre code{background:none;padding:0;color:inherit}
.table-scroll{overflow:auto}table{border-collapse:collapse;width:100%;font-size:14px;margin:20px 0}th,td{text-align:left;
border:1px solid #dfe3e2;padding:12px;vertical-align:top}th{background:#f5f4f0;font-weight:bold}td code{font-size:13px}
li{padding:7px 0}.status{background:#fff1d2;border-radius:11px;padding:16px;font-size:15px}details{margin-top:32px}
summary{cursor:pointer;padding:16px;background:#f5f4f0;border-radius:11px}figure{margin:16px 0}figure img{width:100%;height:auto}
figcaption{font-size:14px;padding:12px;background:#e0eef0;border-radius:11px}footer{font-size:14px;color:#646b70;margin-top:36px}
@media(max-width:950px){.layout{grid-template-columns:1fr;padding:16px}nav{position:static}nav a{padding:8px}
main{padding:20px}h1{font-size:28px}header{padding:16px;flex-wrap:wrap}}
@media(prefers-reduced-motion:reduce){html{scroll-behavior:auto}}
@media print{body{background:white}header{padding:0 0 20px}.layout{display:block;padding:0}nav{display:none}main{border:0;padding:0}
pre{white-space:pre-wrap;overflow-wrap:anywhere}h2,h3{break-after:avoid}tr{break-inside:avoid}details{display:none}a{color:inherit}}
"""
page = f'''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX UI/UX implementation guide · Phase 9</title><style>@font-face{{font-family:Plex;src:url({font})}}{css}</style>
<body><header><img src="{logo}" alt="SecureX"><span>Phase 9 · Native Android UI/UX implementation<br>14–15 October 2026 · Africa/Cairo</span></header>
<div class="layout"><nav aria-label="Guide contents"><strong>Contents</strong>{''.join(navigation)}</nav><main>
<div class="status">Implementation record. Host checks and pending device evidence are distinguished below.
The 8.5+ UX target has not been measured with users.</div>{''.join(blocks)}
<details><summary>View the approved visual reference</summary><figure><img src="{overview}" alt="Approved light and dark Home reference">
<figcaption>Design reference with synthetic data. This image is not a screenshot of the Android build.</figcaption></figure></details>
<footer>Offline guide generated from <a href="phase-9-ui-redesign.md">the editable Markdown source</a>.
No external script, tracking or remote asset is loaded. Browser print is available for a paper copy.</footer></main></div></body></html>'''
TARGET.write_text(page, encoding="utf-8")
print(f"Built {TARGET} ({len(navigation)} sections).")
