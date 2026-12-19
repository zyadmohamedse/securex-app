
const pageArt={missing:'wifi',details:'device',history:'clock',manual:'book',noApps:'apps',noMatches:'search',appsError:'alert',apps:'apps',permissions:'camera',special:'eye',preferences:'lock',method:'key',manage:'lock',locked:'lock',unlocked:'lock'};
function illustrate(id,body){
  if(!pageArt[id])return body;
  const hero='<div class="crest">'+metal(pageArt[id])+'</div>';
  if(['apps','manage','locked','unlocked'].includes(id)){
    const tag=id==='apps'?'<h3>':'<div class="sheetRows">';
    const offset=body.indexOf(tag);
    const end=body.indexOf(id==='apps'?'</h3>':'</div>',offset)+(id==='apps'?5:6);
    return body.slice(0,offset)+'<div class="artLine">'+hero+body.slice(offset,end)+'</div>'+body.slice(end);
  }
  return hero+body;
}
let lastY=0;
function wall(){
  document.body.classList.remove('single');
  $('workspace').hidden=true;
  $('boards').innerHTML='';
  $('wall').hidden=false;
  $('atlasHead').hidden=false;
  $('size').value='normal';
  const category=$('category').value;
  const prevSource=source,prevSubject=subject;
  $('wall').innerHTML=Object.entries(chapters).filter(([name])=>!category||category===name).map(([name,list])=>
    '<section><div class="chapter"><h2>'+name+'</h2><span>'+Object.keys(list).length+' screens</span></div><div class="spread">'+Object.keys(list).map(id=>{
      source=roots.includes(id)?id:['connection','netReview'].includes(id)?'network':'mixed';
      subject=id==='screenLock'?'screenLock':'usb';
      return '<div class="sheet"><div inert>'+frame(id,$('tone').value==='Dark',false,false)+'</div><button aria-label="Open '+titles[id]+'" data-open="'+id+'"><b>'+number(id)+'</b> '+titles[id]+' <span>↗</span></button></div>';
    }).join('')+'</div></section>').join('');
  source=prevSource;subject=prevSubject;
  fit();
}
function fit(){
  const z=Math.min(Number($('zoom').value),(document.documentElement.clientWidth-32)/390);
  $('wall').style.setProperty('--zoom',z);
  $('wall').style.setProperty('--unit',Math.ceil(390*z)+'px');
  $('workspace').style.setProperty('--fit',Math.min(1,(document.documentElement.clientWidth-30)/($('size').value==='wide'?780:$('size').value==='large'?320:390)));
}
function openScreen(id){
  if($('workspace').hidden) lastY=scrollY;
  document.body.classList.add('single');
  $('wall').hidden=true;$('atlasHead').hidden=true;
  $('workspace').hidden=false;
  selectBoard(id);
  fit();scrollTo(0,0);
}
$('wall').onclick=e=>{const b=e.target.closest('[data-open]');if(b)openScreen(b.dataset.open)};
$('homeAtlas').onclick=()=>{const was=$('workspace').hidden;if(was)$('category').value='';wall();scrollTo(0,was?0:lastY)};
$('prev').onclick=()=>openScreen(names[(names.indexOf(current)+names.length-1)%names.length]);
$('next').onclick=()=>openScreen(names[(names.indexOf(current)+1)%names.length]);
for(const name of Object.keys(chapters))$('category').add(new Option(name,name));
$('bar').onchange=e=>{
  if(e.target.id==='zoom'){fit();return}
  if($('workspace').hidden)wall();else{render();fit()}
  if(e.target.id==='category')scrollTo(0,0);
};
addEventListener('resize',fit);
addEventListener('keydown',e=>{
 if($('workspace').hidden||e.target.tagName==='SELECT')return;
 if(e.key==='Escape')$('homeAtlas').click();
 if(e.key==='ArrowLeft')$('prev').click();
 if(e.key==='ArrowRight')$('next').click();
});
if(location.hash&&names.includes(current))openScreen(current);else wall();
