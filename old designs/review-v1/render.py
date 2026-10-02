"""Render the three SecureX review boards as 3x PNGs.

Run: python design/review-v1/render.py
The source layout and navigation remain in index.html/styles.css.
"""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont, ImageChops
import math

OUT = Path(__file__).parent
S = 3
W, H = 390, 844
FONT = Path(r"C:\Windows\Fonts")
REG = FONT / "segoeui.ttf"
SEMI = FONT / "seguisb.ttf"
BOLD = FONT / "segoeuib.ttf"
INK = "#14283B"
MUTED = "#748392"
GREEN = "#145A47"
BG = "#F7F9F5"


def font(size, weight="reg"):
    file = {"reg": REG, "semi": SEMI, "bold": BOLD}[weight]
    return ImageFont.truetype(str(file), round(size * S))


class Canvas:
    def __init__(self):
        self.im = Image.new("RGB", (W*S, H*S), BG)
        self.d = ImageDraw.Draw(self.im)

    def box(self, xy, fill, radius=0, outline=None, width=1):
        x0,y0,x1,y1 = [round(v*S) for v in xy]
        self.d.rounded_rectangle((x0,y0,x1,y1), round(radius*S), fill=fill,
                                 outline=outline, width=round(width*S))

    def line(self, pts, fill, width=1, joint="curve"):
        self.d.line([(round(x*S),round(y*S)) for x,y in pts], fill=fill,
                    width=round(width*S), joint=joint)

    def ellipse(self, xy, fill=None, outline=None, width=1):
        self.d.ellipse(tuple(round(v*S) for v in xy), fill=fill, outline=outline,
                       width=round(width*S))

    def clipped_circles(self, rect, radius, circles):
        x0,y0,x1,y1 = [round(v*S) for v in rect]
        layer = Image.new("RGBA", (x1-x0,y1-y0), (0,0,0,0))
        d = ImageDraw.Draw(layer)
        for box,fill,outline,width in circles:
            b = tuple(round(v*S)-(x0 if i%2==0 else y0) for i,v in enumerate(box))
            d.ellipse(b,fill=fill,outline=outline,width=round(width*S))
        mask = Image.new("L",layer.size,0)
        ImageDraw.Draw(mask).rounded_rectangle((0,0,layer.width-1,layer.height-1),round(radius*S),fill=255)
        layer.putalpha(ImageChops.multiply(layer.getchannel("A"),mask))
        self.im.paste(layer,(x0,y0),layer)
        self.d = ImageDraw.Draw(self.im)

    def spark(self,x,y,color,size=16):
        for ang in range(0,360,45):
            a=math.radians(ang)
            self.line([(x+math.cos(a)*size*.22,y+math.sin(a)*size*.22),
                       (x+math.cos(a)*size*.5,y+math.sin(a)*size*.5)],color,1.5)

    def text(self, xy, value, size, color=INK, weight="reg", anchor=None, spacing=0):
        self.d.multiline_text((round(xy[0]*S), round(xy[1]*S)), value,
                              font=font(size,weight), fill=color, anchor=anchor,
                              spacing=round(spacing*S))

    def icon(self, name, x, y, size=20, color=INK, width=1.8):
        # All icons live in a 24 x 24 drawing grid, like the HTML preview.
        q = size/24
        p = lambda a,b: (x+a*q,y+b*q)
        stroke = width*q
        def path(points): self.line([p(*v) for v in points], color, stroke)
        if name == "home":
            path([(3,10),(12,3),(21,10),(21,21),(3,21),(3,10)])
            path([(9,21),(9,14),(15,14),(15,21)])
        elif name == "scan":
            for points in [[(4,9),(4,5),(9,5)],[(15,5),(20,5),(20,9)],[(20,15),(20,19),(15,19)],[(9,19),(4,19),(4,15)],[(8,12),(16,12)]]: path(points)
        elif name == "settings":
            path([(4,7),(20,7)]); path([(4,17),(20,17)])
            self.ellipse((*p(7,5),*p(11,9)),fill=BG,outline=color,width=stroke)
            self.ellipse((*p(14,15),*p(18,19)),fill=BG,outline=color,width=stroke)
        elif name == "arrow": path([(5,12),(19,12),(13,6)]); path([(19,12),(13,18)])
        elif name == "chevron": path([(9,5),(16,12),(9,19)])
        elif name == "link":
            path([(10,13),(14,9)]); self.ellipse((*p(2,8),*p(12,18)),outline=color,width=stroke)
            self.ellipse((*p(12,6),*p(22,16)),outline=color,width=stroke)
        elif name == "shield":
            path([(12,2),(20,5),(20,11),(18,17),(12,22),(6,17),(4,11),(4,5),(12,2)])
            path([(8,12),(11,15),(16,9)])
        elif name == "lock":
            self.box((*p(5,10),*p(19,21)),None,2,outline=color,width=stroke)
            path([(8,10),(8,7),(9,4),(12,3),(15,4),(16,7),(16,10)])
        elif name == "message":
            path([(4,5),(20,5),(20,17),(9,17),(4,21),(4,5)])
            path([(8,10),(16,10)]); path([(8,14),(14,14)])
        elif name == "qr":
            for a,b in [(3,3),(14,3),(3,14)]: self.box((*p(a,b),*p(a+7,b+7)),None,0,outline=color,width=stroke)
            path([(14,14),(17,14)]);path([(21,14),(21,17)]);path([(14,21),(21,21)]);path([(17,17),(17,21)])
        elif name == "wifi":
            path([(2,10),(6,7),(12,6),(18,7),(22,10)])
            path([(6,14),(9,12),(12,11),(15,12),(18,14)])
            self.ellipse((*p(11,19),*p(13,21)),fill=color)
        elif name == "globe":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(3,12),(21,12)]); path([(12,3),(9,8),(9,16),(12,21)])
            path([(12,3),(15,8),(15,16),(12,21)])
        elif name == "moon":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            self.ellipse((*p(8,1),*p(24,16)),fill=BG)
        elif name == "clock":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(12,7),(12,12),(15,14)])
        elif name == "info":
            self.ellipse((*p(3,3),*p(21,21)),outline=color,width=stroke)
            path([(12,11),(12,17)]);self.ellipse((*p(11.4,7),*p(12.6,8.2)),fill=color)

    def header(self):
        self.text((25,8),"9:41",12,INK,"bold")
        self.box((333,12,347,20),INK,2)
        self.box((353,11,370,20),BG,2,INK,1.3)
        self.box((355,13,367,18),INK,1)
        self.box((370,14,372,17),INK,0)
        self.box((23,43,49,69),GREEN,8)
        self.text((27,40),"›‹",22,"#E5F9EC","bold")
        self.text((57,43),"Secure",17,INK,"bold")
        self.text((111,43),"X",17,"#28A47C","bold")
        self.ellipse((298,52,304,58),fill="#46BB91")
        self.text((310,47),"ON DEVICE",9,"#53706D","bold")

    def nav(self, active):
        self.box((0,750,390,825),"#FFFFFF")
        self.line([(0,750),(390,750)],"#E7ECEB",1)
        tabs=[("health","home","Health",48),("analyze","scan","Analyze",152),("settings","settings","Settings",259)]
        for key,icon,label,x in tabs:
            is_on=key==active
            if is_on:self.box((x,759,x+83,815),"#E5F8ED",17)
            col="#176A54" if is_on else "#899A9D"
            self.icon(icon,x+31,765,20,col,2)
            self.text((x+41,792),label,10,col,"bold",anchor="mt")
        self.box((143,833,247,837),"#1B3038",3)

    def title(self,kicker,line1,line2,description):
        self.text((23,97),kicker,10,"#319D79","bold")
        self.text((23,117),line1,30,INK,"bold")
        self.text((23,150),line2,30,"#269A76","bold")
        self.text((23,193),description,12,"#6E7E86")

    def section(self,label,tag,y):
        self.text((23,y),label,17,INK,"bold")
        self.text((366,y+6),tag,8,"#8BA09E","bold",anchor="rt")


def health():
    c=Canvas(); c.header()
    c.title("GOOD TO SEE YOU","Your digital life,","in good hands.","A calmer way to understand what needs your attention.")
    c.box((23,234,367,447),"#173E43",23)
    c.clipped_circles((23,234,367,447),23,[((176,220,423,467),"#187E69",None,1)]+[(b,None,"#7DCCB0",.7) for b in [(226,255,361,390),(192,221,395,424),(159,188,429,458)]])
    c.spark(51,263,"#B7F5C9",16)
    c.text((63,254),"HEALTH OVERVIEW",9,"#D1E8DA","bold")
    c.text((43,278),"02",49,"#FFFFFF","bold")
    c.text((106,301),"/ 04",19,"#A6DBC7","bold")
    c.text((43,332),"Areas look good",15,"#FFFFFF","bold")
    c.text((43,354),"Two areas are worth a closer look.",11,"#BFDDD1")
    c.box((43,397,202,430),"#E8FAEC",11)
    c.text((54,404),"Explore what to check",10,"#1C6150","bold")
    c.icon("arrow",180,404,14,"#1C6150",2.5)
    c.section("At a glance","UPDATED JUST NOW",470)
    for x,bg,title,sub,linecol,fill,ic in [(23,"#D6F2E4","Device","Looking good","#29A67D",.78,"shield"),(200,"#E8E3F8","Privacy","Review 1 item","#9C8BE4",.41,"lock")]:
        c.box((x,506,x+167,633),bg,18)
        c.box((x+14,519,x+44,549),"#FFFFFF",10)
        c.icon(ic,x+20,525,18,"#19745B" if x==23 else "#7467BB",2)
        c.text((x+14,558),title,13,INK,"bold")
        c.text((x+14,580),sub,10,"#5E7276")
        c.box((x+14,617,x+153,620),"#FFFFFF",2)
        c.box((x+14,617,x+14+139*fill,620),linecol,2)
    c.box((23,646,367,710),"#FFFFFF",17,outline="#E8EEED")
    c.box((35,661,69,695),"#FFE6D6",11)
    c.icon("link",42,668,20,"#C67B4B",2)
    c.text((80,659),"Have a link to check?",11,INK,"bold")
    c.text((80,680),"Take a closer look before opening.",9,"#819096")
    c.icon("chevron",334,667,17,"#638078",2)
    c.nav("health"); return c.im


def analyze():
    c=Canvas(); c.header()
    c.title("YOUR CHECKPOINT","Pause. Check.","Move with confidence.","Choose what you want to understand.")
    c.text((23,211),"Every check stays on your device.",12,"#6E7E86")
    c.box((23,244,367,455),"#DED9FC",23)
    c.clipped_circles((23,244,367,455),23,[((191,190,431,430),"#C3B8F4",None,1)]+[(b,None,"#F7F4FF",.8) for b in [(234,235,397,398),(202,203,429,430)]])
    c.box((41,262,79,300),"#FFFFFF",12)
    c.icon("link",48,269,24,"#6656B8",2)
    c.text((41,313),"MOST USED",9,"#7A65BB","bold")
    c.text((41,330),"Check a link",24,INK,"bold")
    c.text((41,369),"Paste a URL and see the signals",11,"#5C587B")
    c.text((41,385),"before you open it.",11,"#5C587B")
    c.text((41,430),"PASTE · SHARE · SCAN",9,"#6A5FB1","bold")
    c.box((318,407,349,438),"#222748",10)
    c.icon("arrow",326,415,16,"#FFFFFF",2)
    c.section("More ways to check","ALL PRIVATE",477)
    for y,bg,col,icon,label,sub in [
        (512,"#FFE2D5","#C86C4F","message","Suspicious message","Understand a text that feels off"),
        (586,"#E7E0FB","#7863BD","qr","QR code","See where a code takes you"),
        (660,"#D8EEF8","#4080A1","wifi","Wi-Fi network","Understand this connection")]:
        c.box((23,y,367,y+66),"#FFFFFF",16,outline="#E8EEED")
        c.box((34,y+14,71,y+51),bg,12)
        c.icon(icon,43,y+23,19,col,2)
        c.text((82,y+13),label,11,INK,"bold")
        c.text((82,y+35),sub,9,"#89939E")
        c.icon("chevron",338,y+25,15,"#A4B2B4",2)
    c.nav("analyze");return c.im


def settings():
    c=Canvas(); c.header()
    c.title("MAKE IT YOURS","Your space.","Your rules.","The small choices that make SecureX feel right for you.")
    c.box((23,234,367,357),"#1B6358",21)
    c.clipped_circles((23,234,367,357),21,[((251,242,411,402),None,"#82D7BE",.8),((222,213,440,431),None,"#5DB69C",.8)])
    c.box((43,255,73,285),"#CDF5DE",10)
    c.spark(58,270,"#1D8061",20)
    c.text((86,254),"Private by design.",16,"#FFFFFF","bold")
    c.text((86,283),"Checks happen on your device.",10,"#D5EEE2")
    c.text((86,300),"You're in control of your data.",10,"#D5EEE2")
    c.text((25,378),"PREFERENCES",9,"#879B9E","bold")
    def row(y,bg,col,icon,label,sub,value=""):
        c.box((34,y+14,69,y+49),bg,11)
        c.icon(icon,42,y+22,19,col,2)
        c.text((80,y+11),label,11,INK,"bold")
        c.text((80,y+33),sub,9,"#89939E")
        if value:c.text((331,y+26),value,10,"#6B7F87",anchor="rm")
        c.icon("chevron",338,y+25,14,"#A4B2B4",2)
    c.box((23,402,367,532),"#FFFFFF",18,outline="#E8EEED")
    c.line([(23,467),(367,467)],"#ECF0EF",1)
    row(402,"#CBF4DF","#2A9073","globe","Language","Choose how you read SecureX","English")
    row(467,"#E7E0FB","#7863BD","moon","Appearance","Find your preferred look","System")
    c.text((25,553),"PRIVACY & DATA",9,"#879B9E","bold")
    c.box((23,577,367,707),"#FFFFFF",18,outline="#E8EEED")
    c.line([(23,642),(367,642)],"#ECF0EF",1)
    row(577,"#FFE2D5","#C86C4F","clock","Recent activity","Manage your local history")
    row(642,"#D8EEF8","#4080A1","lock","Data controls","Clear or manage saved data")
    c.icon("info",81,722,13,"#8B9B9F",1.8)
    c.text((102,721),"Your protection, explained simply.",9,"#8B9B9F")
    c.nav("settings");return c.im


if __name__ == "__main__":
    for name,fn in [("01-health",health),("02-analyze",analyze),("03-settings",settings)]:
        fn().save(OUT / f"{name}.png",optimize=True)
        print(OUT / f"{name}.png")
