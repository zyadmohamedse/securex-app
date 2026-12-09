/* Supplemental Device reference states built with the November board components. */
const deviceTools = section('أدوات الجهاز') +
  group(row('apps', 'أذونات التطبيقات', 'الكاميرا والميكروفون والموقع'),
    row('lock', 'قفل التطبيقات', 'اختيار التطبيقات وطريقة الفتح'),
    row('badge', 'حماية إضافية', 'تحديث النظام وقفل الشاشة'),
    row('list', 'الملاحظات والتغيّرات'), row('book', 'دليل الأمان'));

page('device-before-check', 'الجهاز', scanEntry() +
  group(row('clock', 'لم يُفحص بعد', 'إعدادات الجهاز والتطبيقات الظاهرة والشبكة الافتراضية.', '')) +
  deviceTools, 'device_phone');

page('device-reading-settings', 'فحص الهاتف', assessment(0));
page('device-reading-apps', 'فحص الهاتف', assessment(2));

page('permissions-before-check', 'أذونات التطبيقات',
  group(row('list', 'تصفّح حسب الإذن'), row('eye', 'صلاحيات خاصة')) +
  buttons(button('فحص التطبيقات الظاهرة', 'scan', 'outline')), 'device_phone');

page('grant-app-lock', 'السماح بقفل التطبيقات',
  identity('قفل التطبيقات', 'lock', 'بانتظار إذن من Android') +
  headingCopy('لماذا يحتاج القفل إلى إذن؟',
    'يستخدم SecureX اسم التطبيق المفتوح لعرض القفل عند فتح تطبيق اخترته.') +
  section('داخل إعدادات Android') +
  steps(['افتح «تسهيل الاستخدام».', 'اختر SecureX ضمن التطبيقات المثبّتة.', 'راجع الإذن وفعّل الخدمة إذا وافقت.']) +
  buttons(button('فتح إعدادات Android لمنح الإذن', 'external', 'solid')));

const unlockActions = buttons(button('استخدام البصمة', 'fingerprint', 'outline'),
  button('نسيت الرمز أو النمط؟', '', 'outline'));
const emptyGrid = pattern().replace(/<path[^>]*>/, '');
const patternClear = button('مسح', '', 'text');
const unlockFeedback = message => '<p class="unlock-feedback">' + icon('alert','mini') + message + '</p>';
const protectedApp = '<p class="muted protected-app" dir="ltr">Facebook</p>';
function unlockPattern(grid, message = '') {
  return protectedApp + result('lock', 'ارسم نمط الفتح', 'قفل تطبيقات SecureX') +
    (message ? unlockFeedback(message) : '') + grid + patternClear + unlockActions;
}
page('pattern-unlock', 'فتح قفل التطبيقات', unlockPattern(pattern()));
page('pattern-wrong', 'فتح قفل التطبيقات', unlockPattern(emptyGrid, 'النمط غير صحيح. حاول مرة أخرى.'));
page('pattern-empty', 'فتح قفل التطبيقات', unlockPattern(emptyGrid, 'ارسم النمط للمتابعة.'));
page('pin-wrong', 'فتح قفل التطبيقات',
  protectedApp + result('lock', 'أدخل رمز PIN', 'قفل تطبيقات SecureX') +
  unlockFeedback('رمز PIN غير صحيح. حاول مرة أخرى.') +
  digits(0) + keypad() + unlockActions);

const deviceAddendum = [
  'device-before-check', 'device-reading-settings', 'device-reading-apps',
  'permissions-before-check', 'grant-app-lock', 'pattern-unlock',
  'pattern-wrong', 'pattern-empty', 'pin-wrong'
];

function renderDeviceAddendum(name, dark) {
  document.body.innerHTML = phone(name, dark);
  const panel = document.querySelector('.phone');
  const header = panel.querySelector('header');
  const headerIcon = header.querySelector('.header-icon');
  if (name === 'device-before-check') {
    headerIcon.replaceWith(panel.querySelector('main h1'));
  } else {
    header.querySelector('.word').remove();
    headerIcon.innerHTML = icon('back');
  }
  panel.querySelector('nav')?.insertAdjacentHTML('beforeend',
    '<div><i>' + icon('settings') + '</i>الإعدادات</div>');
  if (name.startsWith('pattern-') || name === 'pin-wrong') panel.classList.remove('revised');
}
