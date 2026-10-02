import re, sys, pathlib
SRC = pathlib.Path("new designs/assets/icons")
OUT = pathlib.Path("core/designsystem/src/main/res/drawable")
ICONS = ["home","scan","settings","link","message","wifi","shield","lock","apps","book","alert","info","qr","check","clock","eye","globe","trash","help","camera","list"]

def circle(cx, cy, r):
    return f"M{cx-r:g},{cy}a{r:g},{r:g} 0 1,0 {2*r:g},0a{r:g},{r:g} 0 1,0 {-2*r:g},0"

def rect(x, y, w, h, rx=0):
    if not rx:
        return f"M{x:g},{y:g}h{w:g}v{h:g}h{-w:g}z"
    return (f"M{x+rx:g},{y:g}h{w-2*rx:g}a{rx:g},{rx:g} 0 0 1 {rx:g},{rx:g}v{h-2*rx:g}"
            f"a{rx:g},{rx:g} 0 0 1 {-rx:g},{rx:g}h{-(w-2*rx):g}a{rx:g},{rx:g} 0 0 1 {-rx:g},{-rx:g}"
            f"v{-(h-2*rx):g}a{rx:g},{rx:g} 0 0 1 {rx:g},{-rx:g}z")

def attrs(tag):
    return dict(re.findall(r'([\w-]+)="([^"]*)"', tag))

def convert(name, mirrored):
    svg = (SRC / f"{name}.svg").read_text()
    stroke_paths, fill_paths = [], []
    for tag in re.findall(r"<(?:path|circle|rect)[^>]*>", svg):
        a = attrs(tag)
        if tag.startswith("<path"): d = a["d"]
        elif tag.startswith("<circle"): d = circle(float(a["cx"]), float(a["cy"]), float(a["r"]))
        else: d = rect(float(a["x"]), float(a["y"]), float(a["width"]), float(a["height"]), float(a.get("rx", 0)))
        (fill_paths if a.get("fill") == "currentColor" else stroke_paths).append(d)
    body = "".join(
        f'\n    <path\n        android:pathData="{d}"\n        android:strokeColor="#FF000000"\n'
        f'        android:strokeWidth="1.8"\n        android:strokeLineCap="round"\n        android:strokeLineJoin="round" />'
        for d in stroke_paths) + "".join(
        f'\n    <path\n        android:pathData="{d}"\n        android:fillColor="#FF000000" />' for d in fill_paths)
    mirror = '\n    android:autoMirrored="true"' if mirrored else ""
    xml = (f'<?xml version="1.0" encoding="utf-8"?>\n<!-- Generated from "new designs/assets/icons/{name}.svg". Tinted at runtime. -->\n'
           f'<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="24dp"\n    android:height="24dp"\n'
           f'    android:viewportWidth="24"\n    android:viewportHeight="24"{mirror}>{body}\n</vector>\n')
    (OUT / f"sx_ic_{name}.xml").write_text(xml, encoding="utf-8")

for n in ICONS:
    if (SRC / f"{n}.svg").exists(): convert(n, False)
    else: print("missing", n)

# Direction-aware arrows (not in the brand set). autoMirrored flips them in Arabic (RTL).
for name, d in {"chevron_forward": "m9,6 6,6 -6,6", "arrow_back": "M19,12H5M11,6l-6,6 6,6", "arrow_forward": "M5,12h14M13,6l6,6 -6,6"}.items():
    (OUT / f"sx_ic_{name}.xml").write_text(
        '<?xml version="1.0" encoding="utf-8"?>\n<!-- Direction-aware: mirrored automatically in right-to-left layouts. -->\n'
        '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n    android:width="24dp"\n    android:height="24dp"\n'
        '    android:viewportWidth="24"\n    android:viewportHeight="24"\n    android:autoMirrored="true">\n'
        f'    <path\n        android:pathData="{d}"\n        android:strokeColor="#FF000000"\n        android:strokeWidth="1.8"\n'
        '        android:strokeLineCap="round"\n        android:strokeLineJoin="round" />\n</vector>\n', encoding="utf-8")
print("done")
