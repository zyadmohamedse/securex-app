import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve('new designs/consumer-journey-2026-10-20');
const ids=['welcome','home','network','permissions','camera-apps','camera-detail'];
const context=await chromium.launchPersistentContext(path.resolve('output/consumer-concept-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu'],viewport:{width:1270,height:1200},deviceScaleFactor:2});
const page=await context.newPage();
const evidence={date:'2026-10-20',scope:'Six concept screens; no Android implementation',checks:[],themeParity:[],httpRequests:[],errors:[],notes:['Synthetic observations and app memberships.','Browser checks do not establish Android, OEM, TalkBack or performance results.']};
page.on('pageerror',error=>evidence.errors.push(error.message));
await page.route(/^https?:/,route=>{evidence.httpRequests.push(route.request().url());return route.abort();});
const load=async()=>{await page.goto(pathToFileURL(path.join(base,'index.html')).href);await page.evaluate(()=>document.fonts.ready);};
const settle=async()=>page.evaluate(async()=>{await document.fonts.ready;await Promise.all([...document.images].map(i=>i.decode().catch(()=>{})));});
try{
 await load();
 evidence.galleryScreens=await page.locator('.concept-cell').count();
 for(const lang of ['ar','en'])for(const [i,id] of ids.entries()){
  let light;
  for(const theme of ['light','dark']){
   await page.evaluate(input=>{document.body.className='render-stage';document.body.innerHTML='<div id="stage">'+renderPhone(input)+'</div>';},{screen:id,lang,theme,font:1,width:390,height:844,cluster:'camera',app:'facebook',otherCategories:false});
   await settle();
   const data=await page.evaluate(()=>{
    const phone=document.querySelector('.phone'),main=phone.querySelector('.phone-main'),pr=phone.getBoundingClientRect();
    const rect=e=>{const r=e.getBoundingClientRect();return [r.x-pr.x,r.y-pr.y,r.width,r.height];};
    const geometry=[...phone.querySelectorAll('.masthead,.wordmark,.card,.row,.btn,.bottom-nav,.nav-pill,.page-lead')].map(e=>[e.className,rect(e)]);
    return {geometry,frame:rect(phone),overflow:main.scrollWidth>main.clientWidth+1,clippedText:[...phone.querySelectorAll('h1,h2,h3,p,button,.nav-label,.host')].filter(e=>e.clientWidth>0&&e.scrollWidth>e.clientWidth+1).map(e=>e.className),scrollHeight:main.scrollHeight,viewportHeight:main.clientHeight,brokenImages:[...phone.querySelectorAll('img')].filter(e=>!e.complete||!e.naturalWidth).length,switches:phone.querySelectorAll('[role="switch"],input[type="checkbox"]').length,logo:rect(phone.querySelector('.wordmark'))};
   });
   if(theme==='light')light=data.geometry;else evidence.themeParity.push({id,lang,identical:JSON.stringify(light)===JSON.stringify(data.geometry)});
   evidence.checks.push({id,lang,theme,...data});
   const folder=path.join(base,'screens',`${lang}-${theme}`);fs.mkdirSync(folder,{recursive:true});
   await page.locator('.phone').screenshot({path:path.join(folder,`${String(i+1).padStart(2,'0')}-${id}.png`)});
  }
 }
 const boards=[{name:'01-first-impression-ar-light',title:'A clearer next step.',sub:'01 / FIRST IMPRESSION — an illustrated welcome, useful tasks and readable facts',ids:ids.slice(0,3),captions:['A short invitation to get started. Permissions wait until the relevant feature.','Useful actions appear first. No oversized explanation card or unearned health score.','Show what Android can observe, with a separate path for missing details.']},{name:'02-permission-review-ar-light',title:'From access to action.',sub:'02 / PRIVACY REVIEW — category → app → a focused next step',ids:ids.slice(3),captions:['Start with sensitive access categories. Counts describe apps in each group.','Recognizable app icons replace a long undifferentiated list.','One permission and one Manage action. Android remains the permission authority.']}];
 fs.mkdirSync(path.join(base,'boards'),{recursive:true});
 for(const board of boards){
  await page.evaluate(board=>{document.body.className='board-body';document.body.innerHTML=`<div class="eyebrow">SECUREX / SIX-SCREEN CONCEPT / 20 OCTOBER 2026</div><h1 class="board-title">${board.title}</h1><p class="board-subtitle">${board.sub}</p><div class="board-grid" style="grid-template-columns:repeat(3,390px)">${board.ids.map((id,i)=>`<section class="board-cell"><div class="board-label"><span class="board-number">${i+(board.name.startsWith('01')?1:4)}</span><strong>${screens.find(s=>s.id===id).ar}</strong></div>${renderPhone({screen:id,lang:'ar',theme:'light',font:1,width:390,height:844,cluster:'camera',app:'facebook',otherCategories:false})}<p class="board-caption">${board.captions[i]}</p></section>`).join('')}</div><footer class="board-footer"><span>Design concept • Synthetic examples • No scans or permission changes</span><span>Arabic / Light • 390 × 844 shared layout</span></footer>`;},board);
  await page.evaluate(()=>window.scrollTo(0,0));
  await settle();await page.screenshot({path:path.join(base,'boards',board.name+'.png'),fullPage:true});
 }
 await load();
 for(const [width,label] of [[360,'narrow'],[1270,'desktop']]){await page.setViewportSize({width,height:1000});evidence[label]={horizontalOverflow:await page.evaluate(()=>document.documentElement.scrollWidth>window.innerWidth+1)};}
 evidence.summary={designs:6,variantPNGs:24,boards:2,themePairs:evidence.themeParity.length,themeFailures:evidence.themeParity.filter(x=>!x.identical).length,overflowCases:evidence.checks.filter(x=>x.overflow||x.clippedText.length).length,brokenImages:evidence.checks.reduce((a,x)=>a+x.brokenImages,0),httpRequests:evidence.httpRequests.length,pageErrors:evidence.errors.length};
 fs.writeFileSync(path.join(base,'verification.json'),JSON.stringify(evidence,null,2));
 console.log(JSON.stringify(evidence.summary));
 if(evidence.summary.themeFailures||evidence.summary.overflowCases||evidence.summary.brokenImages||evidence.errors.length)process.exitCode=1;
}finally{await context.close();}
