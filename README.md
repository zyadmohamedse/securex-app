# SecureX

SecureX is a privacy-first Android security health app and graduation project. It helps people
review device and network settings, check suspicious content, and understand the evidence behind
each finding. The interface supports Arabic by default, English, and light and dark themes.

**Project status** · Phase 9 hardening and release preparation. See the
[release gate ledger](docs/release/phase-9-gates.md) for device, accessibility, signing, and Play
readiness.

**9 December field-test fixes** · Device Permissions lists reported enabled special access and
keeps ordinary grants browsable by permission. Network Overview and Activity show adaptive live
traffic rates, and Activity shows the byte counts behind each reading.
[Implementation and verification](docs/learning/phase-9-permission-traffic-2026-12-09.md).

## What SecureX does

| Workspace | What you can do |
| --- | --- |
| **Home** | Review the latest saved assessment, its coverage, and the findings that need attention. Open content checks directly. |
| **Device** | Review security settings and visible app permissions. Configure opt-in App Lock with a PIN or pattern and supported Android biometrics. |
| **Network** | Review the default connection, view local traffic totals, and manage app internet access through a local VPN firewall. Optional diagnostics depend on the selected check and available configuration. |
| **Content** | Check a link or QR destination, review suspicious SMS text with local rules, and inspect a selected APK against the bundled fingerprint catalog and supported publisher reference. |
| **Settings** | Change language and appearance, manage history and local assessment data, and review privacy information. |

## Privacy and scope

- Link analysis uses the bundled E8 detector on the phone. An enrolled debug pilot can request
  an online reputation check after the user sees the disclosure and chooses **Check link**.
  [URL pilot guide](docs/learning/phase-url-combined-scan.md) · [ADR-0016](docs/adr/0016-server-backed-url-phishing-detection.md)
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

Open the repository in Android Studio, install the configured Android SDK, and use Android
Studio’s bundled JDK for Gradle. GitHub CI uses JDK 25. The repository includes the Gradle wrapper.

```bash
./gradlew assembleDebug
# With an emulator or USB-debugging device connected:
./gradlew :app:installDebug
```

The debug APK is generated in `app/build/outputs/apk/debug/`. On Windows PowerShell, use
`.\gradlew.bat assembleDebug`.

## Verify changes

```bash
./gradlew testDebugUnitTest :core:domain:test :core:security:test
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

Use the [codebase guide](docs/CODEBASE.md) to trace a feature from screen to policy and storage.
The [Kotlin file index](docs/KOTLIN-INDEX.md) lists the production and test files by module.

Use the [codebase guide](docs/CODEBASE.md) to trace a feature from screen to policy and storage.
The [Kotlin file index](docs/KOTLIN-INDEX.md) lists the production and test files by module.

| Path | Responsibility |
| --- | --- |
| [`app/`](app/) | Application entry points, navigation, and dependency wiring |
| [`feature/`](feature/) | Screens, ViewModels, and UI state by feature |
| [`core/`](core/) | Shared models and domain policy, Android adapters, detector integrations, UI, design system, and test utilities |
| [`benchmark/`](benchmark/) | External Android benchmark and baseline-profile harness |
| [`build-logic/`](build-logic/) and [`gradle/`](gradle/) | Build conventions, module dependency rules, version catalog, and dependency verification |
| [`tools/`](tools/) | Build verification and supporting development scripts |
| [`docs/`](docs/README.md) | Roadmap, architecture decisions, learning guides, and test evidence |
| [`new designs/`](new%20designs/README.md) | Active design references and brand assets |

Gradle enforces the dependency boundaries between app, feature, and core modules. See the
[architecture decision](docs/adr/0001-architecture-and-modules.md) and
[development rules](AGENTS.md) before changing module ownership. The
[documentation index](docs/README.md) links the roadmap, original planning documents, and
historical design material.
