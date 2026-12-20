"""Package the owner-requested visual refinement against the frozen functional-audit baseline."""
from pathlib import Path
import hashlib
import html
import json
import shutil

from collect_verification import collect

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / "output/scan-usability-audit"
OUT = ROOT / "output/visual-scan-feedback"
SCENARIOS = {
    "home-retained": "الرئيسية · ملاحظة سابقة ما زالت مفتوحة",
    "home-areas": "بطاقات المجالات والخطوة التالية",
    "home-review": "ثلاث ملاحظات تحتاج مراجعة",
    "home-clear": "بدون ملاحظات في الفحوص المقيمة · تقييم جزئي",
    "home-not-checked": "قبل أول فحص",
    "home-progress": "مراحل الفحص أثناء العمل",
    "home-save-failed": "فشل الحفظ · النتيجة السابقة محفوظة",
    "network-progress": "الشبكة · مراحل القراءة والنتائج",
    "network-result": "الشبكة · النتيجة ونطاق التقييم",
}
MODES = {
    "ar-light": "عربي · فاتح", "ar-dark": "عربي · داكن",
    "en-light": "English · Light", "en-dark": "English · Dark",
    "ar-large-light": "عربي 160% · عرض 320 · فاتح",
    "ar-large-dark": "عربي 160% · عرض 320 · داكن",
}


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    gates = {}
    for name, relative in {"host": "host/Host.json", "final_copy_and_renders": "final/Focused.json", "release": "release/Release.json", "privacy": "release/privacy.json"}.items():
        gate = json.loads((OUT / relative).read_text(encoding="utf-8-sig"))
        if gate.get("ExitCode") != 0:
            raise SystemExit(f"Required {name} gate has not passed")
        gates[name] = gate
    evidence = collect(ROOT)
    evidence.pop("domain_coverage", None)
    if any(evidence["tests"][k] for k in ("failures", "errors", "skipped")) or any(r["errors"] for r in evidence["lint"]):
        raise SystemExit("Test or lint reports contain failures")
    baseline = json.loads((BASE / "summary.json").read_text(encoding="utf-8"))
    before = {Path(row["file"]).name: row for row in baseline["renders"]}
    captured = OUT / "native"
    captured.mkdir(exist_ok=True)
    old = OUT / "before"
    old.mkdir(exist_ok=True)
    cards, screenshots = [], []
    for mode in MODES:
        for case, label in SCENARIOS.items():
            name = f"{mode}-{case}.png"
            source = BASE / "native" / name
            if not source.is_file():
                raise SystemExit(f"Missing native render: {name}")
            target = captured / name
            shutil.copy2(source, target)
            row = dict(file=f"native/{name}", sha256=sha(target), mode=mode, scenario=case)
            previous = ""
            if name in before:
                original = BASE / before[name]["file"]
                if sha(original) != before[name]["sha256"]:
                    raise SystemExit("Frozen baseline has changed")
                shutil.copy2(original, old / name)
                row["before"] = f"before/{name}"
                previous = f'<details><summary>عرض النسخة السابقة لنفس الحالة</summary><img src="before/{name}" alt="النسخة السابقة" loading="lazy"></details>'
            screenshots.append(row)
            cards.append(f'<article data-mode="{mode}"><h2>{html.escape(label)}</h2><a href="native/{name}"><img src="native/{name}" alt="{html.escape(label)}" loading="lazy"></a>{previous}</article>')
    apk = OUT / "SecureX-visual-scans-2026-10-25-debug.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/debug/app-debug.apk", apk)
    test_apk = OUT / "SecureX-visual-scans-2026-10-25-test.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk", test_apk)
    deployment_path = OUT / "device-installation.json"
    deployment = json.loads(deployment_path.read_text(encoding="utf-8")) if deployment_path.is_file() else None
    installed = bool(deployment and deployment.get("installed") is True and deployment.get("installed_apk_sha256") == sha(apk))
    summary = dict(date="2026-10-25", gates=gates, host=evidence, screenshots=screenshots,
                   baseline="../scan-usability-audit/summary.json",
                   apk=dict(file=apk.name, sha256=sha(apk)), test_apk=dict(file=test_apk.name, sha256=sha(test_apk)),
                   installed=installed,
                   device_acceptance=deployment if installed else None,
                   physical_acceptance="Partial: targeted device tests passed; owner manual acceptance pending" if installed else "Not installed; device acceptance pending",
                   scope="Native component renders with synthetic states; not live scans, model evaluation or a usability study",
                   motion="Actual Compose progress and layout animations; these captures are still frames",
                   policy_storage_permissions="Unchanged from the functional-audit checkpoint")
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    buttons = "".join(f'<button data-mode="{m}" aria-pressed="{str(m == "ar-light").lower()}">{html.escape(label)}</button>' for m, label in MODES.items())
    page = '''<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX — الفحص المرئي وبطاقات الرئيسية</title>
<style>body{margin:0;background:#f5f4ef;color:#262a2e;font:16px/1.7 'Segoe UI',sans-serif}main{max-width:1280px;margin:auto;padding:24px}h1{font-size:26px}h2{font-size:18px}a{color:#315c66}nav{display:flex;flex-wrap:wrap;gap:8px;position:sticky;top:0;background:#f5f4ef;padding:12px 0;z-index:1}button{font:inherit;padding:10px 16px;background:white;color:#262a2e;border:1px solid #dedfd7;border-radius:11px;cursor:pointer}button[aria-pressed=true]{background:#ffc629}section{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:18px}article,.status{border:1px solid #dedfd7;border-radius:17px;background:#fffefa;padding:16px}img{display:block;width:100%;height:auto}details{margin-top:16px}summary{cursor:pointer}article[hidden]{display:none}@media(max-width:430px){main{padding:14px}section{grid-template-columns:1fr}}</style>
<main><h1>SecureX — حالة واضحة قبل الأرقام</h1><p>25 أكتوبر 2026 · التطبيق يعرض مراحل حقيقية للفحص، ثم حالة مفهومة وخطوة للمراجعة. انتهاء القراءة لا يعني أن الفحص اجتاز كل جوانب الأمان.</p>
<div class="status"><strong>COUNT اختبارًا ناجحًا على الكمبيوتر · البناء وLint والإصدار وفحص ثوابت الخصوصية اجتازوا التحقق.</strong><p>الصور من مكونات Android ببيانات تجريبية؛ الحركة مطبقة في التطبيق والصور تعرض حالات ثابتة. لم تُثبت النسخة على الموبايل. لا توجد دراسة استخدام أو درجة دقة كشف في هذه الجولة.</p><a href="APK">نسخة Android الجديدة</a> · <a href="summary.json">الأدلة والحدود</a> · <a href="../../docs/engineering/phase-9-visual-scan-feedback.md">شرح التغيير</a> · <a href="../scan-usability-audit/index.html">المراجعة الوظيفية السابقة</a></div>
<ul><li>الجهاز والاتصال والتطبيقات: رمز لكل مرحلة وحالة قراءة مرتبطة بالفحص الفعلي.</li><li>ملاحظات تحتاج مراجعة، أو لا ملاحظات في النطاق المقيم، أو لم يُقيّم بعد — مع تمييز التقييم الجزئي.</li><li>بطاقات أقصر برموز أكبر وعدّاد للملاحظات؛ حالة الهاتف تأتي قبل أدوات فحص المحتوى.</li><li>الأرقام متاحة في «ما الذي تم تقييمه؟» وتوضح أنها أعداد تغطية وليست عدد الفحوص الناجحة.</li></ul>
<p>سياسة التقييم والحفظ والأذونات لم تتغير. الشبكة فحص سلبي لحالة Android، وفحص المحتوى بقواعد محلية محدودة مع بقاء النماذج غير مفعلة. الاختبارات على الهاتف والكاميرا وTalkBack ما زالت مؤجلة.</p><nav aria-label="لغة وحجم ومظهر المعاينة">BUTTONS</nav><section>CARDS</section></main>
<script>function show(mode){document.querySelectorAll('article').forEach(x=>x.hidden=x.dataset.mode!==mode);document.querySelectorAll('button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.mode===mode)))}document.querySelectorAll('button').forEach(x=>x.onclick=()=>show(x.dataset.mode));show('ar-light')</script></html>'''
    if installed:
        page = page.replace(
            "لم تُثبت النسخة على الموبايل.",
            "اتثبتت هذه النسخة على الموبايل؛ نجح اختبارا التدوير ومستودع القفل المعزول، والخدمة متصلة دون تغيير الإذن. "
            '<a href="../../docs/testing/2026-10-27-device-acceptance.md">تقرير اختبار 27 أكتوبر</a>. '
            "تجربة التطبيقات المقفولة والبصمة والفحص الفعلي بانتظار تأكيد المالك."
        )
    page = page.replace("COUNT", str(evidence["tests"]["tests"])).replace("APK", apk.name).replace("BUTTONS", buttons).replace("CARDS", "\n".join(cards))
    (OUT / "index.html").write_text(page, encoding="utf-8")
    print(json.dumps(dict(review=str(OUT / "index.html"), tests=evidence["tests"], screenshots=len(screenshots), apk_sha256=sha(apk))))


if __name__ == "__main__":
    main()
