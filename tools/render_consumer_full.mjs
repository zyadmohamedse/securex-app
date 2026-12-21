import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve('new designs/consumer-journey-full-2026-10-20');
// Only our previous numbered PNG exports are replaced; references/assets are never removed.
for(const area of ['screens','boards']){
 const folder=path.resolve(base,area);
 if(!folder.startsWith(base+path.sep))throw Error('Export path left the concept folder');
 if(fs.existsSync(folder))for(const file of fs.readdirSync(folder,{recursive:true})){
  const target=path.resolve(folder,String(file));
  if(!target.startsWith(folder+path.sep))throw Error('PNG path left the export folder');
  if(/^\d+-.*\.png$/.test(path.basename(target))&&fs.statSync(target).isFile())fs.unlinkSync(target);
 }
}
const context=await chromium.launchPersistentContext(path.resolve('output/full-journey-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu'],viewport:{width:1400,height:1100},deviceScaleFactor:2});
const page=await context.newPage();
const evidence={date:'2026-10-21',scope:'Visual proposal only; no Android source modified',checks:[],themeParity:[],stress:[],interactions:[],motion:[],httpRequests:[],errors:[],boards:[]};
page.on('pageerror',e=>evidence.errors.push(e.message));
await page.route(/^https?:/,r=>{evidence.httpRequests.push(r.request().url());return r.abort();});
const load=async()=>{await page.goto(pathToFileURL(path.join(base,'index.html')).href);await page.evaluate(()=>{stopPlaying();stopPhases();});await settle();};
const settle=async()=>page.evaluate(async()=>{await document.fonts.ready;await Promise.all([...document.images].map(i=>i.decode().catch(()=>{})));});
const snapshot=async(id,lang,theme,width=390,height=844,font=1)=>{
 await page.evaluate(({id,lang,theme,width,height,font})=>{stopPhases();document.body.className='render-stage export-mode';document.body.innerHTML='<div id="stage">'+renderPhone(screenState(id,{lang,theme,width,height,font}))+'</div>';},{id,lang,theme,width,height,font});
 await settle();
 return await page.evaluate(()=>{
  const p=document.querySelector('.phone'),main=p.querySelector('.phone-main'),pr=p.getBoundingClientRect();
  const rect=e=>{const r=e.getBoundingClientRect();return [r.x-pr.x,r.y-pr.y,r.width,r.height].map(n=>Math.round(n*100)/100);};
  const geometry=[...p.querySelectorAll('.masthead,.wordmark,.card,.row,.btn,.bottom-nav,.nav-indicator,.page-lead,.art-scene,.check-panel')].map(e=>[e.className,rect(e)]);
  const clipping=[...p.querySelectorAll('h1,h2,h3,p,button,.host,.context-title,.copy strong,.phase')].filter(e=>e.clientWidth>0&&e.scrollWidth>e.clientWidth+1).map(e=>({class:e.className,text:e.textContent.slice(0,60)}));
  const controls=[...p.querySelectorAll('button')].filter(e=>!e.disabled&&e.getClientRects().length&&!e.textContent.trim()&&!e.getAttribute('aria-label')).map(e=>e.outerHTML.slice(0,120));
  const nav=[...p.querySelectorAll('.nav-item')].map(e=>({label:e.textContent.trim(),selected:e.hasAttribute('aria-current'),indicator:rect(e.querySelector('.nav-indicator')),radius:getComputedStyle(e.querySelector('.nav-indicator')).borderRadius}));
  const primary=p.querySelector('.btn:not(.secondary):not(.quiet)'),pb=primary?.getBoundingClientRect(),mb=main.getBoundingClientRect();
  return {geometry,clipping,horizontalOverflow:main.scrollWidth>main.clientWidth+1,contentHeight:main.scrollHeight,viewportHeight:main.clientHeight,scrollNeeded:main.scrollHeight>main.clientHeight+2,primaryFirstViewport:pb?pb.bottom<=mb.bottom:null,logo:rect(p.querySelector('.wordmark')),nav,unlabeledControls:controls,literalMarkupVisible:/<br>|<span/.test(p.textContent),packageIdVisible:/com\.facebook\.katana|org\.thoughtcrime|com\.whatsapp/.test(p.textContent),brokenImages:[...p.querySelectorAll('img')].filter(i=>!i.complete||!i.naturalWidth).length,hostLTR:[...p.querySelectorAll('.host')].every(e=>getComputedStyle(e).direction==='ltr'),switches:[...p.querySelectorAll('[role="switch"]')].map(e=>({label:e.textContent.trim(),state:e.getAttribute('aria-checked')}))};
 });
};
try{
 await load();
 const meta=await page.evaluate(()=>({screens:screens.map(s=>({...s})),chapters:CHAPTERS}));
 fs.writeFileSync(path.join(base,'screen-manifest.json'),JSON.stringify(meta,null,2));
 console.log('Exporting '+meta.screens.length+' screens × four locale/theme variants.');
 for(const lang of ['ar','en'])for(const item of meta.screens){
  let light;
  for(const theme of ['light','dark']){
   const data=await snapshot(item.id,lang,theme);
   if(theme==='light')light=data.geometry;else evidence.themeParity.push({id:item.id,lang,identical:JSON.stringify(light)===JSON.stringify(data.geometry)});
   evidence.checks.push({id:item.id,lang,theme,...data});
   const folder=path.join(base,'screens',`${lang}-${theme}`);fs.mkdirSync(folder,{recursive:true});
   const filename=`${String(item.number).padStart(2,'0')}-${item.id}.png`;
   await page.locator('.phone').screenshot({path:path.join(folder,filename)});
   if(data.scrollNeeded){await page.locator('.phone-main').evaluate(e=>e.scrollTop=e.scrollHeight);await page.locator('.phone').screenshot({path:path.join(folder,filename.replace('.png','-bottom.png'))});}
  }
 }
 console.log('Screen exports complete. Building small numbered boards.');
 for(const lang of ['ar','en'])for(const theme of ['light','dark'])for(let chapter=0;chapter<meta.chapters.length;chapter++){
  const items=meta.screens.filter(s=>s.chapter===chapter);
  for(let offset=0;offset<items.length;offset+=3){
   const group=items.slice(offset,offset+3),folder=path.join(base,'boards',`${lang}-${theme}`);fs.mkdirSync(folder,{recursive:true});
   await page.setViewportSize({width:60+group.length*390+(group.length-1)*20,height:1300});
   await page.evaluate(({group,chapter,lang,theme})=>{
    document.body.className='board-body export-mode';
    document.body.innerHTML=`<div class="eyebrow">SECUREX / FULL JOURNEY / VISUAL PROPOSAL</div><h1 class="board-title">${CHAPTERS[chapter][0]}</h1><p class="board-subtitle">Chapter ${chapter+1} · ${lang.toUpperCase()} / ${theme} · Primary flow and alternate states</p><div class="board-grid" style="grid-template-columns:repeat(${group.length},390px)">${group.map(s=>`<section class="board-cell"><div class="board-label"><span class="board-number">${s.number}</span><strong>${esc(lang==='ar'?s.ar:s.en)}</strong></div>${renderPhone(screenState(s.id,{lang,theme}))}<p class="board-caption">${esc(s.change)}</p></section>`).join('')}</div><footer class="board-footer"><span>Synthetic observations and system views • No real permission change or scan</span><span>Motion available in the HTML walkthrough</span></footer>`;
    window.scrollTo(0,0);
   },{group,chapter,lang,theme});
   await settle();
   const filename=`${String(chapter+1).padStart(2,'0')}-${String(offset/3+1).padStart(2,'0')}-journey.png`;
   await page.screenshot({path:path.join(folder,filename),fullPage:true});evidence.boards.push({chapter,lang,theme,filename,ids:group.map(s=>s.id)});
  }
 }
 // A compact image index: real PNGs, so browsing cannot alter the synthetic state.
 const css=['journey.css','motion.css','flat.css','native.css','native-density.css','native-polish.css','freestanding-scan.css','final-polish.css'].map(n=>fs.readFileSync(path.join(base,'src',n),'utf8')).join('\n');
 for(const lang of ['ar','en'])for(const theme of ['light','dark']){
  const html=`<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX image atlas — ${lang} ${theme}</title><style>${css}</style><main class="full-gallery"><div class="thumb-top"><a href="index.html?lang=${lang}&theme=${theme}">Open motion walkthrough</a><a href="full-journey-images.zip">Download PNG package</a>${['ar-light','ar-dark','en-light','en-dark'].map(v=>`<a href="gallery-${v}.html">${v}</a>`).join('')}</div><h1>Every page, one visual journey.</h1><p>${meta.screens.length} numbered designs · ${lang.toUpperCase()} / ${theme} · Synthetic examples, no Android actions. Bottom images are linked where a screen scrolls.</p><div class="thumb-grid">${meta.screens.map(s=>{const filename=`${String(s.number).padStart(2,'0')}-${s.id}`,src=`screens/${lang}-${theme}/${filename}.png`,bottom=src.replace('.png','-bottom.png');return `<article class="thumb"><a href="index.html?screen=${s.id}&lang=${lang}&theme=${theme}"><img loading="lazy" src="${src}" width="390" height="844" alt="${s.en}"></a><strong>${s.number}. ${s.en}</strong><small>${s.ar}</small><p><a href="${src}">Full-size PNG</a>${fs.existsSync(path.join(base,bottom))?` · <a href="${bottom}">Scrolled bottom</a>`:''}</p></article>`;}).join('')}</div></main></html>`;
  fs.writeFileSync(path.join(base,`gallery-${lang}-${theme}.html`),html);
 }
 console.log('Checking recovery layouts, links, motion and interactions.');
 // Stress coverage: main tasks and consent/recovery at narrow, large type and landscape.
 for(const lang of ['ar','en'])for(const [width,height,font,label] of [[320,844,1,'narrow'],[390,844,1.8,'large-text'],[844,390,1,'landscape']])for(const id of ['home','device','permissions','camera-apps','network-check','network','url-result','qr-request','message-result','data-controls','delete-confirm','language','startup-error','app-lock','app-lock-pattern','app-lock-apps','app-lock-biometric','app-lock-retry']){
  const data=await snapshot(id,lang,'light',width,height,font);evidence.stress.push({id,lang,label,width,height,font,...data});
 }
 await page.setViewportSize({width:1400,height:1100});await load();
 const check=async(name,fn)=>{try{await fn();evidence.interactions.push({name,passed:true});}catch(error){evidence.interactions.push({name,passed:false,error:error.message});}};
 await check('App row Manage skips the optional detail and reaches the OS boundary',async()=>{
  await page.evaluate(()=>{state={...exportDefaults};showScreen('permissions');});await page.locator('#stage [data-group="camera"] [data-app="facebook"][data-handoff]').click();
  if(await page.evaluate(()=>currentId)!=='system-handoff')throw Error('Wrong route');
  if((await page.locator('#stage').textContent()).includes('com.facebook'))throw Error('Package exposed');
 });
 await check('Return preserves chosen app/category and does not claim revocation',async()=>{
  await page.evaluate(()=>{state={...exportDefaults,app:'signal',cluster:'mic'};showScreen('system-handoff');});await page.locator('#stage [data-go="permissions"]').first().click();
  const data=await page.evaluate(()=>({app:state.app,cluster:state.cluster,text:$('stage').textContent}));if(data.app!=='signal'||data.cluster!=='mic'||!data.text.includes('Signal'))throw Error('Selection lost');
 });
 await check('Permission categories expand without navigation',async()=>{await page.evaluate(()=>{state={...exportDefaults};showScreen('permissions');});await page.locator('#stage [data-group="mic"]>summary').click();if(await page.evaluate(()=>currentId)!=='permissions'||!await page.locator('#stage [data-group="mic"]').evaluate(e=>e.open))throw Error('Category created a page');});
 await check('Network explanation stays on the connection page',async()=>{await page.evaluate(()=>showScreen('network'));await page.locator('#stage .flat-fold').first().locator('summary').click();if(await page.evaluate(()=>currentId)!=='network')throw Error('Extra page required');});
 await check('Application facts expand within Device',async()=>{await page.evaluate(()=>showScreen('device-apps-open'));if(!await page.locator('#stage .flat-fold[open]').count())throw Error('Missing expanded facts');});
 await check('Other categories include honest empty observations',async()=>{await page.evaluate(()=>{state={...exportDefaults};showScreen('permissions');});await page.locator('#stage .access-groups>.flat-fold>summary').click();await page.locator('#stage [data-group="calendar"]>summary').click();if(await page.locator('#stage [data-group="calendar"] .app-manage-row').count())throw Error('Invented membership');});
 await check('Fifth tab is Settings and merges review actions',async()=>{await page.evaluate(()=>showScreen('home'));await page.locator('#stage .nav-item').last().click();if(await page.evaluate(()=>currentId)!=='settings'||!await page.locator('#stage .review-block').count())throw Error('Settings/action merge missing');});
 await check('Appearance changes directly in Settings',async()=>{await page.evaluate(()=>showScreen('settings'));await page.locator('#stage [data-theme-inline="dark"]').click();if(await page.evaluate(()=>currentId)!=='settings'||!await page.locator('#stage .phone.dark').count())throw Error('Extra appearance page');});
 await check('Language changes with a styled control directly in Settings',async()=>{await page.locator('#stage [data-native-locale="en"]').click();if(await page.evaluate(()=>currentId)!=='settings'||!await page.locator('#stage .phone[lang="en"]').count())throw Error('Extra language page');if(await page.locator('#stage select').count())throw Error('Browser-style dropdown remains');});
 await check('Direct theme changes preserve expanded Settings sections',async()=>{await page.evaluate(()=>showScreen('settings-privacy-open'));const before=await page.locator('#stage details[open]').count();await page.locator('#stage [data-theme-inline="light"]').click();if(before!==await page.locator('#stage details[open]').count())throw Error('Disclosure state lost');});
 await check('Device lock action points at lock settings rather than an example app',async()=>{await page.evaluate(()=>showScreen('device'));await page.locator('#stage .flat-fold').first().locator('summary').first().click();await page.locator('#stage [data-system-target="lock"]').first().click();const copy=await page.locator('#stage').textContent();if(copy.includes('Facebook')||!(/Screen lock|قفل الشاشة/.test(copy)))throw Error('Wrong system destination');});
 await check('Device categories start collapsed and App access has a matching card',async()=>{await page.evaluate(()=>{state={...exportDefaults};showScreen('device');});if(await page.locator('#stage .phone-main>.flat-fold[open]').count())throw Error('Default expanded category');const box=await page.locator('#stage .device-category-link').evaluate(e=>({border:getComputedStyle(e).borderTopWidth,bg:getComputedStyle(e).backgroundColor}));if(box.border!=='1px'||box.bg==='rgba(0, 0, 0, 0)')throw Error('Missing access card surface');});
 await check('Page titles are larger and aligned to locale',async()=>{for(const lang of ['ar','en']){await page.evaluate(lang=>{state.lang=lang;showScreen('device');},lang);const style=await page.locator('#stage .native-context-title').evaluate(e=>({align:getComputedStyle(e).textAlign,size:parseFloat(getComputedStyle(e).fontSize)}));if(style.align!==(lang==='ar'?'right':'left')||style.size<18)throw Error('Wrong title alignment or size');}});
 await check('Home integrates all quick tools and four visual area states',async()=>{await page.evaluate(()=>showScreen('home'));if(await page.locator('#stage .area-card').count()!==4||await page.locator('#stage .tool-launcher').count()!==3)throw Error('Overview incomplete');if(await page.locator('#stage .phone-main>h1,#stage .phone-main>.page-lead h1').count())throw Error('Document-like heading remains');});
 await check('Positive appearance stays scoped to assessed Device checks',async()=>{await page.evaluate(()=>showScreen('home-checks-clear'));if(await page.locator('#stage .area-card.positive').count()!==1)throw Error('Positive state not scoped');const text=await page.locator('#stage .area-card.positive').textContent();if(!/Assessed checks only|الفحوص المقيمة فقط/.test(text))throw Error('Scope hidden');});
 await check('Logo and Skip occupy opposite ends in both locales',async()=>{for(const lang of ['ar','en']){await page.evaluate(lang=>{state.lang=lang;showScreen('welcome');},lang);const ok=await page.evaluate(lang=>{const logo=$('stage').querySelector('.wordmark').getBoundingClientRect(),skip=$('stage').querySelector('.native-skip').getBoundingClientRect();return skip.height>=48&&(lang==='ar'?skip.x>logo.right+30:logo.x>skip.right+30);},lang);if(!ok)throw Error('Skip/wordmark positions incorrect');}});
 await check('English title is left-aligned and wordmark is on the right',async()=>{await page.evaluate(()=>{state.lang='en';showScreen('settings');});const ok=await page.evaluate(()=>{const logo=$('stage').querySelector('.wordmark').getBoundingClientRect(),title=$('stage').querySelector('.native-context-title').getBoundingClientRect();return title.x<logo.x&&getComputedStyle($('stage').querySelector('.native-context-title')).textAlign==='left';});if(!ok)throw Error('English header did not swap');});
 await check('Arabic uses bundled Almarai while English retains Plex',async()=>{await page.evaluate(()=>{state.lang='ar';showScreen('home');});await page.evaluate(()=>document.fonts.ready);if(!await page.evaluate(()=>document.fonts.check('14px Almarai','العربية')))throw Error('Almarai unavailable');await page.evaluate(()=>{state.lang='en';showScreen('home');});if(!await page.evaluate(()=>getComputedStyle($('stage').querySelector('.phone')).fontFamily.startsWith('Plex')))throw Error('English font changed');});
 await check('Health and URL deletion scopes are different',async()=>{await page.evaluate(()=>showScreen('data-controls'));if(await page.locator('#stage [data-delete="health"]').count()!==1||await page.locator('#stage [data-delete="urls"]').count()!==1)throw Error('Deletion scope wiring');});
 await check('Empty link gives an inline error in the same workspace',async()=>{await page.evaluate(()=>showScreen('url-input'));await page.locator('#stage [data-workspace-action="clear"]').click();await page.locator('#stage [data-workspace-action="check"]').click();if(await page.evaluate(()=>currentId)!=='content'||await page.evaluate(()=>state.contentStage)!=='invalid')throw Error('Inline input error missing');});
 await check('QR permission decline keeps paste on the same surface',async()=>{await page.evaluate(()=>showScreen('camera-rationale'));await page.locator('#stage [data-workspace-action="camera-request"]').click();await page.locator('#stage [data-workspace-action="camera-deny"]').click();if(await page.evaluate(()=>currentId)!=='content'||!await page.locator('#stage [data-workspace-action="paste-link"]').count())throw Error('In-place Camera recovery missing');});
 await check('Link progress and result stay in Content',async()=>{await page.evaluate(()=>showScreen('url-input'));await page.locator('#stage [data-workspace-action="check"]').click();if(await page.evaluate(()=>currentId)!=='content')throw Error('Progress opened another page');await page.locator('#stage [data-workspace-action="show-result"]').click();if(await page.evaluate(()=>currentId)!=='content'||!await page.locator('#stage .host').count())throw Error('Result opened another page');});
 await check('Content tool tabs switch in place',async()=>{await page.locator('#stage [data-content-mode="message"]').click();if(await page.evaluate(()=>currentId)!=='content'||!await page.locator('#stage textarea').count())throw Error('Tool tab opened a new page');});
 await check('Scan action has no enclosing card surface',async()=>{await page.evaluate(()=>showScreen('home'));const ok=await page.locator('#stage .scan-hub').evaluate(e=>getComputedStyle(e).borderTopWidth==='0px'&&getComputedStyle(e).backgroundColor==='rgba(0, 0, 0, 0)');if(!ok)throw Error('Scan still boxed in');});
 await check('Shared scan controls cover Device, Network and Content without changing destinations',async()=>{for(const id of ['device','network','content']){await page.evaluate(id=>showScreen(id),id);const scan=page.locator('#stage .scan-action').first();if(!await scan.count()||!await scan.locator('svg').count())throw Error('Missing scan control on '+id);}});
 await check('App Lock is reachable, methods update inline and app choices are labeled',async()=>{await page.evaluate(()=>{state.lockStage='setup';state.lockMethod='pin';showScreen('device');});await page.locator('#stage [data-go="app-lock"]').click();await page.locator('#stage [data-lock-method="pattern"]').click();if(!await page.locator('#stage .pattern-preview').count())throw Error('Pattern missing');await page.locator('#stage [data-lock-stage="confirm"]').click();await page.locator('#stage [data-lock-stage="apps"]').click();const app=page.locator('#stage .lock-app-choice').last();await app.click();if(await app.getAttribute('aria-checked')!=='true')throw Error('Choice state missing');await page.locator('#stage [data-lock-stage="capability"]').click();if(!await page.locator('#stage .lock-preview-banner').count())throw Error('Preview disclosure missing');});
 await check('App Lock does not collect a credential or imply an actual biometric prompt',async()=>{for(const id of ['app-lock-pin','app-lock-pattern','app-lock-biometric','app-lock-retry','app-lock-recovery']){await page.evaluate(id=>showScreen(id),id);if(await page.locator('#stage input,#stage textarea').count())throw Error('Credential input present');if(!await page.locator('#stage .lock-preview-banner').count())throw Error('Disclosure missing');}});
 await check('Consent switch has a name and state in Settings',async()=>{await page.evaluate(()=>showScreen('settings-privacy-open'));const toggle=page.locator('#stage [role="switch"]');if(!await toggle.textContent())throw Error('Unlabeled consent');await toggle.click();if(await toggle.getAttribute('aria-checked')!=='true')throw Error('State not updated');});
 await check('Language and theme keep a reachable screen',async()=>{await page.selectOption('#language','en');await page.selectOption('#theme','dark');if(await page.locator('#stage .phone[lang="en"].dark').count()!==1)throw Error('Variant missing');});
 await check('Page transitions use a short cancellable animation',async()=>{await page.evaluate(()=>{setMotion(true);showScreen('home');showScreen('device');});const timing=await page.evaluate(()=>transitionAnimation?.effect.getTiming());if(timing?.duration!==230)throw Error('Transition missing');});
 for(const id of ['welcome','access-intro','network-check','checking','url-check']){
  await page.evaluate(id=>{setMotion(true);showScreen(id);},id);await page.waitForTimeout(100);
  evidence.motion.push({id,animations:await page.evaluate(()=>document.getAnimations().map(a=>({name:a.animationName||'page-transition',duration:a.effect.getTiming().duration,playState:a.playState})))});
 }
 await check('Check stages visibly change only in the motion fixture',async()=>{await page.evaluate(()=>showScreen('network-check'));const before=await page.locator('#stage .phase.active').textContent();await page.waitForTimeout(1800);const after=await page.locator('#stage .phase.active').textContent();if(before===after)throw Error('No stage change');});
 await page.emulateMedia({reducedMotion:'reduce'});
 await check('System reduced motion stops ornamental and progress animation',async()=>{await page.evaluate(()=>{setMotion(true);showScreen('network-check');});await page.waitForTimeout(100);const running=await page.evaluate(()=>document.getAnimations().filter(a=>a.playState==='running').length);if(running)throw Error('Still animating');});
 await page.emulateMedia({reducedMotion:'no-preference'});
 for(const width of [360,768,1400]){await page.setViewportSize({width,height:1000});await page.evaluate(()=>showScreen('home'));evidence.interactions.push({name:`Viewer ${width}px has no horizontal page overflow`,passed:await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1)});}
 const bad=evidence.checks.filter(x=>x.horizontalOverflow||x.clipping.length||x.brokenImages||x.packageIdVisible||x.literalMarkupVisible||x.unlabeledControls.length||!x.hostLTR);
 const stressBad=evidence.stress.filter(x=>x.horizontalOverflow||x.clipping.length);
 evidence.summary={designs:meta.screens.length,variantPNGs:evidence.checks.length,boards:evidence.boards.length,themePairs:evidence.themeParity.length,themeFailures:evidence.themeParity.filter(x=>!x.identical).length,baseFailures:bad.length,stressCases:evidence.stress.length,stressFailures:stressBad.length,interactionChecks:evidence.interactions.length,interactionFailures:evidence.interactions.filter(x=>!x.passed).length,httpRequests:evidence.httpRequests.length,pageErrors:evidence.errors.length};
 fs.writeFileSync(path.join(base,'verification.json'),JSON.stringify(evidence,null,2));
 console.log(JSON.stringify(evidence.summary));
 if(bad.length||stressBad.length||evidence.summary.themeFailures||evidence.summary.interactionFailures||evidence.errors.length){console.log(JSON.stringify({base:bad.map(x=>({id:x.id,lang:x.lang,theme:x.theme,clipping:x.clipping,unlabeled:x.unlabeledControls})),stress:stressBad.map(x=>({id:x.id,lang:x.lang,label:x.label,clipping:x.clipping})),interactions:evidence.interactions.filter(x=>!x.passed),errors:evidence.errors}));process.exitCode=1;}
}finally{await context.close();}
