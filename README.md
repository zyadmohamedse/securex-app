# SecureX

SecureX is a privacy-first Android security-health app and graduation project.
The current app has five destinations: Home, Device, Network, Content and Settings.
Actions are available from the relevant checks and findings. The [Phase 9 engineering
and handset test record](docs/learning/phase-9-engineering-cleanup-2026-12-07.md) lists
the current verification and the checks that still need the owner or another device.

**18 November repository snapshot:** current application source, tests, build tooling,
architecture decisions, learning guides and authored design references are backed up
in the private application repository. This snapshot predates the current allowlisted
debug reputation pilot.
See [the backup guide](docs/learning/github-backup-update-2026-11-18.md) for scope,
verification and the separate ML/data backup limitations.

**17 November URL integration:** the [integration record](docs/learning/phase-url-e8-integration.md)
records the local E8 detector, bundled assets and the focused Galaxy A15 scan-screen
check. This integration does not establish the deployment recall/FPR target or complete
Android latency, memory, battery and release acceptance.

**Check an APK** in Content compares one Android installer with 124,770 bundled
APK fingerprints, checks Signal website signing identity when
selected, and explains declared accessibility and SMS access in readable APKs.
[Catalog, Version 3 index, and benchmark](docs/learning/phase-9-apk-malware.md).

26 November Network update: Settings is a bottom destination. Network includes on-demand
diagnostic screens for an approved HTTPS deployment and a local foreground view of
attributed firewall drops. See [the Network gallery learning guide](docs/learning/phase-1-gallery-network.md).

25 November Network gallery update: Overview and Activity show device-wide download
and upload rates. Activity can display local per-app byte totals after the user enables
Android Usage Access. See [the Network gallery learning guide](docs/learning/phase-1-gallery-network.md).

14 November Network suite: the [implementation guide](docs/learning/phase-9-network-suite.md)
describes the visible-device finder, Wi-Fi encryption details, DNS diagnostics, and
the remaining prerequisites for traffic monitoring, speed and public IP.

3 November Network field-test repair: [implementation and checks](docs/learning/phase-9-network-repair-2026-11-03.md).
Explicit TUN stop replaces the destruction-only stop path. Active per-app edits, private
saved firewall choices and normal-boot restoration amend ADR-0015. The owner selected a
top scan action with a compact protection row. Results distinguish confirmed encrypted
link presence, explicit port rejection, unrequested tests and genuinely incomplete work;
no whole-network safety verdict or score is inferred.

2 November Network implementation: [ADR-0015](docs/adr/0015-local-app-internet-firewall.md) and [learning/validation](docs/learning/phase-9-network-firewall.md) supersede the earlier no-filtering limitation. The live Network flow adds a user-started local discard VPN, an app allowlist (20 rows then 10 more), transient aggregate blocking activity, and bounded SSH/UPnP gateway checks. Device enforcement, VPN lifecycle and release acceptance are pending.

29 October Network action repair: see [ADR-0014](docs/adr/0014-explicit-network-security-test.md) and [implementation/evidence](docs/learning/phase-9-network-actions.md). This supersedes the 28 October Network UI below. Optional session-only gateway service tests and a fixed Google HTTPS test now require INTERNET permission. Core analysis remains local; no monitoring, traffic filtering or numerical safety score is added. Current validation status is in the linked guide.

28 October Network usability repair: [guide and remaining checks](docs/learning/phase-9-network-usability.md).
Centered circular scan, concise Wi-Fi conclusions, visible warning actions and optional technical
details; app display numbers use 0–9 in both languages. Owner-steered additions include a passive
proxy-presence observation and six manual router-hardening topics. Coverage policy is version 4;
there are no network probes or numerical risk scores. The new candidate was installed on 28 October,
with matching APK checksum and a bounded Arabic/light/portrait scan-and-guide check. Full phone and
usability acceptance remains pending. The 27 October record below describes the preceding version.
Other page redesigns remain outside this change.

25 October Phase 9 follow-up: [scan/result audit](docs/learning/phase-9-scan-usability-audit.md)
and [visual scan feedback](docs/learning/phase-9-visual-scan-feedback.md) cover shared cross-tab
progress/failure, retained findings, explicit saved-overview updates, plain result states and the
revised Home cards. These are host-verified changes; phone acceptance and human comprehension
checks remain pending. Network posture remains passive and URL/SMS models remain unavailable.

27 October: the current candidate is installed on the owner's phone and the two postponed targeted
lock-host/repository tests passed. [Device record](docs/testing/2026-10-27-device-acceptance.md).
Actual selected-app biometric/rotation and scan-to-dashboard acceptance await owner feedback.

The 22 October [fidelity correction](docs/learning/phase-9-consumer-fidelity-correction.md)
records gaps found in the first port and fresh HTML/native comparison evidence.
The 21 October consumer design port applies the approved dashboard, grouped app access,
Content workspace and inline Settings to native Compose. See
[the port and validation guide](docs/learning/phase-9-consumer-native-port.md).

**21 October extension:** Device now includes local PIN/pattern App Lock with optional supported system biometrics, an opt-in Accessibility service, encrypted selected-app configuration and explicit biometric/recovery-code reset. Source/build verification and device/release acceptance are separate; see [the App Lock guide](docs/learning/phase-9-app-lock-extension.md) and [ADR-0013](docs/adr/0013-app-lock-capability-proposal.md). This is additional, bypassable privacy protection, not OS encryption or protection of notifications/recents.

- **Checks URLs** with the bundled local E8 engine. An enrolled debug build can also submit a link for reputation checking when the user chooses **Check link** after disclosure. [URL pilot scope](docs/learning/phase-url-combined-scan.md) · [ADR-0016](docs/adr/0016-server-backed-url-phishing-detection.md).
- **Checks SMS** using local rules.
- **Explains** evidence and coverage limits in Arabic and English. Device settings, passive network posture and scoped app observations feed a coverage-first dashboard.
- **Explicit network access** supports optional gateway and HTTPS tests. App firewall settings and health records stay on the phone. Settings → Privacy policy explains scope and retention.

| | |
|---|---|
| Status | Phase 9 hardening and release preparation are in progress. Remaining handset, participant, signing and Play gates are tracked in the [release ledger](docs/release/phase-9-gates.md). |
| Stack | Kotlin · Jetpack Compose · Material 3 · MVVM · Clean Architecture · Hilt · Navigation Compose · Coroutines/Flow |
| Plan | [docs/ROADMAP.md](docs/ROADMAP.md) |
| Architecture decisions | [docs/adr/](docs/adr/) |
| Learning guides | [docs/learning/](docs/learning/) |
| Brand kit | [new designs/](new%20designs/) |

## Build
Requires Android Studio (bundled JDK) and Android SDK 37.

```bash
./gradlew assembleDebug        # debug APK → app/build/outputs/apk/debug/
./gradlew testDebugUnitTest :core:domain:test
./gradlew lintDebug
./gradlew assembleRelease     # verifies release shrinking; does not publish
```

The ML training work lives in a separate repository (`SecureX-ML`).

Development rules: [AGENTS.md](AGENTS.md). Audit and repair records: [docs/audits/](docs/audits/).

Health implementation: [Phase 5 guide](docs/learning/phase-5.md), [Phase 6 guide](docs/learning/phase-6.md).
Application inspection: [Phase 7 guide](docs/learning/phase-7.md), [visibility decision](docs/adr/0010-scoped-application-inspection.md).
Health snapshots and the latest 100 coded health changes are local, saved atomically only on explicit refresh
and separately deletable in Data Controls. Health deletion preserves URL history and its consent.
No overall security grade, network-attack detection, Wi-Fi scan or location/nearby-device permission is claimed.

The 16 October device/permission/network audit and repairs are explained in the
[walkthrough guide](docs/learning/platform-scan-audit-and-repairs.md) and
[finding register](docs/audits/2026-10-16-platform-scan-audit.md). Device acceptance for the
repaired build remains separate from host validation and earlier phone results.

The deeper [second audit cycle](docs/learning/platform-scan-audit-cycle-2.md) explains five
additional repairs, cross-layer regressions and the latest verification evidence.

The [third-cycle engineering assessment](docs/audits/2026-10-16-engineering-audit-cycle-3.md)
rates architecture, scalability, hygiene and technical debt. Its
[learning guide and ordered repair plan](docs/learning/engineering-audit-cycle-3.md) explain the
original 7.8/10 engineering judgment. The subsequent [repair review](docs/audits/2026-10-17-engineering-repair-review.md)
and [repair learning guide](docs/learning/engineering-repairs-cycle-3.md) cover all nine findings,
updated 8.4/10 overall judgment and explicit pending device/scalability evidence.

The [Phase 8 learning guide](docs/learning/phase-8.md) explains the findings projection, historical
navigation and health migration. Overall scoring remains deferred under
[ADR-0011](docs/adr/0011-security-navigation-and-action-center.md).

The final-reference native UI refinement (14–15 October) is recorded in the
[implementation guide](docs/learning/phase-9-ui-redesign.md) and
[offline HTML guide](docs/learning/phase-9-ui-redesign.html). The old screenshot gallery is a
pre-redesign baseline; device/participant validation must be repeated for the new UI.

The November gallery redesign begins with Network and Home. Home reflects the latest saved phone
check and opens the featured recorded finding directly. The five destinations are Home, Device,
Network, Content and Settings. [Gallery plan](docs/learning/gallery-redesign-plan.md) ·
[Home redesign](docs/learning/phase-2-gallery-home.md). The [Content redesign](docs/learning/phase-4-gallery-content.md)
covers the Link, QR, Message and APK tools and their results.

Phase 9 host hardening is implemented and checked: [learning guide](docs/learning/phase-9.md),
[release gates](docs/release/phase-9-gates.md), [device evidence](docs/testing/phase-9-device-record.md).
It adds real instrumentation, an external benchmark/profile harness, Kotlin style regression checks,
privacy disclosure and release/signing preparation. Pending device/study/public-policy/signing gates
are not release acceptance. Phase 10 has not started.
Phone checks resumed on 11–12 October: seven final real-app tests, camera denial/recovery and real
URL/SMS process death passed. The UI baseline has 760 local synthetic screenshot/element-bound
pairs with explicit normal/stress scope. See [device evidence](docs/testing/phase-9-device-record.md),
[UI findings](docs/audits/2026-10-12-ui-ux-audit.md) and the
[follow-up learning guide](docs/learning/phase-9-ui-audit.md). The owner completed TalkBack and
reports it works in the app. Broader accessibility coverage, recorded usability repairs, other
devices and delivered/store release gates remain open.

23 October installed-device repair: see [Phase 9 feedback repair](docs/learning/phase-9-device-feedback-repair.md). Source and device evidence are separate; pending acceptance checks are listed there.

23 October App Lock follow-up: [latency, app selection and recovery](docs/learning/phase-9-app-lock-latency-recovery.md). Existing credentials migrate after one successful PIN/pattern verification; phone-PIN reset has been removed.

Later 23 October lock-input refinement: [smooth pattern/error/motion feedback](docs/learning/phase-9-lock-input-feedback.md), with installation and physical haptic acceptance pending phone availability.


24 October existing Phase 9 repair: owner accepted smoother lock input and service reconnection
without toggling access. [Rotation continuity](docs/learning/phase-9-lock-rotation.md) and
[shared default icon contrast](docs/learning/phase-9-default-icon-contrast.md) are computer-verified
repairs awaiting phone installation/acceptance. No later phase or new biometric scanning mode started.
