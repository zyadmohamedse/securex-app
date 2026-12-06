// Each fixture represents a selected check. Network includes the optional, consented HTTPS test.
const checks = {
  url: {
    title:'فحص رابط', subject:'account.example', symbol:'link', board:'10-link', name:'Link',
    stages:[
      ['link','قراءة الوجهة','تحديد اسم الموقع من الرابط','Destination'],
      ['device_phone','تحليل الرابط','فحص بنية العنوان على الهاتف','Local analysis'],
      ['globe','التحقق من السمعة','التحقق عبر الخدمة المتاحة','Reputation']
    ], detail:'يبقى الرابط مغلقًا أثناء الفحص.'
  },
  apk: {
    title:'فحص ملف APK', subject:'sample.apk', symbol:'file', board:'13-apk', name:'APK',
    stages:[
      ['file','قراءة الملف','فتح ملف التثبيت المحدّد','Read file'],
      ['fingerprint','مقارنة البصمة','مقارنة محلية ببصمات ملفات معروفة','Fingerprint'],
      ['list','قراءة التصريحات','الأذونات والخدمات المذكورة في الملف','Declarations']
    ], cancel:true
  },
  network: {
    title:'فحص الشبكة', subject:'Home_WiFi', symbol:'wifi', board:'21-checks', name:'Network',
    stages:[
      ['wifi','قراءة حالة الشبكة','التشفير وحالة تسجيل الدخول حسب Android','Network status'],
      ['lock','اختبار اتصال HTTPS','الاتصال بوجهة الاختبار التي وافقت عليها','HTTPS connection']
    ], cancel:true
  },
  dns: {
    title:'اختبار DNS', subject:'connectivitycheck.gstatic.com', symbol:'globe', board:'21-checks', name:'DNS',
    stages:[
      ['globe','إرسال الاستعلام','طلب عناوين اسم الموقع المحدّد','Query'],
      ['list','انتظار إجابة DNS','انتظار ردّ المحلّل على هذا الاستعلام','Response']
    ]
  },
  sms: {
    title:'فحص رسالة', subject:'النص المحدّد', symbol:'message', board:'21-checks', name:'Message',
    stages:[
      ['message','تحليل النص','قراءة مؤشرات الخداع في الرسالة','Message text'],
      ['link','استخراج الروابط','تحديد عناوين الويب داخل النص','Link extraction']
    ], detail:'يُفحص النص على هاتفك.'
  }
};

// The ring describes the active stage. The drawing inside describes the operation.
const checkDrawings = {
  url:
    '<rect x="22" y="34" width="96" height="67" rx="9" class="plate"/><path d="M23 48h94M31 41h2m5 0h2m5 0h2" class="fine"/>'+
    '<g transform="rotate(-33 71 75)"><rect x="40" y="65" width="36" height="20" rx="10" class="tint"/><rect x="66" y="65" width="36" height="20" rx="10" class="plate"/><path d="M58 75h27" stroke-width="4"/><circle class="link-tracer" cx="61" cy="75" r="4" fill="var(--gold)"/></g>',
  apk:
    '<path d="m25 77 45-19 45 19-45 22z" class="plate"/><path d="m25 68 45-19 45 19-45 22z" class="tint"/>'+
    '<g class="apk-layer"><path d="m25 56 45-19 45 19-45 22z" class="plate"/><path d="m47 56 22-9 23 9-23 10z" class="fine"/><path d="m57 56 12-5 12 5-12 5z" fill="var(--gold)" stroke="none"/></g>'+
    '<path d="M37 93v7m7-4v8m7-5v8m7-5v6" class="fine"/>',
  network:
    '<path d="M34 83v-17m72 17v-17" stroke-width="4"/><rect x="27" y="80" width="86" height="22" rx="6" class="plate"/><path d="M39 91h17" class="fine"/><circle cx="98" cy="91" r="3" fill="var(--gold)"/>'+
    '<g class="radio-waves" stroke-width="5"><path d="M41 48q29-25 58 0"/><path d="M50 56q20-17 40 0"/><path d="M60 64q10-9 20 0"/></g><circle cx="70" cy="72" r="3" class="tint"/>',
  dns:
    '<g class="plate"><circle cx="41" cy="63" r="19"/><path d="M22 63h38m-19-19q-16 18 0 38 16-20 0-38z"/></g>'+
    '<g class="plate"><rect x="85" y="43" width="33" height="15" rx="4"/><rect x="85" y="65" width="33" height="15" rx="4"/></g><path d="M92 50h3m-3 22h3M43 88v9h56V85" class="fine"/>'+
    '<path d="M63 63h17" class="fine"/><circle class="dns-packet" cx="64" cy="63" r="4" class="tint"/>',
  sms:
    '<path d="M31 38h74a8 8 0 0 1 8 8v43a8 8 0 0 1-8 8H56l-18 13V97h-7a8 8 0 0 1-8-8V46a8 8 0 0 1 8-8z" class="plate"/>'+
    '<rect class="text-focus" x="38" y="64" width="64" height="11" rx="3" fill="var(--gold)" stroke="none"/><path d="M38 54h49m-49 16h62m-62 15h41" class="fine"/>'
};

function checkDrawing(key) {
  return '<svg class="check-drawing" viewBox="0 0 140 140" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">'+
    '<circle cx="70" cy="70" r="53" fill="var(--sub)" stroke="none"/>'+checkDrawings[key]+'</svg>';
}

function checkBody(key, stage=1) {
  const c=checks[key];
  const rows=c.stages.map(([symbol,title,description],i)=>{
    const state=i<stage?'complete':i===stage?'active':'pending';
    const label=i<stage?'اكتملت':i===stage?'جارٍ الفحص':'في الانتظار';
    return '<div class="stage '+state+'">'+icon(symbol)+'<div><b>'+title+'</b><small>'+description+'</small></div><em>'+label+'</em></div>';
  }).join('');
  return '<div class="scan-instrument check-instrument">'+scanDial(stage,checkDrawing(key),c.stages.length)+
    '<h2>'+c.stages[stage][1]+'</h2><small>المرحلة '+(stage+1)+' من '+c.stages.length+'</small></div>'+
    '<div class="check-subject">'+icon(c.symbol,'mini')+'<bdi dir="auto">'+c.subject+'</bdi></div>'+
    '<div class="stage-list">'+rows+'</div>'+(c.detail?note('info',c.detail):'')+
    (c.cancel?buttons(button('إلغاء الفحص','stop','outline')):'');
}
