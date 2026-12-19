// Run with Node and playwright-core available. The browser reads local files only.
const {chromium}=require('playwright-core');
const {pathToFileURL}=require('node:url');
const fs=require('node:fs'),path=require('node:path');
(async()=>{
 const browser=await chromium.launch({executablePath:process.env.CHROMIUM_PATH||'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',headless:true,args:["--disable-gpu","--disk-cache-size=1","--disable-background-networking"]});
 try{
 const p=await browser.newPage({viewport:{width:1490,height:1120}});
 const errors=[];
 p.on('request',r=>{if(/^https?:/.test(r.url()))errors.push('external request')});
 p.on('pageerror',e=>errors.push(e.message));
 p.on('requestfailed',r=>errors.push(r.url()));
 await p.goto(pathToFileURL(path.join(__dirname,process.argv[2]||'index.html')).href);
 await p.evaluate(()=>document.fonts.ready);
 if(errors.length)throw Error(errors);
 const audit=await p.evaluate(async()=>{
 const errors=[], states=Object.keys(titles); if(document.querySelectorAll('.sheet').length!==56)throw Error('wall');openScreen('mixed'); document.getElementById("wall").replaceChildren();
 let n=0;
 for(const lang of ['ar','en'])for(const size of ['normal','large','wide']){
   $('language').value=lang; $('size').value=size;
   for(const id of states){
     selectBoard(id);
     await document.fonts.ready;
     const phones=[...document.querySelectorAll('.phone')];
     const metrics=phones.map(f=>{
       n++;
       const nodes=[f,...f.querySelectorAll('main,button,.entry,.words,h1,h2,.panel,.sub,.tabs,.navItem,.keypad,nav')];
       for(const el of nodes)if(el.scrollWidth>el.clientWidth+2 && el.clientWidth>0)errors.push([id,lang,size,el.className||el.tagName,el.scrollWidth-el.clientWidth]);
       for(const el of f.querySelectorAll('.words,.tabs button'))if(el.clientWidth<40)errors.push(['narrow',id,lang,size,el.clientWidth]);for(const el of f.querySelectorAll('[data-to]'))if(!states.includes(el.dataset.to)&&!['back','external'].includes(el.dataset.to))errors.push(['route',id,el.dataset.to]);
       const mark=f.querySelector('.word');
       if(mark&&mark.getBoundingClientRect().left-f.getBoundingClientRect().left>24)errors.push(['logo',id]);
       return nodes.map(el=>[el.getBoundingClientRect().top-f.getBoundingClientRect().top,el.offsetWidth,el.offsetHeight,el.scrollHeight]);
     });
     if(JSON.stringify(metrics[0])!==JSON.stringify(metrics[1]))errors.push(['parity',id,lang,size]);
   }
 }
 return {states:states.length,frames:n,errors};
 });
 console.log(JSON.stringify(audit).slice(0,1800));
 const out=path.join(__dirname,'boards'); fs.mkdirSync(out,{recursive:true});
 for(const [id,language,size,mode] of [['mixed','ar','normal','pair'],['mixed','en','normal','pair'],['mixed','ar','large','pair'],['result','en','normal','pair'],['returned','ar','normal','pair'],['manage','en','normal','pair'],['apps','ar','normal','pair'],['progress','ar','normal','pair']]){
 await p.evaluate(([id,lang,size,mode])=>{ $('language').value=lang;$('size').value=size;selectBoard(id);$('mode').value=mode;render();},[id,language,size,mode]);
 await p.evaluate(async()=>{await document.fonts.ready;await Promise.all([...document.images].map(i=>i.decode()))});
 await p.locator('#boards').screenshot({path:path.join(out,[id,language,size,mode].join('-')+'.png')});
 }
 const smoke=await p.evaluate(()=>{
  $('language').value='en'; const paths=[['mixed','review','usb','returned','verify','fixed','serious'],['first','progress','saving','result','all'],['network','netReview','review','all'],['manage','preferences','disable','back'],['apps','permissions','permissionDetail','back']];
  for(const [start,...targets] of paths){
    selectBoard(start);
    for(const target of targets){
      const el=document.querySelector('[data-to="'+target+'"]');
      if(!el)throw Error(current+' to '+target);
      el.click();
      if(target!=='back'&&current!==target)throw Error(current);
      if(current==='review'&&source==='network'&&!document.querySelector('.phone h2').textContent.includes('No findings'))throw Error('filter count');
    }
  }
  return paths.length;
 });
 const report={...audit,smoke,errors:audit.errors.concat(errors)};
 fs.writeFileSync(path.join(__dirname,'verification.json'),JSON.stringify(report,null,2));
 if(report.errors.length)process.exitCode=1;
 }finally{await browser.close()}
})().catch(e=>{console.error(e);process.exitCode=1});