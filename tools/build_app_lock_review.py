"""Refresh the local review page from recorded gates; never invent device/test results."""
from pathlib import Path
import hashlib
import html
import json
import re
import shutil
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'new designs/consumer-journey-full-2026-10-20'


def build():
    gates = {}
    for label, relative in {
        'host': 'output/app-lock-host-confirmed/Host.json',
        'dependencies': 'output/app-lock-lockstate-final/LockState.json',
        'delivery': 'output/app-lock-verified-current/Focused.json',
    }.items():
        value = json.loads((ROOT / relative).read_text(encoding='utf-8-sig'))
        if value['ExitCode'] != 0:
            raise ValueError('Required gate did not pass: ' + label)
        gates[label] = value
    totals = dict(tests=0, failures=0, errors=0, skipped=0)
    suites = 0
    for folder in ['app', 'core', 'feature', 'build-logic/convention']:
        for file in (ROOT / folder).glob('**/build/test-results/*/TEST-*.xml'):
            suite = ET.parse(file).getroot()
            suites += 1
            for key in totals:
                totals[key] += int(suite.get(key, 0))
    if totals['failures'] or totals['errors']:
        raise ValueError('Current test reports include failures')
    browser = json.loads((BASE / 'verification.json').read_text(encoding='utf-8'))['summary']
    icons = json.loads((BASE / 'final-polish-verification.json').read_text(encoding='utf-8'))
    if any(not check['passed'] for check in icons['checks']):
        raise ValueError('Final icon/lock browser checks failed')
    review = BASE / 'review'
    review.mkdir(exist_ok=True)
    for source, filename in {
        'docs/engineering/phase-9-app-lock-extension.md': 'app-lock-implementation.md',
        'docs/adr/0013-app-lock-capability-proposal.md': 'app-lock-proposal.md',
        'docs/audits/2026-10-21-scan-functionality-and-ui-readiness.md': 'scan-audit.md',
    }.items():
        shutil.copyfile(ROOT / source, review / filename)
    apks = {}
    for variant, filename in [('debug', 'app-debug.apk'), ('release', 'app-release-unsigned.apk')]:
        file = ROOT / 'app/build/outputs/apk' / variant / filename
        apks[variant] = {'path': str(file.relative_to(ROOT)), 'bytes': file.stat().st_size,
                         'sha256': hashlib.sha256(file.read_bytes()).hexdigest()}
    data = {'date': '2026-10-21', 'gates': gates, 'tests': totals, 'suites': suites,
            'browser': browser, 'apks': apks,
            'limits': 'Current JVM reports include cached/up-to-date tasks; gate logs distinguish execution. No new device/OEM/biometric enforcement result.'}
    (review / 'build-evidence.json').write_text(json.dumps(data, indent=2), encoding='utf-8')
    (ROOT / 'output/app-lock-test-summary.json').write_text(json.dumps(data, indent=2), encoding='utf-8')
    css = re.search(r'<style>(.*?)</style>', (BASE / 'readiness.html').read_text(encoding='utf-8'), re.S).group(1)
    body = f'''<!doctype html><html lang="en"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>SecureX · App Lock &amp; final polish</title><style>{css}</style>
<header><nav><strong>Secure<b>X</b></strong><a href="index.html?screen=device&amp;revision=icon-lock-7">Open design</a><a href="gallery-ar-light.html">All images</a></nav><h1>Aligned details.<br>A complete lock flow.</h1><p>Shared icon fixes, full-screen lock design and native Android implementation. 21 October 2026 · Source/build evidence and device acceptance stay distinct.</p></header><main>
<div class="strip"><span><b>{browser['designs']}</b> visual states</span><span><b>{totals['tests']}</b> passing tests in current reports</span><span>Debug + release/R8 built</span><span>Device acceptance pending</span></div><div class="grid">
<article><div class="label">01 / alignment</div><h2>One rule for every icon</h2><p>SVGs no longer carry inline-baseline spacing. Navigation indicators, scan marks, QR controls and Back buttons share centered frames. Wi-Fi artwork has balanced internal space in both the source SVG and Android vector.</p><p>Measured across Arabic/English and light/dark. Large text keeps growing controls and accessible hit areas.</p><a href="index.html?screen=device&amp;revision=icon-lock-7">Review the details →</a></article>
<article><div class="label">02 / lock experience</div><h2>Full-screen, end to end</h2><p>PIN and accessible pattern input, confirmation and mismatch, selected-app management, optional system biometrics, failed attempts, explicit reset, disable and success states.</p><p class="notice">This HTML is a visual preview. Actual locking, encrypted persistence and Android authentication are implemented in the native app, with device acceptance still pending.</p><a href="index.html?screen=app-lock-pattern&amp;revision=icon-lock-7">Explore the lock journey →</a></article>
<article><div class="label">03 / native implementation</div><h2>Local and explicit</h2><ul><li>User-enabled Accessibility service; no screen-content retrieval, messages, gestures or usage history. Observation stays off until readable completed setup.</li><li>Keystore-backed encrypted choices and salted credential verification. Search and 20-row batches keep the app list manageable.</li><li>Background cancellation, atomic session handoff and reauthentication after leaving. The private activity preserves enforcement mode through rotation.</li><li>Android confirms the device credential before reset. Reset clears the lock credential and app choices, leaving protection inactive until setup is repeated.</li></ul></article>
<article><div class="label">04 / honest limits</div><h2>Additional privacy</h2><p>App Lock can be bypassed through Android controls, service disable, force-stop or uninstall. It does not encrypt another app or protect its notifications/recents, and an app can appear briefly before interception.</p><p>No test phone or emulator was available for this revision. Actual interception, biometrics, OEM behavior, TalkBack and performance still require device checks. A local release build does not establish Google Play approval.</p><a href="review/app-lock-implementation.md">Implementation and acceptance guide →</a></article>
<article><div class="label">05 / scanner findings retained</div><h2>What scanning means today</h2><div class="capability"><h3>Device &amp; Network</h3><p>Real Android settings checks and passive default-network observations. No malware scan or router vulnerability probe.</p></div><div class="capability"><h3>Links, messages &amp; QR</h3><p>Local evidence checks and QR decoding exist. Production learned detectors remain unavailable; decoding or link structure does not establish safety.</p></div><a href="review/scan-audit.md">Read the functionality audit →</a></article>
<article><div class="label">06 / evidence</div><h2>Verified, with scope</h2><p>Full host gates passed; final affected tests, lint/style, dependency locks and debug/release shrinking passed. Current XML reports: {totals['tests']} tests, zero failures/errors, {totals['skipped']} skipped. Logs distinguish executed and up-to-date tasks.</p><p>Browser: {browser['themePairs']} geometry comparisons, {browser['stressCases']} layout stress cases, {browser['interactionChecks']} interactions, plus icon-centering/motion/recovery checks. No recorded browser HTTP requests or page errors.</p><p><a href="review/build-evidence.json">Build evidence + APK hashes</a> · <a href="verification.json">Browser checks</a> · <a href="review/app-lock-proposal.md">App Lock ADR</a></p></article>
</div><footer>No overall security score, detection accuracy or usability winner is claimed. Browser app choices/observations are synthetic. Native privacy disclosures were updated in Arabic and English; the public policy remains an unpublished draft.</footer></main></html>'''
    (BASE / 'readiness.html').write_text(body, encoding='utf-8')
    print(json.dumps({'tests': totals, 'suites': suites, 'browser': browser, 'report': str(BASE / 'readiness.html')}))


if __name__ == '__main__':
    build()
