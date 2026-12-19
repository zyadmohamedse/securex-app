"""Export the original artwork, font instances and Solar symbols for Android."""
import json
import re
import shutil
import xml.etree.ElementTree as ET
from pathlib import Path

from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
from PIL import Image, ImageChops, ImageFilter

here = Path(__file__).resolve().parent
root = here.parents[2]
images = root / "output/graduation-stage-4a/art-direction"
main = root / "core/designsystem/src/main"
assets = here.parent / "preview/assets"
icons = json.loads((here / "solar.json").read_text(encoding="utf8"))

for family, file in [("cairo", "cairowght"), ("manrope", "manrope")]:
    shutil.copyfile(assets / f"{family}-LICENSE.txt", main / f"assets/licenses/OFL-{family}.txt")
    for weight in (500, 600, 700, 800):
        font = TTFont(assets / f"{file}.woff2")
        instantiateVariableFont(font, {"wght": weight}, inplace=True)
        font.flavor = None
        font.save(main / f"res/font/{family}_{weight}.ttf")

def light_orbit(image):
    # Derive the same orbits and star positions from the RGB backdrop before compression.
    red, green, blue, alpha = image.convert("RGBA").split()
    sky = Image.new("RGB", image.size, "#E6F0FF")
    glow = blue.point(lambda n: 211 * (max(0, n - 58) / 197) ** 1.6)
    sky.paste("#8DBEFF", (0, 0, *image.size), glow)
    # Separate the bright line work from the broad glow. Keep small points crisp.
    detail = ImageChops.subtract(green, green.filter(ImageFilter.GaussianBlur(5)))
    sky.paste("#316AD0", (0, 0, *image.size), detail.point(lambda n: min(228, n * 3)))
    sky.paste("#0874AD", (0, 0, *image.size), green.point(lambda n: (n - 149) * 3))
    stars = ImageChops.subtract(red, blue)
    sky.paste("#DC8600", (0, 0, *image.size), stars.point(lambda n: n * 3))
    sky.paste("#FFBD19", (0, 0, *image.size), red.point(lambda n: (n - 210) * 5))
    sky.putalpha(alpha)
    return sky


densities = {"mdpi": 1, "hdpi": 1.5, "xhdpi": 2, "xxhdpi": 3}
for name in ("orbit", "shield", "neutral", "unknown", "error", "completed", "router", "phone",
             "link", "message", "qr", "box", "inspection", "apk_warning"):
    image = Image.open(images / f"{name}.png")
    if name == "orbit":
        assert image.size == (1236, 1470)
        # Fade the edges into the solid lead surface. Keep text clear of the orbital glow.
        width, height = image.size
        x = Image.new("L", (width, 1))
        x.putdata([min(255, min(i, width-1-i)*4) for i in range(width)])
        y = Image.new("L", (1, height))
        y.putdata([max(0, min(255, i*2, (height*.62-i)*2)) for i in range(height)])
        image.putalpha(ImageChops.multiply(x.resize(image.size), y.resize(image.size)))
        daylight = light_orbit(image)
    else:
        size = 256 if name in ("link", "message", "qr", "box") else 720
        image = image.resize((size, size), Image.Resampling.LANCZOS)
    for bucket, factor in densities.items():
        folder = main / f"res/drawable-{bucket}"
        folder.mkdir(exist_ok=True)
        size = tuple(round(n * factor / 3) for n in image.size)
        scaled = image if factor == 3 else image.resize(size, Image.Resampling.LANCZOS)
        scaled.save(folder / f"sx_art_{name}.webp", quality=94, method=6)
        if name == "orbit":
            light = daylight if factor == 3 else daylight.resize(size, Image.Resampling.LANCZOS)
            light.save(folder / "sx_art_orbit_light.webp", quality=94, method=6)

def vector(name, source):
    paths = []
    def visit(node, parent):
        attrs = {**parent, **node.attrib}
        if node.tag in ("svg", "g"):
            for child in node:
                visit(child, attrs)
            return
        assert node.tag in ("path", "circle") and "transform" not in attrs
        if node.tag == "circle":
            x, y, r = (float(attrs[k]) for k in ("cx", "cy", "r"))
            d = f"M{x-r},{y}a{r},{r} 0 1,0 {2*r},0a{r},{r} 0 1,0 {-2*r},0"
        else:
            d = attrs["d"]
        if source == "scanner-2-bold":
            # 24dp symbol, with a maximum coordinate error of 0.05dp at native size.
            d = re.sub(r"\d+\.\d+", lambda m: f"{float(m[0]):.1f}".removesuffix(".0"), d)
        props = {"pathData": d}
        if attrs.get("fill") != "none":
            props["fillColor"] = "#FF000000"
            if attrs.get("fill-rule") == "evenodd":
                props["fillType"] = "evenOdd"
        if "stroke" in attrs:
            props.update(strokeColor="#FF000000", strokeWidth=attrs.get("stroke-width", "1"),
                         strokeLineCap=attrs.get("stroke-linecap", "butt"),
                         strokeLineJoin=attrs.get("stroke-linejoin", "miter"))
        paths.append("    <path" + "".join(f'\n        android:{k}="{v}"' for k, v in props.items()) + " />")
    visit(ET.fromstring("<svg>" + icons[source] + "</svg>"), {})
    xml = f"""<?xml version="1.0" encoding="utf-8"?>
<!-- Solar {source}, 480 Design, CC BY 4.0. See assets/licenses/Solar.txt. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp" android:height="24dp"
    android:viewportWidth="24" android:viewportHeight="24">
""" + "\n".join(paths) + "\n</vector>\n"
    (main / f"res/drawable/sx_solar_{name}.xml").write_text(xml, encoding="utf8")

for key, solar in dict(home="home-angle-2", device="smartphone-2", network="wi-fi",
                       content="scanner-2", settings="settings-minimalistic").items():
    vector(key, solar + "-linear")
    vector(key + "_selected", solar + "-bold")
for key, solar in dict(clock="clock-circle-bold", unlock="lock-keyhole-unlocked-bold",
                       question="question-circle-bold", history="history-2-linear",
                       guide="book-bookmark-bold", apps="widget-4-bold", refresh="refresh-linear",
                       warning="danger-circle-bold", done="check-circle-bold",
                       info="info-circle-bold", lock="lock-keyhole-bold", tuning="tuning-2-bold",
                       globe="global-bold", server="server-square-bold", protection="shield-check-bold",
                       shield_network="shield-network-bold",
                       fingerprint="fingerprint-linear",
                       key="key-bold",
                       profile="shield-user-bold",
                       checklist="checklist-bold",
                       camera="camera-bold",
                       mic="microphone-2-bold",
                       location="map-point-bold",
                       calendar="calendar-bold",
                       contacts="users-group-two-rounded-bold",
                       phone="phone-bold",
                       media="gallery-bold",
                       chat="chat-round-dots-bold",
                       layers="layers-bold",
                       eye="eye-bold",
                       bell="bell-bing-bold",
                       box="box-bold",
                       idea="lightbulb-minimalistic-bold",
                       letter="letter-bold").items():
    vector(key, solar)
