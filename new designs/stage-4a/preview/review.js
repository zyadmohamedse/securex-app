
const reports=[],errors=[]
function test(f,actions,pg,assertion=()=>true){
fixture=f;s=fresh();S[0]=s;id=0
try{for(const g of actions.split(' ')){
const el=document.createElement('div');el.innerHTML=display(0)
if(!el.querySelector('[data-go="'+g+'"]'))throw Error('Missing '+g+' on '+s.page)
go(g)
}
if(pg!==s.page||!assertion())throw Error('unexpected '+s.page+' for '+pg);reports.push(pg)
}catch(e){errors.push([actions,String(e)])}}
test('first','scope scan scanned results finding android returned checking confirm results timeline','timeline',()=>s.attempt==='verified')
test('multi','finding android returned checking confirm next','wifi')
test('lock','finding manual returned checking unknown results','results',()=>s.retained)
test('verified','scope scan saveFail','home',()=>s.attempt==='fail')
test('lock','device permissions apps groups camera external back','camera')
test('lock','device applock locksetup manageLock toggleLock challenge','challenge')
test('lock','network rules rule saverules vpn deny rule undo','rules',()=>s.saved&&s.rule&&!s.active)
test('lock','network rules rule saverules vpn approve stop','rules',()=>!s.active)
test('lock','sms smsResult handoff url back','handoff')
test('lock','qr decoded offline','offline')
test('lock','apk unreadable back','apk')
test('lock','settings data historyToggle deletePhone erase','data',()=>s.history&&s.deleted)
test('lock','settings data deleteLinks erase','data',()=>s.cleared&&!s.deleted)
test('lock','network net2 dns allowdns','networkExample')
test('lock','network net1 appdata rules back','appdata')
test('lock','results filter2 gap back','results',()=>s.filter===2)
test('first','scope scan saveFail','home',()=>s.noBase)
test('sparse','results gap scope scan scanned','home',()=>!s.sparse)
test('first','scope scan saveFail scope scan saveFail','home',()=>s.noBase)
test('lock','network options router allowrouter allowrouter','options',()=>!s.router)
test('multi','finding android returned checking confirm','proof')
let pages=[...new Set([...screens.toString().matchAll(/case '([^']+)'/g),...other.toString().matchAll(/case '([^']+)'/g)].map(m=>m[1]).concat(['home']))]
let n=0,over=[]
for(let k of [0,1])for(let w of [0,1,2])for(let a of [true,false])for(let pg of pages){
size=w;arab=a;dark=w===1;S[k]=fresh();S[k].page=pg
try{$('phones').innerHTML=display(k);let o=document.querySelector('.body');if(o.scrollWidth>o.clientWidth+1)over.push([pg,w,a,o.scrollWidth-o.clientWidth]);n++}catch(e){errors.push([pg,String(e)])}
}
for(let f=0;f<5;f++)for(let j of ['first','fail','verified','gap','lock','multi','sparse'])for(let t=0;t<3;t++){size=t;arab=true;font=f;fixture=j;S=[fresh(),fresh()];for(let q of [0,1]){ $('phones').innerHTML=display(q);let body=document.querySelector('.body');if(body.scrollWidth>body.clientWidth+1)over.push(['type',q,t,j,f]);n++}}
for(let i=0;i<49;i++){try{setFrame(i)}catch(e){errors.push([i,String(e)])}}
document.body.innerHTML='<pre id="report">'+JSON.stringify({reports,errors,n,over})+'</pre>'
