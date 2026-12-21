import {createRequire} from 'node:module';
const require=createRequire(import.meta.url),{chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const browser=await chromium.launch({headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe'});
try{const page=await browser.newPage();page.on('pageerror',e=>{throw e;});await page.goto('file:///E:/Projects/SecureX/new%20designs/consumer-journey-full-2026-10-20/index.html');await page.evaluate(()=>{stopPhases();document.body.classList.add('export-mode');});const rows=[];
for(const lang of ['ar','en'])for(const width of [320,390,844])rows.push(await page.evaluate(({lang,width})=>{document.body.innerHTML='<div id="stage">'+renderPhone(screenState('home',{lang,width}))+'</div>';const b=document.querySelector('.scan-launch');return {lang,width,scroll:b.scrollWidth,client:b.clientWidth};},{lang,width}));console.log(JSON.stringify(rows));if(rows.some(r=>r.scroll>r.client+1))process.exitCode=1;
}finally{await browser.close();}
