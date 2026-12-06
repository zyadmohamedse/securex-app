// One drawing for scan entry, the frozen assessment board and the motion preview.
function handsetDrawing(stage=0) {
  const subject=['settings','wifi','apps'][stage];
  return '<svg class="handset-drawing" viewBox="0 0 180 148" fill="none" aria-hidden="true">'+
    '<g transform="rotate(-9 90 75)" stroke-linecap="round" stroke-linejoin="round">'+
    '<rect x="55" y="14" width="71" height="119" rx="13" fill="var(--wash)" stroke="var(--goldline)" stroke-width="1.8"/>'+
    '<rect x="48" y="8" width="71" height="119" rx="13" fill="var(--paper)" stroke="var(--ink)" stroke-width="2.6"/>'+
    '<path d="M74 15h19M77 119h13" stroke="var(--ink)" stroke-width="2.6"/>'+
    '<rect x="55" y="24" width="57" height="81" rx="7" fill="var(--sub)"/>'+
    '<g transform="translate(66 33) scale(1.42)">'+icon(subject).replace('<svg','<svg width="24" height="24"')+'</g>'+
    '<path d="M62 78h40m-40 9h26m-26 9h32" stroke="var(--mute)" stroke-width="2.4"/>'+
    '<g class="scan-plane"><rect x="38" y="65" width="91" height="10" rx="3" fill="#ffc629" opacity=".35"/><path d="M36 75h95" stroke="#d09c09" stroke-width="2.5"/><circle cx="131" cy="75" r="3" fill="#ffc629" stroke="var(--ink)"/></g>'+
    '</g><path class="scope-lead" d="M132 74h48" stroke="var(--goldline)" stroke-width="2"/><g stroke="var(--mute)" stroke-width="1.5"><path d="M32 38v-8h8m95 72v8h-8"/></g></svg>';
}
const stages = [
  ['device_phone','إعدادات الجهاز','قفل الشاشة وتصحيح USB'],
  ['wifi','الاتصال الحالي','المعلومات التي يعرضها Android'],
  ['apps','التطبيقات الظاهرة','الأذونات والخدمات المعلنة']
];
function scanDial(stage, drawing=handsetDrawing(stage), count=3) {
  const ticks=Array.from({length:60},(_,i)=>'<path transform="rotate('+i*6+' 100 100)" d="M100 9v'+(i%5===0?7:3)+'" stroke="currentColor" opacity="'+(i%5===0?.8:.35)+'"/>').join('');
  const svg='<svg class="dial-face" viewBox="0 0 200 200" fill="none" aria-hidden="true">'+ticks+
    '<circle cx="100" cy="100" r="78" stroke="currentColor" opacity=".16"/>'+
    '<g transform="rotate(-90 100 100)">'+Array.from({length:count},(_,i)=>'<circle class="sector" data-sector="'+i+'" cx="100" cy="100" r="83" pathLength="360" stroke="'+(i<stage?'var(--mute)':i===stage?'var(--gold)':'var(--line)')+'" stroke-width="5" stroke-dasharray="'+(360/count-8)+' '+(368-360/count)+'" stroke-dashoffset="'+(-360/count*i)+'" stroke-linecap="round"/>').join('')+'</g>'+
    '<g class="dial-hand"><circle cx="100" cy="17" r="4.5" fill="#fff3b6" stroke="#272d28" stroke-width="1.5"/></g></svg>';
  return '<div class="dial">'+svg+drawing+'</div>';
}
function assessment(stage=1) {
  const rows=stages.map(([symbol,title,detail],i)=>{
    const state=i<stage?'complete':i===stage?'active':'pending';
    const label=i<stage?'تمت القراءة':i===stage?'جارٍ الفحص':'في الانتظار';
    return '<div class="stage '+state+'">'+icon(symbol)+'<div><b>'+title+'</b><small>'+detail+'</small></div><em>'+label+'</em></div>';
  }).join('');
  return '<div class="scan-instrument">'+scanDial(stage)+'<h2>'+stages[stage][1]+'</h2><small>المرحلة '+(stage+1)+' من 3</small></div>'+
    '<div class="stage-list">'+rows+'</div>'+note('database','يُحفظ ملخّص الفحص بعد اكتمال القراءة.');
}
function scanEntry() {
  const scope=stages.map(([s,title])=>'<div>'+icon(s,'mini')+title+'</div>').join('');
  return '<div class="scan-entry"><div class="entry-head"><div class="scope-list">'+scope+'</div><svg class="scope-lines" viewBox="0 0 54 90" preserveAspectRatio="none" aria-hidden="true"><path d="M0 45h17q8 0 8-8V17q0-8 9-8h20M17 45h37M17 45q8 0 8 8v20q0 8 9 8h20" fill="none" stroke="var(--goldline)" stroke-width="2"/></svg>'+handsetDrawing()+'</div>'+
    button('بدء فحص الجهاز','scan')+'</div>';
}
function usbObservation() {
  return '<div class="observation"><small>'+icon('clock','mini')+' رُصد اليوم عند 10:22</small><div class="usb-state">'+icon('usb')+'<div><h2>تصحيح أخطاء USB</h2><strong>كان مفعّلًا</strong></div></div></div>';
}
function welcomeMap() {
  return '<div class="welcome-map"><svg viewBox="0 0 320 230" fill="none" aria-hidden="true"><ellipse cx="163" cy="124" rx="107" ry="77" fill="var(--wash)"/>'+
    '<path d="M36 125h31q10 0 10-10V81q0-10 11-10h51m46 85h38q10 0 10-10v-23q0-10 10-10h33" stroke="var(--goldline)" stroke-width="4" stroke-linecap="round"/>'+
    '<g transform="rotate(-7 159 119)"><rect x="118" y="32" width="85" height="153" rx="16" fill="var(--gold)" stroke="var(--ink)" stroke-width="2.5"/><rect x="113" y="27" width="85" height="153" rx="16" fill="var(--paper)" stroke="var(--ink)" stroke-width="3"/><path d="M146 36h19m-15 134h13" stroke="var(--ink)" stroke-width="3" stroke-linecap="round"/>'+
    '<path d="m155 59 23 8v17q0 17-23 32-23-15-23-32V67z" fill="var(--gold)" stroke="var(--ink)" stroke-width="2.7"/><path d="M131 135h48m-48 9h31" stroke="var(--mute)" stroke-width="3" stroke-linecap="round"/></g>'+
    '<g transform="translate(25 100)"><circle cx="23" cy="25" r="28" fill="var(--paper)" stroke="var(--line)" stroke-width="2"/><g transform="translate(7 8) scale(1.35)">'+icon('wifi').replace('<svg','<svg width="24" height="24"')+'</g></g>'+
    '<g transform="translate(247 85)"><path d="M0 8q0-7 8-7h39q7 0 7 7v32q0 8-8 8H23L9 60V48H8q-8 0-8-8z" fill="var(--paper)" stroke="var(--ink)" stroke-width="2"/><g transform="translate(12 9) scale(1.25)">'+icon('link').replace('<svg','<svg width="24" height="24"')+'</g></g></svg></div>';
}
function identity(name,symbol,sub='') {
  return '<div class="identity"><div class="identity-mark">'+(symbol==='whatsapp'?brand('whatsapp'):icon(symbol))+'</div><div><h2>'+name+'</h2><small>'+sub+'</small></div></div>';
}
function permissionMap() {
  return '<div class="permission-map">'+identity('واتساب','whatsapp','تطبيق مراسلة')+
    '<svg viewBox="0 0 300 36" preserveAspectRatio="none" aria-hidden="true"><path d="M150 0v9q0 6-6 6H78q-5 0-5 6v15m77-27q0 6 6 6h66q5 0 5 6v15" fill="none" stroke="var(--line)" stroke-width="2"/></svg>'+
    '<div class="access-pair"><div>'+icon('camera')+'<b>الكاميرا</b><small>ممنوح</small></div><div>'+icon('microphone')+'<b>الميكروفون</b><small>ممنوح</small></div></div></div>';
}
function statusLine(label,detail='') {
  return '<div class="status-line"><i></i><b>'+label+'</b><small>'+detail+'</small></div>';
}
function headingCopy(title,copy) {
  return '<div class="heading-copy"><h2>'+title+'</h2><p>'+copy+'</p></div>';
}
function addressView(domain,prefix='',tail='') {
  return '<div class="address-view">'+icon('globe')+'<div><small>اسم الموقع</small><bdi dir="ltr">'+domain+'</bdi></div></div>'+
    (prefix?'<div class="url-line" dir="ltr"><span>'+prefix+'</span><strong>'+domain+'</strong><span>'+tail+'</span></div>':'');
}
