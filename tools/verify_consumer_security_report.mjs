// Artifact-only browser verification. Uses an isolated headless profile and local
// report files; does not connect to a personal browser or Android device.
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath,pathToFileURL} from 'node:url';
import {createRequire} from 'node:module';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const root=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const out=path.join(root,'output/research');
const target=path.join(out,'securex-consumer-reset-2026-10-19.html');
const markup=fs.readFileSync(target,'utf8');
const checks=[];
function assert(name,ok,detail){checks.push({name,passed:Boolean(ok),...(detail?{detail}: {})});if(!ok)throw Error(name);}
for(const match of markup.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)){
 if(!match[0].startsWith('<script type="application/json"'))new Function(match[1]);
}
assert('No external script/style/font/image dependencies',!/<(?:script|link|img)[^>]+(?:src|href)=["']https?:/i.test(markup));
const browser=await chromium.launch({headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',args:['--disable-gpu']});
const page=await browser.newPage({viewport:{width:1440,height:1000},deviceScaleFactor:1});
const errors=[],external=[];
page.on('pageerror',e=>errors.push(e.message));
await page.route(/^https?:/,route=>{external.push(route.request().url());return route.abort();});
await page.goto(pathToFileURL(target).href);
await page.evaluate(()=>document.fonts.ready);
try{
 assert('32 dossiers including two historical references',await page.locator('.competitor').count()===32);
 assert('72 linked source entries',await page.locator('.sources-list>li').count()===72);
 for(const img of await page.locator('.gallery img').all()){
  await img.scrollIntoViewIfNeeded();await img.evaluate(e=>e.decode());
 }
 assert('Eight embedded images loaded',await page.locator('.gallery img').evaluateAll(es=>es.length===8&&es.every(e=>e.complete&&e.naturalWidth>0)));
 assert('Unique IDs and valid local anchors',await page.evaluate(()=>{const ids=[...document.querySelectorAll('[id]')].map(x=>x.id);return new Set(ids).size===ids.length&&[...document.querySelectorAll('a[href^="#"]')].every(a=>document.getElementById(a.hash.slice(1)));}));
 await page.locator('.hero').scrollIntoViewIfNeeded();await page.screenshot({path:path.join(out,'report-desktop.png')});
 await page.locator('#competitor-search').fill('Panda Dome');
 const matches=await page.locator('.competitor:visible .profile-name').allTextContents();
 assert('Search isolates a relevant dossier',matches.length===1,matches);
 await page.getByRole('button',{name:'Reset filters',exact:true}).click();
 await page.locator('#category-filter').selectOption('Historical');
 assert('Historical references distinguish two entries',await page.locator('.competitor:visible').count()===2);
 await page.getByRole('button',{name:'Reset filters',exact:true}).click();
 await page.locator('#competitor-search').fill('no-such-research-profile');
 assert('Empty search has recovery state',await page.locator('#no-results').isVisible());
 await page.getByRole('button',{name:'Reset filters',exact:true}).click();
 await page.getByRole('button',{name:'Expand visible profiles',exact:true}).click();
 assert('Expand all dossiers',await page.locator('.competitor[open]').count()===32);
 await page.getByRole('button',{name:'Collapse visible profiles',exact:true}).click();
 await page.locator('[data-flow="permissions"]').click();
 await page.locator('[data-cluster="camera"]').click();
 assert('Camera grouping shows only three fictional matching apps',await page.locator('#phone [data-app]').count()===3);
 await page.locator('[data-app="0"]').click();
 await page.locator('[data-settings]').click();
 assert('Settings return exposes explicit recheck',await page.locator('[data-recheck]').isVisible());
 await page.locator('[data-recheck]').click();
 assert('Recheck does not claim a real permission change',await page.locator('#phone').innerText().then(t=>t.includes('changes no permission')));
 const geometry=()=>page.locator('#phone').evaluate(e=>[...e.querySelectorAll('.phone-head,.logo,h3,.p-card,.p-row,button')].map(n=>{const r=n.getBoundingClientRect();return [r.x,r.y,r.width,r.height];}));
 const light=await geometry();await page.locator('#preview-theme').selectOption('dark');
 assert('Shared preview geometry is unchanged by theme',JSON.stringify(light)===JSON.stringify(await geometry()));
 await page.locator('#preview-language').selectOption('ar');
 assert('Arabic preview uses RTL',await page.locator('#phone').getAttribute('dir')==='rtl');
 assert('Wordmark remains on physical left in Arabic',await page.locator('#phone').evaluate(e=>{const h=e.querySelector('.phone-head').getBoundingClientRect(),l=e.querySelector('.logo').getBoundingClientRect();return Math.abs(h.left-l.left)<2;}));
 await page.locator('[data-flow="network"]').click();
 for(const scenario of ['vpn','wifi','none','old','error']){await page.locator('#network-scenario').selectOption(scenario);assert('Network scenario renders '+scenario,(await page.locator('#phone').innerText()).length>80);}
 await page.locator('#preview-language').selectOption('en');
 await page.locator('#preview-theme').selectOption('light');
 await page.locator('[data-flow="onboarding"]').click();
 await page.locator('[data-next]').click();await page.locator('[data-next]').click();
 await page.locator('[data-permission-demo]').click();
 assert('Onboarding requests no real permission',await page.locator('#phone').innerText().then(t=>t.includes('report requests no permission')));
 await page.locator('[data-image="0"]').click();
 assert('Reference enlargement works',await page.locator('#image-dialog').evaluate(e=>e.open));
 await page.keyboard.press('Escape');
 assert('Reference dialog closes on Escape',!(await page.locator('#image-dialog').evaluate(e=>e.open)));
 const layout=[];
 for(const size of [{width:1440,height:1000},{width:390,height:844},{width:320,height:844},{width:844,height:390}]){
  await page.setViewportSize(size);
  for(const lang of ['en','ar'])for(const theme of ['light','dark'])for(const flow of ['home','permissions','network','onboarding']){
   await page.locator('#preview-language').selectOption(lang);await page.locator('#preview-theme').selectOption(theme);await page.locator(`[data-flow="${flow}"]`).click();
   const result=await page.evaluate(()=>({viewport:innerWidth,scroll:document.documentElement.scrollWidth,phone:document.getElementById('phone').scrollWidth,phoneClient:document.getElementById('phone').clientWidth}));
   layout.push({...size,lang,theme,flow,...result});
   assert(`No page/phone horizontal overflow ${size.width}/${lang}/${theme}/${flow}`,result.scroll<=result.viewport+1&&result.phone<=result.phoneClient+1,result);
  }
 }
 await page.setViewportSize({width:390,height:844});await page.locator('[data-flow="permissions"]').click();await page.locator('#preview-language').selectOption('ar');await page.locator('#preview-theme').selectOption('dark');
 await page.locator('#flows').scrollIntoViewIfNeeded();await page.screenshot({path:path.join(out,'report-mobile.png')});
 await page.locator('#phone').screenshot({path:path.join(out,'proposed-permissions-ar-dark.png')});
 await page.locator('.competitor').evaluateAll(es=>es.forEach(e=>e.open=true));
 assert('Expanded dossiers reflow at mobile width',await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth+1));
 // Stress the report and embedded concept with doubled text sizes. This is
 // browser reflow evidence only, not Android font-scale/TalkBack validation.
 await page.evaluate(()=>{const sizes=[...document.querySelectorAll('body, body *')].filter(e=>!['SCRIPT','STYLE','svg','path','IMG'].includes(e.tagName)).map(e=>[e,parseFloat(getComputedStyle(e).fontSize)]);for(const [e,f] of sizes)e.style.fontSize=(f*2)+'px';});
 const stress=await page.evaluate(()=>({viewport:innerWidth,scroll:document.documentElement.scrollWidth,phone:document.getElementById('phone').scrollWidth,phoneClient:document.getElementById('phone').clientWidth,overflow:[...document.querySelectorAll('body *')].filter(e=>{const r=e.getBoundingClientRect();return r.width>0&&r.right>innerWidth+1&&!e.closest('.table-wrap');}).slice(0,20).map(e=>({tag:e.tagName,class:e.className,text:e.textContent.slice(0,75),right:e.getBoundingClientRect().right}))}));
 assert('Doubled-text report/phone reflow',stress.scroll<=stress.viewport+1&&stress.phone<=stress.phoneClient+1,stress);
 assert('No browser JavaScript errors',errors.length===0,errors);
 assert('Offline report made no HTTP/HTTPS requests',external.length===0,external);
 fs.writeFileSync(path.join(out,'verification.json'),JSON.stringify({date:'2026-10-19',scope:'Local HTML artifact only; no Android or live competitor testing',checks,layout,errors,external},null,2));
 console.log(JSON.stringify({passed:checks.filter(c=>c.passed).length,failed:0,layoutCases:layout.length,externalRequests:external.length},null,2));
}catch(error){fs.writeFileSync(path.join(out,'verification-failure.json'),JSON.stringify({checks,errors,external,error:String(error)},null,2));console.error(error);process.exitCode=1;}
finally{await browser.close();}
