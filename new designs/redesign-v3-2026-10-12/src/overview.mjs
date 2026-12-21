import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {fileURLToPath,pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const ctx=await chromium.launchPersistentContext(path.resolve(base,'../../output/design-reference-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',viewport:{width:848,height:1000},deviceScaleFactor:2});
const p=await ctx.newPage();await p.route(/^https?:/,r=>r.abort());
try{
 for(const lang of ['ar','en']){
  await p.goto(pathToFileURL(path.join(base,'reference.html')).href);
  await p.evaluate(lang=>{document.body.className='board-body';document.body.innerHTML=`<h1 class="board-title">SecureX · ${lang.toUpperCase()} · identical geometry</h1><p class="board-subtitle">390 × 844 · logo physical-left · 64 × 32 selected indicator</p><div class="board-grid" style="grid-template-columns:390px 390px">${['light','dark'].map(theme=>renderPhone({screen:'home',lang,theme,width:390,height:844,font:1})).join('')}</div>`;},lang);
  await p.evaluate(()=>document.fonts.ready);await p.screenshot({path:path.join(base,`overview-${lang}.png`),fullPage:true});
 }
 console.log('Exported AR/EN side-by-side Home comparisons.');
}finally{await ctx.close()}
