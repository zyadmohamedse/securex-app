const last='آخر فحص اليوم عند <bdi>10:22</bdi>';
const usb='تصحيح USB مفعّل';
const review='يحتاج إلى مراجعة';
const inconclusive='النتيجة غير حاسمة';
const destination='account.example';
const online='يشمل الفحص عبر الإنترنت مشاركة الرابط ومعاملات الاستعلام مع SecureX وGoogle.';
const choices=seg(['رابط','رمز QR']);
const urlInput=field(latin('https://account.example/verify'),'الرابط');
const reviewAdvice=note('alert','افتح تطبيق الجهة الرسمي للتحقق من الطلب.','warn');
const prefRows=group(row('language','اللغة','العربية'),row('sun','المظهر','حسب الجهاز'));
const dataRows=group(row('clock','سجل الروابط'),row('database','التحكم في البيانات'),row('clock','تغيّرات حالة الجهاز'));
const helpRows=group(row('book','إعادة عرض المقدمة'),row('eye','الأذونات والإمكانات'),row('help','كيف تعمل النتائج؟'),row('lock','الخصوصية'));
const watermark='SecureX  ·  Design concept  /  Sample data';
page('home','الرئيسية',homeBody(),'home');
page('device','الجهاز',scanEntry()+group(row('usb','تصحيح USB يحتاج إلى مراجعة','آخر رصد 10:22 · عرض نتيجة حماية الجهاز',arrow(),'warn'))+
  section('أدوات الجهاز')+group(row('apps','أذونات التطبيقات','الكاميرا والميكروفون والموقع'),row('lock','قفل التطبيقات','اختيار التطبيقات وطريقة الفتح'),row('badge','حماية إضافية','تحديث النظام وقفل الشاشة')),'device_phone');
page('content','المحتوى',choices+'<div class="compose-link"><div class="compose-head">'+scene('link')+'<h2>ما الرابط الذي تريد فحصه؟</h2></div>'+
  field('<bdi class="muted" dir="ltr">https://</bdi>','الرابط')+button('لصق من الحافظة','clipboard','outline')+'</div>'+note('globe',online)+button('فحص الرابط','search')+
  section('أدوات أخرى')+group(row('message','فحص رسالة'),row('box','فحص ملف APK','قبل التثبيت')),'layers');
page('welcome','أهلًا بك في SecureX',
  welcomeMap()+
  headingCopy('هاتفك واتصالك وروابطك','راجع إعدادات هاتفك، وافحص شبكتك، وتعرّف على وجهة الرابط قبل فتحه.')+
  buttons(button('ابدأ','next')));
page('setup','إعداد الوصول',feature('qr','الكاميرا لرموز QR','يمكنك منح الإذن الآن أو عند أول مسح.')+
  button('السماح باستخدام الكاميرا','camera','outline')+section('عند تشغيل الميزة')+
  group(row('wifi','حجب إنترنت التطبيقات','يطلب Android اتصال VPN محليًا وقد يستبدل اتصالًا قائمًا.',''),row('lock','قفل التطبيقات','يحتاج إلى إذن لمعرفة التطبيق المفتوح وعرض قفله.',''))+
  buttons(button('متابعة إلى الرئيسية','next')));
page('first-home','الرئيسية',homeBody(true),'home');
page('scan','فحص الهاتف',assessment());
page('health','نتيجة فحص الهاتف',result('alert','إعداد يحتاج إلى مراجعة',last,'warn')+
  group(row('usb',usb,'حماية الجهاز',arrow(),'warn'))+section('نطاق الفحص')+
  group(row('device_phone','إعدادات الجهاز','قفل الشاشة وأدوات المطوّر',chip('تمت القراءة','cool')),row('apps','التطبيقات الظاهرة','ضمن ما يعرضه Android',chip('تمت القراءة','cool')),row('wifi','الاتصال','بعض المعلومات غير متاحة',chip('فحص جزئي','warn')))+buttons(button('عرض الملاحظة','next')));
page('protection','حماية الجهاز',feature('device_phone','إعدادات الجهاز',last)+section('ما رصده الفحص')+
  group(row('lock','قفل الشاشة','قفل آمن مفعّل',icon('check'),'good'),row('usb','تصحيح USB','مفعّل',chip('للمراجعة','warn'),'warn'),row('settings','خيارات المطوّر','مفعّلة',''))+
  section('معلومات النظام')+group(row('device_phone','إصدار Android','','14'),row('calendar','تصحيح الأمان','','2026-10-01'))+buttons(button('مراجعة تصحيح USB','next')));
page('actions','الملاحظات',feature('list','ملاحظة مفتوحة','من آخر فحص محفوظ على هذا الهاتف.')+seg(['الكل','الجهاز','الشبكة'])+
  group(row('usb',usb,'اليوم · 10:22',arrow(),'warn'))+section('التغطية')+group(row('info','فحوص غير مكتملة','تعذّرت قراءة بعض معلومات الاتصال',''))+
  buttons(button('عرض تغيّرات الحالة','clock','outline')));
page('finding','تفاصيل الملاحظة',usbObservation()+
  headingCopy('متى أوقفه؟','يتيح تصحيح USB لكمبيوتر تصرّح له التواصل مع الهاتف. أوقفه عندما تنتهي من التطوير.')+
  steps(['اعرض خيارات المطوّر أو ابحث عن «تصحيح أخطاء USB» في إعدادات الهاتف.','أوقف تصحيح أخطاء USB.','ارجع وأعد الفحص للتحقق من التغيير.'])+
  buttons(button('عرض خيارات المطوّر','external','solid'),button('فتح إعدادات الهاتف للبحث يدويًا','','text')));
page('timeline','تغيّرات حالة الجهاز',feature('clock','آخر التغيّرات المرصودة','الأوقات المعروضة هي أوقات الفحص.')+
  section('اليوم · 22 نوفمبر')+group(row('usb',usb,'10:22 · رُصد للمرة الأولى',chip('ملاحظة','warn'),'warn'))+
  section('20 نوفمبر')+group(row('lock','تم تفعيل قفل الشاشة','16:40 · تأكّد التغيير بفحص لاحق',chip('تم التحقق','good'),'good'))+
  note('database','تُحفظ آخر 100 تغيّر محليًا بعد الفحوص التي تطلبها.'));
page('apps','أذونات التطبيقات','<div class="permission-overview"><div><strong>8</strong><b>تطبيقات ظاهرة</b></div><div><strong>2</strong><b>للمراجعة</b></div></div>'+
  field(icon('search')+'　ابحث عن تطبيق')+seg(['الكل','للمراجعة'])+
  group(row(brand('whatsapp'),'واتساب','الكاميرا والميكروفون',chip('للمراجعة','warn')+arrow()),row('message','الرسائل','جهات الاتصال',chip('للمراجعة','warn')+arrow()),row('calendar','التقويم','التقويم'),row('camera','الكاميرا','الكاميرا'))+
  note('eye','تظهر التطبيقات التي يتيح Android رؤيتها في هذه الجلسة.')+buttons(button('تحديث القائمة','retry','outline')));
page('app-detail','أذونات واتساب',permissionMap()+section('مراجعة إذن')+
  group(row('camera','استخدام الكاميرا','صور ومكالمات فيديو'),row('microphone','استخدام الميكروفون','الرسائل الصوتية والمكالمات'))+
  section('معلومات التطبيق')+group(row('eye','الوصول الخاص'),row('info','مصدر التثبيت','حسب بيانات Android'))+
  buttons(button('فتح إعدادات واتساب','external','solid')));
page('permission','إذن الكاميرا',identity('واتساب','whatsapp','تطبيق مراسلة')+
  '<div class="permission-use">'+icon('camera')+'<h2>يمكنه استخدام الكاميرا</h2><p>قد تحتاجها عند التصوير أو إجراء مكالمة فيديو.</p></div>'+
  section('تعديل الإذن')+steps(['افتح إعدادات واتساب.','اختر الأذونات ثم الكاميرا.','حدّد متى تسمح بالوصول.'])+
  buttons(button('فتح إعدادات واتساب','external','solid')));
page('manual','حماية إضافية','<div class="system-update">'+icon('device_phone')+icon('retry')+'</div>'+
  headingCopy('تحديث نظام الهاتف','نفّذ هذه الخطوات في إعدادات Android.')+
  steps(['افتح إعدادات الهاتف.','ابحث عن «تحديث النظام» أو «تحديث البرنامج».','ثبّت التحديث إذا كان متاحًا.'])+
  group(row('lock','تأمين قفل الشاشة','',icon('down')),row('usb','إيقاف أدوات المطوّر','',icon('down'))));
page('special','صلاحيات خاصة',headingCopy('ما الذي يمكن للتطبيقات فعله؟','اختر صلاحية لمراجعة التطبيقات المسموح لها في إعدادات Android.')+
  group(row('eye','مساعدة المستخدم على التحكم بالهاتف','خدمات تسهيل الاستخدام',icon('external')),row('bell','قراءة الإشعارات','عرض التطبيقات المسموح لها',icon('external')),row('badge','إدارة الجهاز','تطبيقات مشرفي الجهاز',icon('external')),row('layers','الظهور فوق تطبيق آخر','',icon('external')),row('box','تثبيت تطبيقات من خارج المتجر','',icon('external'))) +
  note('info','إعلان التطبيق عن خدمة لا يعني أنها مفعّلة.'));
page('guide','دليل الأمان',headingCopy('إلى أين يأخذك الرابط؟','اقرأ اسم الموقع أولًا. ما يأتي بعد الشرطة المائلة هو مسار الصفحة.')+
  addressView('account.example','https://','/login')+section('مواقف يومية')+
  '<dl class="editorial"><dt>رسالة تطلب إجراءً عاجلًا</dt><dd>افتح تطبيق الجهة الرسمي وتحقّق من الطلب هناك.</dd><dt>غيّرت إعدادًا في الهاتف</dt><dd>أعد الفحص لترى ما تغيّر.</dd><dt>تطبيق يطلب الكاميرا</dt><dd>راجع إن كنت تستخدم ميزة التصوير فيه.</dd><dt>انتقلت إلى شبكة أخرى</dt><dd>افحص الاتصال الجديد عند الحاجة.</dd></dl>');
page('lock-intro','قفل التطبيقات',large('lock')+section('قبل التفعيل')+
  group(row('eye','يتعرّف على التطبيق المفتوح','عبر خدمة تسهيل الاستخدام، دون قراءة محتوى الشاشة أو الرسائل.',''),row('database','اختياراتك على هاتفك','تُحفظ إعدادات القفل مشفّرة محليًا.',''))+
  note('info','تبقى الإشعارات ومعاينات التطبيقات ظاهرة. يمكن تجاوز القفل بإيقاف الخدمة أو حذف التطبيق.')+buttons(button('أوافق وأبدأ الإعداد','lock')));
const methods=seg(['رمز PIN','نمط']);
page('pin-create','إنشاء قفل',methods+result('pin','اختر رمزًا من 6 أرقام','استخدمه لفتح التطبيقات التي تختارها.')+digits(3)+keypad()+buttons(button('متابعة','next')));
page('pin-confirm','تأكيد القفل',result('lock','أعد إدخال الرمز','أدخل رمز PIN نفسه لتأكيده.')+digits(5)+keypad()+buttons(button('تأكيد الرمز','check')));
page('recovery-code','رمز الاسترداد',large('key')+section('احتفظ بالرمز خارج هذا الهاتف')+host('A126 04C8 B39E EF52<br>602F CC31 989A D145')+
  note('key','يظهر الرمز مرة واحدة. من يملكه يستطيع إزالة قفل التطبيقات.','warn')+buttons(button('حفظت الرمز في مكان آمن','check')));
page('unlock','فتح قفل التطبيقات',result('lock','أدخل رمز PIN','قفل تطبيقات SecureX')+digits(2)+keypad()+
  buttons(button('استخدام البصمة','fingerprint','outline'),button('نسيت الرمز أو النمط؟','','outline')));
page('manage-lock','إدارة قفل التطبيقات',statusLine('القفل متصل','تطبيقان محددان')+
  '<div class="method-line"><span>'+icon('key')+' طريقة الفتح</span><b>رمز PIN '+arrow()+'</b></div>'+
  field(icon('search')+'　ابحث عن تطبيق')+seg(['الكل','المقفلة','غير المقفلة'])+
  group(row(brand('whatsapp'),'واتساب','',toggle(true)),row('message','الرسائل','',toggle(true)),row('calendar','التقويم','',toggle()),row('camera','الكاميرا','',toggle()))+
  buttons(button('تعطيل قفل التطبيقات','','text')));
page('pattern','إنشاء نمط',seg(['رمز PIN','نمط'],1)+result('pattern','ارسم نمط الفتح','صِل 4 نقاط مختلفة على الأقل.')+pattern()+buttons(button('متابعة','next')));
page('reset','استرداد قفل التطبيقات',identity('استعادة الوصول','fingerprint','بالبصمة أو برمز الاسترداد')+
  note('alert','تؤدي إعادة الضبط إلى حذف رمز القفل والتطبيقات المختارة.','warn')+button('التحقق بالبصمة وإعادة الضبط','fingerprint','solid')+section('باستخدام رمز الاسترداد')+
  field('••••　 ••••　 ••••','رمز الاسترداد')+button('التحقق وإعادة الضبط','key','outline'));
page('disable','تعطيل القفل',result('lock','تعطيل قفل التطبيقات؟','يتطلب هذا الإجراء مصادقة حديثة.','warn')+
  group(row('apps','تتوقف حماية التطبيقات المحددة','',''),row('trash','يُحذف رمز القفل وقائمة التطبيقات','',''))+
  buttons(button('إبقاء القفل مفعّلًا','lock','solid'),button('تعطيل القفل وحذف بياناته','trash','danger')));
