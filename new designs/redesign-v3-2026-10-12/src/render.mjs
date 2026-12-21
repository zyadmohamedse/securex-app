import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath,pathToFileURL} from 'node:url';
import {createRequire} from 'node:module';
const require=createRequire(import.meta.url);
const bundle=require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules';
const {chromium}=require(path.join(bundle,'playwright'));
const base=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const work=path.resolve(base,'../../output/design-reference-browser');
const context=await chromium.launchPersistentContext(work,{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu'],viewport:{width:1800,height:1200},deviceScaleFactor:2});
const page=await context.newPage();
await page.route(/^https?:/,route=>route.abort());
await page.goto(pathToFileURL(path.join(base,'reference.html')).href);
await page.evaluate(()=>document.fonts.ready);
const ids=await page.evaluate(()=>SCREEN_IDS);
const evidence={frame:{width:390,height:844,scale:2},screens:ids,checks:[],themeParity:[],navigation:[],stress:[],notes:['Browser references, not Compose/device/TalkBack validation.','No HTTP/HTTPS request is allowed by the renderer.','Fixtures do not perform actual scans or OS actions.']};
const rootIds=['home','device','network','content','actions'];
const snapshot=async(screen,lang,theme,width=390,height=844,font=1)=>{
await page.evaluate(state=>{document.getElementById('stage').innerHTML=renderPhone(state)}, {screen,lang,theme,width,height,font});
await page.evaluate(()=>document.fonts.ready);
return await page.evaluate(()=>{
const p=document.querySelector('.phone'),pr=p.getBoundingClientRect(),header=p.querySelector('.header'),logo=p.querySelector('.logo'),main=p.querySelector('.main');
const box=e=>{const r=e.getBoundingClientRect();return {x:r.x-pr.x,y:r.y-pr.y,w:r.width,h:r.height}};
const geometry=[...p.querySelectorAll('.header,.logo,.context,.card,.row,.button,.fact,.quick,.metric,.nav,.nav-pill,.nav-label,.utility,.field,.disclosure')].map(e=>({class:e.className,box:box(e)}));
const overflow=[...p.querySelectorAll('h1,h2,h3,p,button,.field-label,.support,.badge,.nav-label,.host')].filter(e=>e.scrollWidth>e.clientWidth+1&&e.clientWidth>0).map(e=>({class:e.className,text:e.textContent.slice(0,80)}));
const primary=p.querySelector('.button.primary');
const pb=primary?.getBoundingClientRect(),mb=main.getBoundingClientRect();
return {geometry,logo:box(logo),header:box(header),main:box(main),horizontalOverflow:overflow,rootOverflow:main.scrollWidth>main.clientWidth+1,primaryFirstViewport:pb?pb.bottom<=mb.bottom:null,contentHeight:main.scrollHeight,viewportHeight:main.clientHeight,nav:[...p.querySelectorAll('.nav-button')].map(e=>({selected:e.hasAttribute('aria-current'),pill:box(e.querySelector('.nav-pill')),radius:getComputedStyle(e.querySelector('.nav-pill')).borderRadius,label:e.textContent.trim()}))};
});};
try{
for(const lang of ['ar','en']){
 for(const screen of ids){
  let light=null;
  for(const theme of ['light','dark']){
   const data=await snapshot(screen,lang,theme);
   if(theme==='light')light=data;
   else evidence.themeParity.push({screen,lang,identical:JSON.stringify(light.geometry)===JSON.stringify(data.geometry)});
   const folder=path.join(base,'screens',`${lang}-${theme}`);fs.mkdirSync(folder,{recursive:true});
   await page.locator('.phone').screenshot({path:path.join(folder,screen+'.png')});
   if(data.contentHeight>data.viewportHeight+2){await page.locator('.main').evaluate(e=>e.scrollTop=e.scrollHeight);await page.locator('.phone').screenshot({path:path.join(folder,screen+'-bottom.png')});}
   evidence.checks.push({screen,lang,theme,...data});
   if(rootIds.includes(screen))evidence.navigation.push({screen,lang,theme,pills:data.nav});
  }
 }
}
const stressIds=['home','apps','app-detail','network','url-result','sms-result','health-result','data-controls','qr-camera','settings'];
for(const lang of ['ar','en'])for(const [width,height,font,label] of [[320,844,1,'narrow'],[390,844,2,'large'],[320,844,2,'narrow-large'],[844,390,1,'landscape']]){
for(const screen of stressIds){const data=await snapshot(screen,lang,'light',width,height,font);const folder=path.join(base,'stress',lang,label);fs.mkdirSync(folder,{recursive:true});await page.locator('.phone').screenshot({path:path.join(folder,screen+'.png')});evidence.stress.push({screen,lang,width,height,font,label,...data});}
}
const boards=[
 ['01-home-parity',['home']],['02-primary-navigation',['home','device','network','content','actions']],
 ['03-permissions',['apps','app-detail','camera-detail','special-detail']],['04-qr',['qr-permission','qr-camera','qr-found']],
 ['05-links',['url-input','url-busy','url-result']],['06-messages',['sms-input','sms-result','sms-link']],
 ['07-device',['device','health-busy','health-result','developer-detail']],['08-network',['network','network-detail','network-error']],
 ['09-settings',['settings','language','data-controls']],['10-recovery',['qr-denied','qr-unsupported','url-invalid']],
 ['11-actions',['actions','issue-detail','timeline']],['12-storage',['data-controls','delete-confirm','history']],
 ['13-onboarding',['welcome','setup','setup-error']],['14-guidance',['about','awareness','capabilities']],
 ['15-startup',['startup-error','health-empty']]
];
const boardsDir=path.join(base,'boards');fs.mkdirSync(boardsDir,{recursive:true});
for(const lang of ['ar','en'])for(const [name,screens] of boards){
const width=screens.length*410+28;await page.setViewportSize({width,height:1900});
await page.evaluate(({name,screens,lang})=>{
const rows=['light','dark'].map(theme=>screens.map(screen=>`<section class="board-cell"><h2>${screen} · ${lang.toUpperCase()} · ${theme}</h2>${renderPhone({screen,lang,theme,width:390,height:844,font:1})}</section>`).join('')).join('');
document.body.className='board-body';document.body.innerHTML=`<h1 class="board-title">SecureX · ${name}</h1><p class="board-subtitle">Shared 390 × 844 geometry · Light above / dark below · Synthetic reference data</p><div class="board-grid" style="grid-template-columns:repeat(${screens.length},390px)">${rows}</div><p class="board-metadata">112 × 32 wordmark at physical left · 17 card / 11 control corners · 64 × 32 navigation pill / radius 16 · scale 2</p>`;
},{name,screens,lang});
await page.evaluate(()=>document.fonts.ready);await page.screenshot({path:path.join(boardsDir,`${name}-${lang}.png`),fullPage:true});
// Restore the reference application's helper definitions and review controls for the next page.
await page.goto(pathToFileURL(path.join(base,'reference.html')).href);
}
const fail=evidence.themeParity.filter(v=>!v.identical);
const overflow=evidence.checks.filter(v=>v.rootOverflow||v.horizontalOverflow.length);
const stressOverflow=evidence.stress.filter(v=>v.rootOverflow||v.horizontalOverflow.length);
const pills=evidence.navigation.flatMap(v=>v.pills);
evidence.summary={screens:ids.length,baseRenders:evidence.checks.length,themePairs:evidence.themeParity.length,themeParityFailures:fail.length,baseOverflowCases:overflow.length,stressRenders:evidence.stress.length,stressOverflowCases:stressOverflow.length,allNavPillsIdentical:pills.every(p=>p.pill.w===64&&p.pill.h===32&&p.radius==='16px'),logoAlwaysAtPhysicalLeft:evidence.checks.every(v=>v.logo.x===20&&v.logo.w===112&&v.logo.h===32),boards:boards.length*2};
fs.writeFileSync(path.join(base,'verification.json'),JSON.stringify(evidence,null,2));
console.log(JSON.stringify(evidence.summary));
if(fail.length||overflow.length||stressOverflow.length){console.log('Failures',JSON.stringify({theme:fail,base:overflow.map(v=>({screen:v.screen,lang:v.lang,overflow:v.horizontalOverflow})),stress:stressOverflow.map(v=>({screen:v.screen,lang:v.lang,label:v.label,overflow:v.horizontalOverflow}))}));process.exitCode=1;}
}finally{await context.close();}
