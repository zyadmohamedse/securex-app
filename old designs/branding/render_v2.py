"""Export the SecureX v2 vector mark as crisp PNG previews."""

from pathlib import Path

from PIL import Image, ImageDraw, ImageFont


OUT = Path(__file__).resolve().parent
SCALE = 4
GREEN = "#145A47"
IVORY = "#F5F1E8"
CHARCOAL = "#202C29"


def line(draw, points, color, width):
    draw.line([(round(x * SCALE), round(y * SCALE)) for x, y in points], fill=color, width=width * SCALE)


def icon():
    image = Image.new("RGB", (1024 * SCALE, 1024 * SCALE), GREEN)
    draw = ImageDraw.Draw(image)
    line(draw, [(358, 342), (666, 682)], IVORY, 112)
    line(draw, [(666, 342), (552, 468)], IVORY, 112)
    line(draw, [(472, 556), (358, 682)], IVORY, 112)
    image.resize((1024, 1024), Image.Resampling.LANCZOS).save(OUT / "securex-app-icon-v2.png")


def wordmark(name, text_color, mark_color):
    image = Image.new("RGBA", (540 * SCALE, 180 * SCALE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    font = ImageFont.truetype(r"C:\Windows\Fonts\segoeuib.ttf", 132 * SCALE)
    x = 14 * SCALE
    for char in "Secure":
        draw.text((x, 134 * SCALE), char, font=font, anchor="ls", fill=text_color)
        x += draw.textlength(char, font=font) - 5 * SCALE
    line(draw, [(425, 52), (501, 132)], mark_color, 22)
    line(draw, [(501, 52), (473, 82)], mark_color, 22)
    line(draw, [(453, 103), (425, 132)], mark_color, 22)
    image.resize((1080, 360), Image.Resampling.LANCZOS).save(OUT / name)


def signal_icon():
    image = Image.new("RGB", (1024 * SCALE, 1024 * SCALE), GREEN)
    draw = ImageDraw.Draw(image)
    line(draw, [(348, 346), (486, 512), (348, 678)], IVORY, 82)
    line(draw, [(676, 346), (538, 512), (676, 678)], IVORY, 82)
    image.resize((1024, 1024), Image.Resampling.LANCZOS).save(OUT / "securex-app-icon-v3.png")


def signal_wordmark(name, text_color, mark_color):
    image = Image.new("RGBA", (540 * SCALE, 180 * SCALE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(image)
    font = ImageFont.truetype(r"C:\Windows\Fonts\segoeuib.ttf", 132 * SCALE)
    x = 14 * SCALE
    for char in "Secure":
        draw.text((x, 134 * SCALE), char, font=font, anchor="ls", fill=text_color)
        x += draw.textlength(char, font=font) - 5 * SCALE
    line(draw, [(428, 55), (458, 92), (428, 129)], mark_color, 16)
    line(draw, [(510, 55), (480, 92), (510, 129)], mark_color, 16)
    image.resize((1080, 360), Image.Resampling.LANCZOS).save(OUT / name)


icon()
wordmark("securex-wordmark-v2-light.png", CHARCOAL, GREEN)
wordmark("securex-wordmark-v2-dark.png", IVORY, "#79D0AF")
signal_icon()
signal_wordmark("securex-wordmark-v3-light.png", CHARCOAL, GREEN)
signal_wordmark("securex-wordmark-v3-dark.png", IVORY, "#79D0AF")
