# Phase 9 — learning from the installed-app review (23 October 2026)

## What the phone screenshots exposed

The earlier port verified mostly collapsed/unassessed fixtures. That missed legacy content inside expanded Device, Network and Settings sections, excessive text, duplicated coverage and actual platform authentication behavior. A gallery is not evidence of real biometrics or device settings handoffs.

The source reference remains `new designs/consumer-journey-full-2026-10-20/` through icon-lock-7. The owner explicitly requested further compactness, contextual actions and working feedback in this repair. No new detector or roadmap phase is introduced.

## Repairs and why they matter

- Disclosure bodies now have 16dp padding on every edge. Back/title clusters have a 12dp gap and can reflow. List groups draw one outer border instead of giving each nested row another rounded frame.
- Check observations use a shared compact row with a relevant icon, status color and explanation expanded in place. Device facts no longer repeat the coverage panel. Network no longer repeats the same five observations in an additional All observations list.
- Arabic network labels are shorter: Wi-Fi encryption, network sign-in, internet connectivity, VPN and private DNS. Unknown/informational outcomes are not appended as duplicate unassessed status text.
- Coverage is a small bar with real counts and the recorded timestamp, never an overall security score. Retained findings stay visible/actionable; missing reads cannot clear them.
- Scan buttons display actual busy state in the control itself; the Home hero and connection map also show activity. The domain refresh emits transient provider-start, completed-read and saving progress. Completed reads are provisional until the atomic snapshot save succeeds. There are no fake phase timers or invented detection percentages.
- Security reviews belong to Device/Network, not Settings. Device includes retained app-permission/capability findings; their meaningful next step opens app access rather than generic phone settings. Settings keeps preferences, privacy/data, history and help.
- The platform inspector exposes its last bounded report in process memory through the existing domain port. Explicit inspection always reads again. Device, app-access and Home health refresh share that report; navigation no longer discards it. Nothing serializes the inventory to disk, navigation state or a database.
- Search expands from a labeled magnifier control. Partial scope remains visible; the longer misuse/privacy limits remain available in a local disclosure. URL/SMS safe-next-step guidance is grouped into one panel instead of separate large green-looking cards.

## App Lock behavior

Authentication PINs submit on the sixth digit, with a synchronous busy guard against repeated input. Setup still requires explicit confirmation. Drag patterns submit on release; tap/TalkBack entry retains Continue. Native biometrics are offered once per enforcement challenge when enabled and the Activity is resumed; manual retry remains available.

The biometric completion now carries both pending package and generation, checked atomically by the repository. An old success cannot grant a new challenge, including a new challenge for the same package. The Samsung native biometric window is ignored only while this app has an active native prompt and only after verifying that the exact known package is a preinstalled system app. Other foreground apps still invalidate the challenge; this exception does not authorize any unlock.

PBKDF2-HMAC-SHA256 remains 600,000 iterations. Successful authentication avoids rewriting the encrypted file when the persisted retry counters are already zero. This removes unnecessary IO; it does not claim to eliminate the KDF cost. Device timing uses a synthetic credential and never reads the owner's PIN, lock configuration or selected app list.

## Actual Samsung platform boundary

Connected phone: Samsung SM-A155F, Android 14 / API 34 (read through authorized ADB).
The AOSP accessibility details action resolves to system Settings, but launch is rejected by the signature-only `android.permission.OPEN_ACCESSIBILITY_DETAILS_SETTINGS` permission. The app catches this and uses the public accessibility list with explicit Installed apps → SecureX → On instructions. It cannot silently grant access or guarantee a service-specific landing page on this phone.

Connection settings use Android's Internet connectivity panel on API 29+, with the public wireless-settings fallback. Returning from any system page never marks a finding resolved; an explicit successful observation is required.

Sources: [Android connection panel](https://developer.android.com/reference/android/provider/Settings.Panel), [AOSP accessibility details handler](https://android.googlesource.com/platform/packages/apps/Settings/+/HEAD/src/com/android/settings/accessibility/AccessibilityDetailsSettingsFragment.java), [native biometric contract](https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt).

## Feature purpose / functional audit

| Area | Actual current function | Deliberate boundary |
|---|---|---|
| Home | Explicit refresh reads configured providers, persists coded snapshot/timeline, projects current coverage and retained findings | No overall security grade; Content does not contribute to device health |
| Device protection | Secure-screen-lock, developer options and USB-debugging observations | Not a malware scan or password-strength test |
| Device facts | Reported Android API and patch age | No invented OEM support status or patch-age risk cutoff |
| App access / visible apps | Up to 200 visible launcher apps, reported granted clusters and declared/reported special capabilities | Partial inventory; requested/declaration is not proof of enabled access or misuse |
| Special access | Public Android category settings and reported positive observations | Missing observation never means disabled; Android controls permission changes |
| App Lock | Explicit selected-app foreground interception, PIN/pattern/optional native biometrics, device-credential reset | Additional app gate, not encryption or universal bypass protection |
| Network | Five passive facts about the default connection, available outcomes and retained warnings | No router identity/trust, traffic inspection, active probes or MITM/Evil-Twin detector |
| URL | Canonical destination host, bounded local syntax/evidence rules, policy result and guidance | Model/reputation/page/redirect analysis is unavailable; normal-looking URLs may correctly remain uncertain |
| SMS | Explicit pasted text, local rules, bounded extracted links with visible destinations | No inbox access, no raw message persistence, no production model evaluation |
| QR | Camera permission/CameraX decode, explicit destination review before analysis | No automatic opening of decoded links; real-camera acceptance is separate |
| Settings / data | Per-app language/theme, explicit optional host-only URL history, separate serialized health deletion, local coded timeline | Consent remains OFF by default; deletion and permission return never invent successful checks |
| Introduction / help | Explain present scope and offer replay | No claim that planned detection already exists |

## Verification status

Build, unit/UI regression tests, lint, style, release shrinking and privacy checks are being rerun for this repair. Initial runs exposed a stale UI assertion after removing Continue and a duplicated network limitation; both were corrected. Interrupted/failed logs remain under `output/device-feedback-repair/`; they must not be presented as passing evidence.

Expanded populated Device content now has a shared stateless renderer used by the real route and debug capture. Debug screenshots remain synthetic; device startup, platform settings, KDF timing and human biometric acceptance are separate evidence categories.

Synthetic standalone Android-runtime KDF measurements on this phone: 2351, 1900 and 1850ms (BC provider, unchanged 600,000 iterations). These are synthetic algorithm timings, not end-to-end unlock latency. The phone exposes no other public PBKDF2-HMAC-SHA256 provider.

Pending until recorded below: final host-gate result, installed APK verification, expanded AR/EN light/dark screenshots, real biometric success/cancel/relock, TalkBack, rotation/process-death, narrow/landscape/large text and real QR camera. Do not claim universal exactness or a justified numerical quality score from source inspection alone.

## Owner-requested pause

Paused at the owner’s request because the phone is unavailable. See `../audits/2026-10-23-device-feedback-repair-checkpoint.md` for installed-version evidence, interrupted verification and the exact resume sequence. On-phone instrumented synthetic KDF timings were 4167/4864/5181ms; the lower standalone samples above are not a completed unlock-latency fix.


## Resumed follow-up — 23 October

The owner reconnected the phone and confirmed biometric unlock and automatic PIN/pattern submission.
The remaining 3–4 second PIN/pattern delay, management redesign and biometric/code-only recovery are
tracked in [the follow-up guide](../learning/phase-9-app-lock-latency-recovery.md). The earlier pause
is over. The earlier combined release gate failed; it is not passing evidence.


## Final automated verification for this repair

The complete debug/unit/UI/architecture/lint/style gate passed: 300 tests, 81 suites, no
failures/errors/skips. Release build/R8 and static privacy invariants passed separately. The exact
APK was installed preserving data and its hash verified. See [current acceptance and performance
evidence](phase-9-app-lock-latency-recovery.md) and [native review](../../output/device-feedback-repair/index.html).
This does not close TalkBack, full font/orientation/lifecycle/OEM coverage or real-camera gaps.
