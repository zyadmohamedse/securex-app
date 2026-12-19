const fs=require('fs'),path=require('path')
process.chdir(__dirname)
const get=p=>fs.readFileSync(p,'utf8'),b64=p=>fs.readFileSync(p).toString('base64')
const fonts=[['cairowght','Cairo','200 1000'],['noto-sans-arabicwght','Noto','100 900'],...[500,700,800].map(x=>['tajawal'+x,'Tajawal',x])].map(([f,name,w])=>'@font-face{font-family:'+name+';src:url(data:font/woff2;base64,'+b64('assets/'+f+'.woff2')+');font-weight:'+w+'}').join('')+['manrope','alexandria','readex-pro'].map((name,i)=>'@font-face{font-family:'+['Manrope','Alexandria','Readex'][i]+';src:url(data:font/woff2;base64,'+b64('assets/'+name+'.woff2')+');font-weight:100 900}').join('')
const out='../../../output/graduation-stage-4a/preview/'
fs.mkdirSync(out,{recursive:true})
const credits=fs.readdirSync('assets').filter(f=>f.endsWith('LICENSE.txt')).map(f=>f+'\n'+get('assets/'+f)).join('\n').replaceAll('--','—')
const app=get('app.js')
let page='<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>SecureX · Phone design review</title><!-- '+credits+' --><style>'+fonts+get('style.css')+'</style><main><aside id="tools"></aside><div id="phones"></div><div class="footer">Interactive concept · Sample data only. No device actions or submissions. Use the top controls to switch language, theme, Arabic font, text size and width.</div><div id="extra"></div></main><script>const icons='+get('assets/icons.json')+';'+app+'<\/script></html>'
fs.writeFileSync(out+'inline.html',page)
const snapshots=get('../inventory.psv').trim().split(/\r?\n/).map((line,i)=>{let [name,,,,,,,why]=line.split('|');return [name,b64(out+'../before/'+String(i+1).padStart(2,'0')+'.png'),why]})
const offline=page.replace('<script>','<script>const snapshots='+JSON.stringify(snapshots)+';')
fs.writeFileSync(out+'SecureX-4A3.html',offline.replace('<style>','<style>html{padding:22px 10px;background:#ecefec;color:#24292b}aside{--foreground:#20292d;--background:white;--border:#bbc2c0}button[data-control],select{background:#fff}'))

fs.writeFileSync(out+'qa.html',get(out+'SecureX-4A3.html').replace('</script>',"document.fonts.ready.then(()=>{"+get('review.js')+"})</script>"))
