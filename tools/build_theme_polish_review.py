"""Package representative host evidence without claiming postponed device acceptance."""
from pathlib import Path
import hashlib
import html
import json
import shutil
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "output/shared-theme-polish"


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    gates = {}
    for name, relative in [("host", "host/Focused.json"), ("release", "release/Release.json")]:
        gates[name] = json.loads((OUT / relative).read_text(encoding="utf-8"))
        if gates[name].get("ExitCode") != 0:
            raise SystemExit(f"Current {name} gate has not passed")
    if not (OUT / "release-privacy.txt").read_text(encoding="utf-8-sig").startswith("PASS:"):
        raise SystemExit("Current static privacy verification required")
    totals = dict(tests=0, failures=0, errors=0, skipped=0, suites=0)
    modules = [ROOT / "app", ROOT / "build-logic/convention"]
    for area in ("core", "feature"):
        modules.extend(p for p in (ROOT / area).iterdir() if p.is_dir())
    for module in modules:
        for task in ("testDebugUnitTest", "test"):
            for report in (module / "build/test-results" / task).glob("TEST-*.xml"):
                suite = ET.parse(report).getroot()
                totals["suites"] += 1
                for key in ("tests", "failures", "errors", "skipped"):
                    totals[key] += int(suite.get(key, 0))
    if totals["failures"] or totals["errors"]:
        raise SystemExit("Current test results include failures/errors")
    apk = OUT / "SecureX-rotation-theme-2026-10-24-debug.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/debug/app-debug.apk", apk)
    test_apk = OUT / "SecureX-rotation-theme-2026-10-24-androidTest.apk"
    shutil.copy2(ROOT / "app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk", test_apk)
    after = OUT / "after"
    after.mkdir(exist_ok=True)
    cases = [("app-lock-pin-error", "زر المسح — خطأ PIN"), ("home", "الرئيسية"),
             ("settings", "الإعدادات")]
    expanded = [("device-protection-expanded", "حماية الجهاز — فتح مؤكد"),
                ("permissions-camera-expanded", "وصول الكاميرا — فتح مؤكد")]
    rows, cards = [], []
    for mode in ("ar-dark", "en-dark", "ar-light", "en-light"):
        for key, label in cases:
            filename = f"{mode}-{key}.png"
            before = OUT / "before" / filename
            target = after / filename
            if not before.is_file():
                raise SystemExit(f"Missing baseline: {filename}")
            shutil.copy2(ROOT / "output/consumer-fidelity/native" / filename, target)
            rows.append(dict(mode=mode, screen=key, before_sha256=sha(before), after_sha256=sha(target)))
            cards.append(f'<article data-mode="{mode}"><h2>{html.escape(label)}</h2><div class="pair">'
                         f'<figure><figcaption>قبل</figcaption><a href="before/{filename}"><img src="before/{filename}" alt="قبل — {html.escape(label)}" loading="lazy"></a></figure>'
                         f'<figure><figcaption>بعد</figcaption><a href="after/{filename}"><img src="after/{filename}" alt="بعد — {html.escape(label)}" loading="lazy"></a></figure></div></article>')
        # Old dark expanded captures were actually collapsed. Show corrected current states
        # separately, never as a same-state before/after palette comparison.
        for key, label in expanded:
            filename = f"{mode}-{key}.png"
            target = after / filename
            shutil.copy2(ROOT / "output/consumer-fidelity/native" / filename, target)
            rows.append(dict(mode=mode, screen=key, after_sha256=sha(target),
                             scope="Current expanded state, semantics verified; not a before/after pair"))
            cards.append(f'<article data-mode="{mode}"><h2>{html.escape(label)}</h2><p>حالة حالية مفتوحة، أكدها اختبار دلالات الواجهة. لا تُقارن باللقطة الداكنة القديمة التي كانت مغلقة.</p><figure><a href="after/{filename}"><img src="after/{filename}" alt="{html.escape(label)}" loading="lazy"></a></figure></article>')
    render_gate = json.loads((OUT / "render-verification/Focused.json").read_text(encoding="utf-8"))
    if render_gate.get("ExitCode") != 0:
        raise SystemExit("Corrected expanded-state renders have not passed")
    gates["expanded_render_verification"] = render_gate
    summary = dict(gates=gates, host_tests=totals, screenshots=rows, paired_comparisons=12, current_expanded_states=8,
                   apk=dict(file=apk.name, sha256=sha(apk), bytes=apk.stat().st_size),
                   test_apk=dict(file=test_apk.name, sha256=sha(test_apk), bytes=test_apk.stat().st_size),
                   installed=False,
                   last_confirmed_installed_apk_sha256="1fd1104ef78af43eef3ea1ca0c18dc02644e6452dddaa7bdf99cfff1f5ac1779",
                   includes_rotation_repair=True, physical_acceptance="postponed by owner: phone unavailable",
                   biometric_sensor_after_native_cancel="not implemented; native BiometricPrompt lifetime unchanged",
                   scope="Representative synthetic host fixtures; not real scans, phone evidence or universal pixel parity")
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    page = '''<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX — مراجعة التباين والتدوير</title>
<style>body{margin:0;background:#f5f4ef;color:#262a2e;font:16px/1.7 'Segoe UI',sans-serif}main{max-width:1250px;margin:auto;padding:24px}h1{font-size:25px}h2{font-size:18px;margin:0 0 10px}p{max-width:950px}nav{display:flex;flex-wrap:wrap;gap:8px;position:sticky;top:0;background:#f5f4ef;padding:12px 0;z-index:1}button{font:inherit;padding:10px 18px;border:1px solid #dedfd7;border-radius:11px;background:white;color:#262a2e;cursor:pointer}button[aria-pressed=true]{background:#ffc629}.status,article{border:1px solid #dedfd7;border-radius:17px;background:#fffefa;padding:16px}.status{margin-bottom:16px}section{display:grid;grid-template-columns:repeat(auto-fit,minmax(360px,1fr));gap:18px}.pair{display:grid;grid-template-columns:1fr 1fr;gap:10px}figure{margin:0}img{display:block;width:100%;height:auto}a{color:#315c66}article[hidden]{display:none}@media(max-width:430px){main{padding:14px}section{grid-template-columns:1fr}}</style>
<main><h1>SecureX — مراجعة التباين والتدوير</h1><p>24 أكتوبر 2026 · اللون الافتراضي للأيقونات بقى تابعًا للثيم. ألوان الأزرار والأسطح المخصصة تحتفظ بتباينها؛ المقارنة بنفس أحجام وترتيب المكونات.</p><div class="status"><strong>TESTS اختبارًا على الكمبيوتر · البناء وLint والإصدار وفحص ثوابت الخصوصية نجحوا.</strong><br>النسخة تجمع إصلاح التدوير وتحسين الألوان. لم تُثبت على الموبايل؛ تجربة الجهاز مؤجلة بطلبك.<br><a href="APK">ملف التثبيت</a> · <a href="summary.json">الأدلة وحدودها</a> · <a href="../../docs/engineering/phase-9-default-icon-contrast.md">شرح الإصلاح</a></div><p>هذه صور تجريبية من مكونات Android على الكمبيوتر، وليست نتائج فحص لهاتفك. إصلاح التدوير لا يمنح فتحًا دون تحقق، وقراءة مستشعر البصمة بعد إلغاء نافذة Android لم تُضف.</p><nav aria-label="لغة ومظهر المقارنة"><button data-mode="ar-dark" aria-pressed="true">عربي · داكن</button><button data-mode="en-dark" aria-pressed="false">English · Dark</button><button data-mode="ar-light" aria-pressed="false">عربي · فاتح</button><button data-mode="en-light" aria-pressed="false">English · Light</button></nav><section>CARDS</section></main><script>function show(mode){document.querySelectorAll('article').forEach(x=>x.hidden=x.dataset.mode!==mode);document.querySelectorAll('button').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.mode===mode)))}document.querySelectorAll('button').forEach(x=>x.onclick=()=>show(x.dataset.mode));show('ar-dark')</script></html>'''
    page = page.replace("TESTS", str(totals["tests"])).replace("APK", apk.name).replace("CARDS", "\n".join(cards))
    (OUT / "index.html").write_text(page, encoding="utf-8")
    print(json.dumps(dict(review=str(OUT / "index.html"), host_tests=totals, paired_comparisons=12, current_expanded_states=8, apk=summary["apk"])))


if __name__ == "__main__":
    main()
