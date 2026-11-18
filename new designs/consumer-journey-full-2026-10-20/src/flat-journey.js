/* Owner-requested navigation simplification. No additional security capability. */
const detailedContent=content;
const detailedRenderPhone=renderPhone;
const foldedPages={
 'actions':'settings','actions-empty':'settings','data-controls':'settings','language':'settings','appearance':'settings','history':'settings','history-empty':'settings','about':'settings','timeline':'settings','input-history-error':'settings',
 'camera-apps':'permissions','camera-detail':'permissions','android-guide':'permissions','return-recheck':'permissions','permission-read-error':'permissions','permissions-loading':'permissions',
 'visible-apps':'device','app-observations':'device','app-comparison':'device','device-information':'device','device-coverage':'device','lock-finding':'device','debug-finding':'device',
 'special-access':'device','special-detail':'device','special-listener':'device','special-admin':'device','special-overlay':'device','special-install':'device',
 'vpn-detail':'network','network-unavailable':'network','network-start':'network','previous-finding':'network',
 'url-evidence':'url-result','message-link':'message-result'
};
for(const k of Object.keys(fixtures))if(foldedPages[k]||k.startsWith('permission-'))delete fixtures[k];
for(const s of [...screens])if(foldedPages[s.id]||s.id.startsWith('permission-'))screens.splice(screens.indexOf(s),1);
roots.splice(roots.indexOf('actions'),1,'settings');rootNames.settings=['الإعدادات','Settings'];rootIcons.settings='settings';rootScreens.add('settings');rootScreens.delete('network-start');
const chapters=[['Welcome','البداية','welcome','Short introduction and startup recovery.'],['Overview & device','نظرة عامة والجهاز','home','Overview first; observations, permissions and app facts expand where they belong.'],['App access','وصول التطبيقات','permissions','Open a category inline, then Manage directly.'],['Connection','الاتصال','network','Facts, limits and explanations on one page.'],['Links','الروابط','url-input','Edit, analyze and read evidence within the same task.'],['QR & messages','QR والرسائل','content','Focused tools with inline results and recovery states.'],['Learn','تعلّم','awareness','A small scenario with an in-place reveal.'],['Settings & review','الإعدادات والمراجعة','settings','Preferences, review actions and data controls together.']];
CHAPTERS.splice(0,CHAPTERS.length,...chapters);
for(const s of screens){if(['home','home-assessed','device','device-result','checking','check-save-error'].includes(s.id))s.chapter=1;if(s.id==='network')s.chapter=3;if(s.id==='settings')s.root='settings';}
screens.sort((a,b)=>a.chapter-b.chapter||a.number-b.number);screens.forEach((s,i)=>s.number=i+1);
screens.push({id:'permissions-refresh',ar:'تحديث الوصول في مكانه',en:'Access refresh in place',chapter:2,root:'device',purpose:'Activity stays on the access page.',change:'An inline status replaces a separate loading destination.',limit:'Synthetic state, no real inspection.'});
screens.sort((a,b)=>a.chapter-b.chapter||a.number-b.number);screens.forEach((s,i)=>s.number=i+1);
Object.assign(parent,{'device-result':'device','system-handoff':'permissions','network-check':'network','network-error':'network','network-offline':'network','delete-confirm':'settings','delete-urls':'settings','preference-saving':'settings','preference-error':'settings','delete-error':'settings','delete-busy':'settings'});
function fold(title,body,glyph='info',open=false,sub=''){
 return `<details class="flat-fold" ${open?'open':''}><summary>${icon(glyph,'fold-icon')}<span><strong>${esc(text(title))}</strong>${sub?`<small>${esc(text(sub))}</small>`:''}</span>${icon('chevron','fold-chevron')}</summary><div class="fold-body">${body}</div></details>`;
}
function domainTile(glyph,title,status,to,tone='info'){
 return `<button class="domain-tile" ${go(to)}>${icon(glyph,'tile-icon '+tone)}<strong>${esc(text(title))}</strong><span class="domain-status ${tone}">${esc(text(status))}</span>${icon('chevron','tile-arrow')}</button>`;
}
function coverageLine(){return `<div class="coverage-line">${icon('info')}<span>${L('تغطية جزئية · التطبيقات الظاهرة والشبكة الافتراضية','Partial coverage · visible apps and default network')}</span></div>`;}
function reviewActions(empty=false){
 return `<section class="review-block"><div class="section-head"><h2>${L('ما يحتاج مراجعتك','Your review actions')}</h2>${badge(empty?['لا إجراءات مسجلة','No recorded actions']:['آخر فحص • مثال','Latest check • example'],'review')}</div>${empty?note(['لا إجراءات ضمن الفحص المسجل؛ تبقى حدود التغطية.','No actions in the recorded check; coverage limits still apply.']):fold(['قفل الشاشة وتصحيح USB','Screen lock & USB debugging'],`${time()}${note(['لم يُرصد قفل آمن؛ تصحيح USB مفعّل في المثال.','Secure lock not observed; USB debugging enabled in this example.'],'review')}${btn(['افتح إعدادات قفل الشاشة','Open screen-lock settings'],'system-handoff','secondary','external')}${btn(['أعد فحص الجهاز للتأكيد','Recheck device to confirm'],'checking','quiet')}`,'lock',false,['خطوتان من ملاحظات الجهاز','Two device observations'])}${fold(['ملاحظة شبكة سابقة','Earlier network observation'],`${time(true)}${note(['نوع اتصال مفتوح سابقًا؛ غير مؤكد على الاتصال الحالي.','Open link type observed earlier; not reconfirmed on the current connection.'],'review')}${btn(['راجع الاتصال الحالي','Review current connection'],'network','secondary')}`,'network',false,['تاريخية • لا تُعتبر محلولة تلقائيًا','Historical · never resolved automatically'])}</section>`;
}
function dashboard(assessed=false){
 return `${lead(['نظرة على أمان هاتفك','Your phone security overview'])}<div class="overview-status">${icon('phone','overview-symbol')}<div><strong>${assessed?L('لديك ملاحظات للمراجعة','Observations need review'):L('ابدأ بفحص ما يمكن قراءته','Start with observable settings')}</strong><p>${assessed?L('مثال • آخر تحديث اليوم، ١٠:٣٠','Example · updated today, 10:30'):L('لم يُجرَ فحص للجهاز بعد','Device has not been checked yet')}</p></div></div><div class="domain-grid">${domainTile('lock',['حماية الجهاز','Device protection'],assessed?['إعدادان للمراجعة','Two settings to review']:['لم يُفحص بعد','Not checked'],'device',assessed?'review':'info')}${domainTile('camera',['خصوصية التطبيقات','App privacy'],assessed?['وصول مرصود • تغطية جزئية','Observed access · partial scope']:['راجع الوصول الحساس','Review sensitive access'],'permissions')}${domainTile('network',['الاتصال','Connection'],assessed?['VPN مرصود • تفاصيل محدودة','VPN observed · limited detail']:['لم يُفحص بعد','Not checked'],'network')}${domainTile('link',['الروابط والرسائل','Links & messages'],['فحص عند اختيار المحتوى','Check content you choose'],'content')}</div>${coverageLine()}${btn([assessed?'حدّث فحص الجهاز':'افحص إعدادات الجهاز',assessed?'Refresh device check':'Check device settings'],'checking','','refresh')}${note(['الفحص يحفظ ملخصًا مرمّزًا محليًا. نتائج المحتوى منفصلة عن صحة الجهاز.','A check saves a coded summary locally. Content results stay separate from device health.'],'','database')}${assessed?fold(['ماذا أراجع أولًا؟','What should I review first?'],reviewActions(),'list'):''}<div class="dashboard-tools"><span>${L('فحص سريع','Quick check')}</span><div>${[['link',['رابط','Link'],'url-input'],['qr',['QR','QR'],'camera-rationale'],['message',['رسالة','Message'],'message-input']].map(([g,label,to])=>`<button ${go(to)}>${icon(g)}<span>${esc(text(label))}</span></button>`).join('')}</div></div>`;
}
function groupAppRow(app,cluster){const previous=state.cluster;state.cluster=cluster;const html=appRow(app,appNames[app]).replace('data-handoff="permission"',`data-cluster="${cluster}" data-handoff="permission"`);state.cluster=previous;return html;}
function permissionGroups(){
 const groups=['camera','mic','location','contacts','message','phone','storage','calendar'];
 const body=groups.map((g,i)=>{const apps=memberships[g];return `<details class="access-group" ${g===(state.cluster||'camera')?'open':''} data-group="${g}"><summary>${icon(g,'tile-icon neutral')}<span class="copy"><strong>${esc(text(clusterNames[g]))}</strong><span class="app-strip">${apps.slice(0,3).map(brand).join('')}</span></span><span class="count">${new Intl.NumberFormat(state.lang).format(apps.length)}</span>${icon('chevron','fold-chevron')}</summary><div class="access-group-body">${apps.length?apps.map(a=>groupAppRow(a,g)).join(''):note(['لا أذونات مرصودة ضمن التطبيقات الظاهرة؛ ليس حكمًا على الجهاز كله.','No grants observed within visible apps; not a whole-device conclusion.'])}${apps.length?note(['الإذن لا يثبت الاستخدام الآن.','A grant does not prove current use.']):''}</div></details>`;});
 return `${lead(['مَن يصل إلى ماذا؟','Who can access what?'])}${scope()}<div class="access-groups">${body.slice(0,4).join('')}${fold(['أنواع وصول أخرى','Other access types'],body.slice(4).join(''),'apps')}</div>${btn(['حدّث ملاحظات الوصول','Refresh access observations'],'permissions-refresh','secondary','refresh')}${fold(['حدود قراءة التطبيقات','Inspection limits'],note(['نقرأ التطبيقات الظاهرة فقط، ولا نحفظ هوياتها. عدم ظهور الوصول لا يثبت غيابه.','Visible apps only; identities are not saved. Missing access observations do not establish absence.'],'info'),'info')}`;
}
function devicePage(result=false){
 return `${lead(['إعدادات جهازك، في مكان واحد','Your device settings together'])}${result?time():badge(['مثال لنتيجة مسجلة','Example recorded assessment'],'info')}${fold(['حماية الجهاز','Device protection'],`${fact('lock',['قفل الشاشة','Screen lock'],['قفل آمن غير مرصود','Secure lock not observed'])}${btn(['إعدادات قفل الشاشة','Screen-lock settings'],'system-handoff','secondary','external')}${fact('settings',['تصحيح USB','USB debugging'],['مفعّل وفق المثال','Enabled in this example'])}${btn(['خيارات المطوّر','Developer options'],'system-handoff','quiet','external')}${note(['فتح الإعدادات لا يؤكد زوال الملاحظة. أعد الفحص بعد العودة.','Opening Settings does not confirm resolution. Recheck after returning.'])}`,'lock',true,['ملاحظتان للمراجعة','Two observations to review'])}${row('camera',['وصول التطبيقات','App access'],['الأذونات الحساسة في مجموعات','Sensitive access grouped together'],'permissions')}${fold(['الوصول الخاص','Special access'],`${[['accessibility','eye'],['listener','bell'],['admin','shield'],['overlay','apps'],['install','settings']].map(([key,glyph])=>fold(accessNames[key],`${badge(key==='overlay'||key==='install'?['قدرة معلنة • التفعيل غير مؤكد','Declared capability · enablement unconfirmed']:['ملاحظة إيجابية في المثال','Positive observation in this example'],'info')}${note(key==='overlay'||key==='install'?['راجع الحالة داخل Android؛ الإعلان لا يثبت التفعيل.','Review in Android; declaration does not establish enabled access.']:['غياب الملاحظة لا يثبت أن الوصول متوقف. راجع وظيفة الخدمة قبل تغييرها.','Missing observations do not establish disabled access. Review the service before changing it.'])}${btn(['إدارة الوصول في Android','Manage access in Android'],'system-handoff','secondary','external')}`,glyph)).join('')}`,'eye')}${fold(['التطبيقات الظاهرة','Visible applications'],`${['facebook','whatsapp','signal','securex'].map(a=>fold([appNames[a],appNames[a]],`${fact('apps',['مصدر تثبيت أبلغ عنه Android','Installer reported by Android'],'Google Play')}${note(['مثال فقط. مصدر التثبيت لا يثبت الثقة. ظهر لنا لا تعني ثُبّت الآن.','Example only. Installer does not prove trust. Newly visible does not mean newly installed.'])}${btn(['إدارة التطبيق','Manage app'],'system-handoff','secondary','external')}`,'apps')).join('')}${note(['المقارنة مؤقتة خلال الجلسة، دون حفظ قائمة التطبيقات.','Visibility comparison is transient; no app inventory is saved.'])}`,'apps')}${fold(['معلومات الجهاز وتغطية الفحص','Device facts & check coverage'],`${fact('phone',['إصدار Android','Android version'],'15')}${fact('calendar',['تصحيح أمان معلن','Reported security patch'],'2026-09-05')}${coverageLine()}${note(['قيم مثال. تاريخ التصحيح لا يثبت دعم النظام. الفحوص غير المقيّمة لا تُحسب ناجحة.','Example values. Patch date does not establish OS support. Unassessed checks do not count as passes.'])}`,'info')}${btn(['حدّث فحص الجهاز','Refresh device check'],'checking','','refresh')}${healthScope()}`;
}
function networkPage(){
 const unavailable=note(['الاتصال الافتراضي VPN؛ لا نؤكد نوع Wi-Fi الأساسي. هذه معلومة غير مقيّمة وليست نجاحًا أو دليل خطر.','Default connection is a VPN; underlying Wi-Fi type is not established. This is unassessed, neither a pass nor evidence of harm.'],'info');
 const vpnLimit=note(['لا تثبت حماية مرور كل التطبيقات أو موثوقية المزوّد. هذه حقائق اتصال فقط.','It does not establish every app’s traffic protection or provider trust. These are connection facts only.'],'info');
 return `${lead(['افهم اتصالك الحالي','Understand your connection'])}${time()}${card(`${connection(true)}${fact('vpn',['الاتصال الافتراضي','Default connection'],['VPN مرصود','VPN observed'])}${fact('globe',['الاتصال بالإنترنت','Internet connectivity'],['أبلغ النظام عن اتصال','System reported connectivity'])}${fact('dns',['DNS الخاص بالنظام','System Private DNS'],['نشط وفق التقرير','Reported active'])}`)}${fold(['نوع Wi-Fi غير متاح','Wi-Fi type unavailable'],unavailable,'wifi',false,['اعرف السبب هنا','See the reason here'])}${fold(['ما الذي تعنيه ملاحظة VPN؟','What does VPN observed mean?'],vpnLimit,'vpn')}${fold(['الملاحظات السابقة','Earlier observations'],`${time(true)}${note(['نوع اتصال مفتوح لوحظ سابقًا؛ غير مؤكد على اتصال اليوم. لا نحتفظ بمعرّف شبكة.','An open link type was observed earlier; not confirmed on today’s connection. No network identifier is stored.'],'review')}`,'clock')}${btn(['حدّث فحص الجهاز والشبكة','Refresh device & network check'],'network-check','','refresh')}${healthScope()}`;
}
function settingsPage(mode='normal'){
 const activeTheme=state.theme||'light';
 const pref=`<div class="settings-control"><div><strong>${L('المظهر','Appearance')}</strong><small>${L('غيّر المظهر هنا مباشرة','Change it right here')}</small></div><div class="theme-segments" role="group" aria-label="${L('المظهر','Appearance')}">${[['light','sun',['فاتح','Light']],['dark','moon',['داكن','Dark']],['system','phone',['النظام','System']]].map(([value,glyph,label])=>`<button data-theme-inline="${value}" aria-pressed="${(state.appearance||activeTheme)===value}" class="${(state.appearance||activeTheme)===value?'selected':''}">${icon(glyph)}<span>${esc(text(label))}</span></button>`).join('')}</div></div><div class="language-inline"><label for="inline-language">${L('اللغة','Language')}</label><select id="inline-language" data-locale-inline><option value="ar" ${state.lang==='ar'?'selected':''}>العربية</option><option value="en" ${state.lang==='en'?'selected':''}>English</option></select></div>`;
 const busy=mode==='preference-saving',failed=mode==='preference-error';
 return `${lead(['إعداداتك وخطواتك التالية','Your settings & next steps'])}${card(pref)}${busy?note(['جارٍ حفظ الاختيار • مثال','Saving choice · example'],'info'):failed?note(['لم يُحفظ الاختيار؛ أعد المحاولة دون فقدان الإعداد السابق.','Choice was not saved; retry without losing the previous setting.'],'review'):''}${reviewActions()}${fold(['البيانات والخصوصية','Data & privacy'],`${card(`<button class="consent-row" role="switch" aria-checked="${!!state.historyDemo}" data-history><span class="copy"><strong>${L('سجل الروابط المختصر','Host-only link history')}</strong><small>${state.historyDemo?L('اختيار توضيحي • لم يُحفظ شيء','Demo choice · nothing saved'):L('متوقف افتراضيًا','Off by default')}</small></span><span class="switch ${state.historyDemo?'on':''}" aria-hidden="true"></span></button>`)}${note(['لا نحفظ نص الرسالة أو الرابط الكامل افتراضيًا.','Raw messages and full URLs are not saved by default.'],'info')}${fold(['سجل الروابط','Link history'],state.historyDemo?`<div class="history-entry"><strong class="ltr" dir="ltr">support.example.com</strong><small>${L('مثال • غير حاسمة','Example · uncertain')}</small></div>`:note(['السجل متوقف. يمكنك تفعيله من المفتاح أعلاه.','History is off. You can opt in with the switch above.']),'clock')}${btn(['حذف ملخصات الجهاز','Delete device summaries'],'delete-confirm','secondary','trash').replace('data-go=','data-delete="health" data-go=')}${btn(['حذف سجل الروابط','Delete link history'],'delete-urls','secondary','trash').replace('data-go=','data-delete="urls" data-go=')}${note(['الحذف منفصل؛ حذف ملخص الجهاز لا يغيّر موافقة السجل.','Deletion scopes are separate; health deletion does not change history consent.'])}`,'database')}${fold(['التغيّرات بين الفحوص','Changes between checks'],`${time()}${note(['مثال: ملاحظة القفل ما زالت مفتوحة؛ بعض تغطية الشبكة تغيّرت. هذا ليس وقت التغيير الفعلي.','Example: lock finding remains open; some network coverage changed. These are not exact event times.'])}`,'clock')}${fold(['المساعدة وحدود SecureX','Help & SecureX limits'],`${note(['فحص محلي محدود؛ لا مراقبة مرور أو صندوق رسائل، ولا ضمان شامل للأمان.','Limited local checks; no traffic or inbox monitoring, no whole-device safety guarantee.'],'info')}${btn(['تعلّم بمثال','Learn with an example'],'awareness','secondary')}${btn(['إعادة المقدمة','Replay introduction'],'welcome','quiet')}`,'help')}`;
}
function flattenEvidence(html,id){
 const t=document.createElement('template');t.innerHTML=html;
 for(const e of [...t.content.querySelectorAll('[data-go]')]){
  const dest=e.dataset.go;
  if(['url-evidence','message-link'].includes(dest)){const body=dest==='url-evidence'?`${fact('link',['المخطط','Scheme'],'HTTPS')}${note(['المضيف ظاهر أعلاه؛ شكل الرابط لا يثبت الملكية أو السمعة. نماذج الكشف غير متاحة.','Host is shown above; structure does not establish ownership or reputation. Detection models are unavailable.'])}`:`${host()}${verdict()}${local()}`;const wrapper=document.createElement('div');wrapper.innerHTML=fold(dest==='url-evidence'?['لماذا هذه النتيجة؟','Why this result?']:['رابط داخل الرسالة','Link in this message'],body,'link');e.replaceWith(wrapper.firstElementChild);}
 }
 return t.innerHTML;
}
content=function(id){
 if(id==='home'||id==='home-assessed')return dashboard(id==='home-assessed');
 if(id==='device'||id==='device-result')return devicePage(id==='device-result');
 if(id==='permissions')return permissionGroups();
 if(id==='permissions-refresh')return `${permissionGroups()}${note(['جارٍ تحديث الملاحظات • حالة توضيحية في المكان نفسه','Refreshing observations · illustrative state on this page'],'info')}`;
 if(id==='network')return networkPage();
 if(id==='settings'||id==='preference-saving'||id==='preference-error')return settingsPage(id);
 if(id==='delete-confirm'||id==='delete-urls')return settingsPage()+`<div class="modal-underlay"></div><section class="modal-sheet" role="dialog" aria-modal="true" aria-label="${L('تأكيد الحذف','Confirm deletion')}"><h2>${id==='delete-urls'?L('حذف سجل الروابط؟','Delete link history?'):L('حذف ملخصات الجهاز؟','Delete device summaries?')}</h2><p>${L('يُحذف النطاق المختار فقط. لا تتغيّر موافقة السجل.','Only the selected data is deleted. History consent stays unchanged.')}</p>${btn(['حذف','Delete'],'delete-busy','danger')}${btn(['إلغاء','Cancel'],'settings','secondary')}</section>`;
 let html=detailedContent(id);
 if(['url-result','message-result'].includes(id))html=flattenEvidence(html,id)+fold(['عدّل المدخل وأعد الفحص','Edit input & check again'],`${field(id==='url-result'?['الرابط','Link']:['الرسالة','Message'],id==='url-result'?'https://support.example.com/confirm':L('راجع طلب التسليم.','Review the delivery.'),id==='message-result')}${btn(['أعد الفحص','Check again'],id==='url-result'?'url-check':'message-check','secondary')}`,'edit');
 if(id==='privacy-intro')html=html.replaceAll('data-go="data-controls"','data-go="settings"');
 return html;
};
const aliases=Object.assign({},foldedPages);for(const g of ['mic','location','contacts','message','phone','storage','calendar'])aliases['permission-'+g]='permissions';
for(const id of ['device-result','checking','check-save-error','network-check','network-error','network-offline','preference-saving','preference-error','delete-confirm','delete-urls','delete-busy','delete-error'])rootScreens.add(id);
for(const s of screens)if(['preference-saving','preference-error','delete-confirm','delete-urls','delete-busy','delete-error'].includes(s.id))s.root='settings';
renderPhone=function(input={}){
 const requested=input.screen||state.screen,dest=aliases[requested]||requested;
 let html=detailedRenderPhone({...input,screen:dest});
 if(rootScreens.has(dest)){const t=document.createElement('template');t.innerHTML=html;t.content.querySelector('.masthead .context')?.replaceChildren();html=t.innerHTML;}
 return html;
};
// No information-only links may accidentally send a user into the old page stack.
function inlineRoute(id){return aliases[id]||id;}
Object.assign(exportDefaults,{expandPrivacy:false,expandNetwork:false,expandApps:false});
const inlineStates=[['settings-privacy-open','الخصوصية مفتوحة داخل الإعدادات','Privacy expanded in Settings','settings',7,{expandPrivacy:true}],['permissions-mic-open','الميكروفون مفتوح في مكانه','Microphone expanded in place','permissions',2,{cluster:'mic'}],['network-info-open','توضيح الاتصال في مكانه','Network explanation expanded','network',3,{expandNetwork:true}],['device-apps-open','معلومات التطبيقات في مكانها','Application facts expanded','device',1,{expandApps:true}]];
for(const [id,ar,en,base,chapter,options] of inlineStates){fixtures[id]={screen:base,...options};screens.push({id,ar,en,root:base==='settings'?'settings':base==='network'?'network':'device',chapter,purpose:'Expanded state on the same page, not another navigation destination.',change:'Information opens in place without adding to the Back stack.',limit:'Synthetic design state.'});if(rootScreens.has(base))rootScreens.add(id);}
screens.sort((a,b)=>a.chapter-b.chapter||a.number-b.number);screens.forEach((s,i)=>s.number=i+1);
const flatContent=content;
content=function(id){
 let html=flatContent(id);
 const t=document.createElement('template');t.innerHTML=html;
 for(const fold of t.content.querySelectorAll('.flat-fold')){
  const title=fold.querySelector('summary')?.textContent||'';
  if((state.expandPrivacy&&title.includes(L('البيانات والخصوصية','Data & privacy')))||(state.expandNetwork&&title.includes(L('نوع Wi-Fi','Wi-Fi type')))||(state.expandApps&&title.includes(L('التطبيقات الظاهرة','Visible applications'))))fold.open=true;
 }
 // Every residual information route resolves to its retained owner.
 for(const control of t.content.querySelectorAll('[data-go]'))control.dataset.go=inlineRoute(control.dataset.go);
 return t.innerHTML;
};
document.addEventListener('click',event=>{
 const choice=event.target.closest('[data-theme-inline]');if(!choice)return;
 event.stopImmediatePropagation();stopPlaying();const main=$('stage').querySelector('.phone-main'),scroll=main.scrollTop;
 state.appearance=choice.dataset.themeInline;state.theme=state.appearance==='system'?(window.matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light'):state.appearance;
 $('theme').value=state.theme;showScreen('settings',false,false);$('stage').querySelector('.phone-main').scrollTop=scroll;renderChapterLinks();
 $('motion-status').textContent='Appearance changed in place — prototype choice only; nothing persisted.';
});
document.addEventListener('change',event=>{
 if(!event.target.matches('[data-locale-inline]'))return;state.lang=event.target.value;$('language').value=state.lang;showScreen('settings',false,false);renderChapterLinks();
});
document.addEventListener('toggle',event=>{
 const stage=$('stage');if(!stage||!stage.contains(event.target))return;
 if(event.target.matches?.('.access-group')&&event.target.open){state.cluster=event.target.dataset.group;for(const other of stage.querySelectorAll('.access-group'))if(other!==event.target)other.open=false;}
},true);
screens.find(s=>s.id==='settings').ar='الإعدادات والمراجعة';screens.find(s=>s.id==='settings').en='Settings & review';
for(const s of screens){if(['home','home-assessed'].includes(s.id)){s.change='A broad security overview, with separate status and coverage for each area; no score.';s.purpose='See device, app privacy, connection and content tools together.';}if(s.id==='permissions')s.change='Categories expand inline into app lists; Manage remains direct.';if(s.id==='settings')s.change='Fifth navigation destination merges review actions, direct preferences and data controls.';}

// Keep system actions faithful to their source and restore disclosure continuity on direct changes.
exportDefaults.externalTarget='app';
const inlineSurfaceContent=content;
content=function(id){
 if(id==='system-handoff'&&state.externalTarget&&state.externalTarget!=='app'){
  const target=state.externalTarget==='lock'?['قفل الشاشة','Screen lock']:state.externalTarget==='developer'?['خيارات المطوّر','Developer options']:['الوصول الخاص','Special access'];
  return `${lead(['ستكمل داخل Android','Continue inside Android'])}${card(`<div class="system-chip">${icon('external')}${L('حد خارجي توضيحي','Illustrative external boundary')}</div><div class="recovery-art">${icon('settings')}</div><h2>${esc(text(target))}</h2><p class="muted">${L('قد يختلف المسار حسب الجهاز. فتح الإعدادات لا يؤكد التغيير.','The route varies by device. Opening Settings does not confirm a change.')}</p>`)}${btn(['عُد إلى الجهاز','Return to Device'],'device')}${btn(['أعد الفحص للتأكيد','Recheck to confirm'],'checking','secondary')}`;
 }
 const t=document.createElement('template');t.innerHTML=inlineSurfaceContent(id);
 if(['device','device-result','settings'].includes(id))for(const control of t.content.querySelectorAll('[data-go="system-handoff"]')){const label=control.textContent;control.dataset.systemTarget=label.includes(L('المطوّر','Developer'))?'developer':label.includes(L('قفل','lock'))?'lock':'special';}
 if(id==='message-result'){const folds=[...t.content.querySelectorAll('.flat-fold')].filter(e=>e.querySelector('summary')?.textContent.includes(L('رابط داخل الرسالة','Link in this message')));folds.slice(1).forEach(e=>e.remove());}
 if(id==='url-result')t.content.querySelector('[data-go="url-input"]')?.remove();
 return t.innerHTML;
};
document.addEventListener('click',event=>{
 const boundary=event.target.closest('[data-system-target]');if(boundary)state.externalTarget=boundary.dataset.systemTarget;
 const choice=event.target.closest('[data-theme-inline]');if(!choice)return;
 event.stopImmediatePropagation();stopPlaying();const main=$('stage').querySelector('.phone-main'),scroll=main.scrollTop,expanded=[...main.querySelectorAll('details')].map(e=>e.open);
 state.appearance=choice.dataset.themeInline;state.theme=state.appearance==='system'?(window.matchMedia('(prefers-color-scheme: dark)').matches?'dark':'light'):state.appearance;$('theme').value=state.theme;
 showScreen('settings',false,false);[...$('stage').querySelectorAll('details')].forEach((e,i)=>e.open=!!expanded[i]);$('stage').querySelector('.phone-main').scrollTop=scroll;$('stage').querySelector(`[data-theme-inline="${state.appearance}"]`)?.focus({preventScroll:true});renderChapterLinks();
},true);
document.addEventListener('change',event=>{
 if(!event.target.matches('[data-locale-inline]'))return;event.stopImmediatePropagation();const main=$('stage').querySelector('.phone-main'),expanded=[...main.querySelectorAll('details')].map(e=>e.open),scroll=main.scrollTop;
 state.lang=event.target.value;$('language').value=state.lang;showScreen('settings',false,false);[...$('stage').querySelectorAll('details')].forEach((e,i)=>e.open=!!expanded[i]);$('stage').querySelector('.phone-main').scrollTop=scroll;$('inline-language')?.focus({preventScroll:true});renderChapterLinks();
},true);
