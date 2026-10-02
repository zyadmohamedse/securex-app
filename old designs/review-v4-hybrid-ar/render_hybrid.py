"""SecureX hybrid: dark Arabic identity with the original concept boards' clarity."""
from pathlib import Path
import json
import subprocess
import sys

from PIL import ImageDraw

sys.path.insert(0, str(Path(__file__).resolve().parents[1] / "review-v2-ar"))
from render_ar import Canvas as SharedCanvas, S, W, H

OUT = Path(__file__).parent
BG = "#F7F5EE"
INK = "#152F32"
DARK = "#123E38"
GREEN = "#176B55"
MINT = "#D8F0DF"
LIME = "#D4F48C"
AMBER = "#F4BA49"
PALE_AMBER = "#FFF1D3"
BLUE = "#5576C8"
LILAC = "#E8E3F7"
MUTED = "#72807C"
LINE = "#DFE5DE"


class Canvas(SharedCanvas):
    def __init__(self):
        super().__init__()
        self.im.paste(BG,(0,0,W*S,H*S))
        self.d=ImageDraw.Draw(self.im)

    def base(self,active,kicker,line1,line2,sub):
        self.box((0,0,390,237),DARK)
        self.latin(23,8,"9:41",12,"#F5FBF4",True)
        self.box((334,13,346,20),"#F5FBF4",1)
        self.box((352,11,370,20),DARK,2,outline="#F5FBF4",width=1.2)
        self.box((355,13,367,18),"#F5FBF4",1)
        self.box((371,14,373,17),"#F5FBF4")
        self.box((333,42,367,76),"#1B6453",10)
        self.latin(338,42,"›‹",24,"#D4F48C",True)
        self.latin(250,47,"SecureX",18,"#FFFFFF",True)
        self.ellipse((23,54,30,61),fill="#95DBB5")
        self.ar(103,45,"على الجهاز",11,"#B9D8C8")
        # Signal aperture is present, but subdued behind the content.
        self.clipped_circles((0,83,390,237),0,[((-107,46,140,293),None,"#4A806C",.75),((-63,89,96,248),None,"#4A806C",.75)])
        self.ar(367,93,kicker,11,"#BDE5B5",True)
        self.ar(367,114,line1,27,"#FFFFFF",True)
        self.ar(367,149,line2,27,"#D4F48C",True)
        self.ar(367,197,sub,11,"#C5DCCE")
        self.nav(active)

    def nav(self,active):
        self.box((0,748,390,844),"#FFFFFF")
        self.line([(0,748),(390,748)],LINE,1)
        for key,icon,label,x in [
            ("settings","settings","الإعدادات",17),
            ("analyze","scan","الفحص",144),
            ("health","home","الرئيسية",270)]:
            on=key==active
            col=GREEN if on else "#81918B"
            if on:self.box((x+19,751,x+99,755),GREEN,2)
            self.icon(icon,x+48,769,21,col,2)
            self.ar(x+82,797,label,12,col,on)
        self.box((143,833,247,837),"#213A37",3)

    def section(self,y,title):
        self.box((359,y+6,365,y+25),GREEN,3)
        self.ar(347,y,title,17,INK,True)

    def row(self,y,icon,title,detail,accent,bg,box_x0=22,box_x1=368,separator=True):
        self.box((314,y+6,351,y+43),bg,11)
        self.icon(icon,323,y+15,20,accent,2)
        self.ar(298,y+3,title,13,INK,True)
        self.ar(298,y+27,detail,11,MUTED)
        self.rtl_chevron(39,y+17,16,"#91A29A")
        if separator:self.line([(box_x0+18,y+49),(box_x1-18,y+49)],LINE,1)


def home():
    c=Canvas();c.base("health","نظرة عامة","أمان هاتفك،","بوضوح.","تعرف على ما يحتاج انتباهك الآن.")
    # Original concept's priority action, with the stronger v2 Arabic identity.
    c.box((22,220,368,352),PALE_AMBER,19,outline="#F3DCA6")
    c.box((313,238,350,275),"#FFFFFF",11)
    c.icon("info",321,246,21,"#C48720",2)
    c.ar(298,235,"مراجعة واحدة",12,"#AF741D",True)
    c.ar(345,278,"إذن تطبيق يحتاج مراجعة",18,INK,True)
    c.ar(345,312,"راجع السبب والخطوة المقترحة.",11,"#76664E")
    c.box((39,319,164,342),DARK,8)
    c.ar(151,322,"عرض التفاصيل",11,"#FFFFFF",True)
    c.rtl_arrow(47,322,17,"#FFFFFF")
    c.section(369,"حالة الحماية")
    c.ar(23,379,"3 من 4 فحصت",10,MUTED,anchor="lt")
    c.box((22,402,368,612),"#FFFFFF",17,outline=LINE)
    for y,ic,title,detail,col,bg,sep in [
        (406,"shield","حماية الجهاز","جيد","#238E69",MINT,True),
        (457,"lock","الخصوصية","تحتاج مراجعة","#C88B27",PALE_AMBER,True),
        (508,"wifi","الشبكة","لم تفحص بعد",BLUE,"#E4EBFA",True),
        (559,"qr","ثقة التطبيقات","جيد","#765EB2",LILAC,False)]:
        c.box((316,y+7,350,y+41),bg,10)
        c.icon(ic,323,y+14,20,col,2)
        c.ar(302,y+3,title,13,INK,True)
        c.ar(302,y+27,detail,11,MUTED)
        c.rtl_chevron(39,y+16,16,"#92A39B")
        if sep:c.line([(40,y+49),(350,y+49)],LINE,1)
    c.section(625,"إجراءات سريعة")
    c.box((22,661,189,721),MINT,14)
    c.box((199,661,368,721),"#E8ECF9",14)
    c.icon("qr",39,674,22,"#6859A6",2)
    c.icon("link",216,674,22,GREEN,2)
    c.ar(177,675,"امسح رمزا",12,INK,True)
    c.ar(356,675,"افحص رابطا",12,INK,True)
    c.ar(177,698,"قبل فتحه",10,MUTED)
    c.ar(356,698,"قبل الضغط عليه",10,MUTED)
    return c


def analyze():
    c=Canvas();c.base("analyze","الفحص","تحقق قبل","أن تفتح.","شيء واحد في كل مرة، وإجابة واضحة.")
    # One highlighted path, followed by the original hub's clear action rows.
    c.box((22,220,368,335),LIME,19)
    c.box((310,237,350,277),"#FFFFFF",12)
    c.icon("link",319,246,23,GREEN,2)
    c.ar(298,237,"تحليل رابط",19,INK,True)
    c.ar(346,273,"الصق الرابط أو شاركه معنا للفحص.",11,"#4C6D58")
    c.box((40,301,349,326),DARK,9)
    c.ar(335,304,"ابدأ فحص الرابط",11,"#FFFFFF",True)
    c.rtl_arrow(48,304,17,"#FFFFFF")
    c.section(352,"طرق أخرى للفحص")
    c.box((22,390,368,604),"#FFFFFF",17,outline=LINE)
    for y,ic,title,detail,col,bg,sep in [
        (395,"qr","رمز الاستجابة","اعرف الوجهة قبل فتحها","#735FB8",LILAC,True),
        (465,"message","رسالة مشبوهة","الصق أو شارك نص الرسالة","#C88B27",PALE_AMBER,True),
        (535,"wifi","شبكة لاسلكية","افهم اتصالك الحالي",BLUE,"#E4EBFA",False)]:
        c.box((312,y+12,352,y+52),bg,12)
        c.icon(ic,321,y+21,22,col,2)
        c.ar(298,y+8,title,14,INK,True)
        c.ar(298,y+35,detail,11,MUTED)
        c.rtl_chevron(40,y+24,17,"#92A39B")
        if sep:c.line([(40,y+69),(350,y+69)],LINE,1)
    c.box((22,626,368,721),PALE_AMBER,16)
    c.box((311,643,350,682),"#FFFFFF",11)
    c.icon("lock",320,652,21,"#AD761D",2)
    c.ar(298,641,"خصوصيتك أولا",15,INK,True)
    c.ar(346,675,"يتم الفحص محليا على جهازك.",11,"#776D55")
    c.ar(346,696,"لا نحتفظ بنص رسائلك.",11,"#776D55")
    return c


def settings():
    c=Canvas();c.base("settings","التفضيلات","إعداداتك،","بوضوح.","تحكم باللغة والبيانات كما تريد.")
    c.section(246,"اللغة والمظهر")
    c.box((22,280,368,390),"#FFFFFF",16,outline=LINE)
    c.row(283,"globe","اللغة","العربية · الافتراضية",GREEN,MINT)
    c.row(337,"moon","المظهر","حسب الجهاز","#735FB8",LILAC,separator=False)
    c.section(406,"الخصوصية والبيانات")
    c.box((22,440,368,550),"#FFFFFF",16,outline=LINE)
    c.row(443,"clock","سجل النتائج","محفوظ على جهازك","#C88B27",PALE_AMBER)
    c.row(497,"lock","حذف السجل","امسح بياناتك المحلية",BLUE,"#E4EBFA",separator=False)
    c.section(566,"عن الحماية")
    c.box((22,600,368,710),"#FFFFFF",16,outline=LINE)
    c.row(603,"shield","الأذونات والقدرات","ما الذي يمكن للتطبيق فحصه؟",GREEN,MINT)
    c.row(657,"info","كيف يعمل SecureX","شرح التحليل والنتائج","#735FB8",LILAC,separator=False)
    return c


if __name__ == "__main__":
    boards=[]
    for name,fn in [("01-home-hybrid",home),("02-analyze-hybrid",analyze),("03-settings-hybrid",settings)]:
        board=fn();path=OUT/f"{name}.png"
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
