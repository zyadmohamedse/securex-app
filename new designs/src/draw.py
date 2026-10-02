"""Shared 390 × 844 vector canvas for the SecureX design system."""
from pathlib import Path
import math
from PIL import Image, ImageDraw, ImageFont, ImageChops

SCALE = 3
WIDTH, HEIGHT = 390, 844
ROOT = Path(__file__).resolve().parents[1]

COLORS = {
    "canvas": "#F5F4F1",
    "paper": "#FFFFFF",
    "ink": "#262A2E",
    "deep": "#17191C",
    "brand": "#2B3034",
    "brand_soft": "#34383B",
    "icon_bg": "#080A0D",
    "gold": "#FFC629",
    "lime": "#FFC629",  # compatibility alias in older screen compositions
    "mint": "#E2F0E8",
    "green": "#2D8D72",
    "garnet": "#A83C58",
    "cobalt": "#A83C58",  # compatibility alias for the feature surface
    "garnet_soft": "#F5E3E9",
    "cobalt_soft": "#F5E3E9",
    "amber": "#D69A29",
    "amber_soft": "#FFF0D3",
    "coral": "#D97569",
    "coral_soft": "#FBE4DE",
    "lilac": "#EAE7EE",
    "violet": "#786D89",
    "sky": "#DEECEE",
    "blue": "#4C8290",
    "muted": "#646B70",
    "faint": "#676E73",
    "line": "#E0E4E2",
    "nav_active": "#9B680A",
    "action_text": "#94620A",
}

# Earlier artwork used fixed color literals. Map those to the approved
# black/gold system so every regenerated screen uses the same palette.
LEGACY_REMAP = {
    "#F8FBF6":"#FFFFFF",
    "#BAD4CD":"#C9CCCF", "#BFD7D0":"#C9CCCF", "#BED5CF":"#C9CCCF",
    "#BED8D0":"#C9CCCF", "#B9D4CB":"#C9CCCF", "#BFD5CE":"#C9CCCF",
    "#BAD5CA":"#C9CCCF",
    "#3F7468":"#675329", "#477D70":"#675329", "#77B99C":"#675329",
    "#37645B":"#675329",
    "#3B6450":"#655023", "#426264":"#655023", "#4C6F61":"#655023",
    "#4D6E61":"#655023", "#48695B":"#655023", "#50705F":"#655023",
    "#4B6D5E":"#655023", "#53705F":"#655023", "#56705E":"#655023",
    "#55715C":"#655023", "#57735F":"#655023", "#4D6F5E":"#655023",
    "#54715C":"#655023",
    "#90A5F5":"#D3869B", "#DDE5FF":"#F8E8ED",
    "#B98525":"#94671C", "#B17A22":"#94671C", "#B37C22":"#94671C",
    "#A87221":"#94671C", "#A97420":"#94671C", "#B17B22":"#94671C",
    "#9B6F2A":"#94671C", "#94712F":"#94671C", "#B77D21":"#94671C",
    "#9C7027":"#94671C",
    "#BD6A57":"#A45156", "#A96A60":"#A45156", "#806B4C":"#665B43",
    "#132A30":"#0D0F12", "#1B3539":"#25282B", "#B4E4D1":"#FFDC77",
    "#8C9DA0":"#676E73",
}

def recolor(value):
    return LEGACY_REMAP.get(value.upper(), value) if isinstance(value,str) else value

# Approved interrupted-X master, in a 1024 unit square.
BRAND_POLYGONS = (
    [(607,300),(740,300),(566,522),(492,420)],
    [(430,514),(504,614),(420,724),(288,724)],
    [(300,300),(414,300),(724,724),(610,724)],
)

FONT_PATH = Path(r"C:\Windows\Fonts")


def latin_font(size, bold=False):
    name = "segoeuib.ttf" if bold else "segoeui.ttf"
    return ImageFont.truetype(str(FONT_PATH / name), round(size * SCALE))


class Canvas:
    def __init__(self, page_id, title, category, parent=None, tab="home"):
        self.id = page_id
        self.title = title
        self.category = category
        self.parent = parent
        self.tab = tab
        self.im = Image.new("RGB", (WIDTH*SCALE, HEIGHT*SCALE), COLORS["canvas"])
        self.d = ImageDraw.Draw(self.im)
        self.text_commands = []
        self.hotspots = []

    def box(self, xy, fill, radius=0, outline=None, width=1):
        rect = tuple(round(v*SCALE) for v in xy)
        self.d.rounded_rectangle(rect, round(radius*SCALE), fill=recolor(fill),
                                 outline=recolor(outline), width=round(width*SCALE))

    def line(self, points, fill, width=1):
        pts = [(round(x*SCALE), round(y*SCALE)) for x,y in points]
        self.d.line(pts, fill=recolor(fill), width=max(1,round(width*SCALE)), joint="curve")

    def polygon(self, points, fill):
        self.d.polygon([(round(x*SCALE),round(y*SCALE)) for x,y in points],fill=recolor(fill))

    def brand_mark(self, x, y, size, color=None, *, compact=False):
        if compact:
            convert=lambda vx,vy:(x+(vx-288)/452*size,y+(vy-300)/424*size)
        else:
            convert=lambda vx,vy:(x+vx/1024*size,y+vy/1024*size)
        for poly in BRAND_POLYGONS:
            self.polygon([convert(vx,vy) for vx,vy in poly],color or COLORS["gold"])

    def brand_wordmark(self, x, y, size=18, *, ink="#FFFFFF", accent=None):
        font=ImageFont.truetype(str(FONT_PATH/"bahnschrift.ttf"),round(size*SCALE))
        font.set_variation_by_name("SemiBold")
        word="Secure"
        self.d.text((round(x*SCALE),round(y*SCALE)),word,font=font,fill=recolor(ink))
        width=self.d.textlength(word,font=font)/SCALE
        self.brand_mark(x+width+2,y+2,size*.92,accent or COLORS["gold"],compact=True)

    def ellipse(self, xy, fill=None, outline=None, width=1):
        self.d.ellipse(tuple(round(v*SCALE) for v in xy), fill=recolor(fill),
                       outline=recolor(outline), width=max(1,round(width*SCALE)))

    def clipped_circles(self, rect, radius, circles):
        x0,y0,x1,y1 = [round(v*SCALE) for v in rect]
        layer = Image.new("RGBA", (x1-x0,y1-y0), (0,0,0,0))
        d = ImageDraw.Draw(layer)
        for box,fill,outline,width in circles:
            coords=tuple(round(v*SCALE)-(x0 if i%2==0 else y0) for i,v in enumerate(box))
            d.ellipse(coords,fill=recolor(fill),outline=recolor(outline),width=max(1,round(width*SCALE)))
        mask=Image.new("L",layer.size,0)
        ImageDraw.Draw(mask).rounded_rectangle((0,0,layer.width-1,layer.height-1),round(radius*SCALE),fill=255)
        layer.putalpha(ImageChops.multiply(layer.getchannel("A"),mask))
        self.im.paste(layer,(x0,y0),layer)
        self.d=ImageDraw.Draw(self.im)

    def ar(self, x, y, value, size=13, color=None, bold=False, anchor="rt"):
        self.text_commands.append({"x":x,"y":y,"value":value,"size":size,
                                   "color":recolor(color or COLORS["ink"]),
                                   "bold":bool(bold),"anchor":anchor})

    def latin(self, x, y, value, size=13, color=None, bold=False, anchor=None):
        self.d.text((round(x*SCALE),round(y*SCALE)),value,font=latin_font(size,bold),
                    fill=recolor(color or COLORS["ink"]),anchor=anchor)

    def hotspot(self, target, rect, label):
        self.hotspots.append({"target":target,"rect":list(rect),"label":label})

    def arrow(self, x, y, size=18, color=None):
        # Forward is left in RTL.
        color=color or COLORS["ink"]; q=size/24
        self.line([(x+19*q,y+12*q),(x+5*q,y+12*q),(x+11*q,y+6*q)],color,2)
        self.line([(x+5*q,y+12*q),(x+11*q,y+18*q)],color,2)

    def back_arrow(self, x, y, size=20, color=None):
        # Back to the parent moves right in RTL.
        color=color or COLORS["ink"]; q=size/24
        self.line([(x+5*q,y+12*q),(x+19*q,y+12*q),(x+13*q,y+6*q)],color,2)
        self.line([(x+19*q,y+12*q),(x+13*q,y+18*q)],color,2)

    def chevron(self, x, y, size=17, color=None):
        color=color or COLORS["muted"];q=size/24
        self.line([(x+15*q,y+5*q),(x+8*q,y+12*q),(x+15*q,y+19*q)],color,2)

    def spark(self,x,y,color=None,size=17):
        color=color or COLORS["gold"]
        for angle in range(0,360,45):
            a=math.radians(angle)
            self.line([(x+math.cos(a)*size*.22,y+math.sin(a)*size*.22),
                       (x+math.cos(a)*size*.5,y+math.sin(a)*size*.5)],color,1.5)

    def icon(self, name, x, y, size=20, color=None, width=1.8):
        color=color or COLORS["ink"];q=size/24
        p=lambda a,b:(x+a*q,y+b*q)
        stroke=width*q
        def path(points):self.line([p(*v) for v in points],color,stroke)
        if name=="home":
            path([(3,10),(12,3),(21,10),(21,21),(3,21),(3,10)])
            path([(9,21),(9,14),(15,14),(15,21)])
        elif name=="scan":
            for ps in [[(4,9),(4,5),(9,5)],[(15,5),(20,5),(20,9)],[(20,15),(20,19),(15,19)],[(9,19),(4,19),(4,15)],[(8,12),(16,12)]]:path(ps)
        elif name=="settings":
            path([(4,7),(20,7)]);path([(4,17),(20,17)])
            self.ellipse((*p(7,5),*p(11,9)),fill=COLORS["paper"],outline=color,width=stroke)
            self.ellipse((*p(14,15),*p(18,19)),fill=COLORS["paper"],outline=color,width=stroke)
        elif name=="link":
            path([(9,14),(15,8)])
            self.ellipse((*p(2,8),*p(12,18)),outline=color,width=stroke)
            self.ellipse((*p(12,6),*p(22,16)),outline=color,width=stroke)
        elif name=="shield":
            path([(12,2),(20,5),(20,11),(18,17),(12,22),(6,17),(4,11),(4,5),(12,2)])
            path([(8,12),(11,15),(16,9)])
        elif name=="lock":
            self.box((*p(5,10),*p(19,21)),None,2,outline=color,width=stroke)
            path([(8,10),(8,7),(9,4),(12,3),(15,4),(16,7),(16,10)])
        elif name=="message":
            path([(4,5),(20,5),(20,17),(9,17),(4,21),(4,5)])
            path([(8,10),(16,10)]);path([(8,14),(14,14)])
        elif name=="qr":
            for a,b in [(3,3),(14,3),(3,14)]:self.box((*p(a,b),*p(a+7,b+7)),None,0,outline=color,width=stroke)
            path([(14,14),(17,14)]);path([(21,14),(21,17)]);path([(14,21),(21,21)]);path([(17,17),(17,21)])
        elif name=="wifi":
            path([(2,10),(6,7),(12,6),(18,7),(22,10)])
            path([(6,14),(9,12),(12,11),(15,12),(18,14)])
            self.ellipse((*p(11,19),*p(13,21)),fill=color)
        elif name=="globe":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(3,12),(21,12)]);path([(12,3),(9,8),(9,16),(12,21)])
            path([(12,3),(15,8),(15,16),(12,21)])
        elif name=="moon":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            self.ellipse((*p(8,1),*p(24,16)),fill=COLORS["paper"])
        elif name=="clock":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(12,7),(12,12),(15,14)])
        elif name=="info":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(12,11),(12,17)]);self.ellipse((*p(11.3,7),*p(12.7,8.4)),fill=color)
        elif name=="alert":
            path([(12,2),(22,20),(2,20),(12,2)])
            path([(12,8),(12,14)]);self.ellipse((*p(11.3,17),*p(12.7,18.4)),fill=color)
        elif name=="check":
            path([(4,12),(9,17),(20,5)])
        elif name=="apps":
            for a,b in [(3,3),(13,3),(3,13),(13,13)]:self.box((*p(a,b),*p(a+7,b+7)),None,2,outline=color,width=stroke)
        elif name=="eye":
            path([(2,12),(6,8),(12,6),(18,8),(22,12),(18,16),(12,18),(6,16),(2,12)])
            self.ellipse((*p(9,9),*p(15,15)),outline=color,width=stroke)
        elif name=="bell":
            path([(5,17),(7,15),(7,9),(9,5),(12,4),(15,5),(17,9),(17,15),(19,17),(5,17)])
            path([(10,20),(14,20)])
        elif name=="refresh":
            path([(20,8),(20,4),(16,4)]);path([(20,4),(16,8)])
            path([(20,8),(17,5),(12,3),(6,5),(3,10)])
            path([(4,16),(4,20),(8,20)]);path([(4,20),(8,16)])
            path([(4,16),(7,19),(12,21),(18,19),(21,14)])
        elif name=="camera":
            path([(3,7),(7,7),(9,4),(15,4),(17,7),(21,7),(21,19),(3,19),(3,7)])
            self.ellipse((*p(9,9),*p(15,15)),outline=color,width=stroke)
        elif name=="trash":
            path([(5,6),(19,6)]);path([(7,6),(8,21),(16,21),(17,6)])
            path([(9,4),(15,4)]);path([(10,10),(10,17)]);path([(14,10),(14,17)])
        elif name=="book":
            path([(3,5),(10,5),(12,7),(14,5),(21,5),(21,20),(14,20),(12,22),(10,20),(3,20),(3,5)])
            path([(12,7),(12,20)])
        elif name=="list":
            for yy in (6,12,18):path([(8,yy),(21,yy)])
            for yy in (6,12,18):self.ellipse((*p(3,yy-1),*p(5,yy+1)),fill=color)
        elif name=="chart":
            path([(3,20),(3,13),(7,13),(7,20)]);path([(10,20),(10,9),(14,9),(14,20)])
            path([(17,20),(17,4),(21,4),(21,20)]);path([(2,21),(22,21)])
        elif name=="clipboard":
            path([(7,5),(4,5),(4,21),(20,21),(20,5),(17,5)])
            path([(9,3),(15,3),(16,7),(8,7),(9,3)])
        elif name=="fingerprint":
            self.ellipse((*p(4,4),*p(20,20)),outline=color,width=stroke)
            self.ellipse((*p(8,8),*p(16,16)),outline=color,width=stroke)
            path([(12,11),(12,21)])
        elif name=="spark":
            self.spark(x+size/2,y+size/2,color,size)
        elif name=="help":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(9,9),(10,7),(12,6),(15,7),(16,9),(14,11),(12,13),(12,15)])
            self.ellipse((*p(11.3,18),*p(12.7,19.4)),fill=color)
        else:
            self.ellipse((*p(6,6),*p(18,18)),outline=color,width=stroke)

    def save_base(self, path):
        self.im.save(path,optimize=True)
