function render(){
const T=THREE, R=new T.WebGLRenderer({antialias:true,alpha:true,preserveDrawingBuffer:true})
R.setSize(840,840)
const scene=new T.Scene(),camera=new T.OrthographicCamera(-3.1,3.1,3.1,-3.1,0.01,80)
camera.position.z=12
const add=(p,m,x=0,y=0,z=0)=>{p.add(m);m.position.set(x,y,z);return m},group=(p,...pos)=>add(p,new T.Group(),...pos)
let env=document.createElement('canvas');env.width=1024;env.height=512
let ctx=env.getContext('2d'),grad=ctx.createLinearGradient(0,0,0,512)
for(const [a,c] of [[0,'#e7f0ff'],[.3,'#7391b0'],[.44,'#101833'],[.57,'#283750'],[.82,'#a9c9f8'],[1,'#fff']])grad.addColorStop(a,c)
ctx.fillStyle=grad;ctx.fillRect(0,0,1024,512)
for(let x of [12,254,466,764,970]){ctx.fillStyle='white';ctx.fillRect(x,26,x===764?136:58,240);ctx.fillRect(x+76,65,12,168)}
ctx.fillRect(320,294,546,31)
const tex=new T.CanvasTexture(env);tex.mapping=T.EquirectangularReflectionMapping;tex.colorSpace=T.SRGBColorSpace;scene.environment=tex
for(let [c,n,x,y,z] of [[0xfff8e8,2.15,-4,7,5],[0xbadcff,1.25,5,0,3],[0x93c8ff,3.8,2,4,-3],[0xffac52,1.35,-6,-3,2]])add(scene,new T.DirectionalLight(c,n),x,y,z)
const mat=(color,metalness=.18,roughness=.3,envMapIntensity=.68)=>new T.MeshStandardMaterial({color,metalness,roughness,envMapIntensity})
const ice=mat(0xd0e5ff,.83,.17,1.54),gold=mat(0xffb300,.52,.25,1.07),black=mat(0x101831,.52,.21),yellow=mat(0xffc729,.28,.24),white=mat(0xffffff,.05,.28),blue=mat(0x2859e8,.36,.26),cobalt=mat(0x172955,.62,.28),navy=mat(0x182963,.46,.29),teal=mat(0x01c7b2,.2,.27),violet=mat(0x7753ff,.24,.3),edge=mat(0x7198ff,.58,.18,1.3)
function mesh(parent,geo,m,...pos){return add(parent,new T.Mesh(geo,m),...pos)}
function extr(p,s,m,z,t,b=.05,x=0,y=0){return mesh(p,new T.ExtrudeGeometry(s,{depth:t,bevelEnabled:true,bevelThickness:b,bevelSize:b,bevelSegments:7,curveSegments:28}),m,x,y,z)}
function box(p,m,w,h,r,x,y,z,t=.16,b=.048){
let s=new T.Shape(),l=-w/2,u=h/2
s.moveTo(l+r,u);s.lineTo(-l-r,u);s.quadraticCurveTo(-l,u,-l,u-r);s.lineTo(-l,-u+r);s.quadraticCurveTo(-l,-u,-l-r,-u);s.lineTo(l+r,-u);s.quadraticCurveTo(l,-u,l,-u+r);s.lineTo(l,u-r);s.quadraticCurveTo(l,u,l+r,u)
return extr(p,s,m,z,t,b,x,y)}
function tube(p,m,pts,r){let cp=new T.CatmullRomCurve3(pts.map(a=>new T.Vector3(...a)));return mesh(p,new T.TubeGeometry(cp,96,r,24),m)}
function ball(p,m,r,...xyz){return mesh(p,new T.SphereGeometry(r,40,30),m,...xyz)}
function shield(p,m,scale,z,t,b){
let s=new T.Shape();s.moveTo(0,2.47);s.bezierCurveTo(.55,2.4,1.18,1.94,2.02,1.82);s.quadraticCurveTo(2.22,1.8,2.22,1.56);s.bezierCurveTo(2.22,-.2,2.1,-1.65,0,-2.55);s.bezierCurveTo(-2.1,-1.65,-2.22,-.2,-2.22,1.56);s.quadraticCurveTo(-2.22,1.8,-2.02,1.82);s.bezierCurveTo(-1.18,1.94,-.55,2.4,0,2.47)
let obj=extr(p,s,m,z,t,b);obj.scale.set(scale,scale,1);return obj}
function lock(p){
let pts=[[.59,-.08,.04],[.59,.7,.04]]
for(let i=0;i<=22;i++){let a=i*Math.PI/22;pts.push([.59*Math.cos(a),.93+.59*Math.sin(a),.04])}
tube(p,ice,pts,.16);ball(p,ice,.16,-.59,.93,.04)
box(p,gold,1.95,1.42,.24,0,-.33,-.21,.46,.14)
box(p,yellow,1.94,1.4,.24,0,-.31,.23,.11,.105)
let k=group(p,0,-.23,.44);ball(k,black,.22,0,0,0).scale.z=.25;box(k,black,.16,.42,.08,0,-.24,0,.025,.022)
}
function phone(p){
box(p,ice,2.42,4.34,.4,0,0,-.24,.24,.095);box(p,black,2.35,4.28,.39,0,0,.01,.06,.085);box(p,blue,2.21,4.12,.32,0,0,.145,.02,.045);box(p,black,.68,.13,.06,0,1.85,.193,.009,.01)
box(p,white,.9,.036,.018,0,-1.9,.195,.005,.003)
for(let i=0;i<3;i++){box(p,ice,.045,.33,.02,-1.29,.45+i*.48,-.16,.09,.018)}
}
function capsule(p,m,x,y,z,ry){
let g=group(p,x,y,z);g.rotation.y=ry
let pts=[];for(let k of [0,1])for(let i=0;i<=24;i++){let a=(k+i/24)*Math.PI;pts.push([Math.cos(a)*.82,Math.sin(a)*.82+(k?-0.68:.68),0])}
pts.push(pts[0]);tube(g,m,pts,.32)
}
function packet(p){
box(p,yellow,3.2,2.9,.48,0,0,-.68,1.45,.18)
box(p,gold,3.35,.74,.21,0,1.1,-.85,1.8,.09)
box(p,white,.72,.81,.06,0,1.06,1.04,.04,.018);box(p,white,.72,1.78,.08,0,1.57,-.015,.035,.01).rotation.x=Math.PI/2
box(p,black,.91,.105,.04,.74,-.91,.955,.012,.02)
}
// A separate inspection mark keeps the app package intact at small sizes.
function inspection(p,warning){
  let parcel=group(p,-.54,.36,-.2)
  parcel.rotation.set(.28,-.40,-.04)
  box(parcel,mat(0x17378a,.25,.29,.6),3.17,2.91,.37,0,-.06,-.93,1.74,.15)
  box(parcel,gold,3.31,.82,.22,0,1.1,-1.06,1.98,.095)
  box(parcel,yellow,3.28,.74,.22,0,1.17,-1.05,1.95,.1)
  box(parcel,ice,.6,1.99,.04,0,1.64,0,.026,.016).rotation.x=Math.PI/2
  box(parcel,white,.6,.61,.05,0,1.13,1.036,.03,.017)
  for(let i of [-1,1])for(let j of [-1,1]){
    box(parcel,(i===1&&j===1)?yellow:ice,.4,.4,.09,-.64+.29*i,-.34+.29*j,1,.05,.026)
  }
  let lens=group(p,.91,-.51,1.92)
  lens.rotation.set(.05,-.23,-.08)
  tube(lens,cobalt,[[.57,-.57,0],[1.54,-1.54,0]],.21)
  tube(lens,gold,[[.91,-.91,0],[1.55,-1.55,0]],.25)
  ball(lens,gold,.25,1.55,-1.55,0)
  let disc=mesh(lens,new T.CylinderGeometry(.955,.955,.17,80),black,0,0,-.07)
  disc.rotation.x=Math.PI/2
  mesh(lens,new T.TorusGeometry(1,.155,24,88),ice)
  mesh(lens,new T.TorusGeometry(.86,.036,16,88),edge,0,0,.09)
  if(warning){
    const coral=mat(0xff6956)
    box(lens,coral,.22,.72,.109,0,.19,.09,.075,.04)
    ball(lens,coral,.15,0,-.48,.16)
  }else{
    const cyan=mat(0x52e3f5,.19,.23)
    const ridge=pts=>{
      const path=pts.map(([x,y])=>[x,y,.13])
      tube(lens,cyan,path,.047)
      for(const tip of [path[0],path.at(-1)])ball(lens,cyan,.047,...tip)
    }
    ridge([[-.6,.07],[-.45,.42],[-.14,.59],[.22,.55],[.47,.34]])
    ridge([[-.54,-.35],[-.44,-.16],[-.37,.18],[-.18,.35],[.09,.39],[.34,.24],[.43,-.01],[.36,-.43]])
    ridge([[-.38,-.51],[-.23,-.23],[-.18,.05],[0,.18],[.18,.06],[.13,-.35],[.04,-.6]])
    ridge([[-.16,-.54],[-.06,-.29],[0,-.05]])
    ridge([[.6,.08],[.61,-.14],[.56,-.26]])
  }
}
let all={}
for(const name of ['shield','link','qr','message','box','router','phone','folder','scan','inspection','apk_warning','neutral','unknown','error','completed']){
let p=group(scene);p.rotation.set(.18,-.37,-.12)
if(['shield','neutral','unknown','error','completed'].includes(name)){
// Keep the full lower-left rim visible as the Home state changes.
p.rotation.set(.12,-.18,-.105)
shield(p,cobalt,1,-.43,.41,.105);shield(p,ice,.98,.04,.15,.072);shield(p,edge,.938,.224,.084,.048);shield(p,navy,.91,.33,.11,.055);shield(p,edge,.83,.445,.018,.014);shield(p,black,.816,.465,.022,.02)
if(name==='shield'){
// Offset the lock for the oblique view. Its lower left corner must clear every rim.
let l=group(p,.145,.025,.84);l.scale.setScalar(.96);lock(l)
}else{
    let l=group(p,0,-.14,.82)
    const coral=mat(0xff725c), mint=mat(0x43e5c0)
    if(name==='neutral'){
      l.position.set(-.045,-.055,.82);l.scale.setScalar(.92)
      let ring = mesh(l,new T.TorusGeometry(.82,.16,24,80),ice,-.14,.34,.08)
      tube(l,gold,[[.43,-.28,.08],[1.09,-1.08,.08]],.2)
      ball(l,gold,.2,1.09,-1.08,.08)
    }
    if(name==='completed'){
      tube(l,mint,[[-.99,.04,0],[-.38,-.63,0],[.94,.81,0]],.21)
      ball(l,mint,.21,-.99,.04,0);ball(l,mint,.21,.94,.81,0)
    }
    if(name==='unknown'){
      tube(l,yellow,[[-.66,.71,0],[-.44,1.09,0],[.22,1.13,0],[.59,.69,0],[.46,.23,0],[0,-.16,0],[0,-.41,0]],.19)
      ball(l,yellow,.19,-.66,.71,0);ball(l,yellow,.19,0,-.41,0)
      ball(l,yellow,.24,0,-1.02,0)
    }
    if(name==='error'){
      box(l,coral,.4,1.69,.19,0,.51,0,.16,.055);ball(l,coral,.29,0,-.99,.12)
    }
}
}
if(name==='inspection'||name==='apk_warning'){p.rotation.set(0,0,0);inspection(p,name==='apk_warning')}
if(name==='link'||name==='scan'){p.rotation.set(.16,-.18,-.8);capsule(p,name==='scan'?gold:blue,0,1,0,.14);capsule(p,name==='scan'?ice:teal,0,-1,0,1.17)}
if(name==='message'){box(p,violet,4.1,3.1,.88,0,.22,-.5,.85,.24);let s=new T.Shape();s.moveTo(-1.33,-1);s.lineTo(-1.3,-2);s.lineTo(-.1,-1.12);extr(p,s,violet,-.26,.42,.1);for(let j=-1;j<2;j++)ball(p,white,.265,j*.92,.24,.56)}
if(name==='qr'){box(p,black,3.9,3.9,.65,0,0,-.42,.52,.22);for(let j of [-1,1])for(let k of [-1,1]){if(j==1&&k===-1){for(let [x,y] of [[.44,-.5],[1.35,-1.32],[.44,-1.32]])box(p,yellow,.41,.41,.09,x,y,.35,.07,.04)}else{box(p,white,1.22,1.22,.21,j*.9,k*.9,.34,.06,.06);box(p,black,.56,.56,.12,j*.9,k*.9,.46,.05,.03)}}}
if(name==='box'){p.rotation.set(.38,-.52,.04);packet(p)}
if(name==='router'){
p.rotation.set(.32,-.42,.02)
box(p,black,4,1,.3,0,-.9,-.91,1.95,.15)
box(p,white,4,.73,.3,0,-.66,-.94,2,.15)
for(let x of [-1.63,1.63]){let item=box(p,ice,.16,3.5,.08,x,.78,-.71,.18,.065);item.rotation.z=x*-.09}
for(let i=0;i<4;i++)ball(p,i<3?teal:gold,.082,-1.46+i*.34,-1.26,1.18)
for(let r of [.54,.97,1.4]){let pts=[];for(let j=0;j<=20;j++){let a=.86+j*.072;pts.push([Math.cos(a)*r,.3+Math.sin(a)*r,.55])}tube(p,gold,pts,.09)}
ball(p,gold,.14,0,.39,.55)
}
if(name==='phone'){p.rotation.set(.19,-.54,-.18);phone(p);let l=group(p,.45,-.31,.58);l.scale.setScalar(.89);lock(l)}
if(name==='folder'){
box(p,gold,4,2.8,.28,0,0,-.5,.28,.12);box(p,gold,1.6,.61,.18,-1.2,1.35,-.5,.23,.09)
for(let i of [0,1]){let page=box(p,i?white:blue,3.43,2.63,.2,0,.32,-.12+.3*i,.1,.055);page.rotation.z=i?.18:-.12}
box(p,yellow,4,2.21,.3,0,-.46,.54,.16,.14).rotation.x=-.18}
R.render(scene,camera);all[name]=R.domElement.toDataURL('image/png').split(',')[1];scene.remove(p)
}
document.body.textContent=JSON.stringify(all)
}
