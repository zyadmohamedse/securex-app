"""Fetch three public brand glyphs for synthetic visual examples only."""
from pathlib import Path
import urllib.request

root = Path(__file__).resolve().parents[1]
out = root / "new designs/consumer-journey-2026-10-20/assets/brands"
out.mkdir(parents=True, exist_ok=True)
for name in ("facebook", "whatsapp", "signal"):
    url = f"https://raw.githubusercontent.com/simple-icons/simple-icons/develop/icons/{name}.svg"
    request = urllib.request.Request(url, headers={"User-Agent": "Mozilla/5.0"})
    with urllib.request.urlopen(request, timeout=20) as response:
        data = response.read(100_000)
    if b"<svg" not in data:
        raise ValueError(f"Not an SVG: {name}")
    (out / f"{name}.svg").write_bytes(data)
    print(name)
