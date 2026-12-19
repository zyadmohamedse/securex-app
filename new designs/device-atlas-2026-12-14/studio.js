const names=Object.keys(titles);
const number=id=>String(names.indexOf(id)+1).padStart(2,'0');
const stack=[];
const verifyHint='Choose a USB outcome below. No scan runs in this reference.';
let current=names.includes(location.hash.slice(1))?location.hash.slice(1):'mixed';
let source='mixed', subject='usb';
const hints={
  mixed:'Start with the highest priority. Select a row to follow its journey.',
  returned:'Returning from Android Settings changes no finding. The next scan requires a deliberate tap.',
  progress:'Frozen example. Choose Saving, Save failed or Combined result from the index to inspect the next state.',
  verify:'Choose a USB outcome below. The reference does not run a scan or make a security decision.',
  network:'The only finding belongs to Network. Compare the category counts using the review filters below.',
  retained:'The observation date belongs to the older finding. The last saved scan could not confirm it.',
  auth:'Credential screens are inert. Choose Manage apps in the index to inspect the authorized view.',
  setup:'Layout study only. The full existing disclosure and authorization steps remain required.',
  apps:'The search button opens the empty-query-result example. Application identities are synthetic.'
};
const shortcuts={
  network:['netReview'],progress:['saving','failed'],saving:['result','failed'],verify:['fixed','still','unknown','verifyError'],
  auth:['manage'],pinEntry:['confirm'],confirm:['manage'],patternEntry:['confirm'],returned:['handoffError'],
  usb:['handoffError'],manage:['service'],loading:['mixed','readError']
};
function navigation(){
  const entries=[['home',t('الرئيسية','Home')],['device_phone',t('الجهاز','Device')],['wifi',t('الشبكة','Network')],['layers',t('المحتوى','Content')],['settings_gear',t('الإعدادات','Settings')]];
  return '<nav>'+( $('size').value==='large'?[[...entries[1]],['list',t('الوجهات','Destinations')]]:entries).map(([sym,label])=>
    '<div class="navItem"><i class="'+(sym==='device_phone'?'active':'')+'">'+icon(sym)+'</i>'+label+'</div>').join('')+'</nav>';
}
function frame(id,dark,compare,equal){
  const root=roots.includes(id);
  const [title,body]=root?[t('الجهاز','Device'),rootScreen(id,equal)]:
    assessmentBoard(id,source)||findingBoard(id,subject)||toolsBoard(id);
  const theme=dark?'dark':'light';
  const head=root?'<header><img class="word" alt="SecureX" src="../redesign-v3-2026-10-12/assets/wordmark-'+theme+'.svg"><h1>'+title+'</h1></header>':titleBar(title);
  const label=dark?'Dark':'Light';
  return '<figure class="'+theme+'"><figcaption>'+label+'<span>'+number(id)+' / '+names.length+'</span></figcaption>'+
    '<article data-page="'+id+'" class="phone '+$('size').value+'" lang="'+$('language').value+'" dir="'+t('rtl','ltr')+'">'+
    '<div class="status">10:45<span>'+icon('wifi')+icon('signal')+icon('battery')+' 93%</span></div>'+head+
    '<main tabindex="0">'+illustrate(id,body)+'</main>'+(root?navigation():'')+'</article></figure>';
}
function render(){
  const mode=$('mode').value, compare=mode!=='pair';
  $('title').textContent=titles[current];
  $('brief').innerHTML=(hints[current]||'Inspect the same screen in both themes. Use the index to choose another example.')+
    (shortcuts[current]||[]).map(id=>go(id,titles[id],'jump')).join('');
  $('boards').innerHTML=frame(current,mode==='compareDark',compare,false)+frame(current,mode!=='compare',compare,compare);
  for(const b of $('catalog').querySelectorAll('button')) b.setAttribute('aria-current',String(b.dataset.id===current));
}
function selectBoard(id){
  stack.length=0;
  hints.verify=verifyHint;
  shortcuts.verify=['fixed','still','unknown','verifyError'];
  source=roots.includes(id)?id:id==='netReview'||id==='connection'?'network':'mixed';
  subject=id==='screenLock'?'screenLock':'usb';
  current=id;
  if(id!=='mixed') $('mode').value='pair';
  render();
}
$('catalog').innerHTML=Object.entries(chapters).map(([chapter,entries])=>'<h3>'+chapter+'</h3>'+
  Object.keys(entries).map(id=>'<button data-id="'+id+'"><span>'+number(id)+'</span>'+titles[id]+'</button>').join('')).join('');
$('controls').onchange=e=>{
  if(e.target.id==='mode' && e.target.value!=='pair')selectBoard('mixed');
  else render();
};
const fallback={confirm:'pinEntry',pinEntry:'method',patternEntry:'method',method:'setup',preferences:'manage',
  disable:'preferences',recovery:'auth',appDetail:'apps',permissionDetail:'permissions',handoffError:'usb',
  returned:'review',screenLock:'review',usb:'review',fixed:'serious',unknown:'retained',service:'manage'};
document.addEventListener('click',e=>{
  if(e.target.closest('#wall,#bar,#atlasHead'))return;
  const button=e.target.closest('button');
  if(!button)return;
  if(button.dataset.id){selectBoard(button.dataset.id);return}
  let next=button.dataset.to;
  if(next==='external'){
    $('brief').textContent='Android handoff only · No external settings or protected operations are opened in this reference.';
    return;
  }
  if(next==='back'){
    next=['progress','verify','saving'].includes(current)?'running':stack.pop()||fallback[current]||source;
  } else if(!button.closest('.tabs') && next!=='returned' && next!==current) stack.push(current);
  if(next==='result'){source='mixed';stack.length=0}
  if(next==='fixed')source='serious';
  if(roots.includes(next)){source=next;stack.length=0}
  if(next==='screenLock'||next==='usb')subject=next;
  if(next==='returned' && subject==='screenLock') hints.verify='Screen lock recheck · A new saved reading is required. USB outcomes are separate examples in the index.';
  else if(next==='returned') hints.verify='Choose a USB outcome below. No scan runs in this reference.';
  if(next==='verify') {
    shortcuts.verify=subject==='screenLock'?[]:['fixed','still','unknown','verifyError'];
    hints.verify=subject==='screenLock'?'Screen lock recheck · Confirmation requires a fresh saved reading. USB examples are separate.':verifyHint;
  }
  current=next;
  $('mode').value='pair';
  render();
  $('boards').querySelector('main').focus({preventScroll:true});
});
