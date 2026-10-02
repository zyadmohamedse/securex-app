"""Alternative Arabic-first SecureX concept: editorial sections and a new palette."""
from pathlib import Path
import json
import subprocess
import sys

from PIL import ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "review-v2-ar"))
from render_ar import Canvas as SharedCanvas, S, W, H

OUT = Path(__file__).parent
BG = "#FAF9F6"
INK = "#1C254B"
INDIGO = "#202A59"
CORAL = "#EF684F"
SKY = "#5CC8C5"
LAVENDER = "#DCD2FB"
BUTTER = "#F9E8AB"
MUTED = "#667086"
LINE = "#E3E3E5"


class Canvas(SharedCanvas):
    def __init__(self):
        super().__init__()
        self.im.paste(BG,(0,0,W*S,H*S))
        self.d=ImageDraw.Draw(self.im)

    def base(self,active):
        self.latin(23,8,"9:41",12,INK,True)
        self.box((334,13,346,20),INK,1)
        self.box((352,11,370,20),BG,2,outline=INK,width=1.2)
        self.box((355,13,367,18),INK,1)
        self.box((371,14,373,17),INK)
        self.box((332,42,367,77),INDIGO,10)
        self.latin(337,43,"›‹",24,CORAL,True)
        self.latin(248,48,"SecureX",18,INK,True)
        self.ellipse((23,53,30,60),fill=SKY)
        self.ar(102,45,"على الجهاز",11,MUTED)
        self.line([(22,89),(368,89)],LINE,1)
        self.nav(active)

    def nav(self,active):
        self.box((0,748,390,844),INDIGO)
        for key,icon,label,x in [
            ("settings","settings","الإعدادات",17),
            ("analyze","scan","الفحص",144),
            ("health","home","الرئيسية",270)]:
            on=key==active
            col="#FFFFFF" if on else "#9FACCC"
            if on:self.box((x+18,748,x+101,752),CORAL,2)
            self.icon(icon,x+48,770,21,col,2)
            self.ar(x+82,797,label,12,col,on)
        self.box((143,833,247,837),"#EDEFF9",3)

    def intro(self,kicker,title,subtitle):
        self.box((347,109,367,113),CORAL,2)
        self.ar(337,99,kicker,11,CORAL,True)
        self.ar(367,125,title,27,INK,True)
        self.ar(367,169,subtitle,12,MUTED)

    def section_title(self,y,title,index):
        self.box((363,y+4,367,y+24),CORAL,2)
        self.ar(350,y,title,18,INK,True)
        self.latin(23,y+6,index,11,"#A8A9BA",True)


def home():
    c=Canvas();c.base("health")
    c.intro("لوحة الأمان","اعرف حالة هاتفك.","المهم أولا، والباقي عند الحاجة.")
    # Editorial alert panel with a strong rule and brand signal motif.
    c.box((22,211,368,342),"#FFFFFF",18,outline=LINE)
    c.box((345,227,350,326),CORAL,2)
    c.box((40,229,121,254),"#FFF0E9",8)
    c.ar(109,233,"تنبيه واحد",11,CORAL,True)
    c.ar(331,263,"راجع خصوصية تطبيق",19,INK,True)
    c.ar(331,298,"إذن واحد يحتاج انتباهك الآن.",12,MUTED)
    c.box((40,311,188,332),"#F7F7FB",7)
    c.rtl_arrow(48,313,17,CORAL)
    c.ar(176,311,"عرض التفاصيل",11,INDIGO,True)
    c.section_title(367,"حالة المجالات","01 / 03")
    # Open sections: one aligned RTL column for icon, domain, and status.
    for i,(y,icon,bg,col,title,status) in enumerate([
        (409,"shield","#DCF4E9","#16866B","حماية الجهاز","لا توجد ملاحظات"),
        (477,"lock","#FFE3DA",CORAL,"الخصوصية","تحتاج مراجعة"),
        (545,"wifi","#E0F4F6","#268E9B","الشبكة","لم تفحص بعد")]):
        c.box((326,y+5,365,y+44),bg,11)
        c.icon(icon,335,y+14,21,col,2)
        c.ar(312,y+2,title,14,INK,True)
        c.ar(312,y+28,status,11,MUTED)
        c.latin(28,y+15,f"0{i+1}",13,"#A8A9BA",True)
        c.line([(22,y+59),(368,y+59)],LINE,1)
    c.box((22,628,368,721),CORAL,17)
    c.clipped_circles((22,628,368,721),17,[((-28,598,155,781),None,"#FFC0B0",.8),((1,626,128,753),None,"#FFC0B0",.8)])
    c.ar(346,641,"وصلك رابط أو رسالة؟",16,"#FFFFFF",True)
    c.ar(346,673,"افحصها قبل أن تتفاعل معها.",12,"#FFE8E1")
    c.box((216,691,349,715),"#FFFFFF",8)
    c.ar(335,693,"افتح الفحص",11,CORAL,True)
    c.rtl_arrow(44,674,24,"#FFFFFF")
    return c


def analyze():
    c=Canvas();c.base("analyze")
    c.intro("أدوات الفحص","تحقق قبل التفاعل.","ابدأ بما وصلك، وسنوضح ما نعرفه.")
    # Input as an instrument panel, not a generic feature card.
    c.box((22,210,368,424),"#FFFFFF",18,outline=LINE)
    c.box((347,227,352,405),CORAL,2)
    c.box((42,229,78,265),"#FFE1D8",10)
    c.icon("link",50,237,21,CORAL,2)
    c.ar(332,231,"افحص رابطا",20,INK,True)
    c.ar(332,277,"الصق الرابط الذي تريد التحقق منه.",12,MUTED)
    c.box((41,312,349,358),BG,10,outline="#D9DBE2")
    c.ar(332,323,"الصق رابطا هنا",13,"#8D94A5")
    c.icon("link",53,324,19,"#8D94A5",1.8)
    c.box((41,369,349,409),CORAL,10)
    c.ar(332,377,"تحقق من الرابط",13,"#FFFFFF",True)
    c.rtl_arrow(53,378,19,"#FFFFFF")
    c.section_title(446,"طرق أخرى للفحص","02 / 04")
    for i,(y,icon,bg,col,title,desc) in enumerate([
        (489,"message","#FFE3DA",CORAL,"الرسائل","حلل نصا مريبا"),
        (558,"qr",LAVENDER,"#6956B5","رمز الاستجابة","اعرف الوجهة قبل الفتح"),
        (627,"wifi","#E0F4F6","#268E9B","الشبكة اللاسلكية","افهم اتصالك الحالي")]):
        c.box((325,y+7,365,y+47),bg,11)
        c.icon(icon,335,y+17,20,col,2)
        c.ar(310,y+3,title,14,INK,True)
        c.ar(310,y+31,desc,11,MUTED)
        c.latin(27,y+17,f"0{i+2}",13,"#A8A9BA",True)
        c.rtl_chevron(73,y+21,18,col)
        c.line([(22,y+62),(368,y+62)],LINE,1)
    return c


def settings():
    c=Canvas();c.base("settings")
    c.intro("تفضيلاتك","إعدادات واضحة.","اللغة والبيانات في متناول يدك.")
    c.box((22,210,368,295),"#DFF4F2",17)
    c.box((313,226,350,263),"#FFFFFF",10)
    c.icon("lock",322,235,19,"#238E8B",2)
    c.ar(299,221,"بياناتك على جهازك",16,INK,True)
    c.ar(299,253,"لا حاجة إلى حساب لاستخدام الفحص.",11,"#3E787B")
    c.section_title(319,"واجهة التطبيق","01 / 02")
    for y,icon,bg,col,title,value in [
        (360,"globe",BUTTER,"#B57D24","اللغة","العربية · الافتراضية"),
        (428,"moon",LAVENDER,"#6956B5","المظهر","حسب الجهاز")]:
        c.box((326,y+7,365,y+46),bg,11)
        c.icon(icon,335,y+16,20,col,2)
        c.ar(310,y+2,title,14,INK,True)
        c.ar(310,y+29,value,11,MUTED)
        c.rtl_chevron(41,y+19,18,col)
        c.line([(22,y+62),(368,y+62)],LINE,1)
    c.section_title(515,"الخصوصية","02 / 02")
    for y,icon,bg,col,title,value in [
        (556,"clock","#FFE3DA",CORAL,"سجل الفحوصات","محفوظ محليا"),
        (624,"lock","#E0F4F6","#268E9B","حذف البيانات","أنت تحدد ما يبقى")]:
        c.box((326,y+7,365,y+46),bg,11)
        c.icon(icon,335,y+16,20,col,2)
        c.ar(310,y+2,title,14,INK,True)
        c.ar(310,y+29,value,11,MUTED)
        c.rtl_chevron(41,y+19,18,col)
        c.line([(22,y+62),(368,y+62)],LINE,1)
    c.box((22,708,368,710),SKY,1)
    c.ar(367,715,"تفاصيل أكثر عن الخصوصية",11,"#43817F",True)
    return c


if __name__ == "__main__":
    boards=[]
    for name,fn in [("01-home-alt",home),("02-analyze-alt",analyze),("03-settings-alt",settings)]:
        board=fn()
        path=OUT/f"{name}.png"
        board.im.save(path,optimize=True)
        boards.append({"path":str(path),"text":board.text_commands})
        print(path)
    manifest=OUT/".text-layout.json"
    manifest.write_text(json.dumps(boards,ensure_ascii=False),encoding="utf-8")
    try:
        subprocess.run(["pwsh","-NoProfile","-File",str(OUT.parent/"review-v2-ar"/"render_text.ps1"),
                        "-ManifestPath",str(manifest),"-FontDirectory",str(OUT.parent/"fonts")],check=True)
    finally:
        manifest.unlink(missing_ok=True)
