# 4A.2 · State and disclosure register

[Primary copy](copy.md) covers the 49 task families. Use these variants when the observed state changes. Each row names the trigger, visible outcome and action or limit. Slashes separate lines of copy. Braces mark real substitutions. Do not add explanatory UI where the control already states the action. Never substitute a candidate if a configured provider, scope or consequence differs. Keep approved legal and sensitive disclosures intact pending review.

## Home, Device and verification

| State | العربية | English |
|---|---|---|
| Loading | جارٍ تحميل آخر فحص… | Loading last check… |
| First visit | افحص إعدادات الهاتف وأذونات التطبيقات الظاهرة والاتصال الحالي / بدء الفحص | Check phone settings, visible apps’ access and the current connection / Start check |
| Read failure | تعذّر تحميل آخر فحص / إعادة المحاولة | Couldn’t load the last check / Retry |
| Running | نفحص إعدادات الهاتف… / نفحص الاتصال… / نراجع وصول التطبيقات… / نحفظ النتيجة… | Checking phone settings… / Checking connection… / Reviewing app access… / Saving result… |
| Previous while running | الفحص السابق · {وقت} | Previous check · {time} |
| Write failed | تعذّر حفظ الفحص / إعادة المحاولة | Couldn’t save this check / Retry |
| Write failed with baseline | تظهر نتيجة الفحص السابق · {وقت} | Showing previous result · {time} |
| Lock off | كان قفل الشاشة غير مفعّل / يمكن لمن يحمل الهاتف فتحه / مراجعة القفل | Screen lock was off / Someone holding the phone could open it / Review lock |
| Open Wi-Fi | لم يكن الاتصال مشفّرًا / اختر اتصالًا موثوقًا قبل إدخال بيانات حساسة | Connection was unencrypted / Use a trusted connection before entering sensitive information |
| Multiple | {عدد} للمراجعة / كل النتائج | {count} to review / All results |
| Unknown decision checks | تعذّر التحقق من {أسماء الفحوصات} / عرض السبب | Couldn’t verify {check names} / See why |
| No assessed outcomes | لم نتمكن من تقييم أي فحص / عرض الأسباب | No checks could be assessed / See reasons |
| No priority action | لا يلزم إجراء للفحوصات المكتملة | No action needed for completed checks |
| Context unavailable | بعض المعلومات غير متاحة / عرض التفاصيل | Some information unavailable / View details |
| Retained concern | تعذّر التحقق من القفل / كان غير مفعّل عند {وقت} | Couldn’t verify the lock / Last seen off at {time} |
| Optional and help | مراجعة اختيارية / هل ما زلت تحتاج إلى تصحيح أخطاء USB؟ / قد يلزم تسجيل الدخول إلى الشبكة | Optional review / Still need USB debugging? / Network sign-in may be required |
| Android return | هل غيّرت الإعداد؟ / إعادة الفحص للتأكد | Changed the setting? / Check again to confirm |
| Missing shortcut | تعذّر فتح الإعدادات / عرض الخطوات اليدوية | Couldn’t open settings / Show manual steps |
| Other run or lost target | انتظر انتهاء الفحص ثم أعد التحقق | Wait for this check to finish, then verify again |
| Verified / same | تأكّدنا من تفعيل القفل / لا يزال القفل غير مفعّل | Screen lock confirmed on / Screen lock is still off |
| New connection | عند الفحص التالي · {الحالة} | At the next check · {observation} |
| Scope empty | لا توجد نتائج تتطلب إجراءً في هذا القسم / عرض الكل | No actions in this section / Show all |
| No changes / legacy | لم تُسجَّل تغييرات بعد / استُخدمت قواعد فحص سابقة | No changes recorded yet / Earlier check rules applied |
| Cancellation | إلغاء / الفحص السابق · {وقت} | Cancel / Previous check · {time} |

Use only real stages, in reported order. Cancellation with no baseline returns to first use. Every saved result carries date and time. Earlier issues keep the original observation time. Never replace unresolved evidence with a new pass. Group the six decision-gap names compactly when missing, preserving each distinct label.

| Check group | العربية | English |
|---|---|---|
| Decision | قفل الشاشة، تشفير Wi-Fi، تصحيح أخطاء USB، خيارات المطوّر، تسجيل الدخول للشبكة، اتصال الإنترنت | Screen lock, Wi-Fi encryption, USB debugging, developer options, network sign-in, internet access |
| Device context | إصدار أندرويد، عمر تصحيح الأمان | Android version, security patch age |
| Network context | اتصال VPN، DNS الخاص، الخادم الوكيل | VPN connection, Private DNS, proxy |
| App context | الأذونات الممنوحة، إمكانات الوصول الخاص أو الوصول المُبلّغ عنه، مصدر التثبيت | Granted permissions, special capabilities or reported access, installation source |

## Controls, errors and empty states

| Trigger | العربية | English |
|---|---|---|
| Inspector states | لا تطبيقات ظاهرة / لا نتائج للبحث / لم يُرصد وصول خاص / تعذّر تحميل التطبيقات | No visible apps / No search results / No special access observed / Couldn’t load apps |
| Permission | مطلوب فقط / مسموح / لم يتم التحقق / قد تتوقف بعض الميزات عند إلغاء الإذن | Requested only / Allowed / Unverified / Revoking access may affect features |
| Source | مصدر التثبيت المُبلّغ عنه / لا يثبت موثوقية التطبيق | Reported installation source / Does not establish app trust |
| Lock consent | يستخدم القفل خدمة تسهيل الاستخدام لمعرفة التطبيق المفتوح. قد تظهر الإشعارات ويتوقف القفل عند تعطيل الخدمة أو إزالة التطبيق. | App Lock uses accessibility access to identify the open app. Notifications may remain visible. Disabling the service or removing the app stops protection. |
| Lock service | الخدمة متصلة / الخدمة غير متصلة / فتح إعدادات تسهيل الاستخدام | Service connected / Service disconnected / Open accessibility settings |
| Create and confirm | أنشئ نمطًا من 4 نقاط على الأقل / أكّد الرمز / أكّد النمط / استخدام رمز PIN | Connect at least 4 dots / Confirm PIN / Confirm pattern / Use PIN |
| Mismatch and wait | الإدخالان مختلفان / الرمز غير صحيح / النمط غير صحيح / انتظر {المدة} | Entries don’t match / Incorrect PIN / Incorrect pattern / Wait {duration} |
| Authentication | افتح التطبيق / استخدام بصمة أو وجه / تعذّر التحقق / استخدم طريقة القفل | Unlock app / Use biometrics / Couldn’t authenticate / Use unlock method |
| Recovery | يظهر الرمز مرة واحدة. يمكن لمن يملكه إزالة القفل / رمز الاسترداد غير صحيح | The code appears once. Anyone with it can remove the lock / Incorrect recovery code |
| Reset or disable | سيُحذف رمز القفل واختيارات التطبيقات / إبقاء القفل / تعطيل القفل وحذف بياناته | Lock credentials and app choices will be deleted / Keep enabled / Disable and delete lock data |
| Storage failure | تعذّر حفظ التغييرات / إعادة المحاولة | Couldn’t save changes / Retry |
| No live details | تفاصيل الاتصال غير متاحة | Connection details unavailable |
| Offline or sign-in | لا يوجد اتصال / تسجيل الدخول إلى الشبكة / إعدادات الشبكة | No connection / Sign in to network / Network settings |
| Gateway / HTTPS consent | اختبار خدمات الموجّه الحالي / اختبار اتصال HTTPS مع {المضيف} / الاكتفاء بالفحص الأساسي | Test the current router’s services / Test HTTPS with {host} / Use basic checks only |
| HTTPS failure | تعذّر التحقق من الشهادة / تحقّق من التاريخ أو غيّر الاتصال | Couldn’t verify the certificate / Check the date or change connection |
| VPN request | يستخدم الحظر اتصال VPN محليًا وقد يستبدل اتصال VPN الحالي / متابعة / إلغاء | Blocking uses a local VPN and may replace the current VPN / Continue / Cancel |
| VPN status | القواعد محفوظة والحظر متوقف / جارٍ التشغيل… / الحظر نشط / جارٍ التحديث… / جارٍ الإيقاف… / إيقاف الحظر | Rules saved, blocking off / Starting… / Blocking active / Updating… / Stopping… / Stop blocking |
| Denied or failed | لم يُمنح إذن VPN / تعذّر تشغيل الحظر / إعادة المحاولة | VPN permission denied / Couldn’t start blocking / Retry |
| Mode and conflict | حظر المحدد / السماح للمحدد فقط / احفظ التغييرات أو تراجع عنها أولًا | Block selected / Allow selected only / Save or undo edits first |
| Usage | السرعة الآن / الاستهلاك خلال {المدة} / يلزم إذن الوصول إلى بيانات الاستخدام | Current rate / Usage over {period} / Usage access required |
| Discovery | ابحث فقط في شبكة تملكها أو لديك إذن بفحصها / قد لا تظهر بعض الأجهزة | Search only a network you own or have permission to inspect / Some devices may be hidden |
| Speed | يتلقى {المضيف} عنوان IP العام وبيانات الاتصال. ينقل الاختبار حتى 32 MiB. | {host} receives your public IP and connection metadata. The test transfers up to 32 MiB. |
| Public IP | يتلقى {المضيف} عنوان IP العام لعرض عنوان الاتصال والشبكة والبلد التقريبي | {host} receives your public IP to show the outgoing address, network and approximate country |
| Unavailable / DNS | عنوان IP العام غير متاح / عناوين الجهاز / تعذّر إكمال اختبار DNS / نسخ | Public IP unavailable / Device addresses / DNS test couldn’t finish / Copy |
| DNS prompt | هل تريد إجراء استعلام واحد؟ قد يتلقى محلّل النظام اسم المضيف وبيانات الاتصال. النتيجة تخص الاتصال الحالي فقط. | Run one lookup? The system resolver may receive the hostname and connection metadata. The result applies to this connection only. |
| HTTPS for this session | يتلقى connectivitycheck.gstatic.com التابع لـGoogle عنوان IP العام وبيانات الاتصال. لا تُرفع المدخلات أو النتائج. لهذا الاستخدام فقط. | Google’s connectivitycheck.gstatic.com receives your public IP and connection metadata. No inputs or results are uploaded. This session only. |
| Router for this session | هل تملك الشبكة أو لديك إذن بفحصها؟ قد يسجّل الموجّه الاتصالات. لن تُغيَّر إعداداته. | Do you own this network or have permission to test it? The gateway may log connections. Settings stay unchanged. |
| URL request, configured pilot only | عند الفحص، يُرسل الرابط كاملًا بما فيه معلمات الاستعلام إلى SecureX وGoogle. | Checking sends the full link, including query parameters, to SecureX and Google. |
| Input error | الحافظة فارغة / الرابط غير صالح / نوع الرابط غير مدعوم / الرابط طويل جدًا / تعذّر قراءة العنصر المُشارَك | Clipboard empty / Invalid link / Unsupported link type / Link too long / Couldn’t read shared item |
| Empty or failed | أدخل رابطًا / تعذّر إكمال الفحص / لم تُحفظ النتيجة في السجل | Enter a link / Couldn’t finish the check / Result not saved in history |
| Message limits | أدخل نصًا عاديًا حتى 6000 حرف / تعذّر فحص بعض الروابط / تعذّر إكمال تحليل الرسالة | Enter plain text up to 6,000 characters / Some links weren’t checked / Message analysis incomplete |
| Link outcome | جارٍ فحص الرابط… / لم يظهر خطر ملحوظ في الفحوصات المكتملة / النتيجة غير حاسمة / تعذّر الفحص عبر الإنترنت / استُنفدت الحصة | Checking link… / No significant risk found in completed checks / Inconclusive result / Online check unavailable / Quota reached |
| QR | السماح باستخدام الكاميرا / تعذّر تشغيل الكاميرا / الرمز لا يحتوي على رابط ويب / مسح رمز آخر | Allow camera / Camera unavailable / This code has no web link / Scan another code |
| Message | جارٍ فحص الرسالة… / تطلب الرسالة تصرّفًا عاجلًا / لم نتحقق من هوية المرسل / افتح التطبيق الرسمي للتحقق | Reviewing message… / This message urges immediate action / Sender unverified / Check in the official app |
| Extracted link | يُنقل الرابط وحده إلى شاشة الفحص. لن يُرسل قبل اختيار الفحص. | Only the link moves to the checker. It won’t be submitted until you choose to check it. |
| File | مقارنة الملف… / لم يُعثر على تطابق معروف، وقد تفوتنا ملفات ضارة جديدة / لم يتم التحقق من الناشر / تعذّرت قراءة الملف | Comparing file… / No known match. New threats may be missed / Publisher unverified / Couldn’t read file |
| Preferences | جارٍ الحفظ… / تعذّر تحميل الإعدادات / لم تتغيّر اللغة / المظهر السابق ما زال مستخدمًا | Saving… / Couldn’t load settings / Language unchanged / Previous appearance still in use |
| History | حفظ الروابط متوقف / لا توجد روابط محفوظة بعد / الحفظ متوقف وتبقى السجلات السابقة / تعذّر تحميل السجل | Link history is off / No saved links yet / Saving is off. Earlier entries remain / Couldn’t load history |
| Link deletion | حذف سجل الروابط؟ / تبقى فحوصات الهاتف وخيار الحفظ / حذف السجل | Delete link history? / Phone checks and your history preference stay / Delete history |
| Health deletion | حذف آخر فحص للهاتف والتغييرات المسجلة؟ / يبقى سجل الروابط وخيار حفظه / حذف بيانات الفحص | Delete the last phone check and recorded changes? / Link history and its preference stay / Delete check data |
| Cancel or error | إلغاء / تعذّر الحذف / إعادة المحاولة | Cancel / Couldn’t delete / Retry |

## Spoken labels and counts

- Merge one subject, state and action per interactive row. Example “قفل الشاشة، غير مفعّل عند آخر فحص، مراجعة” / “Screen lock, off at last check, review”. Let Android supply role, disabled, selected and checked states. Decorative illustrations stay silent. Use “رجوع” / “Back” and “نسخ اسم المضيف” / “Copy hostname” for icon-only controls.
- A rule switch describes its mode and proposed action. “حظر {التطبيق}، تغيير غير محفوظ” / “Block {app}, unsaved change”. Announce a saved service change separately. Expansion uses “عرض التفاصيل” / “Show details” and “إخفاء التفاصيل” / “Hide details”. Charts read series, value, period and units.
- Android plurals for unanswered checks use zero “لا فحوصات معلّقة”, one “فحص واحد بلا نتيجة”, two “فحصان بلا نتيجة”, few “{n} فحوصات بلا نتيجة”, many “{n} فحصًا بلا نتيجة”, other “{n} فحص بلا نتيجة”. English one “1 unanswered check”, other “{n} unanswered checks”. Test 0, 1, 2, 3, 11, 100 and 102. Do not turn context-only gaps into action counts.
- Read LTR hosts, dates and Latin digits in isolation. Keep full accessible input available. No spoken secrets in a confirmation or a repeated stream of progress announcements. Arabic phrasing remains subject to owner review.


**Disclosure boundary.** Short labels in this table supplement the existing approved explanations. Preserve the precise gateway test scope, per-session consent and local-only alternative. For VPN activation retain the full mode-specific consequences including which apps lose connectivity, notifications, saved rules, reboot, competing VPNs, shared identities and Android restrictions where applicable. Never replace these with the one-line prompt. For a combined app summary use the combined description. Only a separate positive observation supports “enabled” in the inspector.
