let playing=null,phaseTimer=null,transitionAnimation=null;
const motionQuery=window.matchMedia('(prefers-reduced-motion: reduce)');
let motionEnabled=!motionQuery.matches;
let currentId='welcome';
function stopPlaying(){if(playing)clearInterval(playing);playing=null;$('play').textContent='Play journey';}
function stopPhases(){if(phaseTimer)clearInterval(phaseTimer);phaseTimer=null;}
function setMotion(enabled){motionEnabled=enabled&&!motionQuery.matches;document.body.classList.toggle('motion-enabled',motionEnabled);document.body.classList.toggle('motion-paused',!motionEnabled);$('motion').value=motionEnabled?'on':'off';showScreen(currentId,false,false);}
function updatePhase(){const panel=document.querySelector('[data-check-kind]');if(!panel||!motionEnabled)return;const kind=panel.dataset.checkKind;state.phase=((state.phase??1)+1)%stageLabels[kind].length;panel.outerHTML=checkPanel(kind);}
function showScreen(id,focus=false,animate=true){
 id=applyContentRoute(id);
 id=inlineRoute(id);
 const meta=screens.find(s=>s.id===id);if(!meta)return;
 stopPhases();currentId=id;
 const fixture=fixtures[id];const nextState={...state,screen:id,width:Math.min(390,window.innerWidth-30),phase:1};
 if(fixture)Object.assign(nextState,fixture,{screen:id});
 $('stage').innerHTML=renderPhone(nextState);
 if(transitionAnimation)transitionAnimation.cancel();
 if(motionEnabled&&animate){const main=$('stage').querySelector('.phone-main');transitionAnimation=main.animate([{opacity:0,transform:`translateX(${state.lang==='ar'?-12:12}px)`},{opacity:1,transform:'translateX(0)'}],{duration:230,easing:'cubic-bezier(.2,0,0,1)'});}
 $('screen').value=id;$('step-number').textContent=`${String(meta.number).padStart(2,'0')} / ${screens.length} · ${CHAPTERS[meta.chapter][0]}`;
 $('screen-title').textContent=meta.en;$('screen-purpose').textContent=meta.purpose;$('screen-change').textContent=meta.change;$('screen-limit').textContent=meta.limit;
 $('previous').disabled=meta.number===1;$('next').disabled=meta.number===screens.length;
 $('png-link').href=`screens/${state.lang}-${state.theme}/${String(meta.number).padStart(2,'0')}-${id}.png`;
 $('motion-status').textContent=motionQuery.matches?'System reduced motion: animations disabled.':motionEnabled?'Motion preview on. Check stages are timed design fixtures, not real progress.':'Motion paused. All states and actions remain readable.';
 document.querySelectorAll('[data-chapter]').forEach(b=>b.classList.toggle('active',Number(b.dataset.chapter)===meta.chapter));
 if(motionEnabled&&$('stage').querySelector('[data-check-kind]'))phaseTimer=setInterval(updatePhase,1600);
 if(focus)$('stage').scrollIntoView({behavior:motionEnabled?'smooth':'auto',block:'start'});
 if(id==='delete-confirm'||id==='delete-urls'){
  const dialog=$('stage').querySelector('[role="dialog"]');dialog?.querySelector('button')?.focus({preventScroll:true});
 }
}
function step(delta){const i=screens.findIndex(s=>s.id===currentId);showScreen(screens[Math.max(0,Math.min(screens.length-1,i+delta))].id);}
function renderChapterLinks(){
 $('chapter-cards').innerHTML=CHAPTERS.map((c,i)=>{const items=screens.filter(s=>s.chapter===i),parts=Math.ceil(items.length/3);return `<article class="chapter-card"><span class="eyebrow">CHAPTER ${String(i+1).padStart(2,'0')} · ${items.length} SCREENS</span><h3>${esc(c[0])}</h3><p>${esc(c[3])}</p><button ${go(c[2])}>Explore chapter</button><div class="board-list" style="margin-top:12px">${Array.from({length:parts},(_,p)=>`<a href="boards/${state.lang}-${state.theme}/${String(i+1).padStart(2,'0')}-${String(p+1).padStart(2,'0')}-journey.png">Image board ${p+1} / ${parts}</a>`).join('')}</div><details class="screen-list"><summary>Choose a screen</summary>${items.map(s=>`<button ${go(s.id)}>${s.number}. ${esc(s.en)}</button>`).join('')}</details></article>`;}).join('');
 $('gallery-link').href=`gallery-${state.lang}-${state.theme}.html`;
}
$('chapter-nav').innerHTML=CHAPTERS.map((c,i)=>`<button data-chapter="${i}" ${go(c[2])}><span>${String(i+1).padStart(2,'0')}</span><span>${esc(c[0])}</span></button>`).join('');
$('screen').innerHTML=screens.map(s=>`<option value="${s.id}">${String(s.number).padStart(2,'0')} · ${esc(s.en)}</option>`).join('');
$('source-links').innerHTML=ASSETS.researchSources.map(s=>`<a href="${esc(s.url)}" target="_blank" rel="noopener noreferrer">${s.id} · ${esc(s.title)}</a>`).join('');
const additionalSources=[['Android cross-app permission authority','https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPermissionGrantState(android.content.ComponentName,%20java.lang.String,%20java.lang.String,%20int)'],['Android app-info Settings route','https://developer.android.com/reference/android/provider/Settings#ACTION_APPLICATION_DETAILS_SETTINGS']];
$('source-links').innerHTML+=additionalSources.map(([t,u])=>`<a href="${u}" target="_blank" rel="noopener noreferrer">${t}</a>`).join('');
document.addEventListener('click',e=>{
 const handoff=e.target.closest('[data-handoff]');
 if(handoff){stopPlaying();state.externalTarget='app';state.app=handoff.dataset.app||state.app;state.cluster=handoff.dataset.cluster||state.cluster;state.returnKind=handoff.dataset.handoff;showScreen(handoff.dataset.handoff==='permission'?'system-handoff':'return-recheck');return;}
 const target=e.target.closest('[data-go]');
 if(target){stopPlaying();for(const key of ['cluster','app','access','finding','delete'])if(target.dataset[key])state[key==='delete'?'deleteKind':key]=target.dataset[key];
  let dest=target.dataset.go;if(target.dataset.observationApp)state.app=target.dataset.observationApp;
  if(dest==='lock-finding'&&!target.dataset.finding)state.finding='lock';
  if(['language','appearance'].includes(dest)&&!['language','appearance'].includes(currentId))state.preferenceOrigin=currentId;
  if(currentId==='preference-saving'&&dest==='settings'&&state.preferenceOrigin)dest=state.preferenceOrigin;
  if(dest==='camera-apps'&&!target.dataset.cluster&&currentId!=='return-recheck')state.cluster='camera';
  if(currentId==='url-input'&&dest==='url-check'){const v=$('stage').querySelector('input')?.value||'';if(!/^(https?:\/\/)?[^\s/.]+(?:\.[^\s/]+)+/i.test(v))dest='url-invalid';}
  if(currentId==='message-input'&&dest==='message-check'&&!$('stage').querySelector('textarea')?.value.trim())dest='message-empty';
  if(dest==='return-recheck'&&currentId==='lock-finding')state.returnKind='device';
  if(dest==='return-recheck'&&currentId==='system-handoff')state.returnKind='permission';
  if(dest==='url-input'||dest==='message-input')state.resultOrigin=dest;
  if(dest==='url-evidence')state.evidenceOrigin=currentId;
  if(currentId==='url-evidence'&&dest==='url-result'&&state.evidenceOrigin==='message-link')dest='message-link';
  showScreen(dest);return;
 }
 if(e.target.closest('[data-other-categories]')){state.otherCategories=!state.otherCategories;showScreen('permissions');return;}
 const input=e.target.closest('[data-input]');if(input){const field=$('stage').querySelector('.field');if(input.dataset.input==='clear')field.value='';else{field.value=currentId==='url-input'?'https://support.example.com/confirm':L('راجع طلب التسليم عبر التطبيق الرسمي.','Review the delivery in the official app.');$('motion-status').textContent='Illustrative paste only; this preview never reads your clipboard.';}field.focus();return;}
 const lang=e.target.closest('[data-language]');if(lang){state.lang=lang.dataset.language;$('language').value=state.lang;showScreen(currentId);renderChapterLinks();return;}
 const appearance=e.target.closest('[data-appearance]');if(appearance){state.appearance=appearance.dataset.appearance;state.theme=state.appearance==='system'?(window.matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light'):state.appearance;$('theme').value=state.theme;showScreen('appearance');renderChapterLinks();return;}
 const toggle=e.target.closest('[data-history]');if(toggle){const enabled=toggle.getAttribute('aria-checked')!=='true';state.historyDemo=enabled;toggle.setAttribute('aria-checked',String(enabled));toggle.querySelector('.switch').classList.toggle('on',enabled);toggle.querySelector('small').textContent=enabled?L('اختيار توضيحي • لم يُحفظ شيء','Demo choice • nothing saved'):L('متوقف افتراضيًا','Off by default');const history=$('stage').querySelector('[data-go="history-empty"]');if(history)history.dataset.go=enabled?'history':'history-empty';}
});
$('previous').addEventListener('click',()=>{stopPlaying();step(-1);});$('next').addEventListener('click',()=>{stopPlaying();step(1);});
$('screen').addEventListener('change',e=>{stopPlaying();state={...exportDefaults,lang:state.lang,theme:state.theme};showScreen(e.target.value);});
$('language').addEventListener('change',e=>{state.lang=e.target.value;showScreen(currentId);renderChapterLinks();});
$('theme').addEventListener('change',e=>{state.theme=e.target.value;showScreen(currentId);renderChapterLinks();});
$('motion').addEventListener('change',e=>setMotion(e.target.value==='on'));
$('play').addEventListener('click',()=>{if(playing){stopPlaying();return;}$('play').textContent='Pause journey';playing=setInterval(()=>{if(currentId===screens.at(-1).id){stopPlaying();return;}step(1);},5200);});
document.addEventListener('keydown',e=>{
 const dialog=$('stage').querySelector('[role="dialog"]');if(dialog&&e.key==='Tab'){const focusable=[...dialog.querySelectorAll('button:not([disabled]),a[href]')],first=focusable[0],last=focusable.at(-1);if(e.shiftKey&&document.activeElement===first){e.preventDefault();last.focus();}else if(!e.shiftKey&&document.activeElement===last){e.preventDefault();first.focus();}return;}
 if(e.key==='Escape'&&dialog){showScreen('data-controls');return;}
 if(['INPUT','SELECT','TEXTAREA','BUTTON','SUMMARY'].includes(e.target.tagName))return;
 if(e.key==='ArrowRight'){stopPlaying();step(1);}if(e.key==='ArrowLeft'){stopPlaying();step(-1);}
});
motionQuery.addEventListener('change',()=>setMotion(!motionQuery.matches));
document.addEventListener('visibilitychange',()=>{if(document.hidden){stopPlaying();stopPhases();}else showScreen(currentId,false,false);});
const query=new URLSearchParams(location.search);if(['ar','en'].includes(query.get('lang')))state.lang=query.get('lang');if(['light','dark'].includes(query.get('theme')))state.theme=query.get('theme');if(query.get('motion')==='off')motionEnabled=false;
$('language').value=state.lang;$('theme').value=state.theme;$('motion').value=motionEnabled?'on':'off';document.body.classList.toggle('motion-enabled',motionEnabled);document.body.classList.toggle('motion-paused',!motionEnabled);
renderChapterLinks();showScreen(screens.some(s=>s.id===query.get('screen'))?query.get('screen'):'welcome');
