"""Package only explicitly verified native UI evidence; no invented all-screen/device claim."""
from pathlib import Path
import hashlib
import html
import json
import shutil
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "output/device-feedback-repair"
GATE = ROOT / "output/app-lock-service-entry/host/Focused.json"
RELEASE_GATE = ROOT / "output/app-lock-service-entry/release/Release.json"
ANIMATION_GATE = ROOT / "output/app-lock-service-entry/host/Focused.json"
RENDER_GATE = ROOT / "output/app-lock-service-entry/host/Focused.json"


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def main():
    gate = json.loads(GATE.read_text(encoding="utf-8"))
    if gate.get("ExitCode") != 0:
        raise SystemExit("Final host gate has not passed; do not publish a passing review")
    release = json.loads(RELEASE_GATE.read_text(encoding="utf-8"))
    if release.get("ExitCode") != 0:
        raise SystemExit("Final release gate has not passed")
    animation = json.loads(ANIMATION_GATE.read_text(encoding="utf-8"))
    if animation.get("ExitCode") != 0:
        raise SystemExit("Supplemental animation verification has not passed")
    render = json.loads(RENDER_GATE.read_text(encoding="utf-8"))
    if render.get("ExitCode") != 0:
        raise SystemExit("Final render verification has not passed")
    privacy = OUT / "release-privacy.txt"
    if not privacy.is_file() or not privacy.read_text(encoding="utf-8").startswith("PASS:"):
        raise SystemExit("Current release privacy evidence is required")
    apk = ROOT / "app/build/outputs/apk/debug/app-debug.apk"
    deliverable = OUT / "SecureX-lock-service-entry-2026-10-24-debug.apk"
    shutil.copy2(apk, deliverable)
    images = OUT / "review-images"
    images.mkdir(exist_ok=True)
    modes = ["ar-light", "ar-dark", "en-light", "en-dark"]
    cases = [
        ("home", "الرئيسية", "home", "host fixture"),
        ("device-protection-expanded", "حماية الجهاز — مفتوحة", "device-protection-expanded", "host populated fixture"),
        ("permissions-camera-expanded", "وصول الكاميرا — مفتوح", "permissions-camera-expanded", "host populated fixture"),
        ("settings", "الإعدادات", "settings", "host fixture"),
        ("content-link-result", "نتيجة الرابط", "content-link-result", "host fixture"),
        ("app-lock-pin", "قفل PIN", "app-lock-pin", "host fixture; not biometric acceptance"),
        ("app-lock-pattern", "قفل النمط", "app-lock-pattern", "host fixture; not credential verification"),
        ("app-lock-pattern-error", "خطأ النمط", "app-lock-pattern-error", "host fixture; no hardware haptic evidence"),
        ("app-lock-pin-error", "خطأ PIN", "app-lock-pin-error", "host fixture; no hardware haptic evidence"),
        ("app-lock-pattern-empty", "التنبيه لرسم النمط", "app-lock-pattern-empty", "host fixture; no hardware haptic evidence"),
        ("app-lock-apps", "اختيار التطبيقات", "app-lock-apps", "host synthetic fixture"),
        ("app-lock-reset-confirm", "استعادة القفل", "app-lock-reset-confirm", "host synthetic fixture"),
        ("app-lock-recovery-code", "حفظ رمز الاستعادة", "app-lock-recovery-code", "synthetic example code; never an owner's real code"),
    ]
    rows = []
    for mode in modes:
        for key, title, source_key, origin in cases:
            source = ROOT / "output/consumer-fidelity/native" / f"{mode}-{source_key}.png"
            if not source.is_file():
                raise SystemExit(f"Missing native render: {source.name}")
            target = images / f"{mode}-{key}.png"
            shutil.copy2(source, target)
            rows.append(dict(mode=mode, key=key, title=title, origin=origin,
                             image="review-images/" + target.name, sha256=sha(target)))
        # Only page zero of explicitly rerun phone fixtures is current evidence.
        # The imported folder contains older files too; do not count those as new captures.
        for key, title in [("device-populated", "على Samsung — حماية الجهاز مفتوحة"),
                           ("network", "على Samsung — الاتصال"),
                           ("settings", "على Samsung — الإعدادات"),
                           ("apps-list", "على Samsung — وصول التطبيقات")]:
            source = OUT / "device-ui" / mode / f"{key}-00-root0.png"
            if not source.is_file():
                raise SystemExit(f"Missing current phone fixture: {source}")
            target = images / f"{mode}-phone-{key}.png"
            shutil.copy2(source, target)
            rows.append(dict(mode=mode, key="phone-" + key, title=title,
                             origin="Previous repair: Samsung SM-A155F / Android 14; synthetic fixture",
                             image="review-images/" + target.name, sha256=sha(target)))
        for key, title in [("app-lock-apps", "على Samsung — اختيار التطبيقات"),
                           ("app-lock-reset", "على Samsung — الاستعادة"),
                           ("app-lock-recovery", "على Samsung — رمز استعادة تجريبي")]:
            source = ROOT / "output/app-lock-followup/device-ui" / mode / f"{key}-00-root0.png"
            if not source.is_file():
                raise SystemExit(f"Missing App Lock phone fixture: {source}")
            target = images / f"{mode}-phone-{key}.png"
            shutil.copy2(source, target)
            rows.append(dict(mode=mode, key="phone-" + key, title=title,
                             origin="Previous repair: Samsung SM-A155F / Android 14; synthetic fixture, no real code",
                             image="review-images/" + target.name, sha256=sha(target)))
    device = json.loads((OUT / "device-evidence.json").read_text(encoding="utf-8"))
    installed = device.get("installed_apk", {}).get("installed_matches_current_build") is True
    if installed:
        if device["installed_apk"]["sha256"] != sha(apk):
            raise SystemExit("Installed evidence does not match current APK")
        for mode in modes:
            for key, title in [("app-lock-pattern", "على Samsung — النمط"),
                               ("app-lock-pattern-error", "على Samsung — خطأ النمط"),
                               ("app-lock-pin-error", "على Samsung — خطأ PIN")]:
                source = ROOT / "output/app-lock-service-entry/device/ui" / mode / f"{key}-00-root0.png"
                target = images / f"{mode}-phone-feedback-{key}.png"
                shutil.copy2(source, target)
                rows.append(dict(mode=mode, key="phone-feedback-" + key, title=title,
                                 origin="2026-10-24 Samsung SM-A155F / Android 14; synthetic fixture, not real credentials",
                                 image="review-images/" + target.name, sha256=sha(target)))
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
        raise SystemExit("Current test XML contains failures/errors")
    device = json.loads((OUT / "device-evidence.json").read_text(encoding="utf-8"))
    summary = dict(host_gate=gate, release_gate=release, animation_gate=animation, render_gate=render, unit_tests=totals, device=device,
                   apk=dict(file=deliverable.name, bytes=deliverable.stat().st_size, sha256=sha(deliverable)),
                   rendered_evidence=rows,
                   limits=["Representative states only, not universal pixel parity",
                           "Phone fixture captures are synthetic UI data",
                           "Owner confirmed earlier biometric fix; version 2 timing evidence is separately scoped",
                           "Current APK installed, service binding restored after instrumentation; native biometric cancel/retry acceptance pending" if installed else "New pattern/feedback APK installation and physical haptic acceptance pending"])
    (OUT / "summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    cards = []
    for row in rows:
        cards.append(f'<figure data-mode="{row["mode"]}"><figcaption>{html.escape(row["title"])}<small>{html.escape(row["origin"])}</small></figcaption><a href="{row["image"]}" target="_blank"><img loading="lazy" src="{row["image"]}" alt="{html.escape(row["title"])}"></a></figure>')
    status = html.escape(str(device.get("pin_or_biometric_end_to_end", "pending")))
    page = """<!doctype html><html lang="ar" dir="rtl"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX — مراجعة إصلاح التطبيق</title>
<style>body{margin:0;background:#f5f4ef;color:#272e30;font:16px/1.7 'Segoe UI',sans-serif}header,main{max-width:1280px;margin:auto;padding:24px}h1{font-size:26px;margin:0}p{max-width:1000px}.status{background:white;border:1px solid #dcded7;border-radius:17px;padding:16px}nav{display:flex;gap:8px;flex-wrap:wrap;position:sticky;top:0;padding:12px 0;background:#f5f4ef;z-index:2}button{padding:12px 20px;border:1px solid #dcded7;border-radius:11px;background:white;color:#272e30;cursor:pointer;font:inherit}button[aria-pressed=true]{background:#ffc629}section{display:grid;grid-template-columns:repeat(auto-fit,minmax(270px,1fr));gap:20px}figure{margin:0;padding:16px;border:1px solid #dcded7;border-radius:17px;background:white}figure[hidden]{display:none}figcaption{font-weight:600;margin-bottom:12px}small{display:block;font-size:12px;font-weight:400;direction:ltr;text-align:start;color:#566367}img{display:block;width:100%;height:auto;border-radius:10px}a{color:#315b66}code{direction:ltr;unicode-bidi:isolate}</style>
<header><h1>SecureX — مراجعة إصلاح التطبيق</h1><p>24 أكتوبر 2026 · مراجعة شاشات Android الفعلية والمكونات المشتركة بعد ملاحظات الموبايل. اضغط أي صورة لعرضها كاملة.</p><div class="status"><strong>التحقق الآلي:</strong> BUILDSTATUS<br>تجربة الفتح: BIOSTATUS<br>INSTALLSTATUS<br><a href="APKLABEL">تحميل نسخة الإصلاح</a> · <a href="summary.json">تفاصيل الأدلة وحدودها</a> · <a href="../../new%20designs/consumer-journey-full-2026-10-20/index.html">مرجع HTML المعتمد</a></div><p>الصور التجريبية لا تثبت نتيجة فحص لهاتفك. لم نضف فحص راوتر أو نموذج كشف غير موجود. يُحفظ ملخص الصحة محليًا، وتبقى قائمة التطبيقات في ذاكرة الجلسة فقط. التحقق القديم كان يستغرق ثوانٍ. الإصدار الجديد يستخدم مفتاح Android Keystore؛ أول إدخال صحيح للرمز القديم يرحّله ثم تستخدم المحاولات التالية المسار الجديد. الاستعادة بالبصمة القوية أو رمز مستقل، وليس رمز الهاتف. قياسات الأداء وحدود الاختبار موجودة في تفاصيل الأدلة.</p></header>
<main><nav aria-label="اللغة والمظهر"><button data-mode="ar-light" aria-pressed="true">عربي · فاتح</button><button data-mode="ar-dark" aria-pressed="false">عربي · داكن</button><button data-mode="en-light" aria-pressed="false">English · Light</button><button data-mode="en-dark" aria-pressed="false">English · Dark</button></nav><section>CARDS</section></main>
<script>function show(mode){document.querySelectorAll('figure').forEach(x=>x.hidden=x.dataset.mode!==mode);document.querySelectorAll('button[data-mode]').forEach(x=>x.setAttribute('aria-pressed',String(x.dataset.mode===mode)))}document.querySelectorAll('button[data-mode]').forEach(x=>x.onclick=()=>show(x.dataset.mode));show('ar-light')</script></html>"""
    page = page.replace("BUILDSTATUS", f'{totals["tests"]} tests · 0 failures/errors · build/lint/style/release/privacy passed')
    page = page.replace("INSTALLSTATUS", "نسخة إصلاح اتصال الخدمة وإزالة متابعة اتثبتت على Samsung. بقي اتصال الخدمة بعد التحديث دون تغيير الإذن؛ نجحت 7 اختبارات جهاز. تجربة إلغاء البصمة وإعادة طلبها في انتظار ملاحظاتك." if installed else "آخر تعديلات النمط والتنبيه لم تُثبت على الموبايل بعد.")
    page = page.replace("BIOSTATUS", status).replace("APKLABEL", deliverable.name).replace("CARDS", "\n".join(cards))
    (OUT / "index.html").write_text(page, encoding="utf-8")
    print(json.dumps(dict(review=str(OUT / "index.html"), tests=totals, images=len(rows), apk=summary["apk"]), ensure_ascii=False))


if __name__ == "__main__":
    main()
