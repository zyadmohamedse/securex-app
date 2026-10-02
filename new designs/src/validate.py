"""Check exported screens, prototype routes and core brand handoff assets."""
from collections import deque
from pathlib import Path
import json
from PIL import Image

root = Path(__file__).resolve().parents[1]
pages = json.loads((root / 'screens.json').read_text(encoding='utf-8'))
by_id = {page['id']: page for page in pages}
assert len(pages) == len(by_id) == 36
assert set(('home', 'analyze', 'settings')) <= by_id.keys()

for page in pages:
    image_path = root / 'screens' / f"{page['id']}.png"
    assert image_path.exists(), image_path
    with Image.open(image_path) as image:
        assert image.size == (1170, 2532), (image_path, image.size)
    assert page['hotspots'], f"No way out: {page['id']}"
    if page['parent']:
        assert page['parent'] in by_id
    for area in page['hotspots']:
        assert area['target'] in by_id, (page['id'], area['target'])
        x0, y0, x1, y1 = area['rect']
        assert 0 <= x0 < x1 <= 390 and 0 <= y0 < y1 <= 844, (page['id'], area)

seen = {'welcome'}
queue = deque(['welcome'])
while queue:
    page_id = queue.popleft()
    for area in by_id[page_id]['hotspots']:
        target = area['target']
        if target not in seen:
            seen.add(target)
            queue.append(target)
assert seen == by_id.keys(), f"Unreachable screens: {sorted(by_id.keys() - seen)}"

needed = [
    'assets/logo/app-icon.svg', 'assets/logo/app-icon-1024.png',
    'assets/logo/wordmark-on-dark.svg', 'assets/logo/wordmark-on-light.svg',
    'assets/logo/wordmark-on-dark.png', 'assets/logo/wordmark-on-light.png',
    'assets/logo/splash-portrait.png', 'assets/brand/brand-board.png',
    'assets/tokens/tokens.json', 'assets/tokens/tokens.css',
    'assets/fonts/IBMPlexSansArabic-Regular.ttf',
    'assets/fonts/IBMPlexSansArabic-SemiBold.ttf',
    'assets/fonts/OFL-IBMPlexSansArabic.txt',
    'prototype/index.html', 'prototype/app.js', 'prototype/styles.css',
    'prototype/screens.js', 'BRAND-KIT.md', 'NAVIGATION.md',
    'CONTENT-AND-STATES.md', 'دليل-الهوية.md'
]
for name in needed:
    assert (root / name).is_file(), name
assert len(list((root / 'assets/icons').glob('*.svg'))) == 25
assert (root / 'prototype/screens.js').read_text(encoding='utf-8').startswith('window.SECUREX_SCREENS = ')

colors = json.loads((root / 'assets/tokens/tokens.json').read_text(encoding='utf-8'))['colors']
def luminance(hex_color):
    channels = [int(hex_color[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    linear = [c / 12.92 if c <= 0.04045 else ((c + 0.055) / 1.055) ** 2.4 for c in channels]
    return sum(weight * channel for weight, channel in zip((0.2126, 0.7152, 0.0722), linear))

def contrast(foreground, background):
    light, dark = sorted((luminance(colors[foreground]), luminance(colors[background])), reverse=True)
    return (light + 0.05) / (dark + 0.05)

for foreground, background in (
    ('ink', 'paper'), ('deep', 'paper'), ('gold', 'icon_bg'),
    ('garnet', 'paper'), ('muted', 'paper'), ('muted', 'canvas'),
    ('faint', 'paper'), ('faint', 'canvas'), ('nav_active', 'paper'),
):
    assert contrast(foreground, background) >= 4.5, (foreground, background)
print(f"Validated {len(pages)} screens, all routes, dimensions and brand assets")
