// Run from the repository with a local Playwright installation and Chromium.
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
const { chromium } = require(process.env.PLAYWRIGHT_PATH || 'playwright');
const root = __dirname;
const read = file => fs.readFileSync(path.resolve(root,file),'utf8');
const icons = {};
const folder = path.resolve(root,'../../core/designsystem/src/main/res/drawable');
for(const name of fs.readdirSync(folder).filter(name=>name.startsWith('sx_ic_'))){
  const xml = fs.readFileSync(path.join(folder,name),'utf8');
  icons[name.slice(6,-4)] = [...xml.matchAll(/android:pathData="([^"]+)"/g)].map(m=>'<path d="'+m[1]+'"/>').join('');
}
icons.bell = read('../assets/icons/bell.svg').match(/<g.*<\/g>/)[0];
const source = ['components.js','visuals.js','home.js','check-progress.js','journeys.js','content-settings.js'].map(read).join('\n');
const themeCss = ['board.css','review.css','home-checks.css'].map(read).join('\n');
const base = pathToFileURL(root+path.sep).href;
function gallery(meta, previews){
  const entries=meta.map(([slug,name])=>{
    const preview=previews.filter(p=>p.board===slug).map(p=>'<a class="motionlink" data-preview="'+p.file+'" href="'+p.file+'">Play '+p.name+' scan →</a>').join('　');
    return '<div><a class="boardlink" data-name="'+slug+'" href="light/'+slug+'.png"><img loading="lazy" src="light/'+slug+'.png" alt=""><span>'+name+'</span></a>'+preview+'</div>';
  }).join('\n');
  const refs=['Network overview and scan','App access and activity','Network devices and scan options','Connection tools and DNS setup'].map((s,i)=>'<a class="boardlink" href="network-reference/network-'+(i+1)+'.png"><img loading="lazy" src="network-reference/network-'+(i+1)+'.png" alt=""><span>'+s+'</span></a>').join('');
  return `<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX design boards</title>
  <style>*{box-sizing:border-box}body{margin:0;background:#f7f6f2;color:#252923;font:16px/1.5 system-ui,sans-serif}header,main{max-width:1360px;margin:auto;padding:26px clamp(18px,4vw,55px)}header{display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid #deded6;gap:12px}h1{font-size:clamp(23px,3vw,35px);margin:0;letter-spacing:-.045em}p{margin:4px 0;color:#596054}button{font:inherit;background:transparent;border:0;padding:10px 16px;border-radius:8px;cursor:pointer}.toggle{display:flex;padding:3px;border:1px solid #cfcec5;border-radius:11px}button[aria-pressed=true]{background:#ffc629;color:#20251f}main{display:grid;grid-template-columns:repeat(auto-fit,minmax(min(100%,330px),1fr));gap:27px 22px}.boardlink{color:inherit;text-decoration:none}.boardlink img{width:100%;height:auto;aspect-ratio:1250/886;border-radius:10px;display:block}.boardlink span{display:block;font-size:18px;font-weight:650;margin:8px 0}.boardlink:hover span{text-decoration:underline}@media(max-width:600px){header{align-items:flex-start;flex-direction:column}}</style>
  <header><div><h1>SecureX design boards</h1><p>Arabic screen concepts · Tap a board to view it at full resolution.</p></div><div class="toggle" aria-label="Preview theme"><button aria-pressed="true" data-theme="light">Light</button><button aria-pressed="false" data-theme="dark">Dark</button></div></header><main>${entries}</main>
  <header><h2>Your selected Network references</h2></header><main>${refs}</main><style>.motionlink{display:inline-block;color:#30382f;font-weight:600;padding:5px 0;text-underline-offset:4px}</style><script>document.querySelectorAll('button').forEach(b=>b.onclick=()=>{document.querySelectorAll('button').forEach(x=>x.setAttribute('aria-pressed',x===b));document.querySelectorAll('.motionlink').forEach(a=>a.href=a.dataset.preview+'?theme='+b.dataset.theme);document.querySelectorAll('[data-name]').forEach(a=>{const src=b.dataset.theme+'/'+a.dataset.name+'.png';a.href=src;a.querySelector('img').src=src;});});</script></html>`;
}
function dataUri(file,type){
  return 'data:'+type+';base64,'+fs.readFileSync(path.resolve(root,file)).toString('base64');
}
async function exportMotion(page, preview){
  const {key,id,file,name,labels}=preview;
  const {frames,shell,title}=await page.evaluate(({key,id})=>({
    frames:key==='device'?stages.map((_,i)=>assessment(i)):checks[key].stages.map((_,i)=>checkBody(key,i)),
    shell:phone(id,false),title:screens[id].title
  }),{key,id});
  const css=themeCss.replace(/url\('([^']+\.ttf)'\)/g,(_,file)=>'url('+dataUri(file,'font/ttf')+')');
  const logos=['light','dark'].map(t=>dataUri('../redesign-v3-2026-10-12/assets/wordmark-'+t+'.svg','image/svg+xml'));
  const phoneMarkup=shell.replace('../redesign-v3-2026-10-12/assets/wordmark-light.svg',logos[0]);
  const html=`<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX · ${name} scan motion</title><style>${css}
    body{padding:18px;background:#eeede9}.preview{max-width:780px;margin:auto;display:flex;align-items:flex-start;justify-content:center;gap:26px}.preview .phone{width:min(390px,100%);flex-shrink:0}.panel{font:15px/1.5 system-ui;max-width:260px;color:#252923}.panel h1{font:700 24px/1.3 system-ui;margin:15px 0}.panel p{margin:7px 0 16px}.panel button,.panel a{font:inherit;color:inherit}.panel button{padding:9px 13px;border:1px solid #bbbfb5;background:#fff;border-radius:9px;cursor:pointer}.stage-controls{display:grid;gap:6px;margin:10px 0}.panel button[aria-pressed=true]{background:#ffc629;border-color:#b58e23}.panel a{display:inline-block;padding:4px 0}.preview .phone{height:auto;min-height:780px}.preview .phone main{flex:none}.preview .sys{margin-top:auto}@media(max-width:700px){body{padding:10px}.preview{flex-direction:column;align-items:center;gap:10px}.panel{max-width:390px;width:100%}.stage-controls{display:flex;flex-wrap:wrap}.panel h1{margin:5px 0}.panel p{margin:2px 0 8px}}@media(prefers-reduced-motion:reduce){#motion-toggle{display:none}}</style>
    <div class="preview"><section class="panel"><a href="index.html">← Design boards</a><h1>${name} scan motion</h1><p>Choose a sample stage to see what the user sees during that read.</p><div class="stage-controls">${labels.map((s,i)=>'<button data-stage="'+i+'" aria-pressed="'+(i===1)+'">'+s+'</button>').join('')}</div><button id="motion-toggle">Pause motion</button></section><div id="sample" class="motion-on">${phoneMarkup}</div></div>
    <script>
    const frames=${JSON.stringify(frames)};
    const sample=document.querySelector('#sample');
    const main=sample.querySelector('main');
    const toggle=document.querySelector('#motion-toggle');
    if(new URLSearchParams(location.search).get('theme')==='dark'){
      sample.classList.add('dark');
      sample.querySelector('.word').src=${JSON.stringify(logos[1])};
    }
    document.querySelectorAll('[data-stage]').forEach(btn=>btn.onclick=()=>{
      main.innerHTML='<h1>'+${JSON.stringify(title)}+'</h1>'+frames[Number(btn.dataset.stage)];
      document.querySelectorAll('[data-stage]').forEach(b=>b.setAttribute('aria-pressed',b===btn));
    });
    toggle.onclick=()=>{
      const active=sample.classList.toggle('motion-on');
      toggle.textContent=active?'Pause motion':'Play motion';
    };
    </script></html>`;
  const sequence=key==='device'?'':`<script>
    const controls=[...document.querySelectorAll('[data-stage]')];
    const sequenceButton=document.createElement('button');
    sequenceButton.textContent='Play full check';
    toggle.after(sequenceButton);
    sequenceButton.style.margin='6px';
    const reduced=matchMedia('(prefers-reduced-motion:reduce)');
    const finish=document.createElement('p');
    finish.setAttribute('role','status');
    sequenceButton.after(finish);
    let timer;
    function stopSequence(){
      clearTimeout(timer);
      timer=undefined;
      sequenceButton.textContent='Play full check';
    }
    function showStage(i){
      main.innerHTML='<h1>'+${JSON.stringify(title)}+'</h1>'+frames[i];
      controls.forEach((b,j)=>b.setAttribute('aria-pressed',j===i));
    }
    controls.forEach(b=>b.addEventListener('click',()=>{stopSequence();toggle.disabled=false;finish.textContent=''}));
    toggle.addEventListener('click',()=>{if(!sample.classList.contains('motion-on'))stopSequence()});
    function advance(i){
      if(i===frames.length){
        stopSequence();
        controls.forEach(b=>b.setAttribute('aria-pressed',false));
        main.querySelectorAll('.stage').forEach(row=>{row.className='stage complete';row.querySelector('em').textContent='اكتملت'});
        const instrument=main.querySelector('.scan-instrument');
        instrument.querySelector('h2').textContent='اكتمل الفحص';
        instrument.querySelector('small').textContent='';
        instrument.querySelector('.dial-hand').remove();
        instrument.querySelectorAll('.sector').forEach(s=>s.setAttribute('stroke','var(--mute)'));
        const cancel=main.querySelector('.buttons');if(cancel)cancel.remove();
        sample.classList.remove('motion-on');toggle.textContent='Play motion';toggle.disabled=true;
        finish.textContent='Sample check complete.';
        return;
      }
      showStage(i);
      timer=setTimeout(()=>advance(i+1),2600);
    }
    sequenceButton.onclick=()=>{
      if(timer){stopSequence();sample.classList.remove('motion-on');toggle.textContent='Play motion';return}
      finish.textContent='';toggle.disabled=false;
      if(!reduced.matches){sample.classList.add('motion-on');toggle.textContent='Pause motion'}
      sequenceButton.textContent='Stop playback';
      advance(0);
    };
    </script>`;
  fs.writeFileSync(path.join(root,file),html.replace('</html>',sequence+'</html>'));
}
async function verifyPreview(page,preview){
  await page.emulateMedia({reducedMotion:'no-preference'});
  await page.setViewportSize({width:1100,height:886});
  await page.goto(base+'index.html');
  await page.getByRole('button',{name:'Dark',exact:true}).click();
  await page.locator('[data-preview="'+preview.file+'"]').click();
  if(!await page.locator('#sample.dark').count())throw Error('Dark theme lost on opening motion preview');
  for(const [i,label] of preview.labels.entries()){
    await page.getByRole('button',{name:label,exact:true}).click();
    const active=page.locator('.stage.active');
    if(await active.count()!==1||await page.locator('.stage.complete').count()!==i)throw Error('Incorrect stage indicators');
  }
  await page.getByRole('button',{name:'Pause motion'}).click();
  if(await page.locator('#sample').evaluate(el=>el.getAnimations({subtree:true}).length))throw Error('Motion did not stop');
  await page.getByRole('button',{name:'Play motion'}).click();
  if(!await page.locator('#sample').evaluate(el=>el.getAnimations({subtree:true}).length))throw Error('Motion did not resume');
  await page.emulateMedia({reducedMotion:'reduce'});
  if(await page.locator('#sample').evaluate(el=>el.getAnimations({subtree:true}).length))throw Error('Reduced motion ignored');
  await page.setViewportSize({width:360,height:780});
  if(await page.evaluate(()=>document.documentElement.scrollWidth>innerWidth))throw Error('Motion preview overflows on mobile');
  if(preview.key!=='device'){
    const play=page.getByRole('button',{name:'Play full check'});
    await play.click();
    await page.getByText('Sample check complete.',{exact:true}).waitFor({timeout:14000});
    if(await page.locator('.stage.complete').count()!==preview.labels.length)throw Error('Sequence did not finish all stages');
    await play.click();
    if(await page.locator('.stage.complete').count()!==0)throw Error('Replay did not restart');
    await page.getByRole('button',{name:'Stop playback'}).click();
  }
}
async function run(){
  const browser=await chromium.launch({headless:true,executablePath:process.env.CHROMIUM_PATH,args:['--disable-gpu','--disable-dev-shm-usage','--renderer-process-limit=1']});
  try{
    const page=await browser.newPage({viewport:{width:1250,height:886},deviceScaleFactor:2});
    const errors=[];
    page.on('pageerror',e=>errors.push(e.message));
    await page.goto(base+'board.css');
    await page.setContent('<html><head><base href="'+base+'"><style>'+themeCss+'</style></head><body></body></html>');
    await page.addScriptTag({content:'const nativeIcons='+JSON.stringify(icons)+';\n'+source});
    if(errors.length)throw Error(errors.join('; '));
    const meta=await page.evaluate(()=>boards);
    const geometry=new Map();
    const issues=[];
    for(const theme of ['light','dark']){
      const dir=path.join(root,theme);
      fs.mkdirSync(dir,{recursive:true});
      for(const [slug,name,ids] of meta){
        await page.evaluate(({theme,ids,name})=>{
          document.body.innerHTML='<div class="board '+theme+'">'+ids.map(id=>phone(id,theme==='dark')).join('')+'<div class="foot">'+watermark+'　·　'+name+'</div></div>';
        },{theme,ids,name});
        await page.evaluate(async()=>{await document.fonts.ready;await Promise.all([...document.images].map(i=>i.decode()));});
        const result=await page.evaluate(()=>[...document.querySelectorAll('.phone')].map(p=>{
          const m=p.querySelector('main');
          const rect=e=>{const r=e.getBoundingClientRect();return [r.x,r.y,r.width,r.height].map(Math.round)};
          const d=m.lastElementChild.getBoundingClientRect().bottom-m.getBoundingClientRect().bottom;
          return {id:p.dataset.screen,over:Math.max(0,Math.ceil(d)),wide:m.scrollWidth-m.clientWidth,rects:[...m.children].map(rect)};
        }));
        for(const r of result){
          if(r.over||r.wide)issues.push([theme,r.id,r.over,r.wide]);
          if(theme==='light')geometry.set(r.id,JSON.stringify(r.rects));
          else if(geometry.get(r.id)!==JSON.stringify(r.rects))issues.push(['theme geometry',r.id]);
        }
        await page.locator('.board').screenshot({path:path.join(dir,slug+'.png')});
      }
    }
    const previews=await page.evaluate(()=>[
      {key:'device',id:'scan',name:'Device',board:'03-device-assessment',file:'scan-motion.html',labels:['Device settings','Connection','Visible apps']},
      ...Object.entries(checks).map(([key,c])=>({key,id:key+'-working',name:c.name,board:c.board,file:key+'-motion.html',labels:c.stages.map(s=>s[3])}))
    ]);
    for(const preview of previews)await exportMotion(page,preview);
    fs.writeFileSync(path.join(root,'index.html'),gallery(meta,previews));
    for(const preview of previews)await verifyPreview(page,preview);
    console.log(JSON.stringify({boards:meta.length,layouts:geometry.size,issues,errors}));
    if(issues.length||errors.length)process.exitCode=1;
  }finally{await browser.close();}
}
run().catch(e=>{console.error(e);process.exitCode=1});
