/* Browser states of the native App Lock flow. No real credential or platform authentication here. */
const lockExtraStates=[
 ['app-lock-confirm','تأكيد الرمز','Confirm credential','confirm'],
 ['app-lock-mismatch','عدم تطابق التأكيد','Confirmation mismatch','mismatch'],
 ['app-lock-manage','إدارة قفل التطبيقات','Manage App Lock','manage'],
 ['app-lock-reset-confirm','قرار إعادة التعيين','Reset decision','reset-confirm'],
 ['app-lock-reset-system','تأكيد هوية الجهاز','Device credential confirmation','reset-system'],
 ['app-lock-reset-done','بعد إعادة التعيين','After reset','reset-done'],
 ['app-lock-disable','تعطيل القفل','Disable App Lock','disable'],
 ['app-lock-unlocked','نجاح المصادقة','Authentication success','unlocked']
];
for(const [id,ar,en,stage] of lockExtraStates){fixtures[id]={screen:'app-lock',lockStage:stage,lockMethod:'pin'};screens.push({id,ar,en,root:'device',chapter:1,purpose:'An in-place state of the App Lock workspace.',change:'Explicit confirmation, local reset, selection and disable states complete the interaction design.',limit:'Browser fixture only; native enforcement and OS authentication execute only in the Android build.'});}
screens.sort((a,b)=>a.chapter-b.chapter||a.number-b.number);screens.forEach((s,i)=>s.number=i+1);
const simpleLockWorkspace=lockWorkspace;
lockWorkspace=function(){
 const stage=state.lockStage;
 const preview=`<div class="lock-preview-banner">${icon('info')}<span>${L('معاينة تفاعلية · لا تُدخل رمزًا حقيقيًا','Interactive preview · do not enter a real secret')}</span></div>`;
 if(stage==='capability')return `${preview}<div class="lock-intro"><span class="lock-halo">${icon('lock')}</span><strong>${L('فعّل خدمة القفل','Connect App Lock service')}</strong></div>${badge(['الخدمة غير متصلة · الحماية غير نشطة','Service disconnected · protection inactive'],'info')}${fact('apps',['التطبيقات التي اخترتها','Your selected apps'],L('محفوظة محليًا ومشفّرة','Encrypted on this phone'))}${fact('eye',['ما الذي تلاحظه الخدمة؟','What does the service observe?'],L('اسم التطبيق الظاهر فقط','Foreground app name only'))}${note(['في Android تختار خدمة SecureX لقفل التطبيقات بعد الموافقة. لا تقرأ الخدمة محتوى الشاشة أو الرسائل.','In Android you enable the SecureX App Lock service after disclosure. It does not read screen content or messages.'],'info')}${lockButton(['معاينة خدمة متصلة','Preview connected service'],'manage')}${lockButton(['معاينة شاشة القفل','Preview full-screen lock'],'locked','secondary')}`;
 if(stage==='confirm'||stage==='mismatch')return `${preview}<div class="lock-intro"><span class="lock-halo">${icon('lock')}</span><strong>${L('أكد اختيارك','Confirm your choice')}</strong><small>${L('أعد الرمز أو النمط قبل حفظه.','Repeat the credential before saving.')}</small></div><div class="pin-dots">● ● ● ● ● ●</div>${stage==='mismatch'?note(['لم يتطابق الإدخال. جرّب التأكيد مجددًا.','Entries did not match. Try confirmation again.'],'danger'):''}${lockButton(['محاكاة تطابق التأكيد','Simulate matching confirmation'],'apps')}${lockButton(['محاكاة عدم التطابق','Simulate mismatch'],'mismatch','secondary')}`;
 if(stage==='manage')return `${preview}${badge(['مثال لخدمة متصلة','Example: service connected'],'info')}<div class="lock-intro"><span class="lock-halo">${icon('lock')}</span><strong>${L('اختيارات القفل','Lock choices')}</strong><small>${L('التطبيقات المختارة فقط · ضمن حدود Android','Selected apps only · within Android limits')}</small></div>${row('apps',['التطبيقات المختارة','Selected applications'],['Facebook · مثال','Facebook · example'],'app-lock-apps')}${lockButton(['معاينة شاشة القفل','Preview full-screen lock'],'locked')}${lockButton(['إعادة التعيين','Reset App Lock'],'reset-confirm','secondary')}${lockButton(['تعطيل وحذف الاختيارات','Disable and clear choices'],'disable','quiet')}`;
 if(stage==='recovery'||stage==='reset-confirm')return `${preview}<div class="lock-intro"><span class="lock-halo">${icon('refresh')}</span><strong>${L('إعادة تعيين قفل التطبيقات','Reset App Lock')}</strong></div><div class="reset-steps">${fact('phone',['١ · أكّد رمز الهاتف','1 · Confirm device credential'],L('داخل Android','In Android'))}${fact('trash',['٢ · حذف رمز SecureX واختياراته','2 · Clear SecureX credential & choices'],L('تتوقف الحماية','Protection stops'))}${fact('lock',['٣ · إعداد رمز جديد','3 · Set up a new credential'],L('اختَر التطبيقات مجددًا','Choose applications again'))}</div>${note(['أي شخص يعرف رمز قفل الهاتف يمكنه إعادة التعيين. لا توجد أسئلة أمان أو رمز رئيسي.','Anyone who knows the device credential can reset App Lock. No security questions or master code.'],'info')}${lockButton(['تابع لتأكيد هوية الجهاز','Continue to device authentication'],'reset-system')}${lockButton(['إلغاء','Cancel'],'locked','secondary')}`;
 if(stage==='reset-system')return `${preview}<div class="biometric-outline">${icon('phone')}<h2>${L('Android يؤكد هويتك','Android confirms identity')}</h2><p>${L('نافذة نظام توضيحية. رمز قفل الهاتف لا يصل إلى SecureX.','Illustrative system prompt. SecureX does not receive the device credential.')}</p></div>${lockButton(['محاكاة تأكيد ناجح','Simulate successful confirmation'],'reset-done')}${lockButton(['إلغاء تأكيد النظام','Cancel system confirmation'],'reset-confirm','secondary')}`;
 if(stage==='reset-done')return `${preview}<div class="lock-intro"><span class="lock-halo">${icon('refresh')}</span><strong>${L('ابدأ من جديد','Set up again')}</strong><small>${L('مثال: حُذفت إعدادات القفل.','Example: lock settings cleared.')}</small></div>${badge(['الحماية غير نشطة','Protection inactive'],'info')}${note(['أكمل إعداد الرمز واختيار التطبيقات لتفعيل القفل مجددًا.','Complete credential setup and app selection to enable locking again.'])}${lockButton(['إعداد رمز جديد','Set up a new credential'],'setup')}`;
 if(stage==='disable')return `${preview}<h2>${L('تعطيل القفل؟','Disable App Lock?')}</h2>${note(['سيُحذف رمز القفل واختيارات التطبيقات. يتطلب التنفيذ مصادقة حديثة ناجحة.','The lock credential and app selections will be cleared. Native implementation requires recent successful authentication.'],'info')}${lockButton(['محاكاة التعطيل والحذف','Simulate disable and clear'],'reset-done')}${lockButton(['الاحتفاظ بالقفل','Keep App Lock'],'manage','secondary')}`;
 if(stage==='unlocked')return `${preview}<div class="lock-success"><span class="lock-halo">${icon('check')}</span><h2>${L('المصادقة نجحت','Authentication succeeded')}</h2><p>${L('في Android تعود للتطبيق مباشرة.','On Android you return to the selected app.')}</p></div>${lockButton(['رجوع للإدارة','Back to management'],'manage')}`;
 let html=simpleLockWorkspace();
 if(stage==='setup')html=html.replace('data-lock-stage="apps"','data-lock-stage="confirm"');
 if(stage==='capability')html+=lockButton(['معاينة إدارة القفل','Preview lock management'],'manage','secondary');
 if(stage==='locked'||stage==='biometric')html+=lockButton(['محاكاة مصادقة ناجحة','Simulate successful authentication'],'unlocked','quiet');
 return html;
};
const alignedLockRender=renderPhone;
renderPhone=function(input={}){
 const template=document.createElement('template');template.innerHTML=alignedLockRender(input);
 const phone=template.content.querySelector('.phone');
 if(phone?.querySelector('.lock-screen,.lock-success')){
  phone.classList.add('lock-takeover');
  phone.querySelector('.phone-main').insertAdjacentHTML('afterbegin',`<div class="lock-fullscreen-header"><img src="${state.theme==='dark'?ASSETS.logoDark:ASSETS.logoLight}" alt="SecureX"><button ${go('device')}>${L('إغلاق','Close')}</button></div>`);
 }
 return template.innerHTML;
};
