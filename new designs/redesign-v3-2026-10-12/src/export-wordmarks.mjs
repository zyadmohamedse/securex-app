import fs from 'node:fs';
import path from 'node:path';
import {createRequire} from 'node:module';
import {fileURLToPath,pathToFileURL} from 'node:url';
const require=createRequire(import.meta.url);
const {chromium}=require(require('node:os').homedir()+'/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/node_modules/playwright');
const base=path.resolve(path.dirname(fileURLToPath(import.meta.url)),'..');
const repo=path.resolve(base,'../..');
const masters=path.join(repo,'new designs/assets/logo');
const drawable=path.join(repo,'core/designsystem/src/main/res/drawable-nodpi');
fs.mkdirSync(drawable,{recursive:true});
const ctx=await chromium.launchPersistentContext(path.join(repo,'output/design-reference-browser'),{headless:true,executablePath:'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',deviceScaleFactor:1});
const p=await ctx.newPage();await p.route(/^https?:/,r=>r.abort());
try{
for(const theme of ['light','dark']){
 const file=path.join(masters,`wordmark-on-${theme}.svg`);
 let svg=fs.readFileSync(file,'utf8').replaceAll('#A83C58','#FFC629');
 fs.writeFileSync(file,svg);
 await p.setViewportSize({width:1400,height:360});
 await p.setContent(`<style>html,body{margin:0}</style>${svg}`);
 await p.evaluate(()=>document.fonts.ready);
 await p.screenshot({path:path.join(masters,`wordmark-on-${theme}.png`)});
 svg=svg.replace('viewBox="0 0 1400 360"','viewBox="270 65 860 225"').replace(/<rect[^>]*\/>/,'').replace('<svg ','<svg width="860" height="225" ');
 await p.setViewportSize({width:860,height:225});
 await p.setContent(`<style>html,body{margin:0;background:transparent}</style>${svg}`);
 await p.evaluate(()=>document.fonts.ready);
 await p.screenshot({path:path.join(drawable,`sx_wordmark_on_${theme}.png`),omitBackground:true});
}
console.log('Exported both wordmarks: gold X #FFC629, no theme tint.');
}finally{await ctx.close()}
