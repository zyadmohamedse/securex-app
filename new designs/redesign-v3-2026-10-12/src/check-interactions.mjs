import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {fileURLToPath,pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const ctx=await chromium.launchPersistentContext(path.resolve(base,'../../output/design-reference-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',viewport:{width:1500,height:1100}});
const p=await ctx.newPage();await p.route(/^https?:/,r=>r.abort());
const results=[];
const check=(name,pass)=>{results.push({name,pass});if(!pass)throw new Error(name)};
try{
 await p.goto(pathToFileURL(path.join(base,'reference.html')).href);await p.evaluate(()=>document.fonts.ready);
 await p.selectOption('#screen','url-result');
 await p.locator('.phone').first().locator('[data-disclosure="Why this result?"]').click();
 check('Paired themes expand the same disclosure',await p.locator('.phone').nth(1).locator('[data-disclosure="Why this result?"]').getAttribute('aria-expanded')==='true');
 await p.selectOption('#lang','en');
 check('Language switch keeps route and disclosure state',await p.locator('.phone').first().evaluate(e=>e.dataset.screen==='url-result'&&e.lang==='en'&&e.querySelector('[data-disclosure="Why this result?"]').getAttribute('aria-expanded')==='true'));
 await p.selectOption('#theme','dark');
 check('Theme switch preserves disclosure and route',await p.locator('.phone').first().evaluate(e=>e.dataset.screen==='url-result'&&e.dataset.theme==='dark'&&e.querySelector('[data-disclosure="Why this result?"]').getAttribute('aria-expanded')==='true'));
 await p.selectOption('#screen','language');
 await p.locator('.phone').first().locator('[data-language="ar"]').click();
 check('Locale choice keeps focus on selected choice',await p.evaluate(()=>document.activeElement.dataset.language==='ar'));
 check('Logo physical-left in Arabic',await p.locator('.phone').first().evaluate(e=>e.querySelector('.logo').getBoundingClientRect().left-e.getBoundingClientRect().left===20));
 await p.selectOption('#screen','network-detail');
 await p.locator('.phone').first().locator('[data-go="system-handoff"]').click();
 await p.locator('.phone').first().locator('.context .icon-button').click();
 check('Settings handoff Back returns to origin',await p.locator('.phone').first().getAttribute('data-screen')==='network-detail');
 await p.selectOption('#screen','data-controls');
 check('Consent is one labeled switch row',await p.locator('.phone').first().evaluate(e=>e.querySelectorAll('[role="switch"]').length===1&&e.querySelector('[role="switch"]').getAttribute('aria-label').length>0));
 check('Consent touch target is at least 48 logical units',await p.locator('.phone').first().locator('[role="switch"]').evaluate(e=>e.getBoundingClientRect().width>=48&&e.getBoundingClientRect().height>=48));
 await p.locator('.phone').first().locator('[data-go="link-delete-confirm"]').click();
 check('URL summary deletion has separate confirmation',await p.locator('.phone').first().getAttribute('data-screen')==='link-delete-confirm');
 await p.locator('.phone').first().locator('.context .icon-button').click();
 await p.locator('.phone').first().locator('[data-go="delete-confirm"]').click();
 check('Health deletion has separate confirmation',await p.locator('.phone').first().getAttribute('data-screen')==='delete-confirm');
 await p.selectOption('#screen','network');await p.selectOption('#size','320,844,2');
 await p.locator('.phone').first().locator('[data-go="nav-menu"]').click();
 check('Adaptive menu retains current root',await p.locator('.phone').first().locator('.nav-menu [aria-current="page"]').getAttribute('data-go')==='network');
 await p.locator('.phone').first().locator('.context .icon-button').click();
 check('Adaptive Back returns to owning root',await p.locator('.phone').first().getAttribute('data-screen')==='network');
 await p.selectOption('#size','390,844,1');
 for(const lang of ['ar','en']){
  await p.selectOption('#lang',lang);
  const order=await p.locator('.phone').first().evaluate(e=>[...e.querySelectorAll('.nav-button')].sort((a,b)=>a.getBoundingClientRect().left-b.getBoundingClientRect().left).map(e=>e.dataset.go));
  check(lang+' physical tab order',JSON.stringify(order)===JSON.stringify(lang==='ar'?['actions','content','network','device','home']:['home','device','network','content','actions']));
  const min=await p.locator('.phone').first().evaluate(e=>[...e.querySelectorAll('button')].every(v=>v.getBoundingClientRect().height>=48&&v.getBoundingClientRect().width>=48));
  check(lang+' root interactive targets at least 48 logical units',min);
 }
 await p.selectOption('#screen','home');
 check('Home exposes guidance',await p.locator('.phone').first().locator('[data-go="awareness"]').count()===1);
 await p.selectOption('#screen','settings');
 check('Settings exposes About',await p.locator('.phone').first().locator('[data-go="about"]').count()===1);
 await p.selectOption('#screen','apps');
 await p.locator('.phone').first().locator('[data-go="camera-detail"]').click();
 check('Document reader opens camera-specific guidance',await p.locator('.phone').first().getAttribute('data-screen')==='camera-detail');
 for(const screen of ['url-input','url-invalid','sms-input','apps']){
  await p.selectOption('#screen',screen);
  check(screen+' paired input IDs and label targets',await p.evaluate(()=>{
   const ids=[...document.querySelectorAll('#stage [id]')].map(e=>e.id);
   return new Set(ids).size===ids.length&&[...document.querySelectorAll('#stage label[for]')].every(e=>document.getElementById(e.htmlFor)?.closest('.phone')===e.closest('.phone'));
  }));
 }
 await p.selectOption('#screen','health-result');
 await p.locator('.phone').first().locator('[data-go="developer-detail"]').click();
 check('Developer options opens its own explanation',await p.locator('.phone').first().getAttribute('data-screen')==='developer-detail');
 await p.selectOption('#screen','actions');
 check('Action settings button routes directly to handoff',await p.locator('.phone').first().locator('[data-go="system-handoff"]').count()===1);
 check('Action explanation remains separately accessible',await p.locator('.phone').first().locator('[data-go="issue-detail"]').count()===1);
 const audit=await p.evaluate(()=>{
  const failures=[];
  for(const screen of SCREEN_IDS)for(const lang of ['ar','en'])for(const theme of ['light','dark']){
   document.getElementById('stage').innerHTML=renderPhone({screen,lang,theme,width:390,height:844,font:1});
   for(const e of document.querySelectorAll('.phone button')){
    const r=e.getBoundingClientRect();if(!r.width||!r.height)continue;
    if(r.width<48||r.height<48)failures.push({screen,lang,theme,issue:'target',text:e.textContent.trim(),width:r.width,height:r.height});
    if(!(e.getAttribute('aria-label')||e.textContent.trim()))failures.push({screen,issue:'unnamed button'});
    if((e.classList.contains('filter')||e.dataset.theme)&&!e.hasAttribute('aria-pressed'))failures.push({screen,issue:'missing selected state'});
    if(e.dataset.go&&!SCREEN_IDS.includes(e.dataset.go)&&!['clear','clipboard'].includes(e.dataset.go))failures.push({screen,issue:'missing route',route:e.dataset.go});
   }
  }
  return failures;
 });
 if(audit.length)console.log(JSON.stringify(audit));
 check('All screen themes/locales have named 48-unit buttons and valid routes',audit.length===0);
 console.log(JSON.stringify({checks:results.length,failures:results.filter(v=>!v.pass).length,audit}));
}finally{fs.writeFileSync(path.join(base,'interaction-verification.json'),JSON.stringify({scope:'Browser reference interactions only; not actual Android storage/camera/OS behavior',checks:results},null,2));await ctx.close()}
