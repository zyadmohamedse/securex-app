"""Package verified scan audit evidence; synthetic host renders are not live device results."""
from pathlib import Path
import hashlib
import html
import json
import shutil

from collect_verification import collect

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "output/scan-usability-audit"
SCENARIOS = {
    "home-retained": "الرئيسية · نتيجة محفوظة وملاحظة سابقة",
    "home-areas": "الرئيسية · بطاقات المجالات ووقت رصد الملاحظة",
    "home-progress": "الرئيسية · تقدم الفحص الفعلي",
    "home-save-failed": "الرئيسية · فشل الحفظ مع إبقاء النتيجة السابقة",
    "network-progress": "الشبكة · قراءة الفحوص داخل الصفحة",
}


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    gates = {}
    for name, relative in {
        "host": "final-host/Host.json",
        "release": "release/Release.json",
        "privacy": "release/privacy.json",
    }.items():
        gate = json.loads((OUT / relative).read_text(encoding="utf-8-sig"))
        if gate.get("ExitCode") != 0:
            raise SystemExit(f"Required {name} gate has not passed")
        gates[name] = gate
    evidence = collect(ROOT)
    if any(evidence["tests"][key] for key in ("failures", "errors", "skipped")):
        raise SystemExit("Test reports contain failures/errors/skips")
    if any(row["errors"] for row in evidence["lint"]):
        raise SystemExit("Lint reports contain errors")
    # No stale coverage percentage: this batch does not run the coverage report task.
    evidence.pop("domain_coverage", None)
    cards, renders = [], []
    captured = OUT / "captured"
    captured.mkdir(exist_ok=True)
    for mode in ("ar-light", "ar-dark", "en-light", "en-dark"):
        for scenario, label in SCENARIOS.items():
            path = OUT / "native" / f"{mode}-{scenario}.png"
            if not path.is_file():
                raise SystemExit(f"Missing render: {path.name}")
            target = captured / path.name
            shutil.copy2(path, target)
            path = target
            relative = path.relative_to(OUT).as_posix()
            renders.append(dict(file=relative, sha256=sha(path)))
            cards.append(
                f'<article data-mode="{mode}"><h2>{html.escape(label)}</h2>'
                f'<a href="{relative}"><img src="{relative}" alt="{html.escape(label)}" '
                'loading="lazy"></a></article>'
            )
    apk = OUT / "SecureX-scan-feedback-2026-10-25-debug.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/debug/app-debug.apk", apk)
    test_apk = OUT / "SecureX-scan-feedback-2026-10-25-test.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk", test_apk)
    summary = dict(
        date="2026-10-25", gates=gates, host=evidence, renders=renders,
        apk=dict(file=apk.name, sha256=sha(apk), bytes=apk.stat().st_size),
        test_apk=dict(file=test_apk.name, sha256=sha(test_apk)),
        installed=False,
        physical_acceptance="Postponed by owner: phone unavailable",
        scope="Actual native components with synthetic fixtures and host regression tests",
        limits=[
            "No model accuracy or real-world threat-detection evaluation",
            "Production URL/SMS models unavailable; local rules remain explicitly limited",
            "Passive default-network posture only; no probes, traffic or router-trust verification",
            "No participant usability study or universal pixel-parity/device claim",
            "Real camera, OEM behavior, TalkBack and full device configuration matrix pending",
        ],
    )
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    count = evidence["tests"]["tests"]
    page = '''<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1"><title>SecureX — مراجعة الفحص والنتائج</title>
<style>body{margin:0;background:#f5f4ef;color:#262a2e;font:16px/1.7 'Segoe UI',sans-serif}main{max-width:1280px;margin:auto;padding:24px}h1{font-size:26px}h2{font-size:18px}p{max-width:1000px}a{color:#315c66}nav{display:flex;gap:8px;flex-wrap:wrap;padding:12px 0;position:sticky;top:0;background:#f5f4ef;z-index:1}button{font:inherit;background:white;color:#262a2e;border:1px solid #dedfd7;border-radius:11px;padding:10px 16px;cursor:pointer}button[aria-pressed=true]{background:#ffc629}section{display:grid;grid-template-columns:repeat(auto-fit,minmax(300px,1fr));gap:18px}article,.status{padding:16px;border:1px solid #dedfd7;border-radius:17px;background:#fffefa}img{display:block;width:100%;height:auto}article[hidden]{display:none}.status{margin:16px 0}@media(max-width:430px){main{padding:14px}section{grid-template-columns:1fr}}</style>
<main><h1>SecureX — مراجعة الفحص والنتائج والرئيسية</h1><p>25 أكتوبر 2026 · إصلاح دورة الفحص والنتيجة والحفظ، مع الحفاظ على حدود كل أداة.</p>
<div class="status"><strong>COUNT اختبارًا على الكمبيوتر · البناء وLint وتنسيق الكود والإصدار وفحص ثوابت الخصوصية نجحوا.</strong><p>هذه معاينات من مكونات Android ببيانات تجريبية، وليست نتائج فحص لهاتفك. النسخة لم تُثبت؛ اختبار الموبايل مؤجل بطلبك.</p><a href="APK">نسخة Android للمراجعة</a> · <a href="summary.json">الأدلة وحدود التحقق</a> · <a href="../../docs/engineering/phase-9-scan-usability-audit.md">تفاصيل الإصلاح</a></div>
<ul><li>ملاحظات الوصول الخاص تظهر ضمن بطاقة التطبيقات؛ الملاحظات السابقة تظل ظاهرة حتى يؤكد فحص جديد حلها.</li><li>التقدم مشترك بين التبويبات؛ الطلبات المتزامنة تشترك في فحص واحد. القراءات الجارية أولية حتى نجاح الحفظ.</li><li>فحص التطبيقات مؤقت؛ زر مستقل يحدّث نظرة الهاتف المحفوظة. فشل الحفظ لا يستبدل النتيجة السابقة.</li><li>تعديل الرابط أو الرسالة يلغي النتيجة القديمة. فحوص المحتوى مستقلة عن أمان الجهاز.</li></ul>
<p>فحص الشبكة يقرأ حالة الاتصال الافتراضي من Android دون إرسال طلبات. فحص الروابط والرسائل يستخدم قواعد محلية محدودة؛ النماذج غير مفعلة. لا توجد نتيجة أمان شامل أو قياس دقة كشف أو دراسة استخدام بشرية في هذه الجولة.</p>
<nav aria-label="لغة ومظهر المعاينة"><button data-mode="ar-light" aria-pressed="true">عربي · فاتح</button><button data-mode="ar-dark" aria-pressed="false">عربي · داكن</button><button data-mode="en-light" aria-pressed="false">English · Light</button><button data-mode="en-dark" aria-pressed="false">English · Dark</button></nav><section>CARDS</section></main>
<script>function show(mode){document.querySelectorAll('article').forEach(x=>x.hidden=x.dataset.mode!==mode);document.querySelectorAll('button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.mode===mode)))}document.querySelectorAll('button').forEach(x=>x.onclick=()=>show(x.dataset.mode));show('ar-light')</script></html>'''
    page = page.replace("COUNT", str(count)).replace("APK", apk.name).replace("CARDS", "\n".join(cards))
    (OUT / "index.html").write_text(page, encoding="utf-8")
    print(json.dumps(dict(review=str(OUT / "index.html"), tests=evidence["tests"], renders=len(renders), apk_sha256=sha(apk))))


if __name__ == "__main__":
    main()
