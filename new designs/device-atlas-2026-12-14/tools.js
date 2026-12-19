function findingBoard(id,subject) {
  const L=labels(), screen=subject==='screenLock';
  const action=screen?t('فتح إعدادات الأمان','Open security settings'):t('فتح خيارات المطوّر','Open developer options');
  const heading=t('تفاصيل الملاحظة','Finding details');
  if(id==='connection')return [heading,intro('wifi',t('شبكة مفتوحة وقت الفحص','Open network at scan time'),L.low+' · '+dt)+
    info(t('رُصد الاتصال الافتراضي وقت الفحص وقد يكون تغيّر.','Your default connection may have changed since the scan.'))+
    go('external',t('فتح إعدادات الشبكة','Open network settings'))+go('progress',L.scan,'action secondary')];
  if(id==='access')return [heading,intro('camera',L.grant,L.low+' · '+dt)+
    info(t('وجود الإذن لا يثبت إساءة استخدامه. راجع حاجة التطبيق إليه.','A grant alone does not establish misuse. Check whether the app needs access.'))+go('permissions',L.permission)];
  if(['screenLock','usb','returned','handoffError'].includes(id)){
    const back=id==='returned';
    return [heading,intro(screen?'lock':'usb',screen?L.screen:L.usb,(screen?L.high:L.low)+' · '+dt)+
      '<p class="reason">'+(screen?t('قد يتمكن أي شخص يحمل هاتفك من فتحه. اختر قفلًا للشاشة.','Anyone holding your phone could open it. Set a screen lock.'):
      t('يسمح بالاتصال بكمبيوتر معتمَد. أوقفه بعد الانتهاء.','Authorized computers can connect to your phone. Turn debugging off when finished.'))+'</p>'+
      (id==='handoffError'?info(t('تعذّر فتح الصفحة. ابحث عن الإعداد في إعدادات الهاتف.','Couldn’t open this page. Search for the option in phone settings.'))+go('external',t('فتح إعدادات الهاتف','Open phone settings')):
      back?info(t('لم يتم التحقق من التغيير بعد.','The change hasn’t been verified yet.')):go('returned',action))+
      subline(t('يشمل الفحص الجهاز والاتصال والتطبيقات الظاهرة ويحفظ النتيجة.','Rescans device, connection and visible apps. Saves a new summary.'))+
      go('verify',L.verify,back?'action':'action secondary')+(back?go('external',action,'action textAction'):'')];
  }
  const states={
    fixed:['check',t('تم تأكيد التغيير','Change confirmed'),t('تصحيح USB غير مفعّل. ما زال قفل الشاشة بحاجة إلى مراجعة.','USB debugging is off. Screen lock still needs review.'),'screenLock',t('الملاحظة التالية','Next finding')],
    still:['usb',t('ما زال تصحيح USB مفعّلًا','USB debugging is still on'),t('راجع خيارات المطوّر إذا انتهيت من استخدامه.','Review Developer options if you’ve finished using it.'),'usb',L.reviewOne],
    unknown:['clock',t('تعذّر تأكيد التغيير','Couldn’t verify change'),t('كان تصحيح USB مفعّلًا. بقيت الملاحظة لأن القراءة غير متاحة.','USB debugging was on. The finding stays open because this reading is unavailable.'),'verify',L.verify],
    verifyError:['alert',t('لم تُحفظ النتيجة','Result not saved'),t('لا يمكن تأكيد التغيير. لا يزال السجل السابق معروضًا.','The change is unconfirmed. The previous record is still shown.'),'verify',L.verify]
  };
  if(states[id]){
    const [sym,label,body,dest,cta]=states[id];
    return [t('نتيجة التحقق','Verification result'),intro(sym,label,body)+
      subline(id==='unknown'?L.prior:id==='verifyError'?L.time:'<bdi>14/12/2026 · 10:42</bdi>')+
      go(dest,cta)+go(id==='fixed'?'serious':id==='unknown'?'retained':'mixed',L.done,'action secondary')];
  }
}
function toolsBoard(id){
  const L=labels();
  const apps=t('التطبيقات','Apps'), perm=t('الأذونات','Permissions'), special=t('وصول خاص','Special access');
  const camera=t('الكاميرا','Camera'), studio=t('استوديو','Studio'), notes=t('مفكّرة','Notes');
  const find=t('البحث عن تطبيق','Find an app');
  if(['apps','permissions','special','noApps','noMatches','appsError'].includes(id)){
    const body={
      apps:headline(t('3 تطبيقات ظاهرة','3 visible apps'))+go('noMatches',icon('search')+find,'action secondary')+'<label class="filter"><input type="checkbox">'+t('للمراجعة فقط · 1','Review only · 1')+'</label>'+
        block(item('camera',studio,t('إذن الكاميرا ممنوح','Camera granted'),'appDetail'),item('book',notes,t('لا أذونات معروضة','No grants shown')),item('clock',t('ساعة','Clock'),t('لا أذونات معروضة','No grants shown'))),
      permissions:block(item('camera',camera,t('تطبيق واحد لديه إذن','1 app with access'),'permissionDetail'),item('message',t('الميكروفون','Microphone'),t('لا أذونات ظاهرة','No grants visible')),item('device_phone',t('الموقع','Location'),t('لا أذونات ظاهرة','No grants visible'))),
      special:info(t('قد تكون خدمة غير ظاهرة مفعّلة. راجع إعدادات Android.','Unlisted services may still be on. Check Android settings.'))+
        block(...[t('تسهيلات الاستخدام','Accessibility'),t('قراءة الإشعارات','Notification access'),t('إدارة الجهاز','Device administration'),t('الظهور فوق التطبيقات','Display over apps'),t('تثبيت تطبيقات غير معروفة','Install unknown apps')].map(name=>item('external',name,'','external'))),
      noApps:info(t('لم يُظهر Android أي تطبيقات. لا يمكن تحديد الأذونات.','Android returned no visible apps. Permissions could not be assessed.'))+go('apps',L.retry),
      noMatches:info(t('لا نتائج مطابقة للبحث.','No matching apps.'))+go('apps',t('مسح البحث','Clear search')),
      appsError:info(t('تعذّر تحميل التطبيقات الظاهرة.','Apps unavailable.'))+go('apps',L.retry)
    }[id];
    return [L.permission,tabs(['permissions','special'].includes(id)?id:'apps',[['apps',apps],['permissions',perm],['special',special]])+subline(L.partial)+body];
  }
  if(id==='appDetail'||id==='permissionDetail')return [id==='appDetail'?studio:camera,
    intro('camera',id==='appDetail'?camera:studio,t('الإذن ممنوح وفق آخر قراءة.','Granted at the last reading.'))+
    info(t('راجع الإذن إن لم تستخدم التصوير.','Review access if you don’t take photos in this app.'))+
    go('external',t('فتح إعدادات التطبيق','Open app settings'))+go('apps',t('تحديث قائمة التطبيقات','Refresh visible apps'),'action secondary')];
  if(id==='manual')return [t('خطوات يدوية','Manual guidance'),info(t('فتح الإعدادات لا يغيّر نتيجة الفحص.','Opening settings does not update your result.'))+
    block(item('lock',t('قفل الشاشة','Screen lock'),t('اختر طريقة قفل من إعدادات الأمان.','Choose a lock in Security settings.'),'external'),
      item('settings',t('خيارات المطوّر','Developer options'),t('راجع تصحيح USB عند انتهاء التطوير.','Review USB debugging after development.'),'external'),
      item('device_phone',t('تحديث النظام','System update'),t('تحقّق من التحديثات في إعدادات الهاتف.','Check for updates in phone settings.'),'external'))+go('progress',L.scan)];
  const pin=t('رمز PIN','PIN'), pat=t('نمط','Pattern'), prefs=t('إعدادات القفل','Lock settings');
  const recover=t('استرداد الوصول','Recover access'), disable=t('إيقاف قفل التطبيقات','Disable App Lock');
  const service=t('حالة الخدمة','Service status');
  if(id==='setup')return [L.lock,intro('lock',t('اختر ما تريد قفله','Choose which apps to lock'),t('يحتاج القفل إلى خدمة تسهيلات الاستخدام لمعرفة التطبيق المفتوح وعرض شاشة القفل.','App Lock uses the accessibility service to recognize the foreground app and show the lock screen.'))+
    info(t('قد يتوقف القفل إذا تعطّلت الخدمة. راجع حدودها قبل المتابعة.','Locking may stop if the service is disabled. Review its limits before continuing.'))+go('method',t('اختيار طريقة الفتح','Choose unlock method'))+go('back',t('لاحقًا','Later'),'action textAction')];
  if(id==='method')return [t('طريقة الفتح','Unlock method'),block(item('pin',pin,'','pinEntry'),item('pattern',pat,'','patternEntry'))];
  if(['pinEntry','patternEntry','confirm','auth'].includes(id)){
    const auth=id==='auth', isPattern=id==='patternEntry';
    return [L.lock,'<div class="tinyArt">'+metal(isPattern?'pattern':'lock')+'</div><h2 class="center">'+(auth?t('أدخل الرمز للمتابعة','Enter PIN to continue'):isPattern?t('ارسم النمط','Draw pattern'):id==='confirm'?t('تأكيد الرمز','Confirm PIN'):t('إنشاء رمز','Create PIN'))+'</h2>'+
      (isPattern?pattern():digits(auth?0:3)+keypad())+(auth?go('recovery',recover,'action textAction'):'')];
  }
  if(['manage','locked','unlocked'].includes(id)){
    const on=t('مقفّل','Locked'), off=t('غير مقفّل','Unlocked');
    return [L.lock,block(item('check',service,t('الخدمة مفعّلة','Service enabled'),'preferences','ok'))+
      tabs(id,[['manage',t('الكل','All')],['locked',on],['unlocked',off]])+
      '<div class="mockSearch">'+icon('search')+find+'</div>'+
      block(...(id==='unlocked'?[]:[item('camera',studio,on,'','',toggle(true))]),...(id==='locked'?[]:[item('book',notes,off,'','',toggle())]))+
      go('preferences',icon('settings')+prefs,'action secondary')+subline(L.partial)];
  }
  if(id==='preferences')return [prefs,block(item('pin',t('طريقة الفتح','Unlock method'),pin,'auth'),
    item('fingerprint',t('القياسات الحيوية','Biometrics'),t('تتطلب المصادقة','Authentication required'),'auth'),
    item('check',service,t('الخدمة مفعّلة','Service enabled'),'external','ok'),item('key',recover,'','recovery'))+
    block(item('trash',disable,'','disable','high'))];
  if(id==='service')return [L.lock,intro('alert',t('الخدمة غير متاحة','Service unavailable'),t('اختيار التطبيقات وحده لا يضمن قفلها. راجع خدمة تسهيلات الاستخدام.','Selecting apps alone cannot ensure locking. Review the accessibility service.'))+go('external',t('فتح إعدادات الخدمة','Open service settings'))];
  if(id==='recovery'||id==='disable')return [id==='recovery'?recover:disable,
    intro(id==='recovery'?'key':'lock',t('تأكيد الهوية مطلوب','Authentication required'),id==='recovery'?t('استخدم طريقة الاسترداد التي أعددتها.','Use your configured recovery method.'):t('سيؤدي الإيقاف إلى إزالة حماية التطبيقات المحددة.','Disabling App Lock removes protection from selected apps.'))+
    go('external',id==='recovery'?t('استخدام رمز الاسترداد','Use recovery code'):t('التحقق من الهوية','Authenticate'))+go('back',t('إلغاء','Cancel'),'action secondary')];
}