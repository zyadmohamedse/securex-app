"""Render the Arabic-first SecureX design review as high-resolution PNGs."""
from pathlib import Path
import json
import subprocess
import sys

from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "review-v1"))
from render import Canvas as BaseCanvas, S, W, H  # shared vector drawing helpers

OUT = Path(__file__).parent
FONT = Path(r"C:\Windows\Fonts")
BG = "#F5F6F2"
INK = "#112D36"
DARK = "#102D35"
LIME = "#D1F864"
MUTED = "#617980"


class Canvas(BaseCanvas):
    def __init__(self):
        super().__init__()
        self.im.paste(BG, (0, 0, W*S, H*S))
        self.d = ImageDraw.Draw(self.im)
        self.text_commands = []

    def ar(self, x, y, value, size, color=INK, bold=False, anchor="rt"):
        self.text_commands.append({"x":x,"y":y,"value":value,"size":size,
                                   "color":color,"bold":bool(bold),"anchor":anchor})

    def latin(self,x,y,value,size,color=INK,bold=False,anchor=None):
        f=ImageFont.truetype(str(FONT / ("segoeuib.ttf" if bold else "segoeui.ttf")),round(size*S))
        self.d.text((round(x*S),round(y*S)),value,font=f,fill=color,anchor=anchor)

    def rtl_arrow(self,x,y,size=18,color=INK):
        q=size/24
        self.line([(x+19*q,y+12*q),(x+5*q,y+12*q),(x+11*q,y+6*q)],color,2)
        self.line([(x+5*q,y+12*q),(x+11*q,y+18*q)],color,2)

    def rtl_chevron(self,x,y,size=17,color=INK):
        q=size/24
        self.line([(x+15*q,y+5*q),(x+8*q,y+12*q),(x+15*q,y+19*q)],color,2)

    def base(self,tab):
        self.box((0,0,390,258),DARK)
        self.latin(23,9,"9:41",12,"#F5F9F4",True)
        self.box((334,13,346,20),"#F5F9F4",1)
        self.box((352,11,370,20),DARK,2,outline="#F5F9F4",width=1.2)
        self.box((355,13,367,18),"#F5F9F4",1)
        self.box((371,14,373,17),"#F5F9F4")
        self.box((333,42,366,75),"#205350",10)
        self.latin(339,41,"›‹",24,LIME,True)
        self.latin(252,47,"SecureX",18,"#FFFFFF",True)
        self.ellipse((24,51,31,58),fill=LIME)
        self.ar(93,45,"على الجهاز",10,"#B6CEC7",False)
        self.nav(tab)

    def nav(self,active):
        self.box((0,749,390,825),"#FFFFFF")
        self.line([(0,749),(390,749)],"#DDE6E2",1)
        tabs=[("settings","settings","الإعدادات",20),("analyze","scan","الفحص",146),("health","home","الرئيسية",273)]
        for key,icon,label,x in tabs:
            on=key==active
            if on:self.box((x+21,756,x+97,760),"#18A87D",2)
            col="#126E5A" if on else "#84979A"
            self.icon(icon,x+48,773,20,col,2)
            self.ar(x+80,799,label,11,col,on)
        self.box((143,833,247,837),"#15313A",3)

    def dark_title(self,kicker,line1,line2,sub):
        self.ar(367,92,kicker,10,LIME,True)
        self.ar(367,112,line1,28,"#FFFFFF",True)
        self.ar(367,148,line2,28,LIME,True)
        self.ar(367,202,sub,11,"#B9D0C9")


def home():
    c=Canvas();c.base("health")
    c.dark_title("مساحة الأمان", "أمان هاتفك،", "بصورة أوضح.", "الذي يحتاج انتباهك يظهر أولا.")
    # Signature signal aperture: the inward strokes are derived from the brand mark.
    c.line([(22,127),(35,149),(22,171)],"#477D70",2)
    c.line([(61,127),(48,149),(61,171)],"#477D70",2)
    c.box((22,236,368,391),"#D1F864",20)
    c.ar(344,255,"الحالة الحالية",11,"#3B6450",True)
    c.ar(344,277,"هناك ما يستحق المراجعة",18,INK,True)
    c.ar(344,309,"إذن واحد في التطبيقات يحتاج نظرة منك.",11,"#426264")
    c.box((41,341,349,374),DARK,10)
    c.ar(332,348,"اعرض التفاصيل",12,"#FFFFFF",True)
    c.rtl_arrow(56,349,17,"#FFFFFF")
    c.ar(367,413,"نظرة على هاتفك",17,INK,True)
    c.ar(23,417,"آخر فحص",9,"#8A9D9B",False,anchor="lt")
    # A connected diagnostic rail, not four disconnected metric cards.
    c.box((22,452,368,610),"#FFFFFF",17,outline="#DFE8E4")
    c.line([(331,472),(331,587)],"#D9E6DF",1.5)
    for y,col,bg,label,state,icon in [
        (458,"#1DAB83","#DDF6EA","حماية الجهاز","لا توجد ملاحظات","shield"),
        (509,"#FA795E","#FFE7DF","الخصوصية","إذن يحتاج مراجعة","lock"),
        (560,"#6C81E8","#E8EDFF","الشبكة","لم تفحص بعد","wifi")]:
        c.box((314,y+6,349,y+41),bg,10)
        c.icon(icon,322,y+14,19,col,2)
        c.ar(299,y+4,label,13,INK,True)
        c.ar(299,y+28,state,11,MUTED)
        if y<560:c.line([(40,y+49),(349,y+49)],"#EDF1EF",1)
    c.box((22,625,368,721),"#4164DB",18)
    c.clipped_circles((22,625,368,721),18,[((25,576,176,727),None,"#90A5F5",.8),((50,601,150,701),None,"#90A5F5",.8)])
    c.ar(344,640,"قبل أن تفتح رابطا",15,"#FFFFFF",True)
    c.ar(344,670,"افحصه هنا أولا.",12,"#DDE5FF")
    c.box((225,689,349,713),"#FFFFFF",8)
    c.ar(337,691,"افحص الرابط",11,"#3150B8",True)
    c.rtl_arrow(45,674,23,"#FFFFFF")
    return c


def analyze():
    c=Canvas();c.base("analyze")
    c.dark_title("أدوات الفحص", "افحص قبل", "أن تفتح.", "الرابط والرسالة والرمز، في مكان واحد.")
    c.clipped_circles((0,76,390,258),0,[((-83,67,125,275),None,"#3C776A",.9),((-52,98,94,244),None,"#3C776A",.9)])
    c.box((22,237,368,465),"#D1F864",21)
    c.box((306,253,349,296),"#FFFFFF",12)
    c.icon("link",316,263,23,"#1D6755",2)
    c.ar(294,255,"فحص رابط",20,INK,True)
    c.ar(344,307,"تحقق من الرابط قبل فتحه أو مشاركته.",11,"#426264")
    c.box((41,341,349,384),"#FFFFFF",11)
    c.ar(332,350,"الصق رابطا هنا",12,"#809391")
    c.icon("link",53,352,18,"#95A8A2",1.8)
    c.box((41,396,349,442),DARK,12)
    c.ar(332,407,"افحص الرابط",13,"#FFFFFF",True)
    c.rtl_arrow(54,409,19,LIME)
    c.ar(367,485,"ماذا تريد أن تفحص؟",18,INK,True)
    for x,bg,col,icon,title,sub in [
        (22,"#FFE1D8","#D56047","message","رسالة","نص مريب"),
        (199,"#E3E1FB","#6B62B7","qr","رمز","قبل المسح")]:
        c.box((x,523,x+169,651),bg,18)
        c.box((x+115,538,x+153,576),"#FFFFFF",11)
        c.icon(icon,x+124,547,20,col,2)
        c.ar(x+103,538,title,14,INK,True)
        c.ar(x+103,565,sub,11,MUTED)
        c.rtl_arrow(x+17,607,17,col)
    c.box((22,664,368,714),"#FFFFFF",14,outline="#DFE8E4")
    c.box((315,674,351,704),"#DAF0F6",10)
    c.icon("wifi",322,679,22,"#378EAF",2)
    c.ar(303,674,"الشبكة اللاسلكية",12,INK,True)
    c.ar(303,694,"افهم اتصالك الحالي",9,MUTED)
    c.rtl_arrow(43,679,17,"#378EAF")
    return c


def settings():
    c=Canvas();c.base("settings")
    c.dark_title("تفضيلاتك", "الحماية على", "طريقتك.", "اللغة والبيانات، كلها تحت سيطرتك.")
    c.clipped_circles((0,75,390,258),0,[((-81,54,145,280),None,"#3C776A",.8),((-40,95,104,239),None,"#3C776A",.8)])
    c.box((22,237,368,326),"#4164DB",18)
    c.box((308,254,348,294),"#FFFFFF",11)
    c.icon("lock",317,263,21,"#4164DB",2)
    c.ar(294,249,"بياناتك تبقى هنا",15,"#FFFFFF",True)
    c.ar(294,279,"الفحص يتم على جهازك، دون حساب.",10,"#DDE5FF")
    c.ar(367,349,"العرض واللغة",11,"#4B7770",True)
    c.box((22,376,368,518),"#FFFFFF",17,outline="#DFE8E4")
    c.line([(40,447),(350,447)],"#EDF1EF",1)
    for y,bg,col,icon,title,val in [
        (376,"#D1F864","#37735E","globe","اللغة","العربية · الافتراضية"),
        (447,"#E3E1FB","#6B62B7","moon","المظهر","حسب الجهاز")]:
        c.box((310,y+16,349,y+55),bg,11)
        c.icon(icon,319,y+25,20,col,2)
        c.ar(296,y+10,title,14,INK,True)
        c.ar(296,y+37,val,11,MUTED)
        c.rtl_chevron(43,y+27,17,"#9AABA6")
    c.ar(367,532,"خصوصيتك وبياناتك",12,"#4B7770",True)
    c.box((22,558,368,700),"#FFFFFF",17,outline="#DFE8E4")
    c.line([(40,629),(350,629)],"#EDF1EF",1)
    for y,bg,col,icon,title,val in [
        (558,"#FFE1D8","#D56047","clock","سجل الفحوصات","محفوظ على جهازك"),
        (629,"#DAF0F6","#378EAF","lock","حذف البيانات","امسح السجل متى شئت")]:
        c.box((310,y+16,349,y+55),bg,11)
        c.icon(icon,319,y+25,20,col,2)
        c.ar(296,y+10,title,14,INK,True)
        c.ar(296,y+37,val,11,MUTED)
        c.rtl_chevron(43,y+27,17,"#9AABA6")
    c.ar(367,714,"خصوصيتك تحت سيطرتك دائما.",11,"#4D6E68",True)
    return c


if __name__ == "__main__":
    boards=[]
    for name,fn in [("01-home-ar",home),("02-analyze-ar",analyze),("03-settings-ar",settings)]:
        path=OUT/f"{name}.png"
        board=fn()
        board.im.save(path,optimize=True)
        boards.append({"path":str(path),"text":board.text_commands})
        print(path)
    manifest=OUT/".text-layout.json"
    manifest.write_text(json.dumps(boards,ensure_ascii=False),encoding="utf-8")
    try:
        subprocess.run(["pwsh","-NoProfile","-File",str(OUT/"render_text.ps1"),
                        "-ManifestPath",str(manifest),"-FontDirectory",str(OUT.parent/"fonts")],check=True)
    finally:
        manifest.unlink(missing_ok=True)
