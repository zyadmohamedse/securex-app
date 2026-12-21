import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve('new designs/consumer-journey-full-2026-10-20');
const context=await chromium.launchPersistentContext(path.resolve('output/full-motion-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',viewport:{width:500,height:1000},deviceScaleFactor:1});
const page=await context.newPage();await page.route(/^https?:/,r=>r.abort());
try{
 for(const [name,id] of [['onboarding','welcome'],['network-check','network-check']]){
  await page.goto(pathToFileURL(path.join(base,'index.html')).href);await page.evaluate(()=>document.fonts.ready);
  await page.evaluate(id=>{stopPhases();stopPlaying();state={...exportDefaults,screen:id};document.body.className='motion-enabled';document.body.innerHTML=`<div id="motion-capture" style="width:390px;background:#eeede7">${renderPhone(screenState(id))}<p style="font:12px/1.6 Arial,sans-serif;text-align:center;padding:12px;margin:0;color:#586164">Motion concept · synthetic progress · no real scan</p></div>`;},id);
  await page.evaluate(async()=>Promise.all([...document.images].map(i=>i.decode().catch(()=>{}))));
  const folder=path.resolve('output/full-motion-frames',name);fs.mkdirSync(folder,{recursive:true});
  for(let n=0;n<40;n++){
   await page.evaluate(({n,id})=>{
    if(id==='network-check'){state.phase=Math.floor(n/10)%4;const old=document.querySelector('.check-panel');old.outerHTML=checkPanel('network');}
    for(const animation of document.getAnimations()){animation.pause();animation.currentTime=n*100;}
   },{n,id});
   await page.locator('#motion-capture').screenshot({path:path.join(folder,`${String(n).padStart(3,'0')}.png`)});
  }
  console.log('Captured '+name+' motion frames.');
 }
}finally{await context.close();}
