/* Shared visual components for the concept boards. All values are illustrative fixtures. */
const symbols = {
  settings:'m10 2-.6 2.3-1.9.8-2.1-1.2-2 2 1.1 2.1-.8 1.9L1.5 11v2l2.2.9.8 1.9-1.1 2.1 2 2 2.1-1.2 1.9.8L10 22h4l.6-2.5 1.9-.8 2.1 1.2 2-2-1.1-2.1.8-1.9 2.2-.9v-2l-2.2-1.1-.8-1.9 1.1-2.1-2-2-2.1 1.2-1.9-.8L14 2zM15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z',
  next: 'm15 5-7 7 7 7', back: 'M3 12h17m-6-6 6 6-6 6', down: 'm5 9 7 7 7-7',
  external: 'M14 3h7v7m0-7L10 14m0-10H5a2 2 0 0 0-2 2v13a2 2 0 0 0 2 2h13a2 2 0 0 0 2-2v-5',
  file: 'M5 2h9l5 5v15H5zM14 2v6h5M8 13h8m-8 4h5',
  search: 'M16 10a6 6 0 1 1-12 0 6 6 0 0 1 12 0zm-2 5 7 7',
  key: 'M12 8a5 5 0 1 1-10 0 5 5 0 0 1 10 0zm-1 3 10 10m-5-5 3-3m-6 0 2-2',
  pattern: 'M4 5h15L6 18h13M4 4v2m15-2v2M6 17v2m13-2v2',
  usb:'M12 21V4m-3 3 3-4 3 4M12 17l-6-5V9m6 5 6-4V7',
  storage:'M3 5h18v14H3zM7 15h.1m3 0h.1', signal:'M3 20v-3m5 3v-7m5 7V9m5 11V4',
  battery:'M6 3h10v2h2v17H5V5h2V3z', box:'m12 2 9 5v10l-9 5-9-5V7zm0 10v10M3 7l9 5 9-5M7 5l9 5',
  language:'M2 5h12M8 2v3m-4 3c2 5 6 7 10 8M12 6c-1 5-5 9-10 12m12 3 4-11 4 11m-7-4h6',
  pin:'M4 9h16M4 15h16M10 3 7 21M17 3l-3 18', erase:'m9 5-7 7 7 7h12V5zm3 4 5 6m0-6-5 6',
  clipboard:'M8 5H5v17h14V5h-3M8 3h8v5H8z', dash:'M5 12h14',
  layers:'m12 3 10 5-10 5L2 8zm-9 10 9 5 9-5m-18 5 9 5 9-5',
  badge:'M12 2 20 5v6c0 5-3 8-8 11-5-3-8-6-8-11V5z',
  retry:'M20 7a8 8 0 1 0 0 10M20 2v6h-6', stop:'M5 5h14v14H5z'
};
function icon(name, extra=''){
  if(!symbols[name] && !nativeIcons[name]) throw Error('Missing icon '+name);
  const path = symbols[name] ? '<path d="'+symbols[name]+'"/>' : nativeIcons[name];
  return '<svg aria-hidden="true" class="icon '+extra+'" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">'+path+'</svg>';
}
const brand = name => '<img class="appimg" src="../consumer-journey-full-2026-10-20/assets/brands/'+name+'.svg" alt="">';
const chip = (title,tone='cool') => '<span class="chip '+tone+'">'+title+'</span>';
const arrow=()=>icon('next');
const select=(on=false)=>'<i class="select '+(on?'on':'')+'">'+(on?icon('check'):'')+'</i>';
const toggle=(on=false)=>'<i class="switch '+(on?'on':'')+'"></i>';
function row(sym,title,detail='',end=arrow(),tone=''){
  const leading=sym.startsWith('<')?sym:'<span class="icbox '+tone+'">'+icon(sym)+'</span>';
  return '<div class="row">'+leading+'<div class="words"><div class="label">'+title+'</div>'+(detail?'<div class="muted">'+detail+'</div>':'')+'</div><div class="end">'+end+'</div></div>';
}
const group=(...rows)=>'<div class="group">'+rows.join('')+'</div>';
const section=s=>'<div class="section">'+s+'</div>';
const note=(sym,s,tone='neutral')=>'<div class="note '+tone+'">'+icon(sym)+'<span>'+s+'</span></div>';
const button=(label,sym='',kind='')=>'<div class="btn '+kind+'">'+(sym?icon(sym):'')+label+'</div>';
const buttons=(...els)=>'<div class="buttons">'+els.join('')+'</div>';
const seg=(labels,selected=0)=>'<div class="segments">'+labels.map((s,i)=>'<div class="seg '+(i===selected?'on':'')+'">'+s+'</div>').join('')+'</div>';
const tiles=(items)=>'<div class="tiles">'+items.map(([s,l])=>'<div class="tile">'+icon(s)+'<b>'+l+'</b></div>').join('')+'</div>';
const stats=(items)=>'<div class="stats">'+items.map(([v,l])=>'<div><b>'+v+'</b><small>'+l+'</small></div>').join('')+'</div>';
const field=(value,label='')=>'<div class="field">'+(label?'<small>'+label+'</small>':'')+value+'</div>';
const latin=v=>'<bdi class="destination" dir="ltr">'+v+'</bdi>';
const host=v=>'<div class="destination host">'+v+'</div>';
const steps=list=>'<ol class="procedure">'+list.map((label,i)=>'<li><span aria-hidden="true">'+String(i+1).padStart(2,'0')+'</span><b>'+label+'</b></li>').join('')+'</ol>';
const result=(sym,title,caption,tone='gold')=>'<div class="result"><div class="seal '+tone+'">'+icon(sym)+'</div><h2>'+title+'</h2><small>'+caption+'</small></div>';
const ring=(sym,title,amount)=>'<div class="ring" style="--portion:'+amount+'%"><div>'+icon(sym)+title+'</div></div>';
function scene(kind){
  const glyph=(s,x,y,w)=>'<g transform="translate('+x+' '+y+') scale('+w/24+')">'+icon(s).replace('<svg','<svg width="24" height="24"')+'</g>';
  const panel='<rect class="sheet stroke" x="19" y="22" width="80" height="62" rx="7"/><path class="detail" d="M20 36h78M28 29h1m6 0h1m6 0h1"/>';
  const tel='<rect class="sheet stroke" x="37" y="9" width="47" height="85" rx="9"/><path class="detail" d="M52 16h16m-11 70h8"/>';
  const badge=(s,x,y)=>'<rect class="tint stroke" x="'+x+'" y="'+y+'" width="36" height="36" rx="10"/>'+glyph(s,x+7,y+7,22);
  let graphic;
  if(['device_phone','badge','lock','fingerprint'].includes(kind)) graphic=tel+glyph(kind==='badge'?'scan':kind==='device_phone'?'scan':kind,46,35,28)+badge(kind==='device_phone'?'scan':kind,71,58);
  else if(kind==='file'||kind==='box') graphic='<path class="sheet stroke" d="M34 10h39l16 17v65H34z"/><path class="stroke" fill="none" d="M73 10v18h16"/><path class="detail" d="M43 43h33m-33 9h22"/>'+badge('box',66,61);
  else if(kind==='message') graphic='<rect class="tint stroke" x="34" y="36" width="63" height="41" rx="10"/><path class="sheet stroke" d="M16 23h64q6 0 6 7v26q0 7-7 7H47L30 75V63H20q-7 0-7-7V30q0-7 7-7z"/><path class="detail" d="M24 36h48m-48 9h32"/>'+badge('link',74,57);
  else if(kind==='book') graphic='<path class="tint stroke" d="M13 28q27-9 48 2 20-11 46-2v56q-29-7-46 1-22-9-48-1z"/><path class="sheet stroke" d="M16 22q25-7 45 4 22-11 43-4v55q-23-6-43 4-21-9-45-4z"/><path class="detail" d="M61 28v51m-35-43 24 2m-24 8 22 2m23-8 22-4m-22 14 18-4"/>';
  else graphic=panel+glyph(kind,31,43,28)+badge(kind==='link'?'search':kind,75,60);
  return '<svg class="scene" viewBox="0 0 120 106" fill="none" aria-hidden="true"><circle class="under" cx="61" cy="55" r="45"/>'+graphic+'</svg>';
}
const feature=(sym,title,caption)=>'<div class="feature"><div class="text"><h2>'+title+'</h2><p>'+caption+'</p></div>'+scene(sym)+'</div>';
const large=s=>'<div class="large-scene">'+scene(s)+'</div>';
const digits=n=>'<div class="digits">'+Array.from({length:6},(_,i)=>'<i class="'+(i<n?'filled':'')+'"></i>').join('')+'</div>';
const keypad=()=>'<div class="keypad">'+['1','2','3','4','5','6','7','8','9','','0',icon('erase')].map(s=>'<span class="'+(s?'':'space')+'">'+s+'</span>').join('')+'</div>';
const pattern=()=>'<svg class="pattern" viewBox="0 0 180 180"><path d="M24 24h66v66h66" fill="none" stroke="#ffc629" stroke-width="9" stroke-linecap="round" stroke-linejoin="round"/>'+[24,90,156].flatMap(y=>[24,90,156].map(x=>'<circle cx="'+x+'" cy="'+y+'" r="7" fill="var(--ink)"/>')).join('')+'</svg>';
const swatches=()=>'<div class="swatches">'+['','night'].map(v=>'<div class="swatch '+v+'"><i></i><b></b><b></b></div>').join('')+'</div>';
const camera=()=>'<div class="camera"><svg viewBox="0 0 100 100" fill="none" stroke="#ffc629" stroke-width="3" stroke-linecap="round"><path d="M3 24V3h21m52 0h21v21m0 52v21H76m-52 0H3V76"/></svg></div>';
const navItems=[['home','الرئيسية'],['device_phone','الجهاز'],['wifi','الشبكة'],['layers','المحتوى']];
const screens={};
function page(id,title,body,root=''){screens[id]={title,body,root};}
function phone(id,dark){
  const {title,body,root}=screens[id];
  const nav=root?'<nav>'+navItems.map(([s,l])=>'<div><i class="'+(root===s?'active':'')+'">'+icon(s)+'</i>'+l+'</div>').join('')+'</nav>':'';
  const word='../redesign-v3-2026-10-12/assets/wordmark-'+(dark?'dark':'light')+'.svg';
  const revised=!['content','health','protection','actions','timeline','qr-camera','qr-permission','unlock','pin-create','pin-confirm','lock-intro','dns','dns-consent','dns-result'].includes(id);
  return '<article class="phone '+(revised?'revised':'')+'" lang="ar" data-screen="'+id+'"><div class="status">10:24<span>'+icon('wifi')+icon('signal')+icon('battery')+' 93%</span></div><header><img class="word" src="'+word+'" alt="SecureX"><div class="header-icon">'+(['welcome','startup'].includes(id)?'':icon(root?'settings':'back'))+'</div></header><main><h1>'+title+'</h1>'+body+'</main>'+nav+'<div class="sys"></div></article>';
}
