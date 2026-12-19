Promise.all([document.fonts.load('700 23px Almarai','قفل'),document.fonts.load('400 15px Almarai','قفل'),document.fonts.load('600 23px Plex','Lock'),document.fonts.load('400 15px Plex','Lock')]).then(()=>document.fonts.ready).then(()=>{
let checks=[];
for (let s of ['regular','large','xl']) {
 let heights;
 for(let mode of ['light','dark']){
 document.getElementById(mode).click();document.getElementById(s).click();
 let list=[...document.querySelectorAll('.spec')],h=list.map(el=>el.offsetHeight);
 let spills=[...document.querySelectorAll('main, .spec, .spec *')].filter(x=>x.clientWidth>0&&x.scrollWidth>x.clientWidth+1).length;
 checks.push([s,mode,spills,heights?JSON.stringify(h)===JSON.stringify(heights):true,h[0],h[1]]);
 heights=h;
 }}
console.log(JSON.stringify(checks));document.getElementById('dark').click();document.getElementById('regular').click()})
