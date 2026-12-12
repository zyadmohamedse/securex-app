# ADR-0012 — Phase 9 release hardening and external device tests

### 12 December 2026 update

On Android 13 and newer the main activity asks Android to omit its Recents screenshot.
Earlier versions set FLAG_SECURE on pause and remove the flag on resume only if this
policy added it. This is best effort because snapshot timing varies. The private App Lock
window retains its own continuous protection. A newly shared message or link is accepted
once. Recreation and task history must never requeue the original share. Validate actual
previews on a device separately from the activity policy tests.

Date: 2026-10-10. Status: implemented decisions; verification and release acceptance recorded separately.
Authority: owner requested Phase 9 under the same rules as Phase 8, and connected a phone for testing.

## Scope

Preserve all verdict/health policy, permissions, consent and storage. No models, telemetry, scans,
new risk score or background assessment. Production dependency structure remains unchanged.
Phase 0/0.5 PDFs are still unavailable; original-PDF traceability remains a gap.

## Decisions

- Add `:benchmark`, an external `com.android.test` APK using the new `securex.android.test`
  convention. Explicit allowed-edge rule: no project dependencies; communicate only through the
  target package and public UI. Other production modules cannot depend on `:benchmark`. The target
  `benchmark` app variant derives from release without shrinking during profile collection, uses the existing debug test key and permits
  shell profiling in that variant only. Production release stays nonprofileable and unsigned unless
  signing is explicitly requested. This is a test harness, not a new app layer.
- Collect a real ART Baseline Profile from a connected supported device using fixed startup/tab
  journeys. No manual invented method list or claimed speed gain. Only generated artifacts with
  recorded provenance may become app profiles. Startup measurement and profile efficacy are separate.
  Cold startup without compilation is a baseline; it is not a before/after experiment.
- Device tests use the real MainActivity/Hilt graph. They do not delete databases, enable consent,
  silently finish onboarding or scan participant inventories. Complete onboarding on a dedicated
  test installation first. Shares use synthetic example.com text. Real camera/TalkBack and participant
  evidence still require separately recorded observation.
- Use pinned ktlint CLI in its own JVM. Record historical style debt explicitly with a reviewed XML
  baseline and reject new violations; do not reformat unrelated phases wholesale. Baseline creation
  is explicit and cannot run from CI/check. Full unbaselined reporting remains available.
  Detekt type-resolution integration is deferred: its current alpha is built against older Kotlin
  than this app's pinned compiler. Do not downgrade production Kotlin just to satisfy an analyzer.
- A standard-library release checker rejects changes to exported components, permissions, backup
  exclusions, persisted columns and production logging; require an R8 mapping file. Negative probes
  establish that the gate rejects selected bad cases. This is not dynamic testing or certification.
- Sign only with explicit `-Psecurex.signRelease=true` and four environment variables. Missing
  credentials or keystore fails; ordinary engineering builds remain unsigned. Do not create a release
  identity, upload, enroll in Play App Signing or start a testing track without owner release details.
- Bundle an AR/EN privacy screen using shared components. Public HTML policy/contact and Play answers
  remain release preparation until the owner finalizes identity/contact/hosting and validates the
  exact artifact. No WebView, browser dependency or INTERNET permission is added.

## Evidence and alternatives

Profile collection disables minification/resource shrinking to preserve source method names for R8
to map into the real release. The explicit ProfileInstaller dependency is benchmark-only, but AndroidX
already brings its runtime transitively into release builds. The merged-release gate found its
DUMP-protected exported tool receiver: the main manifest removes it, and the benchmark manifest
explicitly restores its four fixed tool actions. The production sole-launcher-export rule is preserved.
Debug lint's MissingClass check is suppressed only on that removal directive; the release artifact
gate continues to reject the exported receiver. No global lint suppression is introduced.
Collection-target timing is not delivered-build
performance. Startup and navigation profiles are collected separately; navigation is not startup layout.

See [Phase 9 guide](../learning/phase-9.md) and [release gates](../release/phase-9-gates.md).
An emulator-only result would not satisfy OEM, camera, TalkBack or physical-device performance gates.
Leaving style unchecked allows regressions; formatting every historical file now obscures the hardening
review. The baseline is disclosed debt, not a cleanliness claim. Do not grow it automatically.

References checked on 2026-10-10:
[Android Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/create-baselineprofile),
[Android signing](https://developer.android.com/studio/publish/app-signing),
[ktlint CLI](https://ktlint.github.io/ktlint/1.8.0/install/cli/),
[detekt release compatibility](https://github.com/detekt/detekt/releases).


Device follow-up (2026-10-11): the external custom benchmark variant explicitly uses the existing debug signing configuration; an unsigned harness was rejected by Android. No production signing choice changed. Real startup/navigation profiles were collected and their exact union added to app/src/main/baseline-prof.txt, with the collected startup rules in startup-prof.txt. Provenance is recorded in docs/testing/phase-9-profile-provenance.json. ActivityScenario tests use component-only intents matching MainActivity sanitization; no production sanitizer relaxation was made. Packaging and measured profile gains remain separate evidence gates.

Follow-up (2026-10-12): the public v2 custom-rule factory passed on-device. A nonexported debug-only
UI audit Activity and feature-local debug bridges render synthetic stateless fixtures through the
existing shell; they add no production routes or module edges. Capture excludes camera frames and
notifications, with visible bounds recorded locally. Actual storage tests use isolated UUID files,
not owner databases. The external permission test restores the original camera grant in finally.
Bundle language splitting is disabled so both supported languages remain available to the offline
in-app picker; no language-download library or INTERNET permission is introduced. Packaging and
the full delivered-build validation remain distinct. See the Phase 9 UI-audit learning guide.
