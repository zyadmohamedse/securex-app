"""Build the proposed SecureX image journey using the research asset helper."""
from pathlib import Path
import importlib.util
import json
import hashlib

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "new designs/consumer-journey-2026-10-20"
spec = importlib.util.spec_from_file_location("consumer_report", ROOT / "tools/build_consumer_security_report.py")
report = importlib.util.module_from_spec(spec)
spec.loader.exec_module(report)


def build():
    assets = BASE / "assets"
    assets.mkdir(exist_ok=True)
    art = {name: report.uri(assets / f"{name}.png") for name in ("welcome", "permissions", "qr")}
    prior = ROOT / "new designs/redesign-v3-2026-10-12/assets"
    icons = {p.stem: p.read_text(encoding="utf-8") for p in (ROOT / "new designs/assets/icons").glob("*.svg")}
    brands = {p.stem: p.read_text(encoding="utf-8") for p in (assets / "brands").glob("*.svg")}
    data = {
        "art": art, "icons": icons, "brands": brands,
        "logoLight": report.uri(prior / "wordmark-light.svg"),
        "logoDark": report.uri(prior / "wordmark-dark.svg"),
        "appIcon": report.uri(ROOT / "new designs/assets/logo/app-icon.svg"),
        "researchDate": report.DATA["date"],
        "researchSources": [{"id": s["id"], "title": s["title"], "url": s["url"]}
                            for s in report.DATA["sources"] if s["id"] in {"S24", "S56", "S61", "S62", "S65"}],
    }
    template = (BASE / "src/concept-viewer.html").read_text(encoding="utf-8")
    replacements = {
        "REGULAR": report.uri(prior / "regular.ttf"),
        "SEMIBOLD": report.uri(prior / "semibold.ttf"),
        "CSS": (BASE / "src/journey.css").read_text(encoding="utf-8"),
        "DATA": json.dumps(data, ensure_ascii=False).replace("</", "<\\/"),
        "JS": (BASE / "src/journey.js").read_text(encoding="utf-8").split("let playing=null;")[0],
    }
    for key, value in replacements.items():
        template = template.replace("{{" + key + "}}", value)
    (BASE / "index.html").write_text(template, encoding="utf-8")
    hashes = {str(p.relative_to(BASE)).replace("\\", "/"): hashlib.sha256(p.read_bytes()).hexdigest()
              for p in assets.rglob("*") if p.is_file()}
    (BASE / "asset-hashes.json").write_text(json.dumps(hashes, indent=2), encoding="utf-8")
    print(json.dumps({"file": str(BASE / "index.html"), "bytes": (BASE / "index.html").stat().st_size,
                      "art": list(art), "source": "Existing consumer report helper and source data"}, indent=2))


if __name__ == "__main__":
    build()
