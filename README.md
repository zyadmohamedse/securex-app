# SecureX

**Graduation review · 21 December 2026** · [Model research and Web Risk service](https://github.com/zyadmohamedse/SecureX-ML) · [URL results](docs/benchmarks/url.md) · [SMS results](docs/benchmarks/sms.md)

Use the **debug** variant for the bilingual SMS demonstration. Stage 127 separates manual review from automatic warnings. The manual scanner works without SMS delivery permissions. The optional incoming-message experiment requires explicit opt-in and permissions. The release variant omits that receiver and uses local rules and extracted links for SMS.

The Network report explains Android Private DNS and proxy observations and distinguishes unexpected replies in the optional HTTPS test. [Message review](docs/adr/0006-sms-analysis-without-model.md) flags requests for remote control, transfers to a supposed safe account, and verification codes in Arabic and English.

Open **All results → Security → App security review** for a local review of enabled special access and debuggable third-party builds. [Scope and limitations](docs/adr/0010-scoped-application-inspection.md) apply to every app inspection.

The [Phase 9 field repair](docs/engineering/phase-9-field-repair.md) adds an internal storage encryption check, separates security results from connection details and brings optional access setup into one list.

SecureX is an Android graduation project that helps people review phone security, understand their connection and check suspicious content. It shows what Android observed, which findings need attention and how to verify a change. The interface supports Arabic and English, right-to-left layouts, and light and dark themes.

**Start here** · [Build the app](#build-and-run) · [Architecture](docs/adr/0001-architecture-and-modules.md) · [Inspect scan results](docs/testing/2026-12-19-scan-output-review.md) · [Review release criteria](docs/release/phase-9-gates.md)

## Benchmarks

[Detector results and evaluation scope](docs/benchmarks/README.md) cover the Android URL detector, optional reputation lookup and offline SMS experiments. [Android performance tests](benchmark/README.md) measure startup and navigation separately.

## A five-minute walkthrough

1. Open **Home** and run a phone check. Open **All results** to see five security checks and ten supporting observations. A partial reading stays visible when Android exposes only part of the evidence.
2. Open a finding, review the suggested response and use **Check again**. SecureX requires new evidence before clearing a previous finding. You can follow this flow without weakening a device setting.
3. Open **Network** and review the default connection. Device discovery covers advertised services and cannot enumerate every client on a router. External measurements require a separate confirmation.
4. Open **Content** and enter `https://example.org/` for a local link check. A shared link or decoded QR destination stays available for review until the user submits it.
5. Open **Settings → Scan history** for the latest shared report, device changes and opt-in link history. Use **Data controls** for deletion.

The [decision rules](docs/graduation/decision-rules.md) explain each assessment. The [two-phone report](docs/testing/2026-12-19-stage-4b-phones.md) and [scan review](docs/testing/2026-12-19-scan-output-review.md) distinguish handset observations from automated tests. The current build is a graduation demonstration. Release signing, accessibility and broader device validation have separate gates.

## What SecureX does

| Workspace | What you can do |
| --- | --- |
| **Home** | Start a scan or open its full report with one tap. Open content checks directly. |
| **Device** | Review security settings and visible app permissions. Configure opt-in App Lock with a PIN or pattern and supported Android biometrics. |
| **Network** | Review the default connection, view local traffic totals, and manage app internet access through a local VPN firewall. The [graduation debug build](docs/adr/0020-requested-network-measurements.md) can measure speed and public IP through Cloudflare after confirmation on Wi-Fi. Release measurements require a configured owner service. |
| **Content** | Check a link or QR destination, review suspicious SMS text with local rules, and inspect a selected APK against the bundled fingerprint catalog and supported publisher reference. |
| **Settings** | Change language and appearance, manage history and local assessment data, and review privacy information. |

## Privacy and scope

- Link analysis runs on the phone using [E8 Cycle 19](docs/engineering/phase-url-e8-integration.md) (`url-local-4`). The [model assets](core/ml/src/main/assets/e8/) ship in this repository. Local checks need no training data or API keys. An enrolled debug pilot can request
  an online reputation check after the user sees the disclosure and chooses **Check link**.
  [URL pilot guide](docs/engineering/phase-url-combined-scan.md) · [ADR-0016](docs/adr/0016-server-backed-url-phishing-detection.md)
- Debug SMS review combines on-device inference with local rules and link extraction. APK inspection reports catalog matches and publisher evidence within the supported scope.
- URL history starts disabled. Opting in saves a redacted record. SMS text is processed for the
  current check. Data Controls manages history and saved device assessments.
  [Content history](docs/adr/0005-url-qr-and-history.md) · [Health storage](docs/adr/0008-health-coverage-and-storage.md)
- Network results describe the observed connection and the checks the user requested. Viewing
  per-app traffic totals requires Android Usage Access.
  [Network scope](docs/adr/0009-passive-network-posture.md) · [Traffic totals](docs/adr/0019-local-network-traffic-totals.md)

Device finding and permission screens explain what Android exposed and which checks could be
assessed. See the [project privacy policy](docs/release/privacy-policy.html) for data handling.

## Build and run

The app supports **Android 8.0 (API 26) and later**. The project uses **compile SDK 37** and
**target SDK 36**. It is built with Kotlin, Jetpack Compose, Material 3, Hilt, and coroutines.

Open the folder containing `settings.gradle.kts` in Android Studio. Use Gradle JDK 25 and install Android SDK Platform 37. Allow the first sync to download dependencies. Select **app** and the **debug** build variant, choose an API 26 or newer phone or emulator, then click **Run**. The project uses the included Gradle wrapper and a 1,536 MiB Gradle heap by default, matching CI. Local URL and bilingual SMS checks use bundled assets.

The following terminal commands are optional.

```bash
./gradlew :app:assembleDebug
# With an emulator or USB-debugging device connected
./gradlew :app:installDebug
```

The debug APK is generated in `app/build/outputs/apk/debug/`. On Windows PowerShell, use
`.\gradlew.bat assembleDebug`.

## Verify changes

```bash
./gradlew testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test
./gradlew :build-logic:convention:test
./gradlew lintDebug ktlintCheck
./gradlew assembleRelease
```

The default release build produces an unsigned APK and runs R8 shrinking. The Windows
[verification script](tools/verify.ps1) also provides `Host`, `Release`, and `DeviceBuild` gates.
The [Android CI workflow](.github/workflows/android.yml) verifies builds, tests, architecture,
lint, style, dependency integrity, privacy checks, and API 30 and 35 emulator smoke tests. It also
builds the instrumented test and benchmark APKs. See the
[verification and release index](docs/README.md#verification-and-release) for physical-device
and release evidence.

## Repository map

See the [documentation index](docs/README.md) for architecture, implementation records and verification results.

| Path | Responsibility |
| --- | --- |
| [`app/`](app/) | Application entry points, navigation, and dependency wiring |
| [`feature/`](feature/) | Screens, ViewModels, and UI state by feature |
| [`core/`](core/) | Shared models and domain policy, Android adapters, detector integrations, UI, design system, and test utilities |
| [`benchmark/`](benchmark/) | External Android benchmark and baseline-profile harness |
| [`build-logic/`](build-logic/) and [`gradle/`](gradle/) | Build conventions, module dependency rules, version catalog, and dependency verification |
| [`tools/`](tools/) | Build verification and supporting development scripts |
| [`docs/`](docs/README.md) | Roadmap, architecture decisions, implementation records, and test evidence |
| [`new designs/`](new%20designs/README.md) | Active design references and brand assets |

Gradle enforces the dependency boundaries between app, feature, and core modules. See the
[architecture decision](docs/adr/0001-architecture-and-modules.md) before changing module ownership. The
[documentation index](docs/README.md) links the roadmap, original planning documents, and
historical design material.
