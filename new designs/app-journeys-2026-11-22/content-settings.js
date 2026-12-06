page('url-filled','فحص رابط',urlInput+addressView(destination)+
  note('globe',online)+buttons(button('فحص الرابط','search')));
page('url-working',checks.url.title,checkBody('url'));
page('url-result','نتيجة الرابط',result('alert','إشارة تصيّد مرتفعة','ظهر تطابق أثناء فحص السمعة.','bad')+addressView(destination)+
  note('alert','تجنّب فتح الرابط أو إدخال بياناتك. استخدم التطبيق الرسمي.','bad')+section('سبب التحذير')+
  group(row('globe','تطابق مع قائمة تهديدات','ورد تطابق أثناء فحص السمعة.','', 'bad'),row('list','تفاصيل الفحص','',icon('down')))+buttons(button('فحص رابط آخر','link','solid')));
page('qr-permission','مسح رمز QR',large('qr')+result('camera','السماح باستخدام الكاميرا','تُقرأ الرموز على هاتفك دون حفظ صور الكاميرا.')+
  buttons(button('السماح بالكاميرا','camera'),button('إدخال رابط يدويًا','link','outline')));
page('qr-camera','مسح رمز QR',camera()+note('qr','ضع الرمز داخل الإطار.')+buttons(button('إدخال رابط يدويًا','link','outline')));
page('qr-decoded','رابط من رمز QR','<div class="qr-receipt">'+icon('qr')+'<div><b>تمت قراءة الرمز</b><small>الرابط لم يُفتح بعد.</small></div></div>'+
  addressView('menu.example','https://','/today')+note('globe',online)+buttons(button('فحص الرابط','search'),button('مسح رمز آخر','qr','text')));
page('sms','فحص رسالة',feature('message','راجع نص الرسالة','ألصق النص أو شاركه مع SecureX.')+
  field('سيتم إيقاف حسابك اليوم. أكّد بياناتك الآن عبر '+latin('https://account.example/verify'),'نص الرسالة')+
  note('lock','يُفحص النص على الهاتف دون قراءة صندوق الرسائل أو حفظه.')+buttons(button('فحص الرسالة','search')));
page('sms-result','نتيجة الرسالة',result('message','رسالة تستحق المراجعة','هوية المرسل غير مؤكدة.','warn')+reviewAdvice+
  group(row('clock','طلب عاجل','تضغط الرسالة لتأكيد البيانات اليوم.','','warn'))+
  section('رابط داخل الرسالة')+group(row('link',latin(destination),inconclusive))+
  buttons(button('مسح النص والنتيجة','trash','outline')));
page('sms-link','رابط داخل الرسالة',result('help',inconclusive,'الوجهة المستخرجة من نص الرسالة','cool')+host(destination)+
  note('info','لا تكفي الإشارات المتاحة للحكم على هذا الرابط.')+reviewAdvice+
  group(row('list','تفاصيل الرابط','',icon('down')))+buttons(button('العودة إلى الرسالة','back','outline')));
page('apk','فحص ملف APK',large('box')+section('اختر ملف تثبيت Android')+
  note('lock','يُفحص الملف على الهاتف دون رفعه أو تثبيته.')+section('تحقّق اختياري من الناشر')+
  group(row('badge','تخطي فحص الناشر','',select(true)),row(brand('signal'),'Signal · تطبيق المراسلة','نسخة الموقع الرسمي',select()))+
  buttons(button('اختيار ملف APK','file')));
page('apk-working',checks.apk.title,checkBody('apk'));
page('apk-result','نتيجة ملف APK',result('search','لا تطابق معروف','ضمن قائمة بصمات الملفات المفحوصة.','cool')+
  host('sample.apk')+note('info','قد تفوت المقارنة ملفات ضارة جديدة أو معدّلة.')+
  group(row('badge','الناشر غير متحقق منه','لم يُحدّد مصدر مرجعي.',''),row('list','الوصول المعلن','قراءة الرسائل · إذا مُنح الإذن',icon('down'))) +
  buttons(button('اختيار ملف آخر','file','solid')));
page('settings','الإعدادات',section('اللغة')+seg(['العربية','English'])+section('المظهر')+seg(['فاتح','داكن','حسب الجهاز'],2)+section('الخصوصية والبيانات')+dataRows+
  section('حول SecureX')+group(row('book','المساعدة والخصوصية','الدليل والإمكانات وكيف تعمل النتائج',icon('down'))));
page('language','لغة التطبيق',feature('language','العربية','لغة العرض الحالية.')+
  group(row('language','العربية','من اليمين إلى اليسار',select(true)),row('language','English','من اليسار إلى اليمين',select())));
page('appearance','مظهر التطبيق',swatches()+section('اختر المظهر')+
  group(row('device_phone','حسب الجهاز','يتبع إعداد Android.',select(true)),row('sun','فاتح','',select()),row('moon','داكن','',select())));
page('data','التحكم في البيانات',group(row('clock','حفظ سجل الروابط','معطّل افتراضيًا',toggle()))+
  note('info','عند التفعيل يُحفظ اسم الموقع وملخّص النتيجة لآخر 100 رابط. قد يكشف الاسم الخدمات التي تستخدمها.')+
  section('بيانات محفوظة محليًا')+group(row('clock','مسح سجل الروابط','يحذف الملخّصات المحفوظة.',icon('trash')),row('device_phone','حذف بيانات فحوص الهاتف','يشمل آخر فحص وتغيّرات الحالة.',icon('trash'))) +
  note('lock','لا تُحفظ نصوص الرسائل أو الروابط الكاملة في السجل.'));
page('history','سجل الروابط',feature('clock','ملخّصات على هاتفك','يظهر اسم الموقع ونتيجة الفحص فقط.')+
  section('اليوم')+group(row('link',latin('account.example'),'10:18 · إشارة تصيّد مرتفعة','','bad'),row('link',latin('menu.example'),'09:42 · نتيجة غير حاسمة','','cool'))+
  section('أمس')+group(row('link',latin('help.example'),'18:10 · نتيجة غير حاسمة','','cool'))+
  note('info','إيقاف الحفظ يوقف إضافة النتائج الجديدة. يمكنك مسح السجل من التحكم في البيانات.'));
page('clear-health','حذف بيانات الفحوص',result('trash','حذف فحوص الهاتف؟','لا يمكن التراجع عن الحذف.','bad')+
  group(row('device_phone','آخر ملخّص لفحص الهاتف','سيُحذف',''),row('clock','تغيّرات الحالة المسجّلة','ستُحذف',''))+
  note('info','يحتفظ سجل الروابط ببياناته وإعداد الحفظ الخاص به.')+buttons(button('إلغاء','','solid'),button('حذف بيانات الفحوص','trash','danger')));
page('capabilities','الأذونات والإمكانات',feature('eye','متى يُطلب الوصول؟','لكل إذن استخدام محدد داخل التطبيق.')+
  group(row('camera','الكاميرا','لمسح رمز QR عند طلبك.',''),row('apps','التطبيقات الظاهرة','لرصد الأذونات التي يتيحها Android.',''),row('wifi','اتصال VPN المحلي','لتطبيق قواعد حجب الإنترنت التي تختارها.',''),row('lock','تسهيل الاستخدام','لمعرفة التطبيق المفتوح عند تفعيل قفل التطبيقات.',''))+
  note('message','تختار الرسائل التي تفحصها باللصق أو المشاركة.'));
page('about','كيف تعمل النتائج؟',feature('book','من الإشارة إلى النتيجة','يعرض كل فحص ما استطاع رصده.')+
  group(row('link','الرابط','تحليل على الهاتف وفحص سمعة عبر الإنترنت عند توفره.',''),row('message','الرسالة','عبارات لافتة وروابط مستخرجة.',''),row('device_phone','الهاتف','ملاحظات يعرضها Android وقت الفحص.',''))+
  note('help','تظهر نتيجة غير حاسمة عندما لا تكفي الأدلة.','cool'));
page('privacy','الخصوصية',feature('lock','ما الذي يُشارك؟','تبدأ الفحوص عندما تطلبها.')+
  group(row('globe','فحص الروابط عبر الإنترنت','يُرسل الرابط ومعاملات الاستعلام إلى SecureX وGoogle.',''),row('device_phone','الرسائل وملفات APK','تُحلّل على الهاتف.',''),row('database','السجل الاختياري','يحتفظ بأسماء المواقع وملخّصات النتائج محليًا.',''),row('wifi','اختبارات الشبكة','قد تتصل بعض الاختبارات بوجهة خارجية بعد موافقتك.','')));
page('startup','فتح SecureX',result('info','تعذّرت قراءة الإعدادات','احتفظ التطبيق بالبيانات المحفوظة.','warn')+buttons(button('إعادة المحاولة','retry')));
page('offline','نتيجة الرابط',result('help',inconclusive,'اكتمل الفحص المتاح على الهاتف.','cool')+host('help.example')+
  note('globe','تعذّر فحص السمعة عبر الإنترنت.','warn')+reviewAdvice+group(row('list','تفاصيل الفحص','',icon('down')))+buttons(button('إعادة فحص الرابط','retry')));
page('unreadable','فحص ملف APK',result('file','تعذّرت قراءة الملف','اختر ملف APK يمكن الوصول إليه.','warn')+
  note('info','لم يكتمل فحص الملف.')+buttons(button('اختيار ملف آخر','file')));
page('service','السماح بقفل التطبيقات',identity('قفل التطبيقات','lock','بانتظار إذن من Android')+
  headingCopy('لماذا يحتاج القفل إلى إذن؟','يستخدم SecureX اسم التطبيق المفتوح ليعرض القفل عند فتح تطبيق اخترته. لا يقرأ محتوى الشاشة أو رسائلك.')+
  section('داخل إعدادات Android')+steps(['افتح «تسهيل الاستخدام».','ضمن التطبيقات المثبّتة، اختر SecureX.','راجع الإذن ثم فعّل الخدمة إذا وافقت.'])+
  buttons(button('فتح إعدادات Android لمنح الإذن','external','solid')));
page('clear-links','مسح سجل الروابط',result('trash','مسح جميع الملخّصات؟','لا يمكن التراجع عن الحذف.','bad')+
  note('info','تُحذف أسماء المواقع ونتائجها المحفوظة. يبقى اختيار حفظ النتائج الجديدة كما ضبطته.')+
  buttons(button('إلغاء','','solid'),button('مسح سجل الروابط','trash','danger')));
page('settings-failed','الإعدادات',feature('settings','تعذّر حفظ المظهر','ما زال المظهر السابق مستخدمًا.')+
  swatches()+note('info','اختر المظهر مرة أخرى لإعادة المحاولة.','warn')+seg(['فاتح','داكن','حسب الجهاز'],2));
const dnsName='connectivitycheck.gstatic.com';
page('apk-match','نتيجة ملف APK',result('alert','تطابق مع ملف ضار معروف','تطابقت بصمة الملف مع بصمة معروفة.','bad')+
  host('sample.apk')+note('alert','تجنّب تثبيت هذا الملف. احصل على التطبيق من مصدره الرسمي.','bad')+
  section('دليل التطابق')+group(row('file','تطابق كامل لبصمة الملف','المصدر المرجعي · Zimperium zLabs','','bad'),row('list','الأذونات المعلنة','',icon('down')))+buttons(button('اختيار ملف آخر','file','solid')));
page('url-clear','نتيجة الرابط',result('check','لم يظهر خطر ملحوظ','ضمن الفحوص التي اكتملت لهذا الرابط.','good')+
  host('help.example')+group(row('device_phone','التحليل على الهاتف','لم يرصد إشارات تستدعي التنبيه.',''),row('globe','فحص السمعة','لم يُعثر على تطابق.',''))+
  note('info','قد تتغيّر وجهة الرابط أو محتواه.')+buttons(button('فحص رابط آخر','link','solid')));
page('qr-other','مسح رمز QR',result('qr','هذا الرمز لا يحتوي على رابط ويب','لم يُفتح محتوى الرمز.','cool')+
  note('info','يمكن فحص روابط HTTP وHTTPS.')+buttons(button('مسح رمز آخر','qr'),button('إدخال رابط يدويًا','link','outline')));
page('dns','DNS وتسجيل الدخول',feature('globe','الاتصال الحالي','معلومات يعرضها Android عن الشبكة الافتراضية.')+
  group(row('wifi','الوصول إلى الإنترنت','أكّد Android توفر الاتصال.','','good'),row('lock','DNS الخاص','مفعّل على هذا الاتصال.',''),row('globe','تسجيل الدخول','لم يُبلغ Android عن صفحة دخول.',''))+
  buttons(button('اختبار DNS','search'),button('إعداد DNS الخاص','settings','outline')));
page('dns-consent','اختبار DNS',result('globe','إجراء استعلام واحد؟','اسم الموقع المستخدم في الاختبار')+host(dnsName)+
  note('info','قد يتلقى محلّل DNS اسم الموقع وبيانات عن الاتصال. تنطبق النتيجة على هذا الاستعلام فقط.')+
  buttons(button('بدء الاختبار','search'),button('إلغاء','','outline')));
page('dns-result','نتيجة اختبار DNS',result('check','أعاد محلّل DNS عناوين','نتيجة الاستعلام على الاتصال الحالي.','good')+
  host(dnsName)+stats([['2','عدد الإجابات'],['36','المدة بالمللي ثانية']])+note('info','قد تكون الإجابة من الذاكرة المؤقتة.')+
  buttons(button('إعادة الاختبار','retry','outline')));
for(const key of ['network','dns','sms'])page(key+'-working',checks[key].title,checkBody(key));
const boards=[
  ['01-main-tabs','Main tabs',['home','device','content']],
  ['02-first-use','First use',['welcome','setup','first-home']],
  ['03-device-assessment','Device assessment',['scan','health','protection']],
  ['04-findings','Findings and changes',['actions','finding','timeline']],
  ['05-permissions','App permissions',['apps','app-detail','permission']],
  ['06-device-guidance','Device guidance and awareness',['manual','special','guide']],
  ['07-lock-setup','App Lock setup',['lock-intro','pin-create','pin-confirm']],
  ['08-lock-use','Unlock and manage apps',['recovery-code','unlock','manage-lock']],
  ['09-lock-recovery','Pattern, recovery and removal',['pattern','reset','disable']],
  ['10-link','Link analysis',['url-filled','url-working','url-result']],
  ['11-qr','QR scanning',['qr-permission','qr-camera','qr-decoded']],
  ['12-message','Message analysis',['sms','sms-result','sms-link']],
  ['13-apk','APK inspection',['apk','apk-working','apk-result']],
  ['14-settings','Settings and preferences',['settings','language','appearance']],
  ['15-local-data','Local data controls',['data','history','clear-health']],
  ['16-transparency','Capabilities, results and privacy',['capabilities','about','privacy']],
  ['17-retry','Unavailable and retry states',['startup','offline','unreadable']],
  ['18-controls','Service access and settings decisions',['service','clear-links','settings-failed']],
  ['19-dns','Network · DNS diagnostic',['dns','dns-consent','dns-result']],
  ['20-other-outcomes','Content · other outcomes',['apk-match','url-clear','qr-other']],
  ['21-checks','Network, DNS and message checks',['network-working','dns-working','sms-working']]
];
