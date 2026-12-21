// Local browser-only regression evidence; no Android/device access.
import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve('new designs/consumer-journey-full-2026-10-20');
const browser=await chromium.launch({headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu']});
const page=await browser.newPage({viewport:{width:1400,height:1000}});
const result={checks:[],errors:[],httpRequests:[]};
page.on('pageerror',e=>result.errors.push(e.message));
await page.route(/^https?:/,r=>{result.httpRequests.push(r.request().url());return r.abort();});
const check=async(name,fn)=>{try{await fn();result.checks.push({name,passed:true});}catch(e){result.checks.push({name,passed:false,error:e.message});}};
try{
 await page.goto(pathToFileURL(path.join(base,'index.html')).href);
 await page.evaluate(()=>{stopPlaying();stopPhases();state.lang='en';showScreen('app-lock-pattern');});
 await check('Lock artwork animates, pauses and respects reduced motion',async()=>{
  await page.evaluate(()=>setMotion(true));
  if(!await page.locator('#stage .pattern-line').evaluate(e=>e.getAnimations().some(a=>a.playState==='running')))throw Error('No pattern motion');
  await page.evaluate(()=>setMotion(false));
  if(await page.locator('#stage .pattern-line').evaluate(e=>e.getAnimations().length))throw Error('Pause ignored');
  await page.emulateMedia({reducedMotion:'reduce'});await page.evaluate(()=>setMotion(true));
  if(await page.locator('#stage .pattern-line').evaluate(e=>e.getAnimations().length))throw Error('Reduced motion ignored');
 });
 await check('Every designed scan mark resolves to an actual SVG',async()=>{
  for(const id of ['device','network','content']){await page.evaluate(id=>showScreen(id),id);if(!await page.locator('#stage .scan-action-mark svg').count())throw Error('Missing mark on '+id);}
 });
 await check('Shared icon frames are centered in AR/EN and both themes',async()=>{
  for(const lang of ['ar','en'])for(const theme of ['light','dark'])for(const screen of ['device','network','content','app-lock']){
   const failures=await page.evaluate(({lang,theme,screen})=>{
    document.body.classList.add('export-mode');state={...exportDefaults,lang,theme};showScreen(screen,false,false);stopPhases();
    const center=e=>{const r=e.getBoundingClientRect();return [r.x+r.width/2,r.y+r.height/2];};
    return [...$('stage').querySelectorAll('.nav-indicator,.scan-action-mark,.native-back,.workspace-tabs button')].map(frame=>{
     const svg=frame.querySelector('svg');if(!svg)return null;const a=center(frame),b=center(svg);
     const delta=Math.abs(a[1]-b[1]);
     const horizontal=frame.matches('.workspace-tabs button')?0:Math.abs(a[0]-b[0]);
     return delta>.6||horizontal>.6?{type:frame.className,delta,horizontal}:null;
    }).filter(Boolean);
   },{lang,theme,screen});
   if(failures.length)throw Error(JSON.stringify({lang,theme,screen,failures}));
  }
 });
 await check('Lock views take over the screen and recovery has an explicit confirmation chain',async()=>{
  await page.evaluate(()=>showScreen('app-lock-pin'));
  if(!await page.locator('#stage .lock-takeover').count())throw Error('Not full-screen');
  if(await page.locator('#stage .masthead').isVisible())throw Error('Ordinary masthead still visible');
  await page.evaluate(()=>showScreen('app-lock-recovery'));
  await page.locator('#stage [data-lock-stage="reset-system"]').click();
  await page.locator('#stage [data-lock-stage="reset-done"]').click();
  if(!await page.locator('#stage [data-lock-stage="setup"]').count())throw Error('Recovery not complete');
 });
 await page.goto(pathToFileURL(path.join(base,'readiness.html')).href);
 await check('Readiness report fits desktop and narrow screens and local targets exist',async()=>{
  for(const width of [1400,360]){await page.setViewportSize({width,height:1000});if(await page.evaluate(()=>document.documentElement.scrollWidth>innerWidth+1))throw Error('Report overflow at '+width);}
  const links=await page.locator('a').evaluateAll(nodes=>nodes.map(n=>n.getAttribute('href')).filter(x=>!x.startsWith('http')));
  for(const href of links)if(!fs.existsSync(path.resolve(base,decodeURIComponent(href.split('?')[0]))))throw Error('Missing report link '+href);
 });
 await page.setViewportSize({width:1400,height:1000});await page.screenshot({path:path.join(base,'readiness-preview.png'),fullPage:true});
 fs.writeFileSync(path.join(base,'final-polish-verification.json'),JSON.stringify(result,null,2));
 console.log(JSON.stringify(result));
 if(result.errors.length||result.httpRequests.length||result.checks.some(c=>!c.passed))process.exitCode=1;
}finally{await browser.close();}
