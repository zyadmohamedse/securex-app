const fs=require('fs'),path=require('path')
process.chdir(__dirname)
const read=p=>fs.readFileSync(p,'utf8'),o='../../../output/graduation-stage-4a/art-direction/'
const icons=JSON.parse(read('solar.json'))
const fonts=['cairowght','manrope'].map((f,i)=>'@font-face{font-family:'+(i?'Manrope':'Cairo')+';src:url(data:font/woff2;base64,'+fs.readFileSync('../preview/assets/'+f+'.woff2').toString('base64')+');font-weight:100 900}').join('')
const screens=Function('icons',read('screens.js')+';return screens()')(icons)
const css=fonts+read('styles.css')
const doc=(body,extra='')=>'<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8"><style>'+css+extra+'</style><body>'+body+'</body></html>'
for(const [k,v] of Object.entries(screens))fs.writeFileSync(o+k+'.html',doc(v))
const batch=Object.values(screens).join('')
fs.writeFileSync(o+'batch.html',doc(batch,'body{display:flex;direction:ltr;width:2472px}.phone{flex:none;direction:rtl}'))
