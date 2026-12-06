// The last observed setting and the unassessed state share the same Home composition.
function homeIllustration(empty) {
  const display = empty
    ? '<path d="M65 66v-7h7m27 0h7v7m0 21v7h-7m-27 0h-7v-7" stroke-width="3"/><path d="M60 79h50" stroke="#b38000"/><circle cx="85" cy="78" r="5" fill="#ffc629"/>'
    : '<path d="M85 96V57m-5 6 5-6 5 6m-5 21L73 73v-6m12 11 12-10v-6" stroke-width="3"/><circle cx="85" cy="95" r="3" fill="currentColor"/><circle cx="73" cy="66" r="3" fill="#ffc629"/><path d="M94 58h6v6h-6z" fill="currentColor"/>';
  return '<svg class="home-drawing" viewBox="0 0 150 179" fill="none" aria-hidden="true">'+
    '<g stroke="var(--goldline)" stroke-width="1"><circle cx="70" cy="91" r="61" stroke-dasharray="1 5"/><path d="M4 91h20m102 0h21M69 15v18m0 116v18"/></g>'+
    (empty?'':'<path d="M81 141v12q0 16-18 16H35q-22 0-22-20v-7" stroke="var(--ink)" stroke-width="3" stroke-linecap="round"/>')+
    '<g transform="rotate(-11 78 88)" stroke="var(--ink)" stroke-linejoin="round" stroke-linecap="round">'+
    '<rect x="47" y="24" width="75" height="122" rx="12" fill="var(--gold)" stroke-width="2.2"/><rect x="42" y="19" width="75" height="123" rx="12" fill="var(--paper)" stroke-width="2.6"/>'+
    '<rect x="49" y="34" width="61" height="91" rx="5" fill="var(--sub)" stroke="none"/><path d="M68 26h20m-16 107h16" stroke-width="2.5"/>'+
    '<g transform="translate(-5 0)">'+display+'</g><path d="M59 110h32m-32 6h20" stroke="var(--mute)" stroke-width="2"/></g>'+
    (empty?'<path d="M21 43v-9h10m84 108h10v-9" stroke="var(--ink)" stroke-width="2" fill="none"/>':'<g transform="rotate(9 14 134)" stroke="var(--ink)" stroke-width="2"><path d="M9 119h10v10H9z" fill="var(--paper)"/><rect x="6" y="127" width="16" height="15" rx="3" fill="var(--gold)"/></g>')+'</svg>';
}

function quickMark(key) {
  const shape={
    link:'<g transform="rotate(-32 21 21)"><rect x="3" y="14" width="21" height="13" rx="6.5" fill="var(--gold)"/><rect x="18" y="14" width="21" height="13" rx="6.5" fill="var(--paper)"/><path d="M14 20.5h14"/></g>',
    qr:'<path d="M5 13V6h7m17 0h7v7m0 16v7h-7m-17 0H5v-7"/><path d="M11 12h6v6h-6zm12 0h6v6h-6zM11 24h6v6h-6z" fill="var(--paper)"/><path d="M22 23h8v8h-8z" fill="var(--gold)"/>',
    message:'<path d="M12 15h22q4 0 4 4v11l-6-3H12z" fill="var(--gold)"/><path d="M6 8h22q3 0 3 4v10q0 3-4 3H15l-8 6v-6H6q-3 0-3-3V12q0-4 3-4z" fill="var(--paper)"/><path d="M9 14h15m-15 5h10"/>'
  };
  return '<svg viewBox="0 0 42 42" fill="none" stroke="currentColor" stroke-width="2.15" stroke-linejoin="round" stroke-linecap="round" aria-hidden="true">'+shape[key]+'</svg>';
}

function homeBody(empty=false) {
  const headline = empty?'ابدأ بفحص<br>هاتفك':'إعداد واحد<br>للمراجعة';
  const caption = empty?'إعدادات الجهاز والاتصال والتطبيقات':'كان تصحيح USB مفعّلًا';
  const hero = '<section class="home-lead"><div class="lead-reading"><div class="lead-copy"><small>'+icon('clock','mini')+
    (empty?'قبل الفحص الأول':'آخر فحص · اليوم <bdi>10:22</bdi>')+'</small><h2>'+headline+'</h2><p>'+caption+'</p></div>'+homeIllustration(empty)+'</div>'+
    '<div class="lead-actions">'+button(empty?'بدء فحص الهاتف':'مراجعة إعداد USB',empty?'scan':'next','solid')+
    (empty?'':'<span>'+icon('retry','mini')+'إعادة الفحص</span>')+'</div></section>';
  const domainRow=(symbol,title,value)=>'<div class="domain-entry">'+icon(symbol)+'<b>'+title+'</b><small class="'+(empty?'unread':symbol==='wifi'?'partial':'finding')+'">'+value+'</small>'+arrow()+'</div>';
  const domainList='<section class="home-domains"><h3>حالة الجهاز والشبكة</h3>'+
    domainRow('device_phone','الجهاز',empty?'لم يُفحص بعد':'ملاحظة واحدة')+
    domainRow('wifi','الشبكة',empty?'لم تُفحص بعد':'قراءة جزئية')+'</section>';
  const quick='<section class="home-quick"><h3>فحص سريع</h3><div>'+
    [['link','رابط'],['qr','رمز QR'],['message','رسالة']].map(([s,l])=>'<div>'+quickMark(s)+'<b>'+l+'</b></div>').join('')+'</div></section>';
  return hero+domainList+quick+'<div class="home-guide">'+icon('book','mini')+'<b>دليل الأمان</b>'+arrow()+'</div>';
}
