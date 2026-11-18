/* Owner's native-app hierarchy refinement: appearance only, existing policy intact. */
function quickTools(){return `<section class="quick-tools"><div class="tools-label">${L('افحص قبل أن تتفاعل','Check before you act')}</div><div class="tool-launchers">${[['link',['رابط','Link'],['الصق وتحقّق','Paste & check'],'url-input'],['qr',['رمز QR','QR code'],['اقرأ الوجهة','See destination'],'camera-rationale'],['message',['رسالة','Message'],['راجع النص','Review text'],'message-input']].map(([glyph,title,sub,to])=>`<button class="tool-launcher ${glyph}" ${go(to)}>${icon(glyph,'tool-symbol')}<strong>${esc(text(title))}</strong><small>${esc(text(sub))}</small></button>`).join('')}</div></section>`;}
function visualArea(glyph,title,value,detail,to,tone='unassessed'){
 return `<button class="area-card ${tone}" ${go(to)}><span class="area-top">${icon(glyph,'area-icon')}${icon(tone==='positive'?'check':tone==='review'?'info':tone==='unassessed'?'clock':'info','area-state')}</span><strong>${esc(text(title))}</strong><span class="area-value">${esc(text(value))}</span><small>${esc(text(detail))}</small></button>`;
}
dashboard=function(assessed=false,clear=false){
 return `<section class="scan-hub"><div class="hub-status"><span class="hub-chip ${assessed&&!clear?'review':''}">${icon(assessed&&!clear?'info':'clock')}${assessed?(clear?L('آخر فحص مسجل','Latest recorded check'):L('ملاحظات للمراجعة','Review observations')):L('لم يُفحص بعد','Not checked yet')}</span><small>${assessed?L('مثال · اليوم ١٠:٣٠','Example · today 10:30'):L('ابدأ حين تكون مستعدًا','Start when you are ready')}</small></div><button class="scan-launch" ${go('checking')}><span class="scan-emblem" aria-hidden="true"><i></i>${icon('scan')}</span><span class="scan-copy"><strong>${L(assessed?'حدّث فحص الجهاز':'افحص جهازك','Scan your device')}</strong><small>${L('الإعدادات · التطبيقات الظاهرة · الاتصال','Settings · visible apps · connection')}</small></span>${icon('chevron','scan-forward')}</button><div class="hub-foot">${icon('database')}<span>${L('ملخص مرمّز محليًا عند طلب الفحص','Local coded summary when you request a check')}</span></div></section>${quickTools()}<section class="areas-section"><div class="areas-heading"><span>${L('على هاتفك','On your phone')}</span><small>${L('الحالة ضمن ما تم تقييمه','Status within assessed coverage')}</small></div><div class="area-grid">${visualArea('lock',['حماية الجهاز','Device protection'],!assessed?['لم يُقيّم بعد','Not assessed']:clear?['لا ملاحظات مرصودة','No findings observed']:['إعدادان للمراجعة','Two settings to review'],!assessed?['ابدأ بفحص الجهاز','Start a device check']:clear?['الفحوص المقيمة فقط','Assessed checks only']:['قفل الشاشة وتصحيح USB','Screen lock & USB'],'device',!assessed?'unassessed':clear?'positive':'review')}${visualArea('camera',['خصوصية التطبيقات','App privacy'],assessed?['وصول مرصود','Access observed']:['لم يُقيّم بعد','Not assessed'],['تطبيقات ظاهرة فقط','Visible apps only'],'permissions',assessed?'info':'unassessed')}${visualArea('network',['الاتصال','Connection'],assessed?['تغطية جزئية','Partial view']:['لم يُقيّم بعد','Not assessed'],assessed?['VPN مرصود • حقائق محدودة','VPN observed · limited facts']:['حقائق الشبكة الافتراضية','Default-network facts'],'network',assessed?'info':'unassessed')}${visualArea('message',['المحتوى','Content'],['فحص عند الطلب','Check on demand'],['روابط ورسائل وQR','Links, messages & QR'],'content','neutral')}</div></section>${assessed&&!clear?`<button class="next-step-strip" ${go('device')}>${icon('lock')}<span><strong>${L('ابدأ بقفل الشاشة','Start with screen lock')}</strong><small>${L('افتح الملاحظة وخطوتها من الجهاز','Review the observation in Device')}</small></span>${icon('chevron')}</button>`:''}${coverageLine()}`;
};
const flatNativeContent=content;
content=function(id){
 if(id==='home-checks-clear')return dashboard(true,true);
 const t=document.createElement('template');t.innerHTML=flatNativeContent(id);
 if(['device','device-result'].includes(id)){
  // Primary Device categories all use the same surface and begin collapsed.
  for(const panel of [...t.content.children].filter(e=>e.matches('.flat-fold'))){
   const isExpandedAppFixture=state.expandApps&&panel.querySelector('summary')?.textContent.includes(L('التطبيقات الظاهرة','Visible applications'));
   panel.open=!!isExpandedAppFixture;
  }
  const access=t.content.querySelector('.row[data-go="permissions"]');
  if(access)access.classList.add('device-category-link');
 }
 // Controls look and behave as part of the product; no browser-native dropdown popup.
 for(const control of t.content.querySelectorAll('.language-inline'))control.outerHTML=`<div class="language-inline native-language"><span>${L('اللغة','Language')}</span><div role="group" aria-label="${L('لغة التطبيق','App language')}"><button data-native-locale="ar" aria-pressed="${state.lang==='ar'}" class="${state.lang==='ar'?'selected':''}">العربية</button><button data-native-locale="en" aria-pressed="${state.lang==='en'}" class="${state.lang==='en'?'selected':''}">English</button></div></div>`;
 return t.innerHTML;
};
const compactTitles={home:['ملخصك','Overview'],'home-assessed':['ملخصك','Overview'],'home-checks-clear':['ملخصك','Overview'],device:['الجهاز','Device'],'device-result':['الجهاز','Device'],network:['الاتصال','Connection'],content:['أدوات الفحص','Check tools'],permissions:['وصول التطبيقات','App access'],settings:['الإعدادات','Settings'],checking:['فحص الجهاز','Device check'],'network-check':['فحص الاتصال','Connection check'],'url-input':['فحص رابط','Check a link'],'url-result':['نتيجة الرابط','Link result'],'message-input':['فحص رسالة','Review message'],'message-result':['نتيجة الرسالة','Message result']};
const flatNativeRender=renderPhone;
renderPhone=function(input={}){
 const requested=input.screen||state.screen,dest=inlineRoute(requested),mapped=fixtures[dest]?.screen||dest;
 const html=flatNativeRender(input),t=document.createElement('template');t.innerHTML=html;
 const phone=t.content.querySelector('.phone'),onboarding=phone.classList.contains('onboarding');
 const meta=screens.find(s=>s.id===dest)||screens.find(s=>s.id===mapped);
 const title=text(compactTitles[mapped]||[meta?.ar||'',meta?.en||'']);
 const header=phone.querySelector('.masthead'),oldBack=header.querySelector('.back'),isRoot=rootScreens.has(dest)||rootScreens.has(mapped);
 let action='';
 if(onboarding)action=`<button class="native-skip" ${go('home')}>${L('تخطَّ','Skip')}</button>`;
 else if(!isRoot)action=`<button class="native-back" ${go(inlineRoute(oldBack?.dataset.go||parent[mapped]||'home'))} aria-label="${L('رجوع','Back')}">${icon(state.lang==='ar'?'chevron':'back')}</button>`;
 header.querySelector('.context')?.remove();header.insertAdjacentHTML('beforeend',`<div class="native-context">${!onboarding?`<span class="native-context-title" dir="${state.lang==='ar'?'rtl':'ltr'}">${esc(title)}</span>`:''}${action}</div>`);
 if(!onboarding){for(const leadNode of phone.querySelectorAll('.phone-main>.page-lead')){leadNode.querySelector('h1')?.remove();if(!leadNode.textContent.trim())leadNode.remove();else leadNode.classList.add('native-instruction');}}
 if(mapped==='home'||mapped==='home-assessed'||mapped==='home-checks-clear')phone.classList.add('native-dashboard');
 const scan=phone.querySelector('.scan-launch');
 if(scan)scan.innerHTML=`<span class="hero-orb" aria-hidden="true"><i class="orb-contour"></i><i class="orb-spark"></i>${icon('phone')}<span class="orb-scan">${icon('scan')}</span></span><span class="scan-copy"><strong>${L('فحص الجهاز','Device check')}</strong><small>${L('إعدادات · تطبيقات · اتصال','Settings · apps · connection')}</small><span class="scan-invitation">${L('ابدأ الفحص','Start checking')}${icon('arrow')}</span></span><span class="scan-corner" aria-hidden="true"></span>`;
 return t.innerHTML;
};
screens.push({id:'home-checks-clear',ar:'الملخص: دون ملاحظات ضمن المقيم',en:'Overview: assessed checks have no findings',root:'home',chapter:1,purpose:'A scoped positive device observation, without a whole-phone safety claim.',change:'Green applies only to the assessed Device checks; partial and on-demand areas retain their own states.',limit:'Synthetic illustration; no actual assessment or overall-safe verdict.'});rootScreens.add('home-checks-clear');
screens.sort((a,b)=>a.chapter-b.chapter||a.number-b.number);screens.forEach((s,i)=>s.number=i+1);
for(const s of screens)if(['home','home-assessed'].includes(s.id))s.change='Integrated scan hub, prominent content tools and compact visual area states; title belongs in the app bar.';
document.addEventListener('click',event=>{
 const choice=event.target.closest('[data-native-locale]');if(!choice)return;
 event.stopImmediatePropagation();stopPlaying();const main=$('stage').querySelector('.phone-main'),expanded=[...main.querySelectorAll('details')].map(e=>e.open),scroll=main.scrollTop;
 state.lang=choice.dataset.nativeLocale;$('language').value=state.lang;showScreen('settings',false,false);[...$('stage').querySelectorAll('details')].forEach((e,i)=>e.open=!!expanded[i]);$('stage').querySelector('.phone-main').scrollTop=scroll;$('stage').querySelector(`[data-native-locale="${state.lang}"]`)?.focus({preventScroll:true});renderChapterLinks();
},true);
