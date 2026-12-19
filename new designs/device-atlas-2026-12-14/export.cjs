
const {chromium}=require('playwright-core');
const {pathToFileURL}=require('node:url');
const fs=require('node:fs'),path=require('node:path');
(async()=>{
 const browser=await chromium.launch({executablePath:process.env.CHROMIUM_PATH||'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',headless:true,args:["--disable-gpu","--disk-cache-size=1","--disable-background-networking"]});
 try{
 const p=await browser.newPage({viewport:{width:1720,height:1060}});
 p.on('pageerror',e=>console.log('ERROR',e.message));
 await p.goto(pathToFileURL(path.join(__dirname,'Device-atlas.html')).href);
 await p.evaluate(()=>document.fonts.ready);
 console.log(await p.evaluate(()=>[document.querySelectorAll('.sheet').length,document.body.scrollWidth]));
 await p.addStyleTag({content:`#bar,#atlasHead,.chapter{display:none!important}#wall{padding:24px 16px}#wall section{display:contents}#wall{display:grid;grid-template-columns:repeat(4,390px);justify-content:center;gap:28px}.spread{display:contents}.sheet button{pointer-events:none}.phone{box-shadow:none}figure{margin:0} body{background:#e3e3df}`});
 const out=path.join(__dirname,'boards');fs.mkdirSync(out,{recursive:true});
 for(const lang of ['ar','en'])for(const theme of ['Light','Dark']){
  await p.evaluate(([lang,theme])=>{
    $('language').value=lang;$('tone').value=theme;wall();
    document.body.style.background=theme==='Dark'?'#343638':'#e3e3df';
    $('wall').style.color=theme==='Dark'?'white':'#181a1d';
  },[lang,theme]);
  await p.evaluate(async()=>{await document.fonts.ready;await Promise.all([...document.images].map(i=>i.decode()))});
  if(!process.argv.includes('fast'))await p.screenshot({path:path.join(out,lang+'-'+theme+'-56.jpg'),fullPage:true,quality:94});
  await p.evaluate(()=>{
   const elements=[...document.querySelectorAll('.sheet')];
   const pick=['mixed','progress','result','usb','apps','manage','history','fixed'];
   $('wall').replaceChildren(...pick.map(id=>elements.find(el=>el.querySelector('[data-page]').dataset.page===id)));
  });
  await p.screenshot({path:path.join(out,lang+'-'+theme+'-overview.png'),fullPage:true});
  if(process.argv.includes('fast'))break;
 }
 } finally{await browser.close()}
})().catch(e=>{console.error(e);process.exitCode=1});
