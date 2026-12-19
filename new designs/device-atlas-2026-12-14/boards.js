// Ordered fixture index. Labels outside the phone belong to the review workspace.
const chapters = {
  'Device overview': {
    mixed:'Two findings + a gap', first:'Before first scan', serious:'Single high priority',
    appsOnly:'App access only', network:'Network only', clear:'No findings', gap:'Incomplete read',
    retained:'Earlier observation', older:'Earlier policy', loading:'Loading', readError:'Read failed'
  },
  'Assessment': {
    running:'Scan in progress', progress:'Checking connection', saving:'Saving', failed:'Save failed',
    result:'Combined result', review:'Device findings', all:'All findings', netReview:'Network findings',
    missing:'Coverage and limits', details:'Device security', history:'Changes history', baseline:'First record'
  },
  'Fix and verify': {
    screenLock:'Screen lock', usb:'USB debugging', returned:'Back from Settings',
    handoffError:'Settings unavailable', verify:'Checking again', fixed:'Change confirmed',
    still:'Still enabled', unknown:'Unable to verify', verifyError:'Verification save failed',
    connection:'Recorded connection', access:'Application evidence'
  },
  'App permissions': {
    apps:'Visible apps', permissions:'By permission', special:'Special access',
    appDetail:'Application detail', permissionDetail:'Camera access', noApps:'No visible apps',
    noMatches:'Empty search', appsError:'Read unavailable', manual:'Manual guidance'
  },
  'App Lock': {
    setup:'Disclosure', method:'Choose a method', pinEntry:'Create PIN', confirm:'Confirm PIN',
    patternEntry:'Pattern', auth:'Authentication', manage:'Manage apps', locked:'Locked apps',
    unlocked:'Unlocked apps', preferences:'Lock settings', service:'Service unavailable',
    recovery:'Recovery', disable:'Disable protection'
  }
};
const titles = Object.assign({},...Object.values(chapters));
const roots = Object.keys(chapters['Device overview']).concat('running','failed');
const $ = id => document.getElementById(id);
const t = (ar,en) => $('language').value === 'ar' ? ar : en;
const dt = '<bdi>14/12/2026 · 10:30</bdi>';
const old = '<bdi>12/12/2026 · 09:10</bdi>';
const subline = s => '<span class="sub">'+s+'</span>';
const block = (...items) => '<div class="sheetRows">'+items.join('')+'</div>';
const headline = s => '<h3>'+s+'</h3>';
const go = (dest,label,style='action') => '<button class="'+style+'" data-to="'+dest+'">'+label+'</button>';
const info = (s,dest='') => {
  const body=icon('info')+'<span>'+s+'</span>'+(dest?icon('next','direction'):'');
  return dest?go(dest,body,'context'):'<div class="context">'+body+'</div>';
};
const item = (sym,label,hint='',dest='',tone='',end='') => {
  const body='<span class="leading '+tone+'">'+icon(sym)+'</span><span class="words">'+label+
    (hint?subline(hint):'')+'</span>'+end+(dest?icon('next','direction'):'');
  return dest?go(dest,body,'entry'):'<div class="entry">'+body+'</div>';
};
const tabs = (id,entries) => '<div class="tabs">'+entries.map(([key,name])=>
  '<button data-to="'+key+'" aria-pressed="'+(id===key)+'">'+name+'</button>').join('')+'</div>';
const intro = (sym,name,copy) => '<div class="portrait">'+metal(sym)+'</div><h2 class="center">'+name+'</h2><p class="explain">'+copy+'</p>';
const titleBar = name => '<div class="innerTitle">'+go('back',icon('back')+'<span class="sr">'+t('رجوع','Back')+'</span>','return')+'<h1>'+name+'</h1></div>';
const labels = () => ({
  settings:t('إعدادات الجهاز','Device settings'), access:t('وصول التطبيقات','App access'),
  apps:t('التطبيقات الظاهرة','Visible apps'), network:t('الاتصال الحالي','Current connection'),
  review:t('مراجعة الأمان','Security review'), history:t('سجل التغييرات','Changes history'),
  permission:t('أذونات التطبيقات','App permissions'), lock:t('قفل التطبيقات','App Lock'),
  usb:t('تصحيح USB مفعّل','USB debugging is on'), screen:t('قفل الشاشة غير مفعّل','Screen lock is off'),
  retry:t('إعادة المحاولة','Try again'), scan:t('إعادة الفحص','Scan again'),
  done:t('تم','Done'), gap:t('حماية Wi-Fi غير معروفة','Wi-Fi security unknown'),
  verify:t('إعادة الفحص للتحقق','Scan again to verify'), partial:t('يتيح Android عرض بعض التطبيقات فقط.','Android shows only some apps.'),
  grant:t('تطبيق لديه إذن الكاميرا','An app has camera access'), limit:t('حدود الفحص','Assessment limits'),
  time:t('آخر فحص · ','Last scan · ')+dt, reviewOne:t('مراجعة الملاحظة','Review finding'),
  prior:t('آخر رصد · ','Last observed · ')+old, high:t('أولوية عالية','High priority'), low:t('أولوية منخفضة','Low priority')
});
function rootScreen(id,equal) {
  const L=labels();
  const states={
    mixed:['alert','high',L.high,t('ملاحظتان على الجهاز','2 device findings'),L.screen,t('مراجعة الملاحظتين','Review both findings'),'review',L.gap],
    first:['scan','quiet',t('قبل أول فحص','Before your first scan'),t('افحص جهازك','Check your device'),t('إعدادات الجهاز والاتصال الحالي والتطبيقات الظاهرة.','Device settings, current connection and visible apps.'),t('بدء فحص الجهاز','Start device scan'),'progress'],
    serious:['alert','high',L.high,L.screen,t('ملاحظة واحدة على الجهاز','1 device finding'),L.reviewOne,'screenLock'],
    appsOnly:['apps','low',L.low,L.grant,t('راجع ما إذا كان التطبيق يحتاج إلى الإذن.','Review whether the app needs this permission.'),L.reviewOne,'access'],
    network:['wifi','low',t('الشبكة · أولوية منخفضة','Network · Low priority'),t('شبكة مفتوحة وقت الفحص','Open network at scan time'),t('لا ملاحظات على الجهاز ضمن ما تم فحصه.','No findings in the device checks completed.'),t('مراجعة ملاحظة الشبكة','Review network finding'),'connection'],
    clear:['check','ok',t('نتيجة الفحص','Recorded result'),t('لا ملاحظات ضمن ما تم فحصه','No findings in completed checks'),L.partial,t('عرض التفاصيل','View details'),'details'],
    gap:['info','quiet',t('فحص جزئي','Partial assessment'),L.gap,t('لا ملاحظات في الفحوصات المكتملة.','No findings in completed checks.'),t('مراجعة الفحص الناقص','Review incomplete check'),'missing'],
    retained:['clock','low',t('ملاحظة سابقة','Earlier finding'),t('تعذّر التحقق من تصحيح USB','USB debugging couldn’t be rechecked'),L.prior,t('مراجعة آخر رصد','Review earlier finding'),'unknown'],
    older:['clock','quiet',t('نتيجة سابقة','Earlier result'),t('تغيّر نطاق الفحص','Assessment scope changed'),t('لا يشمل السجل السابق كل الفحوصات الحالية.','The earlier record lacks newer checks.'),L.scan,'progress'],
    loading:['clock','quiet',t('السجل المحلي','Local record'),t('جارٍ تحميل النتيجة…','Loading saved result…'),''],
    readError:['storage','low',t('السجل المحلي','Local record'),t('تعذّرت قراءة النتيجة','Couldn’t read saved result'),t('لم تتغيّر البيانات المحفوظة.','Saved data is unchanged.'),L.retry,'loading'],
    running:['scan','quiet',t('المرحلة 2 من 3','Step 2 of 3'),t('جارٍ فحص الاتصال','Checking connection'),t('المرحلة 2 من 3','Step 2 of 3'),t('عرض التقدّم','View progress'),'progress'],
    failed:['alert','low',t('لم يُحفظ الفحص الأخير','Latest scan not saved'),t('تعذّر حفظ النتيجة','Couldn’t save result'),t('نعرض ملاحظتي الفحص السابق.','Showing the previous two findings.'),L.scan,'progress']
  };
  const [sym,tone,eyebrow,title,caption,buttonText,dest,notice]=states[id];
  const saved=!['first','loading','readError','running'].includes(id);
  const scan=saved && dest!=='progress';

  const hasIssues=['mixed','failed'].includes(id);
  const art={mixed:'alert',first:'first',serious:'lock',appsOnly:'camera',network:'wifi',clear:'check',gap:'wifi',retained:'usb',older:'clock',loading:'clock',readError:'file',running:'scan',failed:'file'}[id];
  const pre=id==='first';
  const priority=['mixed','serious','appsOnly','network'].includes(id);
  const meta=priority?'<div class="priority '+tone+'">'+icon('alert')+eyebrow+'</div>':'';
  const mainText=id==='mixed'?t('ملاحظتان للمراجعة','2 items to review'):title;
  const secondary=id==='mixed'?t('قفل الشاشة غير مفعّل','Screen lock is off'):caption;
  const banner='<div class="mast '+(pre?'welcomeArt':'')+'">'+metal(art,sym)+'<div><h2>'+mainText+'</h2>'+
    (secondary?'<p>'+secondary+'</p>':'')+meta+'</div></div>';
  const run=dest?go(dest,(dest==='progress'?icon('scan'):'')+buttonText):'';
  const main=banner+(saved?subline(id==='older'?L.prior:L.time):'')+
    (notice?info(notice,'missing'):'')+
    '<div class="intent">'+run+(scan?go('progress',icon('retry')+L.scan,'action textAction'):'')+'</div>';
  const rows=saved?'<div class="overview">'+
    item('device_phone',L.settings,hasIssues?t('قفل الشاشة وتصحيح USB','Screen lock and USB debugging'):
    id==='serious'?L.screen:id==='retained'?L.prior:'','details')+
    item('wifi',t('الاتصال وقت الفحص','Connection at scan time'),id==='network'?t('شبكة مفتوحة','Open network'):id==='gap'||hasIssues?t('فحص جزئي','Partial check'):'',id==='network'?'connection':'missing')+
    item('clock',L.history,'','history')+'</div>':'';
  const tools='<div class="toolShelf">'+go('apps',metal('camera')+L.permission,'tool')+
    go(pre?'setup':'auth',metal('lock')+L.lock,'tool')+'</div>';
  return main+rows+tools+(!saved?item('book',t('خطوات يدوية','Manual guidance'),'','manual'):'');
}
function assessmentBoard(id,source) {
  const L=labels();
  const observed=['result','details'].includes(id)?'':' · '+dt;
  const lock=item('lock',L.screen,L.high+observed,'screenLock','high');
  const usb=item('usb',L.usb,L.low+observed,'usb','low');
  const wifi=item('wifi',t('اتصال مفتوح وقت الفحص','Open connection at scan time'),L.low+' · '+dt,'connection','low');
  const empty=t('لا ملاحظات في هذه الفئة.','No findings in this category.');
  const when=t('تمت القراءة','Read complete');
  const history=item('clock',L.history,'','history');
  if(['progress','saving','verify'].includes(id)){
    const saving=id==='saving';
    return [id==='verify'?t('التحقق من التغيير','Verify change'):t('فحص الجهاز','Device scan'),
      scanDial(saving?2:1,metal(saving?'file':'scan'))+'<h2 class="center">'+(saving?t('جارٍ حفظ النتيجة…','Saving result…'):L.network)+'</h2>'+
      '<p class="center">'+(saving?t('اكتملت القراءة','Readings complete'):t('المرحلة 2 من 3','Step 2 of 3'))+'</p>'+
      block(item('device_phone',L.settings,when),item('wifi',L.network,saving?L.gap:t('جارٍ الفحص','Checking'),'','quiet'),
        item('apps',L.apps,saving?when:t('في الانتظار','Waiting')))+
      info(t('يمكنك متابعة الفحص من تبويب الجهاز.','Follow progress in Device.'))];
  }
  if(id==='result')return [t('نتيجة الفحص','Scan result'),
    '<div class="resultTop">'+metal('file','list')+'<div><h2>'+t('ملاحظتان للمراجعة','2 items to review')+'</h2>'+subline(L.time)+'</div></div>'+block(lock,usb)+
    info(L.gap,'missing')+headline(t('ما شمله الفحص','Assessment scope'))+block(
      item('device_phone',L.settings,t('ملاحظتان','2 findings'),'details'),
      item('wifi',L.network,t('قراءة جزئية','Partial read'),'missing','quiet'),
      item('apps',L.apps,t('وصول محدود','Limited visibility'),'apps'))+go('all',t('مراجعة الملاحظتين','Review both findings'))+go('mixed',L.done,'action secondary')];
  if(['review','all','netReview'].includes(id)){
    const onlyNet=source==='network', net=id==='netReview', device=id==='review';
    const count=onlyNet?(device?0:1):net?0:2;
    return [L.review,tabs(id,[['all',t('الكل','All')],['review',t('الجهاز','Device')],['netReview',t('الشبكة','Network')]])+
      '<div class="resultTop">'+metal(count?'file':'eye',count?'alert':'info')+'<h2>'+[t('لا ملاحظات','No findings'),t('ملاحظة واحدة','1 finding'),t('ملاحظتان','2 findings')][count]+'</h2></div>'+
      (count?onlyNet?block(wifi):block(lock,usb):'')+
      info(!device&&!onlyNet?L.gap:L.limit,'missing')+block(history)];
  }
  if(id==='missing')return [L.limit,
    block(...(source==='retained'?[item('usb',t('تعذّرت إعادة القراءة','USB reading unavailable'),L.prior,'unknown')]:[]),...(['mixed','failed','gap'].includes(source)?[item('wifi',L.gap,t('لم يعرض Android نوع الحماية.','Android didn’t report the security type.'),'','quiet')]:[]),
      item('apps',L.apps,L.partial),item('info',t('معلومات النظام','System information'),t('الإصدار والتصحيح للمعلومات فقط.','Version and patch age are informational.')))+
      info(t('لا يُعدّ الفحص غير المتاح ناجحًا.','Unavailable checks do not count as passed.'))+go('progress',L.scan)];
  if(id==='details'){
    const mixed=['mixed','failed'].includes(source);
    const basic=source==='serious'||mixed;
    const unknown=['retained','older'].includes(source);
    return [t('أمان الجهاز','Device security'),subline(source==='older'?L.prior:L.time)+
      block(basic?lock:item('lock',t('قفل الشاشة','Screen lock'),t('مفعّل وقت الفحص','On at scan time'),'manual'),
        mixed?usb:item('usb',t('تصحيح USB','USB debugging'),unknown?t('غير مؤكّد','Unconfirmed'):t('غير مفعّل وقت الفحص','Off at scan time'),unknown?'missing':'manual'),
        item('settings',t('خيارات المطوّر','Developer options'),t('راجع الإعدادات يدويًا','Review manually'),'manual'))+
      '<details><summary>'+t('معلومات النظام','System information')+'</summary>'+block(item('info',t('إصدار Android','Android version'),'Android 14'),
      item('clock',t('عمر تصحيح الأمان','Security patch age'),t('51 يومًا · للمعلومات فقط','51 days · Information only'),'manual'))+'</details>'+info(L.limit,'missing')];
  }
  if(id==='history'&&!['mixed','failed'].includes(source))return [L.history,info(t('تظهر التغييرات عند مقارنة فحصين.','Changes are recorded between comparable scans.'))+headline(source==='older'?old:dt)+block(item('clock',t('فحص محفوظ','Assessment saved'),t('لا توجد تغييرات أخرى معروضة.','No additional changes shown.')))];
  if(id==='history'||id==='baseline')return [L.history,
    id==='baseline'?intro('clock',t('أول فحص محفوظ','First saved scan'),t('تظهر التغييرات بعد فحص آخر قابل للمقارنة.','Changes appear after another comparable scan.')):
    info(t('التواريخ لوقت الرصد. قد يكون التغيير أسبق.','Changes may predate the scan shown.'))+
    headline(dt)+block(item('lock',t('رُصد إيقاف قفل الشاشة','Screen lock observed off'),L.settings,'','high'))+
    headline(old)+block(item('usb',t('رُصد تشغيل تصحيح USB','USB debugging observed on'),L.settings,'','low'))];
}
