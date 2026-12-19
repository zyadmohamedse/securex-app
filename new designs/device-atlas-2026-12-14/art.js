
// Original miniature product illustrations. Each drawing owns its gradients.
let drawingId=0;
function metal(kind='shield',variant=''){
  const id='m'+(++drawingId);
  const grad=(key,colors,x=1,y=1)=>`<linearGradient id="${id+key}" x2="${x}" y2="${y}">${colors.map((c,i)=>`<stop offset="${100*i/(colors.length-1)}%" stop-color="${c}"/>`).join('')}</linearGradient>`;
  const g=k=>`url(#${id+k})`;
  const gold=g('au'),ink=g('ink'),edge=g('edge'),brass=g('brass'),rim=g('rim'),black='#141719';
  const defs=grad('au',['#fff6c2','#ffda54','#ffbd12','#f09700'],.42,1)+grad('ink',['#565b61','#292e32','#111417','#26292b'],.52,1)+
    grad('edge',['#363a3e','#b9bcc0','#414449','#131518','#787a7e','#26282b'],0,1)+
    grad('brass',['#a25b00','#ffdf54','#ffbe0d','#9c4600','#ffc12b','#b66e02'],0,1)+
    grad('rim',['#fff7df','#ffd974','#eeae00','#fff4b1','#f2ae06'],1,.3);
  const rect=(x,y,w,h,r,fill,stroke='none',sw=1)=>`<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${fill}" stroke="${stroke}" stroke-width="${sw}"/>`;
  const circle=(x,y,r,f,s='none',w=1)=>`<circle cx="${x}" cy="${y}" r="${r}" fill="${f}" stroke="${s}" stroke-width="${w}"/>`;
  const path=(d,f,s='none',w=1)=>`<path d="${d}" fill="${f}" stroke="${s}" stroke-width="${w}"/>`;
  const symbol=(sym,x,y,w,color=black)=>`<g color="${color}" transform="translate(${x} ${y}) scale(${w/24})">${icon(sym).replace('<svg','<svg width="24" height="24"')}</g>`;
  const place=(a,x,y,z,deg)=>`<g transform="translate(${x} ${y}) rotate(${deg}) scale(${z})">${a}</g>`;
  const gem=(s,x,y,r)=>place(circle(3,4,r,brass)+circle(0,0,r,gold,rim,2)+circle(0,0,r-4,'none','#f9c134')+symbol(s,-r*.6,-r*.6,r*1.2),x,y,1,8);
  const shieldPath='M0 -69 Q24 -53 58 -47 L58 -8 Q59 42 0 71 Q-59 42 -58 -8 L-58 -47 Q-24 -53 0 -69Z';
  const shield=(sym)=>place(path(shieldPath,brass),6,5,1,0)+path(shieldPath,gold,rim,2)+
    place(path(shieldPath,ink,'#624610',1.8),0,0,.86,0)+place(path(shieldPath,'none','#777772',1),0,0,.81,0)+
    path('M0 -54Q21 -41 46 -37V-7Q46 32 0 56Z','#ffffff09')+
    (sym==='alert'?rect(-5,-27,10,33,5,gold)+circle(0,19,5.4,gold):sym==='check'?path('M-23 -3l16 16 31-34','none','#ffcd32',9):symbol(sym,-26,-29,52,'#ffce3e'));
  const device=rect(-44,-81,95,168,19,edge,'#252622',1.8)+rect(-47,-82,94,167,18,ink,'#94938d',1.3)+
    rect(-43,-78,86,158,15,'#0c0d0d')+rect(-40,-75,80,152,13,ink)+rect(-16,-71,32,7,4,'#090909')+circle(10,-68,1.8,'#395068')+
    rect(-49,-45,3,15,1.5,edge)+rect(-49,-22,3,26,1,edge)+rect(48,-28,4,28,2,edge)+rect(-17,70,34,2.6,1.2,'#93989b')+
    `<g transform="translate(0 -6)">${[17,27,36].map(r=>circle(0,0,r,'none','#ffcb3333')).join('')}${Array.from({length:24},(_,i)=>`<path d="M0 -34v${i%3?2:4}" transform="rotate(${i*15})" stroke="#ffd14f" opacity=".7"/>`).join('')}${symbol('fingerprint',-18,-18,36,'#ffcc32')}</g>`;
  const shackle=(offset,color,w)=>path(`M${-34+offset} 0v-32a34 34 0 0 1 68 0V0`,'none',color,w);
  const lock=shackle(6,edge,18)+shackle(0,ink,17)+shackle(-4,'#757a7e',2)+rect(-53,-13,116,86,18,brass)+rect(-58,-17,115,85,17,gold,rim,2)+
    rect(-53,-12,105,75,13,'none','#ffe58a',1)+circle(0,19,12,black)+path('M-5 23L-8 44H8L5 23Z',black);
  const camera=rect(-68,-39,142,97,21,edge)+rect(-72,-43,140,96,20,ink,'#7d8186',1.5)+rect(-50,-51,32,9,4,gold)+rect(36,-32,17,8,4,gold)+
    circle(-4,4,45,'#090c0e',edge,4)+circle(-4,4,39,ink,rim,5)+circle(-4,4,29,black,edge,3)+circle(-4,4,22,ink,'#656970')+circle(-12,-4,8,'#a7bfd1')+circle(7,12,3,'#ffdf90');
  const wifi=[0,1,2].map((i)=>{const r=72-i*23;const d=`M${-.79*r} ${43-.61*r}Q0 ${43-1.33*r} ${.79*r} ${43-.61*r}`;return place(path(d,'none',i===0?brass:edge,15),3,4,1,0)+path(d,'none',i===0?gold:ink,15)}).join('')+circle(0,46,10,gold);
  const clock=circle(4,5,69,edge)+circle(0,0,68,ink,rim,4)+circle(0,0,61,'none','#818386')+
    Array.from({length:12},(_,i)=>`<path d="M0 -54v6" transform="rotate(${i*30})" stroke="#ffe699" stroke-width="3"/>`).join('')+path('M0 -36V0L28 16','none','#ffca2c',7)+circle(0,0,6,gold);
  const apps=[[-53,-53], [4,-53],[-53,4],[4,4]].map(([x,y],i)=>rect(x+3,y+4,49,49,13,i===1?brass:edge)+rect(x,y,49,49,13,i===1?gold:ink,i===1?rim:'#747679',1.4)).join('');
  const usb=rect(-27,-74,59,48,3,edge)+rect(-30,-77,56,52,3,'#a8adb1','#e8e9e7')+rect(-20,-65,12,12,2,black)+rect(4,-65,12,12,2,black)+rect(-6,23,16,63,7,ink)+rect(-37,-33,80,82,13,brass)+rect(-41,-36,78,81,13,gold,rim,2)+symbol('usb',-25,-23,46);
  const file=place(rect(-52,-65,103,131,12,gold),12,1,.96,9)+rect(-52,-66,103,131,12,ink,'#81858a',2)+
    [-39,-18,3,24].map((y,i)=>rect(-34,y,i===3?36:65,5,2.5,i===0?gold:'#848684')).join('');
  const objects={
    alert:place(shield('alert'),116,102,1.03,-10),check:place(shield('check'),117,102,1.05,-9),
    first:place(device,102,97,.98,-14)+place(shield('check'),169,133,.56,10),
    device:place(device,110,97,.98,-13)+gem(variant||'settings',164,142,31),
    lock:place(lock,115,98,1.03,-11),camera:place(camera,118,103,1.02,-11),
    clock:place(clock,115,100,1,-12),usb:place(usb,119,99,1.05,22),
    wifi:place(wifi,119,97,1.12,-9),apps:place(apps,114,100,1.18,-11),
    scan:place(device,118,101,.9,-9)+path('M45 99h147','none','#ffca3350',10)+path('M45 99h147','none','#ffce32',2),
    file:place(file,110,100,.95,-9)+gem(variant||'check',167,140,29)
  };
  const star='M0 -11Q1 -1 9 0Q1 1 0 11Q-1 1 -9 0Q-1 -1 0 -11';
  return `<svg class="metal" aria-hidden="true" viewBox="0 0 240 210" fill="none" stroke-linecap="round" stroke-linejoin="round"><defs>${defs}<radialGradient id="${id}shadow"><stop stop-color="#321d05" stop-opacity=".34"/><stop offset="1" stop-color="#422904" stop-opacity="0"/></radialGradient></defs>
  <ellipse cx="120" cy="184" rx="85" ry="13" fill="${g('shadow')}"/>
  <g class="orbit"><ellipse cx="118" cy="104" rx="111" ry="51" transform="rotate(-29 118 104)" stroke="${rim}" stroke-width="1.5"/>
  ${place(path(star,gold),188,39,1,0)}${place(path(star,gold),39,125,.72,0)}${circle(60,36,3,gold)}${circle(197,146,4,gold)}${circle(208,112,2.8,brass)}</g>
  ${objects[kind]||place(shield(kind),116,101,1,-8)}</svg>`;
}
