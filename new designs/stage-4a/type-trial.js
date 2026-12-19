Promise.all([document.fonts.load('700 23px Almarai','قفل'),document.fonts.load('400 15px Almarai','قفل'),document.fonts.load('600 23px Plex','Lock'),document.fonts.load('400 15px Plex','Lock')]).then(()=>document.fonts.ready).then(()=>{const rows=[];for(const el of [...document.querySelectorAll('.spec')].slice(0,2)){
for(const [h,b,g,a,z] of [[22,15,4,10,20],[23,15,4,12,20],[24,16,6,12,24]]){
const t=el.querySelector('strong');t.style.fontSize=h+'px';t.nextElementSibling.style.fontSize=b+'px';t.parentElement.style.gap=g+'px';el.style.gap=a+'px';el.querySelector('.cta').style.marginTop=(z-a)+'px';
rows.push([el.lang,h,t.offsetHeight,t.nextElementSibling.offsetHeight,el.querySelector('.cta').offsetTop-el.offsetTop+el.querySelector('.cta').offsetHeight,el.offsetHeight]);}
}console.log(JSON.stringify(rows))})
