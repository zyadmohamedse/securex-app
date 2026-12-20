# Scan functionality and consumer UI readiness

**Later 21 October revision:** the owner subsequently authorized native App Lock implementation. The proposed-only status and “no Android changes” statements below describe the earlier scan-audit revision. Current App Lock implementation, privacy exceptions and evidence are recorded in [the extension guide](../engineering/phase-9-app-lock-extension.md) and [ADR-0013](../adr/0013-app-lock-capability-proposal.md). Device/Network/content scan policy findings below remain applicable.

21 October 2026. Scope: current working tree, existing Android scanners, final consumer **browser proposal**. No Android production source, permission, security policy or stored data changed in this revision.

## Decision

The current Device and Network features perform genuine, scoped Android observations. They are useful security-health checks, not antivirus or active network vulnerability scans. URL/SMS local analysis and QR decoding exist; learned threat detection is **not integrated**. The visual proposal can be reviewed for native integration, but is not a claim that its full interaction model is already implemented on Android. App Lock remains a proposed capability, not a working cross-app lock.

## Capability audit

| Area | What really executes | Required limits and UI treatment | Assessment |
|---|---|---|---|
| Device | Keyguard secure-lock state, Android API, reported patch age, developer options and USB debugging through Android APIs, off the main thread | No malware/root/file scan. Patch age/API are information; no invented support dates, cutoffs or overall grade. Show observed time, unavailable reads and a supported Settings action. | Implements the approved settings-health scope. Physical-device truth/latency checks remain pending in this audit. |
| Network | Default active network/capabilities; connection validation, captive portal, VPN, optional Wi-Fi security type and Private DNS observation | Passive facts only. No sockets/probes, router identity, reputation, exact PSK/EAP cipher, provider trust or all-app VPN/DNS guarantee. Underlying Wi-Fi through VPN is unavailable. VPN/DNS presence is information, not a pass. | Implements ADR-0009 scope. “Unknown” often represents a platform limit; replacing it with a green result would be incorrect. |
| App inspection | Launcher-visible package query, up to 200 app metadata entries; requested vs granted clusters, declarations vs positively observed enabled special access | Visibility is partial. Initial launcher query is not limited to 200; subsequent metadata inspection is. No durable app inventory, installer-trust claim, or inference that an unobserved service is disabled. | Real bounded inspection, not every installed app or a misuse detector. |
| URL | Bounded parsing, canonical ASCII host and deterministic evidence rules; policy combines available evidence | Production binds `UnavailableUrlThreatDetector`. No reputation service, site visit or learned phishing inference. Structure alone cannot establish ownership or safety. | Functional limited local analysis; not a complete phishing detector. |
| Selected message | Up to 6,000 characters; normalization for rules, link extraction from original input, at most five link analyses, incomplete-coverage propagation | Production SMS detector is also unavailable. No inbox/background message access. Preserve original link forms and display canonical destinations. | Functional local evidence review; not a complete scam classifier. |
| QR | CameraX lifecycle-bound preview; latest-frame backpressure, worker executor, luminance extraction and ZXing QR decoder; one delivered result | Decode is not a risk verdict. Destination must be presented before analysis/opening. No automatic website launch or guaranteed camera/OEM behavior. | Real decoder implementation and unit coverage; current audit has no physical-camera measurement. |

## Reliability and performance review

- `RunSecurityHealthRefresh` serializes refresh and health deletion with a mutex. Providers run sequentially. Duplicate/missing ownership becomes unassessed. Unknown/failed reads cannot resolve earlier findings. Repository save completes before success is returned.
- Provider work has a **5-second cooperative budget per provider**, not a five-second deadline for the whole operation. A blocking platform/Binder call may outlast cancellation. Existing timeout/cancellation tests exercise cooperative fakes; they do not benchmark a blocked Android service.
- Device, Network and app metadata reads use `Dispatchers.IO`. App metadata iteration checks cancellation. Large visible inventories and slow OEM package services still need real-device measurement.
- URL/message entry points bound input to 2,048/6,000 characters; message links are capped at five. ViewModels launch their use cases in the main scope; the current small rule/parser work is synchronous. Before a CPU-heavy detector is added, its implementation must be main-safe, with cancellation and measurements. Do not infer jank from source alone or claim a measured speed gain.
- `HealthStateController` guards repeated refresh while busy/loading, propagates cancellation and exposes read/write recovery. Merely opening Settings does not resolve an issue.
- QR frames close in `finally`; the analyzer keeps only the latest frame, avoids duplicate delivery and tears down its executor/camera bindings. Frame-stride/buffer tests are independent of QR decoding tests.
- Native progress must follow **actual work and save state**. The browser's animated stage sequence is an explicitly labeled design fixture; do not transplant its timer into production as progress or delay fast results to show an animation.

No new confirmed functional regression was established by this scoped review. That is not proof of universal correctness, detection efficacy or adequate real-device performance.

## Verification performed

The first Gradle invocation was up-to-date; a second run explicitly reran all nine selected test tasks with `--rerun`. Offline dependency verification remained strict; the existing low-memory test init script was used. The same run checked `assembleDebug` and `lintDebug`.

- **181 tests, zero failures/errors/skips** across domain (71), data (49), ML boundary (3), shared UI (4), device health (15), network (6), permission inspection (14), URL/QR (13), SMS (6).
- Gradle: **BUILD SUCCESSFUL**, 832 actionable tasks: 26 executed, 6 from cache, 800 up-to-date. Some compilation/build/lint work was up-to-date; test tasks were explicitly rerun. No release build was run in this revision.
- Exact log: `output/scan-audit-verified-2026-10-21.log` (`../../output/scan-audit-verified-2026-10-21.log`). Counts: `output/scan-audit-test-counts-2026-10-21.json` (`../../output/scan-audit-test-counts-2026-10-21.json`).
- Gradle reports deprecation and native-access warnings. Success does not mean those warnings were repaired.
- Browser render, interaction and layout results live in the prototype's `verification.json`. They are separate from Compose/device evidence.
- A sandboxed ADB inventory attempt could not start its daemon. No connected-device tests, personal app inspection, camera session, scan latency benchmark or TalkBack session were performed for this audit. Earlier device evidence, if present elsewhere, is not relabeled as fresh evidence here.

## Applied visual changes

Shared scan controls use a single gold shaped surface with asymmetric corners, a restrained scan mark and directional end cue. Device refresh, network checks and content checks share the same treatment. The existing unboxed dashboard scan composition stays freestanding. Buttons keep text labels, locale direction, growing height and focus treatment.

Device gains an App Lock entry and nine review states: method selection, pattern setup, app choices, capability status, PIN lock, pattern lock, system-biometric illustration, attempt lockout and recovery. They are states of one workspace rather than nine new navigation levels. App choices are synthetic, and credential previews accept no secrets. Every state states that it does not lock apps.

Lock artwork has a restrained breathing outline and a traced pattern. Motion pauses with the viewer control and system reduced-motion preference. Native biometrics must use Android's prompt, not a custom success animation pretending a fingerprint was verified.

## Before native implementation and acceptance

1. Review the visual changes with the owner. Reconcile proposed Settings navigation/English logo placement with DESIGN-RULES and ADR-0011 before porting; the browser iteration is not an implicit accepted ADR change.
2. Use shared design-system scan components and localized resources. Drive loading/error/coverage from actual UiState; preserve all policy, consent and storage behavior.
3. Decide App Lock capability separately using proposed ADR-0013. Cross-app locking changes ADR-0010's monitoring boundary and potentially app visibility, permissions, lifecycle and release declarations. No hidden Accessibility/overlay implementation is authorized by a visual mockup.
4. Measure explicit refresh on small and large **test** inventories, offline/Wi-Fi/mobile/VPN/captive portal, API/OEM variants and failure paths. Record elapsed time, input fixture/device details and UI responsiveness, without raw inventories/identifiers or remote telemetry.
5. Validate AR/EN, both themes, font scaling, narrow/landscape, TalkBack, rotation/process death, repeat taps/shares, actual Camera/Settings return, no permission and save failure. No fixed overall score or usability winner is claimed.

## Source trail

- [Device provider](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidDeviceProtectionProvider.kt), [device policy](../../core/domain/src/main/kotlin/com/securex/core/domain/health/DeviceProtectionPolicy.kt).
- [Network provider](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidNetworkPostureProvider.kt), [network policy](../../core/domain/src/main/kotlin/com/securex/core/domain/health/NetworkPosturePolicy.kt).
- [App inspector](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidAppInspector.kt), [refresh coordinator](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt), [health presentation controller](../../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthStateController.kt).
- [Production detector bindings](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt), [URL use case](../../core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt), [SMS use case](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/AnalyzeSmsUseCase.kt).
- [Camera analyzer](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrScannerScreen.kt), [QR decoder](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrFrameDecoder.kt).
- [App Lock capability proposal](../adr/0013-app-lock-capability-proposal.md), [updated browser walkthrough](../../new%20designs/consumer-journey-full-2026-10-20/index.html).
