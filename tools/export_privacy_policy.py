"""Render the public-policy draft directly from the app's AR/EN disclosures.

No remote assets, telemetry or JavaScript. Final public identity/contact remain owner gates.
"""
from html import escape
from pathlib import Path
import xml.etree.ElementTree as ET


def render(repository: Path) -> str:
    sections = []
    for language, folder, direction in (("ar", "values", "rtl"), ("en", "values-en", "ltr")):
        strings = {node.get("name"): "".join(node.itertext()) for node in ET.parse(
            repository / "feature/settings/src/main/res" / folder / "privacy_strings.xml"
        ).getroot()}
        parts = [f'<section lang="{language}" dir="{direction}">',
                 f'<h1>SecureX — {escape(strings["privacy_title"])}</h1>',
                 f'<p>{escape(strings["privacy_date"])}</p>',
                 f'<p>{escape(strings["privacy_summary"])}</p>']
        for code in ("local", "content", "storage", "observations", "permissions", "controls", "limits"):
            parts += [f'<h2>{escape(strings[f"privacy_{code}_title"])}</h2>',
                      f'<p>{escape(strings[f"privacy_{code}_body"])}</p>']
        parts.append("</section>")
        sections.append("\n".join(parts))
    return '''<!doctype html>
<html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>SecureX privacy policy — unpublished draft</title>
<style>body{font:1.1rem/1.7 system-ui,sans-serif;max-width:52rem;margin:2rem auto;padding:0 1.2rem;color:#172b30;background:#fff}h1,h2{line-height:1.3}section{margin:3rem 0}aside{border:2px solid #7b233a;padding:1rem}a{color:#7b233a}</style>
<body><aside><strong>Unpublished draft / مسودة غير منشورة</strong>
<p>Developer identity: OWNER TO FINALIZE. Support contact: OWNER TO FINALIZE. Public policy URL: OWNER TO FINALIZE.</p>
<p>يجب تحديد هوية المطوّر ووسيلة التواصل ورابط السياسة العام قبل النشر.</p>
<p>Hosting is separate from the offline app. A website host may process visitor metadata under its own privacy terms; review the selected host before publishing.</p>
</aside><nav aria-label="Policy language"><a href="#arabic">العربية</a> · <a href="#english">English</a></nav>
''' + sections[0].replace('<section ', '<section id="arabic" ', 1) + "\n" + sections[1].replace('<section ', '<section id="english" ', 1) + "\n</body></html>\n"


if __name__ == "__main__":
    root = Path(__file__).resolve().parents[1]
    destination = root / "docs/release/privacy-policy.html"
    destination.parent.mkdir(parents=True, exist_ok=True)
    destination.write_text(render(root), encoding="utf-8")
    print("Rendered unpublished AR/EN privacy policy from app resources")
