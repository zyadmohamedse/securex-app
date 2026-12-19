const fs=require('fs'),path=require('path')
process.chdir(path.resolve(__dirname,'../..'))
const d='new designs/stage-4a/',o='output/graduation-stage-4a/'
const read=p=>fs.readFileSync(p,'utf8').replace(/\r\n/g,'\n')
const write=(file,s)=>fs.writeFileSync(o+file,s)
fs.mkdirSync(o,{recursive:true})
const base='core/designsystem/src/main/'
const fonts=['ibm_plex_sans_arabic_regular','ibm_plex_sans_arabic_semibold','almarai_regular','almarai_bold'].map((f,i)=>`@font-face{font-family:${i<2?'Plex':'Almarai'};font-weight:${[400,600,400,700][i]};src:url(data:font/ttf;base64,${fs.readFileSync(base+'res/font/'+f+'.ttf').toString('base64')})}`).join('\n')
const tokens=read(base+'kotlin/com/securex/core/designsystem/theme/Color.kt').split(/val (?:Light|Dark)SecureXColors = SecureXColors\(/).slice(1).map(section=>Object.fromEntries([...section.matchAll(/(\w+) = Color\(0xFF([\dA-F]{6})\)/g)].map(m=>[m[1],'#'+m[2]])))
const icons={}
for(const k of ['check','alert','lock','forward','down']){
 const s=k==='forward'||k==='down'?`<svg viewBox="0 0 24 24" class="${k}"><path fill="none" stroke="currentColor" stroke-width="2" d="${k==='forward'?'M9 6l6 6-6 6':'M6 9l6 6 6-6'}"/></svg>`:read('new designs/assets/icons/'+k+'.svg').trim().replace(/ role="img" aria-label="[^"]+"/,'')
 icons[k]=s.replace('<svg ','<svg width="22" height="22" aria-hidden="true" ')
}
const page=read(d+'specimens.html.in').replace('/*TOKENS*/',JSON.stringify(tokens)).replace('/*ICONS*/',JSON.stringify(icons)).replace('/*FONTS*/',fonts)
write('components.html',page.replace('<style>','<style>html{color-scheme:light dark;padding:18px}'))
write('trial.html',page.replace('/*TEST*/',read(d+'type-trial.js')))
write('review.html',page.replace('/*TEST*/',read(d+'layout-check.js')))
write('inline.html',page.replace('pairs.map','pairs.slice(0,3).map'))
const lum=c=>c.slice(1).match(/../g).map(v=>parseInt(v,16)/255).map(x=>x<=.04045?x/12.92:((x+.055)/1.055)**2.4).reduce((a,x,i)=>a+x*[.2126,.7152,.0722][i],0)
let out=['pair,light,dark']
for(const [a,b] of [['ink','paper'],['muted','paper'],['muted','canvas'],['onGold','gold'],['greenText','mint'],['blueText','sky'],['amberText','amberSoft'],['coralText','coralSoft'],['ink','canvas']]){
 const scores=tokens.map(t=>{const vals=[lum(t[a]),lum(t[b])];return (Math.max(...vals)+.05)/(Math.min(...vals)+.05)})
 if(scores.some(n=>n<4.5))throw Error(a)
 out.push([a+'/'+b,...scores.map(n=>n.toFixed(2))].join(','))
}
console.log(out.join('\n'));write('contrast.csv',out.join('\n')+'\n')
const records=read(d+'baseline.csv').trim().split('\n').slice(1).map(r=>r.split(','))
const data=read(d+'inventory.psv').trim().split('\n').map(r=>r.split('|'))
const extras=['Urgent · 13 unanswered','Progress above saved state','Failed save','Narrow Home','Device label · Arabic','History enabled, empty','History off, empty','First URL draft','Lock finding','Verification running','Urgent · Arabic','Open Wi-Fi']
const crypto=require('crypto')
const assert=require('assert')
assert.equal(records.length,61)
assert.equal(data.length,49)
let gallery=[]
for(const [i,[id,p,lang,mode,size,scale,hash]] of records.entries()){
const saved=o+'before/'+id+'.png'
const valid=f=>fs.existsSync(f)&&crypto.createHash('sha256').update(fs.readFileSync(f)).digest('hex')===hash
if(!valid(saved)&&valid(p)){fs.mkdirSync(o+'before',{recursive:true});fs.copyFileSync(p,saved)}
if(!valid(saved)){console.warn('Capture unavailable or changed',id);continue}
let [name,q,route,code,x,subject,act,note]=data[i]||[extras[i-49],'Regression fixture','','','','','','']
gallery.push({id,name,q,route,code,subject,act,note,info:[lang,mode,size,scale+'×'].join(' · '),src:'data:image/png;base64,'+fs.readFileSync(saved).toString('base64')})
}
if(gallery.length===61)write('reference.html',read(d+'atlas.html.in').replace('/*DATA*/',JSON.stringify(gallery)))

const ledger=read(d+'inventory.psv').trim().split('\n').map(r=>r.split('|'))
const taskHeader=read(d+'tasks.md').split('\n| 01 |')[0]
const copyHeader=read(d+'copy.md').split('\n| 01 |')[0]
let tasks=taskHeader,copy=copyHeader
ledger.forEach(([label,q,route,code,x,c,a,n],i)=>{
const id=String(i+1).padStart(2,'0')
const [ar,en]=c.split(' / '),[act,verb]=a.split(' / ')
assert(ar&&en&&act&&verb&&n)
tasks+='\n| '+[id,label,q,route,code,n].join(' | ')+' |'
copy+='\n| '+[id,ar,act,en,verb,n].join(' | ')+' |'
})
assert.equal(tasks.trim(),read(d+'tasks.md').trim())
assert.equal(copy.trim(),read(d+'copy.md').trim())
console.log('Verified',ledger.length,'tasks and bilingual entries;',gallery.length,'capture references')
