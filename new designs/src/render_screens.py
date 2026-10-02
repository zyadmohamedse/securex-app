"""Render the complete Arabic-first SecureX design concept and navigation manifest.

Run from any working directory: python "new designs/src/render_screens.py"
These are design illustrations. Findings are sample states, never live device data.
"""
from pathlib import Path
import json
import subprocess

from draw import Canvas, COLORS as C, ROOT, WIDTH, HEIGHT

SCREENS = ROOT / "screens"
PROTOTYPE = ROOT / "prototype"


def status_and_brand(c, dark=True, back=None):
    fg = "#F8FBF6" if dark else C["ink"]
    c.latin(24,8,"9:41",12,fg,True)
    c.box((334,13,346,20),fg,1)
    c.box((352,11,370,20),None,2,outline=fg,width=1.2)
    c.box((355,13,367,18),fg,1)
    c.box((371,14,373,17),fg)
    c.box((333,42,367,76),C["icon_bg"],10)
    c.brand_mark(333,42,34,C["lime"])
    c.brand_wordmark(249,47,18,ink="#FFFFFF" if dark else C["ink"],accent=C["gold"] if dark else C["garnet"])
    c.ellipse((23,53,30,60),fill=C["lime"] if dark else C["green"])
    c.ar(103,45,"على الجهاز",10,"#BAD4CD" if dark else C["muted"])
    if back:
        c.back_arrow(28,49,21,fg)
        c.hotspot(back,(12,37,68,83),"رجوع")


def nav(c, active):
    c.box((0,749,390,825),C["paper"])
    c.line([(0,749),(390,749)],C["line"],1)
    tabs=[("settings","settings","الإعدادات",18),("analyze","scan","الفحص",144),("home","home","الرئيسية",270)]
    for key,icon,label,x in tabs:
        is_on=active==key
        col=C["brand"] if is_on else "#8C9DA0"
        if is_on:c.box((x+21,755,x+98,759),C.get("nav_active",C["green"]),2)
        c.icon(icon,x+47,771,21,col,2)
        c.ar(x+82,797,label,12,col,is_on)
        c.hotspot(key,(x,749,x+120,825),label)
    c.box((143,833,247,837),C["ink"],3)


def masthead(c, kicker, title, subtitle, *, bottom=205, back=None, active="home", nav_visible=True):
    c.box((0,0,390,bottom),C["deep"])
    c.clipped_circles((0,78,390,bottom),0,[
        ((-86,65,139,290),None,"#3F7468",.8),
        ((-47,104,100,251),None,"#3F7468",.8),
    ])
    status_and_brand(c,True,back)
    c.ar(367,91,kicker,11,C["lime"],True)
    c.ar(367,112,title,27,"#FFFFFF",True)
    c.ar(367,156,subtitle,11,"#BFD7D0")
    if nav_visible:nav(c,active)


def section(c, y, title, action=None, target=None):
    c.ar(367,y,title,17,C["ink"],True)
    if action:
        c.ar(23,y+5,action,10,C.get("action_text",C["green"]),True,anchor="lt")
        if target:c.hotspot(target,(20,y-5,118,y+31),action)


def icon_tile(c, x, y, icon, bg=None, color=None, size=38):
    c.box((x,y,x+size,y+size),bg or C["mint"],11)
    c.icon(icon,x+round((size-21)/2),y+round((size-21)/2),21,color or C["green"],2)


def action_row(c, y, icon, title, detail, target, *, bg=None, color=None, h=62, border=True):
    c.box((22,y,368,y+h),C["paper"],15,outline=C["line"] if border else None)
    icon_tile(c,311,y+11,icon,bg,color,38)
    c.ar(296,y+8,title,13,C["ink"],True)
    c.ar(296,y+33,detail,11,C["muted"])
    c.chevron(43,y+21,17,C["faint"])
    c.hotspot(target,(22,y,368,y+h),title)


def grouped_rows(c, y, rows, *, height=58):
    total=height*len(rows)
    c.box((22,y,368,y+total),C["paper"],16,outline=C["line"])
    for i,row in enumerate(rows):
        yy=y+i*height
        icon,title,detail,target,bg,color=row
        icon_tile(c,313,yy+10,icon,bg,color,36)
        c.ar(298,yy+7,title,13,C["ink"],True)
        c.ar(298,yy+30,detail,10,C["muted"])
        c.chevron(42,yy+19,16,C["faint"])
        if i<len(rows)-1:c.line([(40,yy+height),(350,yy+height)],C["line"],1)
        c.hotspot(target,(22,yy,368,yy+height),title)
    return y+total


def button(c, y, text, target, *, x=22, w=346, fill=None, fg=None, h=45):
    fill=fill or C["deep"];fg=fg or "#FFFFFF"
    c.box((x,y,x+w,y+h),fill,12)
    c.ar(x+w-17,y+9,text,13,fg,True)
    c.arrow(x+15,y+13,20,fg)
    c.hotspot(target,(x,y,x+w,y+h),text)


def note(c, y, title, body, *, fill=None, icon="info", color=None, h=78):
    fill=fill or C["amber_soft"];color=color or "#B17A22"
    c.box((22,y,368,y+h),fill,16)
    icon_tile(c,310,y+14,icon,C["paper"],color,38)
    c.ar(296,y+10,title,14,C["ink"],True)
    c.ar(296,y+39,body,11,C["muted"])


def home():
    c=Canvas("home","الرئيسية","main",tab="home")
    # Preserve the accepted v2 composition, adding an explicit route to all domains.
    c.box((0,0,390,258),C["deep"])
    status_and_brand(c,True)
    c.ar(367,92,"مساحة الأمان",11,C["lime"],True)
    c.ar(367,113,"أمان هاتفك،",29,"#FFFFFF",True)
    c.ar(367,150,"بصورة أوضح.",29,C["lime"],True)
    c.ar(367,203,"الذي يحتاج انتباهك يظهر أولا.",11,"#BED5CF")
    c.line([(22,127),(35,149),(22,171)],"#477D70",2)
    c.line([(61,127),(48,149),(61,171)],"#477D70",2)
    c.box((22,237,368,391),C["lime"],20)
    c.ar(344,254,"الحالة الحالية",11,"#3B6450",True)
    c.ar(344,278,"هناك ما يستحق المراجعة",18,C["ink"],True)
    c.ar(344,310,"إذن واحد في التطبيقات يحتاج نظرة منك.",11,"#426264")
    button(c,341,"اعرض التفاصيل","issue_detail",x=41,w=308,fill=C["deep"],h=33)
    section(c,414,"نظرة على هاتفك","كل المجالات","health_overview")
    c.box((22,452,368,610),C["paper"],17,outline=C["line"])
    for y,icon,title,detail,bg,color,target in [
        (458,"shield","حماية الجهاز","لا توجد ملاحظات",C["mint"],C["green"],"device_protection"),
        (509,"lock","الخصوصية","إذن يحتاج مراجعة",C["coral_soft"],C["coral"],"privacy"),
        (560,"wifi","الشبكة","لم تفحص بعد",C["sky"],C["blue"],"network")]:
        icon_tile(c,314,y+6,icon,bg,color,35)
        c.ar(299,y+4,title,13,C["ink"],True)
        c.ar(299,y+28,detail,11,C["muted"])
        if y<560:c.line([(40,y+49),(350,y+49)],C["line"],1)
        c.hotspot(target,(22,y,368,y+51),title)
    c.box((22,625,368,721),C["garnet"],18)
    c.clipped_circles((22,625,368,721),18,[
        ((25,576,176,727),None,"#90A5F5",.8),
        ((50,601,150,701),None,"#90A5F5",.8),
    ])
    c.ar(344,640,"قبل أن تفتح رابطا",15,"#FFFFFF",True)
    c.ar(344,670,"افحصه هنا أولا.",12,"#DDE5FF")
    c.box((225,689,349,713),"#FFFFFF",8)
    c.ar(337,691,"افحص الرابط",11,C["garnet"],True)
    c.arrow(45,674,23,"#FFFFFF")
    c.hotspot("url_input",(22,625,368,721),"افحص الرابط")
    nav(c,"home")
    return c


def welcome():
    c=Canvas("welcome","أهلا بك","onboarding",tab="home")
    c.box((0,0,390,844),C["deep"])
    c.latin(25,12,"9:41",12,"#FFFFFF",True)
    c.box((63,139,327,403),C["icon_bg"],62)
    c.clipped_circles((63,139,327,403),62,[((42,118,348,424),None,"#77B99C",1),((93,169,297,373),None,"#77B99C",1)])
    c.brand_mark(63,139,264,C["gold"])
    c.brand_wordmark(101,447,42,ink="#FFFFFF",accent=C["gold"])
    c.ar(345,523,"افهم هاتفك. وتصرّف بثقة.",24,"#FFFFFF",True)
    c.ar(345,572,"فحوص واضحة لروابطك ورسائلك وأمان جهازك.",12,"#BED8D0")
    button(c,676,"ابدأ الآن","setup",fill=C["lime"],fg=C["ink"],h=50)
    c.ar(345,747,"يعمل على جهازك، وبياناتك تبقى معك.",10,"#B9D4CB")
    return c


def setup():
    c=Canvas("setup","إعداد البداية","onboarding",parent="welcome",tab="home")
    masthead(c,"الخطوة الأولى","اختر ما تريد فحصه","يمكنك تغيير هذه الخيارات لاحقا.",bottom=191,back="welcome",nav_visible=False)
    section(c,218,"الفحوص المتاحة")
    grouped_rows(c,255,[
        ("shield","حماية الجهاز","شاشة القفل والتحديثات","full_scan",C["mint"],C["green"]),
        ("wifi","الشبكة","قد يحتاج إذن الموقع أو الأجهزة القريبة","wifi_permission",C["amber_soft"],C["amber"]),
        ("qr","رمز الاستجابة","استخدام الكاميرا عند الطلب","qr_scan",C["lilac"],C["violet"]),
    ],height=66)
    note(c,480,"لا حساب مطلوب","يمكنك البدء بفحوص الجهاز المتاحة.",fill=C["mint"],icon="lock",color=C["green"],h=81)
    button(c,676,"متابعة إلى الرئيسية","home",fill=C["brand"],h=49)
    return c


def analyze():
    c=Canvas("analyze","الفحص","main",tab="analyze")
    masthead(c,"مساحة الفحص","افحص قبل أن تفتح.","اختر نوع المحتوى. لن نفتحه نيابة عنك.",bottom=216,active="analyze")
    c.box((22,202,368,330),C["lime"],19)
    icon_tile(c,309,218,"link",C["paper"],C["brand"],40)
    c.ar(296,220,"فحص رابط",19,C["ink"],True)
    c.ar(344,263,"الصق الرابط وتعرّف على إشاراته.",11,"#4C6F61")
    button(c,286,"افحص الرابط","url_input",x=40,w=309,h=34)
    section(c,352,"طرق أخرى للفحص")
    grouped_rows(c,386,[
        ("qr","رمز الاستجابة","اعرف الوجهة قبل فتحها","qr_scan",C["lilac"],C["violet"]),
        ("message","رسالة مشبوهة","الصق النص للتحليل","sms_input",C["coral_soft"],C["coral"]),
        ("wifi","الشبكة اللاسلكية","افهم اتصالك الحالي","network",C["sky"],C["blue"]),
        ("apps","سلوك التطبيقات","راجع مؤشرات التطبيقات","behavior_scan",C["mint"],C["green"]),
    ],height=59)
    note(c,634,"خصوصيتك أولا","تجري هذه الفحوص على جهازك.",fill=C["amber_soft"],icon="lock",color="#B98525",h=82)
    return c


def settings():
    c=Canvas("settings","الإعدادات","main",tab="settings")
    masthead(c,"تفضيلاتك","إعداداتك، بوضوح.","اللغة والبيانات والحماية تحت سيطرتك.",bottom=206,active="settings")
    section(c,218,"اللغة والمظهر")
    grouped_rows(c,251,[
        ("globe","اللغة","العربية · الافتراضية","language",C["mint"],C["green"]),
        ("moon","المظهر","حسب الجهاز","appearance",C["lilac"],C["violet"]),
    ],height=57)
    section(c,378,"الخصوصية والبيانات")
    grouped_rows(c,411,[
        ("clock","السجل المحلي","نتائج محفوظة على جهازك","history",C["amber_soft"],"#B98525"),
        ("trash","التحكم في البيانات","امسح السجل أو غيّر الاحتفاظ","data_controls",C["sky"],C["blue"]),
    ],height=57)
    section(c,539,"عن الحماية")
    grouped_rows(c,572,[
        ("shield","الأذونات والقدرات","ما الذي يستطيع SecureX فحصه؟","capabilities",C["mint"],C["green"]),
        ("info","كيف يعمل SecureX","النتائج وحدودها","about",C["lilac"],C["violet"]),
    ],height=57)
    c.ar(346,702,"تحليلك الأساسي يعمل دون اتصال.",10,C["muted"])
    return c


def full_scan():
    c=Canvas("full_scan","الفحص الشامل","health",parent="home")
    masthead(c,"حالة الهاتف","الفحص الشامل","نجمع نتائج المجالات المتاحة فقط.",back="home")
    c.box((22,203,368,378),C["paper"],20,outline=C["line"])
    c.ellipse((119,222,271,374),outline=C["mint"],width=13)
    c.d.arc(tuple(round(v*3) for v in (119,222,271,374)),35,270,fill=C["green"],width=round(13*3))
    c.icon("shield",177,257,35,C["brand"],2)
    c.ar(254,305,"٣ مجالات اكتملت",14,C["ink"],True)
    section(c,395,"ما الذي نفحصه؟")
    grouped_rows(c,428,[
        ("shield","حماية الجهاز","مكتمل","device_protection",C["mint"],C["green"]),
        ("lock","الخصوصية","مكتمل","privacy",C["coral_soft"],C["coral"]),
        ("wifi","الشبكة","تحتاج إذنا","wifi_permission",C["amber_soft"],C["amber"]),
        ("apps","ثقة التطبيقات","مكتمل","app_trust",C["lilac"],C["violet"]),
    ],height=57)
    button(c,676,"عرض ملخص الفحص","scan_complete",fill=C["brand"],h=45)
    return c


def scan_complete():
    c=Canvas("scan_complete","ملخص الفحص","health",parent="full_scan")
    masthead(c,"اكتمل الفحص","هذه خلاصة ما وجدناه","تغطية الفحص ظاهرة مع كل نتيجة.",back="full_scan")
    c.box((22,203,368,337),C["lime"],19)
    c.ar(344,218,"حالة هاتفك",12,"#42645B",True)
    c.ar(344,246,"مسألة واحدة للمراجعة",20,C["ink"],True)
    c.ar(344,285,"فحصنا ٣ من ٤ مجالات متاحة.",12,"#4D6E61")
    c.box((40,306,350,311),"#FFFFFF",3)
    c.box((40,306,273,311),C["green"],3)
    section(c,357,"النتائج حسب المجال")
    grouped_rows(c,390,[
        ("shield","حماية الجهاز","لا توجد ملاحظات","device_protection",C["mint"],C["green"]),
        ("lock","الخصوصية","تحتاج مراجعة","privacy",C["coral_soft"],C["coral"]),
        ("wifi","الشبكة","غير مكتمل","network",C["amber_soft"],C["amber"]),
        ("apps","ثقة التطبيقات","لا توجد ملاحظات","app_trust",C["lilac"],C["violet"]),
    ],height=58)
    button(c,650,"افتح تفاصيل الأمان","health_overview",fill=C["brand"],h=50)
    return c


def health_overview():
    c=Canvas("health_overview","تفاصيل الأمان","health",parent="home")
    masthead(c,"كل المجالات","أمانك، مجالا مجالا","النتيجة تتبع ما أمكن فحصه فقط.",back="home")
    c.box((22,204,368,298),C["lime"],17)
    c.ar(344,215,"التغطية الحالية",12,"#48695B",True)
    c.ar(344,244,"٣ من ٤ مجالات فحصت",18,C["ink"],True)
    c.ar(344,275,"الشبكة تنتظر الإذن المناسب.",11,"#4D6E61")
    c.ar(42,221,"كيف نحسبها؟",10,C["brand"],True,anchor="lt")
    c.hotspot("security_score",(22,204,145,251),"كيف نحسب درجة الأمان")
    section(c,316,"المجالات","فحص شامل","full_scan")
    grouped_rows(c,349,[
        ("shield","حماية الجهاز","القفل والتحديثات","device_protection",C["mint"],C["green"]),
        ("lock","الخصوصية","الأذونات والتطبيقات","privacy",C["coral_soft"],C["coral"]),
        ("wifi","الشبكة","أمان الاتصال الحالي","network",C["sky"],C["blue"]),
        ("apps","ثقة التطبيقات","مؤشرات التطبيقات","app_trust",C["lilac"],C["violet"]),
    ],height=55)
    action_row(c,585,"clock","التغييرات الأخيرة","ماذا تغير منذ آخر فحص؟","timeline",bg=C["amber_soft"],color=C["amber"],h=60)
    action_row(c,655,"book","دليل الأمان","نصائح قصيرة تعمل دون إنترنت","feed",bg=C["mint"],color=C["green"],h=60)
    return c


def issue_detail():
    c=Canvas("issue_detail","تفاصيل الملاحظة","health",parent="home")
    masthead(c,"الخصوصية","إذن يحتاج مراجعة","تفسير واضح، وخطوة يمكنك اتخاذها.",back="home")
    c.box((22,204,368,338),C["amber_soft"],18)
    icon_tile(c,309,220,"alert",C["paper"],"#B37C22",40)
    c.ar(295,218,"مستوى التنبيه · متوسط",11,"#A87221",True)
    c.ar(344,256,"تطبيق يجمع أذونات حساسة",18,C["ink"],True)
    c.ar(344,294,"الكاميرا والموقع متاحان للتطبيق.",12,C["muted"])
    section(c,357,"ماذا يعني هذا؟")
    c.box((22,390,368,485),C["paper"],16,outline=C["line"])
    c.ar(344,406,"الجمع بين هذه الأذونات قد يزيد",13,C["ink"])
    c.ar(344,432,"من نطاق وصول التطبيق إلى بياناتك.",13,C["ink"])
    c.ar(344,458,"هذا مؤشر للمراجعة، وليس دليلا على ضرر.",10,C["muted"])
    section(c,507,"ما الذي يمكنك فعله؟")
    note(c,541,"راجع إذن التطبيق","أوقف ما لا يحتاجه التطبيق فعلا.",fill=C["mint"],icon="shield",color=C["green"],h=86)
    button(c,656,"عرض الأذونات","permission_detail",fill=C["brand"],h=49)
    return c


def device_protection():
    c=Canvas("device_protection","حماية الجهاز","health",parent="health_overview")
    masthead(c,"مجال الحماية","جهازك يبدو جيدا","فحوص يمكن للنظام تأكيدها.",back="health_overview")
    c.box((22,204,368,295),C["mint"],17)
    icon_tile(c,308,219,"shield",C["paper"],C["green"],40)
    c.ar(295,218,"حماية الجهاز",13,C["brand"],True)
    c.ar(344,251,"لا توجد ملاحظات حاليا",17,C["ink"],True)
    section(c,315,"ما الذي فحصناه؟")
    grouped_rows(c,348,[
        ("lock","قفل الشاشة","قفل آمن مفعّل","capabilities",C["mint"],C["green"]),
        ("shield","تحديثات الأمان","مستوى التصحيح متاح","about",C["mint"],C["green"]),
        ("info","خيارات المطور","حالة واضحة للمراجعة","about",C["sky"],C["blue"]),
    ],height=66)
    note(c,572,"حدود هذا الفحص","لا نفحص كل الملفات أو نشاط التطبيقات.",fill=C["amber_soft"],icon="info",color=C["amber"],h=78)
    button(c,674,"أعد فحص الهاتف","full_scan",fill=C["brand"],h=49)
    return c


def privacy():
    c=Canvas("privacy","الخصوصية","health",parent="health_overview")
    masthead(c,"مجال الخصوصية","أذوناتك أمامك","افهم وصول التطبيقات، دون تخمين النوايا.",back="health_overview")
    c.box((22,204,368,295),C["coral_soft"],17)
    icon_tile(c,309,219,"lock",C["paper"],C["coral"],40)
    c.ar(294,216,"ملخص الخصوصية",12,"#BD6A57",True)
    c.ar(344,252,"إذن واحد للمراجعة",18,C["ink"],True)
    section(c,315,"افهم التطبيقات")
    action_row(c,350,"lock","فاحص الأذونات","مجموعات الوصول الحساسة","permissions",bg=C["mint"],color=C["green"],h=75)
    action_row(c,435,"apps","ثقة التطبيقات","التطبيقات الظاهرة ومصدر تثبيتها","app_trust",bg=C["lilac"],color=C["violet"],h=75)
    action_row(c,520,"eye","مؤشرات السلوك","ما يمكن ملاحظته من بيانات النظام","behavior_scan",bg=C["sky"],color=C["blue"],h=75)
    note(c,617,"ما الذي لا نراقبه؟","لا نقرأ محتوى التطبيقات أو نشاطها الخفي.",fill=C["amber_soft"],icon="info",color=C["amber"],h=86)
    return c


def permissions():
    c=Canvas("permissions","فاحص الأذونات","privacy",parent="privacy")
    masthead(c,"خصوصية التطبيقات","من يصل إلى ماذا؟","مراجعة أذونات التطبيقات الظاهرة للنظام.",back="privacy")
    c.box((22,205,368,283),C["lime"],16)
    c.ar(344,216,"مجموعة حساسة واحدة",17,C["ink"],True)
    c.ar(344,250,"تستحق نظرة أقرب منك.",12,"#50705F")
    section(c,305,"مجموعات الأذونات")
    grouped_rows(c,338,[
        ("camera","الكاميرا والميكروفون","تطبيق واحد يحتاج مراجعة","permission_detail",C["coral_soft"],C["coral"]),
        ("globe","الموقع","تطبيقان لديهما وصول","permission_detail",C["amber_soft"],C["amber"]),
        ("apps","الملفات والوسائط","افحص استخدام الوصول","permission_detail",C["lilac"],C["violet"]),
        ("bell","الإشعارات","تحكم في الوصول","permission_detail",C["sky"],C["blue"]),
    ],height=59)
    note(c,594,"تغطية الفحص","بعض التطبيقات قد لا تظهر بسبب قيود أندرويد.",fill=C["sky"],icon="info",color=C["blue"],h=90)
    button(c,699,"كيف نستخدم هذه الأذونات؟","capabilities",fill=C["brand"],h=41)
    return c


def permission_detail():
    c=Canvas("permission_detail","تفاصيل الأذونات","privacy",parent="permissions")
    masthead(c,"تطبيق واحد","راجع هذه الأذونات","القرار النهائي لك بعد قراءة السياق.",back="permissions")
    c.box((22,205,368,306),C["paper"],16,outline=C["line"])
    icon_tile(c,309,220,"apps",C["coral_soft"],C["coral"],40)
    c.ar(295,220,"قارئ PDF",16,C["ink"],True)
    c.ar(295,252,"مثبت حديثا · مصدر معروف",11,C["muted"])
    c.ar(344,279,"مثال توضيحي للمراجعة",10,"#BD6A57",True)
    section(c,329,"ما الذي رصدناه؟")
    grouped_rows(c,362,[
        ("camera","الكاميرا","مسموح للتطبيق","capabilities",C["coral_soft"],C["coral"]),
        ("globe","الموقع","مسموح أثناء الاستخدام","capabilities",C["amber_soft"],C["amber"]),
        ("lock","الميكروفون","مسموح للتطبيق","capabilities",C["lilac"],C["violet"]),
    ],height=60)
    note(c,558,"توصية قابلة للتنفيذ","راجع الأذونات التي لا تحتاجها فعلا.",fill=C["mint"],icon="shield",color=C["green"],h=92)
    button(c,674,"إرشادات التغيير","capabilities",fill=C["brand"],h=49)
    return c


def app_trust():
    c=Canvas("app_trust","ثقة التطبيقات","privacy",parent="privacy")
    masthead(c,"تطبيقات هاتفك","تطبيق يستحق نظرة","مؤشرات واضحة، دون وصفه ببرمجية خبيثة.",back="privacy")
    c.box((22,205,368,296),C["amber_soft"],17)
    c.ar(344,216,"تطبيق جديد",12,"#A97420",True)
    c.ar(344,247,"راجع أذونات قارئ PDF",17,C["ink"],True)
    c.hotspot("app_detail",(22,205,368,296),"تفاصيل التطبيق")
    section(c,316,"التطبيقات الظاهرة")
    grouped_rows(c,349,[
        ("apps","قارئ PDF","توجد مؤشرات للمراجعة","app_detail",C["coral_soft"],C["coral"]),
        ("apps","الخرائط","لا ملاحظات الآن","app_detail",C["mint"],C["green"]),
        ("apps","المتصفح","لا ملاحظات الآن","app_detail",C["mint"],C["green"]),
    ],height=68)
    action_row(c,571,"eye","مراجعة سلوك التطبيقات","أذونات خاصة وتغييرات حديثة","behavior_scan",bg=C["sky"],color=C["blue"],h=75)
    note(c,662,"حدود الرؤية","يعرض النظام بعض التطبيقات فقط.",fill=C["amber_soft"],icon="info",color=C["amber"],h=67)
    return c


def app_detail():
    c=Canvas("app_detail","تفاصيل التطبيق","privacy",parent="app_trust")
    masthead(c,"قارئ PDF","مراجعة التطبيق","نجمع مؤشرات يمكن لأندرويد كشفها.",back="app_trust")
    c.box((22,205,368,302),C["coral_soft"],17)
    icon_tile(c,310,220,"apps",C["paper"],C["coral"],40)
    c.ar(296,220,"يحتاج انتباهك",15,C["ink"],True)
    c.ar(344,257,"أذونات حساسة مجتمعة",13,"#A96A60")
    section(c,325,"المؤشرات")
    grouped_rows(c,358,[
        ("lock","أذونات التطبيق","الكاميرا والموقع والميكروفون","permission_detail",C["coral_soft"],C["coral"]),
        ("clock","تاريخ التثبيت","ثبت حديثا","timeline",C["amber_soft"],C["amber"]),
        ("shield","مصدر التثبيت","ما أتاحه النظام","capabilities",C["mint"],C["green"]),
    ],height=63)
    note(c,571,"هذا تقييم مؤشرات","لا نؤكد أن التطبيق ضار من هذه البيانات.",fill=C["amber_soft"],icon="info",color=C["amber"],h=88)
    button(c,678,"راجع الأذونات","permission_detail",fill=C["brand"],h=45)
    return c


def behavior_scan():
    c=Canvas("behavior_scan","مؤشرات السلوك","privacy",parent="privacy")
    masthead(c,"فحص التطبيقات","راجع ما يظهر للنظام","أذونات خاصة وتغييرات، لا مراقبة خفية.",back="privacy")
    c.box((22,204,368,309),C["lime"],17)
    icon_tile(c,310,221,"eye",C["paper"],C["brand"],40)
    c.ar(295,219,"ما الذي نراجعه؟",16,C["ink"],True)
    c.ar(344,258,"صلاحيات خاصة · تثبيت جديد",11,"#4B6D5E")
    c.ar(344,281,"ومجموعات أذونات حساسة.",11,"#4B6D5E")
    section(c,331,"المؤشرات المتاحة")
    grouped_rows(c,364,[
        ("lock","صلاحيات خاصة","الوصول والإشراف والتراكب","capabilities",C["coral_soft"],C["coral"]),
        ("clock","تغييرات حديثة","تطبيقات ثبتت مؤخرا","timeline",C["amber_soft"],C["amber"]),
        ("apps","مجموعات الأذونات","التركيبات التي تستحق مراجعة","permissions",C["lilac"],C["violet"]),
    ],height=65)
    note(c,577,"حدود مهمة","لا نتابع استخدام التطبيق في الخلفية.",fill=C["sky"],icon="info",color=C["blue"],h=76)
    button(c,671,"اعرض نتائج المراجعة","behavior_result",fill=C["brand"],h=50)
    return c


def behavior_result():
    c=Canvas("behavior_result","نتائج المؤشرات","privacy",parent="behavior_scan")
    masthead(c,"مراجعة التطبيقات","توجد نقطة للمراجعة","هذه مؤشرات، وليست حكما على التطبيق.",back="behavior_scan")
    c.box((22,204,368,300),C["amber_soft"],17)
    icon_tile(c,309,219,"alert",C["paper"],"#A97420",40)
    c.ar(295,219,"تطبيق واحد",15,C["ink"],True)
    c.ar(344,257,"صلاحيات مجتمعة تحتاج نظرة",13,"#806B4C")
    section(c,323,"ما الذي وجدناه؟")
    grouped_rows(c,356,[
        ("apps","قارئ PDF","أذونات حساسة مجتمعة","app_detail",C["coral_soft"],C["coral"]),
        ("clock","تثبيت حديث","يمكنك مراجعة المصدر","timeline",C["amber_soft"],C["amber"]),
        ("eye","لا مراقبة خفية","لا نستنتج ما يفعله داخل التطبيق","about",C["sky"],C["blue"]),
    ],height=64)
    note(c,568,"الخطوة المقترحة","راجع إذن كل تطبيق من إعدادات أندرويد.",fill=C["mint"],icon="shield",color=C["green"],h=88)
    button(c,676,"افتح تفاصيل التطبيق","app_detail",fill=C["brand"],h=49)
    return c


def network():
    c=Canvas("network","الشبكة","health",parent="health_overview")
    masthead(c,"اتصالك الحالي","افهم هذه الشبكة","نصف خصائص الاتصال التي يتيحها النظام.",back="health_overview")
    c.box((22,205,368,299),C["amber_soft"],17)
    icon_tile(c,309,220,"wifi",C["paper"],"#B17B22",40)
    c.ar(295,218,"الشبكة الحالية",12,"#9B6F2A",True)
    c.ar(344,251,"معلومات الفحص غير مكتملة",16,C["ink"],True)
    section(c,320,"ما الذي يمكن عرضه؟")
    grouped_rows(c,353,[
        ("wifi","نوع حماية Wi-Fi","عند إتاحة معلومات الشبكة","wifi_permission",C["sky"],C["blue"]),
        ("globe","حالة الاتصال","اتصال صالح أو بوابة دخول","wifi_permission",C["mint"],C["green"]),
        ("shield","VPN و DNS خاص","حين يتيحها النظام","wifi_permission",C["lilac"],C["violet"]),
    ],height=64)
    note(c,558,"تفسير حذر","لا يمكننا إثبات وجود مهاجم على الشبكة.",fill=C["amber_soft"],icon="info",color=C["amber"],h=88)
    button(c,674,"إتاحة فحص الشبكة","wifi_permission",fill=C["brand"],h=49)
    return c


def wifi_permission():
    c=Canvas("wifi_permission","إذن الشبكة","health",parent="network")
    masthead(c,"تغطية الفحص","لنوضح سبب الإذن","بدون الإذن سنعرض ما هو متاح فقط.",back="network")
    c.box((22,205,368,300),C["sky"],17)
    icon_tile(c,310,221,"wifi",C["paper"],C["blue"],40)
    c.ar(296,218,"تفاصيل Wi-Fi",16,C["ink"],True)
    c.ar(344,257,"قد تتطلب إذن الموقع أو الأجهزة القريبة.",11,C["muted"])
    section(c,323,"أنت تختار")
    action_row(c,358,"check","السماح عند الحاجة","لإكمال فحص الاتصال الحالي","network",bg=C["mint"],color=C["green"],h=78)
    action_row(c,448,"info","المتابعة بدون إذن","تظل النتيجة جزئية بوضوح","network",bg=C["amber_soft"],color=C["amber"],h=78)
    note(c,552,"لا نرسل اسم الشبكة","تستخدم البيانات لهذا الفحص على جهازك.",fill=C["sky"],icon="lock",color=C["blue"],h=93)
    button(c,671,"رجوع إلى الشبكة","network",fill=C["brand"],h=50)
    return c


def url_input():
    c=Canvas("url_input","فحص الرابط","analyze",parent="analyze",tab="analyze")
    masthead(c,"رابط أو عنوان","افحص رابطا قبل فتحه","ألصقه هنا؛ لن نزوره أثناء التحليل.",back="analyze",active="analyze")
    section(c,220,"الرابط")
    c.box((22,253,368,310),C["paper"],13,outline=C["line"])
    c.ar(344,267,"https://example.com/verify",13,C["muted"])
    c.icon("link",40,271,21,C["faint"],2)
    c.box((22,323,368,377),C["amber_soft"],13)
    c.ar(344,331,"لا نفتح الرابط نيابة عنك.",11,"#94712F",True)
    c.ar(344,350,"افحص الوجهة قبل المتابعة.",10,C["muted"])
    button(c,395,"حلل الرابط","url_result",fill=C["brand"],h=52)
    section(c,476,"طرق إدخال أخرى")
    action_row(c,510,"clipboard","لصق من الحافظة","بعد موافقتك فقط","url_result",bg=C["mint"],color=C["green"],h=65)
    action_row(c,586,"qr","امسح رمز استجابة","اكتشف الرابط قبل فتحه","qr_scan",bg=C["lilac"],color=C["violet"],h=65)
    c.ar(344,681,"نتائج الفحص توضح الأدلة والحدود.",10,C["muted"])
    return c


def qr_scan():
    c=Canvas("qr_scan","مسح الرمز","analyze",parent="analyze",tab="analyze")
    c.box((0,0,390,844),"#132A30")
    status_and_brand(c,True,"analyze")
    c.ar(367,103,"رمز الاستجابة",26,"#FFFFFF",True)
    c.ar(367,147,"وجّه الكاميرا نحو الرمز.",12,"#BFD5CE")
    c.box((31,207,359,568),"#1B3539",20)
    c.clipped_circles((31,207,359,568),20,[((18,176,372,530),None,"#37645B",.8),((60,218,329,487),None,"#37645B",.8)])
    # Scanner corners rather than a fabricated camera feed.
    for x,y,dx,dy in [(74,249,1,1),(316,249,-1,1),(74,523,1,-1),(316,523,-1,-1)]:
        c.line([(x+dx*32,y),(x,y),(x,y+dy*32)],C["lime"],4)
    c.icon("qr",173,365,45,"#B4E4D1",2)
    c.ar(344,595,"الرابط المكتشف",12,"#BAD5CA",True)
    c.box((22,626,368,676),"#FFFFFF",12)
    c.ar(344,637,"example.com/verify",13,C["ink"])
    button(c,689,"افحص الوجهة","url_result",fill=C["lime"],fg=C["ink"],h=45)
    return c


def url_result():
    c=Canvas("url_result","نتيجة الرابط","analyze",parent="url_input",tab="analyze")
    masthead(c,"نتيجة الفحص","تعامل معه بحذر","النتيجة تعتمد على الإشارات المتاحة.",back="url_input",active="analyze")
    c.box((22,204,368,320),C["amber_soft"],18)
    icon_tile(c,310,220,"alert",C["paper"],"#B77D21",40)
    c.ar(295,218,"إشارة خطر مرتفع",13,"#9C7027",True)
    c.ar(344,258,"قد يقلّد جهة موثوقة",18,C["ink"],True)
    c.ar(344,292,"لم نفتح الرابط أثناء الفحص.",11,C["muted"])
    section(c,343,"لماذا هذه النتيجة؟")
    grouped_rows(c,376,[
        ("globe","اسم النطاق","يشبه اسما معروفا بطريقة مضللة","about",C["amber_soft"],C["amber"]),
        ("link","بنية الرابط","يحتوي على مسار يطلب التحقق","about",C["coral_soft"],C["coral"]),
        ("shield","حدود الفحص","لا يعني غياب إشارة أن الرابط آمن","uncertain_result",C["mint"],C["green"]),
    ],height=64)
    note(c,585,"الخطوة الأنسب","افتح الخدمة من تطبيقها أو عنوانها المعروف.",fill=C["mint"],icon="shield",color=C["green"],h=86)
    button(c,686,"افحص رابطا آخر","url_input",fill=C["brand"],h=42)
    return c


def sms_input():
    c=Canvas("sms_input","فحص الرسالة","analyze",parent="analyze",tab="analyze")
    masthead(c,"نص مريب","افهم الرسالة قبل الرد","الصق النص أو شاركه إلى SecureX.",back="analyze",active="analyze")
    section(c,220,"نص الرسالة")
    c.box((22,253,368,400),C["paper"],14,outline=C["line"])
    c.ar(344,269,"تم تعليق حسابك. تحقق الآن",13,C["ink"])
    c.ar(344,298,"باستخدام الرابط المرفق...",13,C["ink"])
    c.ar(344,360,"مثال توضيحي · الصق رسالتك هنا",10,C["faint"])
    button(c,418,"حلل الرسالة","sms_result",fill=C["brand"],h=50)
    section(c,494,"قبل أن تبدأ")
    grouped_rows(c,528,[
        ("lock","لا نقرأ رسائلك تلقائيا","أنت تختار النص المراد فحصه","about",C["mint"],C["green"]),
        ("link","الروابط داخل النص","تفحص عبر مسار الرابط نفسه","url_input",C["sky"],C["blue"]),
    ],height=68)
    c.ar(344,694,"لن نحفظ نص الرسالة في السجل.",10,C["muted"])
    return c


def sms_result():
    c=Canvas("sms_result","نتيجة الرسالة","analyze",parent="sms_input",tab="analyze")
    masthead(c,"نتيجة التحليل","الرسالة مريبة","لأنها تجمع بين استعجال وطلب تحقق.",back="sms_input",active="analyze")
    c.box((22,204,368,311),C["amber_soft"],18)
    icon_tile(c,310,220,"alert",C["paper"],"#B77D21",40)
    c.ar(295,219,"تحذير قابل للتفسير",12,"#9C7027",True)
    c.ar(344,260,"لا تتفاعل مع الرابط",17,C["ink"],True)
    section(c,333,"الإشارات التي وجدناها")
    grouped_rows(c,366,[
        ("clock","ضغط زمني","تطلب الرسالة التصرف فورا","about",C["amber_soft"],C["amber"]),
        ("lock","طلب بيانات","تدفعك إلى تأكيد الحساب","about",C["coral_soft"],C["coral"]),
        ("link","رابط مضمن","يمكن فحصه بصورة منفصلة","url_input",C["sky"],C["blue"]),
    ],height=63)
    note(c,574,"الخطوة المقترحة","تواصل مع الجهة عبر قناتها المعروفة.",fill=C["mint"],icon="shield",color=C["green"],h=86)
    button(c,680,"افحص رسالة أخرى","sms_input",fill=C["brand"],h=46)
    return c


def uncertain_result():
    c=Canvas("uncertain_result","نتيجة غير حاسمة","analyze",parent="url_result",tab="analyze")
    masthead(c,"حدود التحليل","لا تكفي الإشارات","الأفضل أن تتوقف قبل اتخاذ قرار.",back="url_result",active="analyze")
    c.box((22,204,368,315),C["sky"],18)
    icon_tile(c,310,220,"info",C["paper"],C["blue"],40)
    c.ar(295,219,"غير حاسم",14,C["blue"],True)
    c.ar(344,258,"لا نستطيع ترجيح نتيجة موثوقة",16,C["ink"],True)
    section(c,338,"لماذا؟")
    grouped_rows(c,371,[
        ("globe","معلومات محدودة","لم تتوفر إشارات كافية","about",C["sky"],C["blue"]),
        ("shield","لا وعد بالسلامة","تجنب مشاركة معلومات حساسة","about",C["mint"],C["green"]),
    ],height=67)
    note(c,539,"ما الذي يمكنك فعله؟","تحقق من العنوان مع الجهة نفسها.",fill=C["amber_soft"],icon="help",color=C["amber"],h=98)
    button(c,681,"جرّب فحص رابط آخر","url_input",fill=C["brand"],h=45)
    return c


def timeline():
    c=Canvas("timeline","التغييرات الأخيرة","health",parent="health_overview")
    masthead(c,"سجل الأمان","ما الذي تغيّر؟","أحداث مختصرة، دون محتوى حساس.",back="health_overview")
    section(c,220,"اليوم")
    grouped_rows(c,253,[
        ("apps","تطبيق جديد","قارئ PDF ثبت حديثا","app_detail",C["amber_soft"],C["amber"]),
        ("lock","مراجعة أذونات","إذن يحتاج انتباهك","issue_detail",C["coral_soft"],C["coral"]),
    ],height=72)
    section(c,420,"أمس")
    grouped_rows(c,453,[
        ("wifi","تغيّر الاتصال","شبكة مختلفة عن السابقة","network",C["sky"],C["blue"]),
        ("shield","فحص الجهاز","لا ملاحظات جديدة","device_protection",C["mint"],C["green"]),
    ],height=72)
    note(c,630,"خصوصية السجل","لا نحتفظ برسائل أو روابط خام هنا.",fill=C["mint"],icon="lock",color=C["green"],h=84)
    return c


def feed():
    c=Canvas("feed","دليل الأمان","awareness",parent="health_overview")
    masthead(c,"تعلّم بخطوات صغيرة","وعي يحمي قراراتك","نصائح مضمّنة تعمل دون اتصال.",back="health_overview")
    c.box((22,204,368,328),C["lime"],18)
    icon_tile(c,310,220,"book",C["paper"],C["brand"],40)
    c.ar(295,218,"موضوع اليوم",11,"#56705E",True)
    c.ar(344,258,"كيف تميّز رابط التصيّد؟",18,C["ink"],True)
    c.ar(344,294,"ثلاث إشارات قبل أن تضغط.",11,"#53705F")
    c.hotspot("article",(22,204,368,328),"اقرأ موضوع اليوم")
    section(c,349,"موضوعات أخرى")
    grouped_rows(c,382,[
        ("message","الرسالة المستعجلة","توقف عند طلب التحقق الفوري","article",C["coral_soft"],C["coral"]),
        ("wifi","شبكة عامة","ماذا تفعل عند اتصال غير موثوق؟","article",C["sky"],C["blue"]),
        ("lock","أذونات التطبيقات","راجع الحاجة قبل منح الوصول","article",C["lilac"],C["violet"]),
    ],height=68)
    note(c,605,"محتوى ثابت ومحدّث مع التطبيق","هذا دليل توعوي، وليس نشرة أخبار حية.",fill=C["mint"],icon="info",color=C["green"],h=92)
    return c


def article():
    c=Canvas("article","مقالة توعوية","awareness",parent="feed")
    masthead(c,"دليل الأمان","قبل أن تضغط الرابط","أربع خطوات قصيرة لحماية قرارك.",back="feed")
    c.box((22,204,368,278),C["lime"],16)
    c.ar(344,218,"قاعدة عملية",12,"#55715C",True)
    c.ar(344,246,"تحقق من الوجهة، لا شكل الرسالة.",13,C["ink"],True)
    section(c,301,"خطوات بسيطة")
    for y,num,title,body in [
        (339,"١","اقرأ النطاق","انتبه للأحرف المضللة والأسماء الطويلة."),
        (419,"٢","تجاهل الضغط","لا تتبع الاستعجال في الرسالة."),
        (499,"٣","افتح المصدر بنفسك","اكتب عنوان الخدمة المعروف مباشرة."),
        (579,"٤","افحص قبل التفاعل","استخدم فحص الرابط داخل SecureX.")]:
        c.box((22,y,368,y+70),C["paper"],13,outline=C["line"])
        c.box((314,y+16,348,y+50),C["mint"],10)
        c.ar(338,y+16,num,15,C["green"],True)
        c.ar(298,y+8,title,13,C["ink"],True)
        c.ar(298,y+34,body,10,C["muted"])
    button(c,668,"انتقل إلى فحص الرابط","url_input",fill=C["brand"],h=49)
    return c


def security_score():
    c=Canvas("security_score","درجة الأمان","health",parent="health_overview")
    masthead(c,"تقييم الأمان","افهم نتيجة هاتفك","النتيجة تعتمد على التغطية المتاحة.",back="health_overview")
    c.box((22,204,368,330),C["lime"],18)
    c.ar(344,216,"التقييم الحالي",12,"#57735F",True)
    c.ar(344,245,"يحتاج مراجعة",21,C["ink"],True)
    c.ar(344,285,"٣ من ٤ مجالات فحصت",12,"#4D6F5E")
    c.box((42,309,348,314),C["paper"],3)
    c.box((42,309,270,314),C["green"],3)
    section(c,351,"كيف تكونت النتيجة؟")
    grouped_rows(c,384,[
        ("shield","حماية الجهاز","لا ملاحظات","device_protection",C["mint"],C["green"]),
        ("lock","الخصوصية","مراجعة واحدة","privacy",C["coral_soft"],C["coral"]),
        ("wifi","الشبكة","خارج التقييم حتى الإذن","wifi_permission",C["amber_soft"],C["amber"]),
        ("apps","ثقة التطبيقات","لا ملاحظات","app_trust",C["lilac"],C["violet"]),
    ],height=55)
    note(c,621,"لماذا لا نعرض رقما الآن؟","طريقة الدرجة تحتاج فحصا مكتملًا واختبارا مع المستخدمين.",fill=C["sky"],icon="info",color=C["blue"],h=98)
    return c


def history():
    c=Canvas("history","سجل الفحوصات","settings",parent="settings",tab="settings")
    masthead(c,"محفوظ على جهازك","سجلك المحلي","ملخصات فقط دون محتوى الرسائل.",back="settings",active="settings")
    section(c,222,"الأحدث")
    grouped_rows(c,255,[
        ("link","رابط فحصته","إشارات تستحق الحذر","url_result",C["amber_soft"],C["amber"]),
        ("wifi","فحص شبكة","معلومات جزئية","network",C["sky"],C["blue"]),
        ("shield","فحص الجهاز","نتيجة مجالات الأمان","scan_complete",C["mint"],C["green"]),
    ],height=72)
    section(c,494,"التحكم في السجل")
    action_row(c,528,"trash","حذف السجل المحلي","تحكم بما يبقى على جهازك","data_controls",bg=C["coral_soft"],color=C["coral"],h=76)
    note(c,623,"نحفظ أقل قدر ممكن","لا نخزن نصوص الرسائل أو روابطها كاملة.",fill=C["mint"],icon="lock",color=C["green"],h=83)
    return c


def data_controls():
    c=Canvas("data_controls","التحكم في البيانات","settings",parent="settings",tab="settings")
    masthead(c,"خصوصيتك","بياناتك ملكك","اختر ما تريد الاحتفاظ به محليا.",back="settings",active="settings")
    c.box((22,204,368,288),C["mint"],16)
    icon_tile(c,310,219,"lock",C["paper"],C["green"],40)
    c.ar(296,215,"على جهازك فقط",15,C["ink"],True)
    c.ar(344,253,"لا يحتاج الفحص الأساسي إلى حساب.",11,C["muted"])
    section(c,312,"البيانات المحفوظة")
    grouped_rows(c,345,[
        ("clock","سجل النتائج","ملخصات من فحوص سابقة","history",C["amber_soft"],C["amber"]),
        ("message","نصوص الرسائل","لا تُحفظ في السجل","about",C["mint"],C["green"]),
        ("link","الروابط الحساسة","تُخفى الأجزاء الحساسة في التاريخ","about",C["sky"],C["blue"]),
    ],height=61)
    note(c,557,"قبل المسح","حذف السجل المحلي إجراء لا يمكن التراجع عنه.",fill=C["amber_soft"],icon="info",color=C["amber"],h=89)
    button(c,677,"حذف السجل المحلي","clear_confirm",fill=C["coral"],h=47)
    return c


def clear_confirm():
    c=Canvas("clear_confirm","تأكيد الحذف","settings",parent="data_controls",tab="settings")
    masthead(c,"البيانات المحلية","هل تريد حذف السجل؟","ستزال ملخصات الفحوص المحفوظة.",back="data_controls",active="settings")
    c.box((22,213,368,388),C["paper"],18,outline=C["line"])
    icon_tile(c,306,231,"trash",C["coral_soft"],C["coral"],44)
    c.ar(348,293,"سيُحذف سجل النتائج المحلي",17,C["ink"],True)
    c.ar(348,333,"لن يؤثر ذلك على إعدادات اللغة أو المظهر.",11,C["muted"])
    note(c,419,"إجراء توضيحي في هذا النموذج","المعاينة لا تحذف أي بيانات حقيقية.",fill=C["sky"],icon="info",color=C["blue"],h=86)
    button(c,607,"العودة دون حذف","data_controls",fill=C["brand"],h=47)
    button(c,666,"تأكيد حذف السجل","history",fill=C["coral"],h=47)
    return c


def language():
    c=Canvas("language","اللغة","settings",parent="settings",tab="settings")
    masthead(c,"لغة التطبيق","اختر لغتك","العربية هي اللغة الافتراضية.",back="settings",active="settings")
    section(c,225,"اللغات المتاحة")
    c.box((22,260,368,336),C["mint"],15)
    c.ar(344,271,"العربية",16,C["ink"],True)
    c.ar(344,303,"محددة حاليا · اتجاه من اليمين إلى اليسار",11,C["muted"])
    c.icon("check",47,282,25,C["green"],2.5)
    c.box((22,350,368,426),C["paper"],15,outline=C["line"])
    c.latin(261,362,"English",16,C["ink"],True)
    c.ar(344,395,"اتجاه من اليسار إلى اليمين",11,C["muted"])
    c.chevron(45,377,18,C["faint"])
    c.hotspot("settings",(22,350,368,426),"اختيار الإنجليزية")
    note(c,470,"تصميم بلغتين","النصوص والأيقونات الاتجاهية تتكيف مع اللغة.",fill=C["sky"],icon="globe",color=C["blue"],h=101)
    button(c,672,"العودة إلى الإعدادات","settings",fill=C["brand"],h=48)
    return c


def appearance():
    c=Canvas("appearance","المظهر","settings",parent="settings",tab="settings")
    masthead(c,"شكل التطبيق","المظهر المريح لك","الألوان واضحة في الوضعين.",back="settings",active="settings")
    section(c,223,"اختر المظهر")
    for y,icon,title,desc,bg,color,selected in [
        (259,"settings","حسب الجهاز","يتبع إعدادات أندرويد",C["mint"],C["green"],True),
        (345,"spark","فاتح","خلفيات هادئة ونص داكن",C["amber_soft"],C["amber"],False),
        (431,"moon","داكن","سطوح داكنة وتباين واضح",C["lilac"],C["violet"],False),
    ]:
        c.box((22,y,368,y+73),C["paper"],15,outline=C["green"] if selected else C["line"])
        icon_tile(c,309,y+17,icon,bg,color,40)
        c.ar(295,y+11,title,14,C["ink"],True)
        c.ar(295,y+40,desc,11,C["muted"])
        if selected:c.icon("check",43,y+25,23,C["green"],2.5)
        c.hotspot("settings",(22,y,368,y+73),title)
    note(c,554,"إمكانية الوصول","راجع التباين وحجم الخط مع جهازك.",fill=C["sky"],icon="eye",color=C["blue"],h=99)
    button(c,673,"العودة إلى الإعدادات","settings",fill=C["brand"],h=47)
    return c


def capabilities():
    c=Canvas("capabilities","الأذونات والقدرات","settings",parent="settings",tab="settings")
    masthead(c,"بشفافية","ما الذي يستطيع فحصه؟","تختلف الرؤية حسب الجهاز وإذنك.",back="settings",active="settings")
    section(c,222,"الأذونات عند الحاجة")
    grouped_rows(c,255,[
        ("camera","الكاميرا","لمسح رمز الاستجابة فقط","qr_scan",C["lilac"],C["violet"]),
        ("wifi","الشبكة","قد تحتاج إذنا لتفاصيل Wi-Fi","wifi_permission",C["sky"],C["blue"]),
        ("apps","التطبيقات الظاهرة","قد يقيد أندرويد عرضها","app_trust",C["mint"],C["green"]),
    ],height=70)
    section(c,485,"ما لا نطلبه")
    note(c,519,"قراءة الرسائل تلقائيا","تحليل الرسالة يبدأ بما تلصقه أو تشاركه.",fill=C["amber_soft"],icon="message",color=C["amber"],h=91)
    note(c,621,"الإنترنت للفحص الأساسي","فحوص SecureX الأساسية تعمل محليا.",fill=C["mint"],icon="lock",color=C["green"],h=91)
    return c


def about():
    c=Canvas("about","كيف يعمل SecureX","settings",parent="settings",tab="settings")
    masthead(c,"شرح مبسط","النتيجة ومعناها","نعرض الأدلة، والحدود، والخطوة التالية.",back="settings",active="settings")
    c.box((22,204,368,308),C["lime"],17)
    c.ar(344,218,"القاعدة الأساسية",12,"#54715C",True)
    c.ar(344,251,"لا يوجد فحص يضمن الأمان المطلق",15,C["ink"],True)
    section(c,329,"من أين تأتي النتيجة؟")
    grouped_rows(c,362,[
        ("link","إشارات الرابط","بنية الرابط ومؤشرات محتملة","url_result",C["sky"],C["blue"]),
        ("message","إشارات الرسالة","أساليب ضغط وروابط مضمنة","sms_result",C["coral_soft"],C["coral"]),
        ("shield","حالة الجهاز","حقائق يكشفها أندرويد","device_protection",C["mint"],C["green"]),
    ],height=61)
    note(c,568,"متى نتوقف عن الجزم؟","عند نقص الأدلة نعرض نتيجة غير حاسمة.",fill=C["amber_soft"],icon="info",color=C["amber"],h=85)
    button(c,674,"مثال لنتيجة غير حاسمة","uncertain_result",fill=C["brand"],h=48)
    return c


RENDERERS = [
    welcome,setup,home,full_scan,scan_complete,health_overview,security_score,
    issue_detail,device_protection,privacy,permissions,permission_detail,
    app_trust,app_detail,behavior_scan,behavior_result,network,wifi_permission,
    analyze,url_input,qr_scan,url_result,sms_input,sms_result,uncertain_result,
    timeline,feed,article,settings,history,data_controls,clear_confirm,
    language,appearance,capabilities,about,
]


def main():
    SCREENS.mkdir(parents=True,exist_ok=True)
    PROTOTYPE.mkdir(parents=True,exist_ok=True)
    boards=[];manifest=[]
    for fn in RENDERERS:
        c=fn()
        path=SCREENS/f"{c.id}.png"
        c.save_base(path)
        boards.append({"path":str(path),"text":c.text_commands})
        manifest.append({"id":c.id,"title":c.title,"category":c.category,
                         "parent":c.parent,"tab":c.tab,"image":f"../screens/{c.id}.png",
                         "hotspots":c.hotspots})
    ids={x["id"] for x in manifest}
    assert len(ids)==len(manifest),"Duplicate screen IDs"
    for page in manifest:
        if page["parent"]:assert page["parent"] in ids,(page["id"],page["parent"])
        for area in page["hotspots"]:assert area["target"] in ids,(page["id"],area["target"])
    tmp=ROOT/"src"/".text-layout.json"
    tmp.write_text(json.dumps(boards,ensure_ascii=False),encoding="utf-8")
    try:
        subprocess.run(["pwsh","-NoProfile","-File",str(ROOT/"src"/"render_text.ps1"),
                        "-ManifestPath",str(tmp),"-FontDirectory",str(ROOT/"assets"/"fonts")],check=True)
    finally:
        tmp.unlink(missing_ok=True)
    (ROOT/"screens.json").write_text(json.dumps(manifest,ensure_ascii=False,indent=2),encoding="utf-8")
    (PROTOTYPE/"screens.js").write_text("window.SECUREX_SCREENS = "+json.dumps(manifest,ensure_ascii=False)+";\n",encoding="utf-8")
    print(f"Rendered {len(manifest)} screens")


if __name__=="__main__":
    main()
