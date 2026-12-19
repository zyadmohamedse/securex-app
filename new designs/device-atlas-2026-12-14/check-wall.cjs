
const {chromium}=require('playwright-core'),{pathToFileURL}=require('node:url'),path=require('node:path');
(async()=>{
 const b=await chromium.launch({executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu','--disk-cache-size=1']});
 try{
 const p=await b.newPage({viewport:{width:1450,height:1080}});
 p.on('pageerror',e=>console.log('Error',e.message));
 await p.goto(pathToFileURL(path.resolve('Device-atlas.html')).href);
 await p.evaluate(()=>document.fonts.ready);
 for(const lang of ['en','ar']){
 await p.selectOption('#language',lang);
 console.log(lang,await p.evaluate(()=>[...document.querySelectorAll('#wall main')].map(el=>[el.parentElement.dataset.page,el.scrollHeight-el.clientHeight]).filter(a=>a[1]>1)));
 }
 await p.selectOption('#tone','Dark'); await p.selectOption('#category','App Lock');await p.selectOption('#zoom','1.5');
 await p.click('button[data-open="manage"]');
 await p.waitForSelector('#boards [data-page="manage"]');
 await p.click('#next');await p.waitForSelector('#boards [data-page="locked"]');
 await p.click('#homeAtlas'); await p.waitForSelector('[data-open="locked"]');
 console.log('zoom/filters/next/back verified');
 }finally{await b.close()}
})().catch(e=>{console.error(e);process.exitCode=1});
