# SecureX codebase guide

Use the [Kotlin file index](KOTLIN-INDEX.md) to look up individual files and their declarations.

```text
SecureX/
├── app/            Android entry points, navigation and dependency wiring
├── feature/        Screens and screen state organized by capability
├── core/           Models, policy, adapters, detectors, shared UI and test helpers
├── benchmark/      Separate test APK for performance and baseline profiles
├── build-logic/    Gradle conventions and architecture checks
├── gradle/         Version catalog, checksums, locking rules and wrapper
├── .github/        Build, lint and emulator CI
├── config/         Kotlin style baseline and build tool settings
├── tools/          Verification scripts, test fixtures and design utilities
├── docs/           Roadmap, decisions, audits and release evidence
├── Documentation/  Original planning and detection specification PDFs
├── new designs/    Active design references and brand assets
└── old designs/    Historical design work
```

[settings.gradle.kts](../settings.gradle.kts) registers modules and repositories.
[build.gradle.kts](../build.gradle.kts) sets common build tasks.
[gradle.properties](../gradle.properties) configures Gradle and AndroidX.
[libs.versions.toml](../gradle/libs.versions.toml) defines dependency and plugin versions.
Lockfiles record selected versions. [verification-metadata.xml](../gradle/verification-metadata.xml) pins checksums.
[gradlew](../gradlew) and [gradlew.bat](../gradlew.bat) launch the pinned wrapper.
[AGENTS.md](../AGENTS.md) and [PRODUCT.md](../PRODUCT.md) describe engineering constraints and the product.

Inside an Android module, `src/main/kotlin` is production code, `src/main/res` is Android resources,
`src/main/assets` is packaged data, and `AndroidManifest.xml` declares components and permissions.
Arabic strings are in `res/values` and English in `res/values-en`. `res/drawable` contains icons
and artwork, and `res/xml` contains platform configuration. `src/test` runs on the host.
`src/androidTest` runs on Android. `src/debug` and `src/release` contain variant-specific code.
Local `build/`, `output/`, `.gradle/`, `.idea/` and `local.properties` are ignored.
`SecureX-ML/` is a separate repository.

## App entry points

| Path under [app/src/main/kotlin/com/securex](../app/src/main/kotlin/com/securex) | Responsibility |
| --- | --- |
| `SecureXApplication.kt` | Starts Hilt and schedules cleanup of an interrupted APK inspection |
| `MainActivity.kt` and `MainActivityViewModel.kt` | Start Compose, load preferences and hold pending share data in memory |
| `share/SharedAnalysisIntake.kt` | Validates external plain-text shares, rejects restoration and routes a URL or message |
| `privacy/TaskPreviewProtection.kt` | Applies the Recents preview policy |
| `ui/` | Navigation shell, layout adaptation and recoverable startup failure |
| `navigation/` | Destinations, the NavHost, Android settings handoffs and the APK picker route |
| `applock/` | Android Accessibility service, private lock activity, biometric prompt and system integration |

The [app manifest](../app/src/main/AndroidManifest.xml) declares the launcher/share activity, App Lock
components, permissions and backup policy. `baseline-prof.txt` and `startup-prof.txt` guide optimization.

## Where each feature lives

Feature Kotlin files sit under `feature/<module>/src/main/kotlin/com/securex/feature/<module>/`.

| Area | Module and first files to open | Behind the screen |
| --- | --- | --- |
| First run | [onboarding](../feature/onboarding/) · `WelcomeScreen.kt`, `SetupScreen.kt` | `OnboardingViewModel` saves progress through preferences |
| Home | [home](../feature/home/) · `HomeScreen.kt`, `HomeViewModel.kt` | `OverviewProjection` converts the latest health snapshot into dashboard sections |
| Device and Content hubs | [analyze](../feature/analyze/) · `DeviceScreen.kt`, `AnalyzeScreen.kt` | App NavHost connects the entry points |
| APK check | [analyze/apk](../feature/analyze/src/main/kotlin/com/securex/feature/analyze/apk/) · `ApkInspectionScreen.kt`, `ApkInspectionViewModel.kt` | `core:data/apk` reads and fingerprints the selected APK. `core:domain/apk` defines its evidence |
| Permissions | [permissioninspector](../feature/permissioninspector/) · `PermissionInspectorScreen.kt`, `PermissionInspectorViewModel.kt` | `core:data/health/AndroidAppInspector.kt` supplies scoped Android observations |
| App Lock | [applock](../feature/applock/) · `AppLockScreen.kt`, `AppLockViewModel.kt` | `app/applock` owns Android entry points. `core:data/applock` verifies credentials and stores encrypted lock state |
| Network and firewall | [wifianalyzer](../feature/wifianalyzer/) · `NetworkRoute.kt`, `NetworkPostureViewModel.kt`, `InternetAccessViewModel.kt` | `core:data/network` handles diagnostics, traffic totals and local VPN rules. `core:domain/network` defines the contracts |
| Link scan | [urlscanner](../feature/urlscanner/) · `UrlScannerRoute.kt`, `UrlScannerViewModel.kt`, `LinkResultPage.kt` | `AnalyzeUrlUseCase.kt` collects evidence and `RiskVerdictPolicy.kt` decides what to show |
| QR scan | [urlscanner/qr](../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/) · `QrScannerScreen.kt`, `QrFrameDecoder.kt`, `LuminancePlane.kt`, `QrDestinationPage.kt` | Camera and permission UI, QR decoding, image bounds and destination review. The link scan runs after confirmation |
| SMS scan | [smsscanner](../feature/smsscanner/) · `SmsScannerScreen.kt`, `SmsScannerViewModel.kt`, `SmsResultPage.kt` | `AnalyzeSmsUseCase.kt` normalizes input and analyzes extracted links |
| Device assessment and Actions | [securityscore](../feature/securityscore/) · `SecurityHealthViewModel.kt`, `ActionCenterViewModel.kt` | `RunSecurityHealthRefresh.kt` runs health checks. `ProjectHealthActions.kt` derives actions |
| Settings and data controls | [settings](../feature/settings/) · `SettingsNavigation.kt`, `SettingsViewModel.kt`, `DataControlsScreen.kt` | DataStore settings, Room URL history and Room health storage |
| Awareness | [awareness](../feature/awareness/) · `AwarenessScreen.kt` | In-app guidance and learning content |

## Core modules and dependency direction

| Module | Responsibility |
| --- | --- |
| [model](../core/model/) | Pure Kotlin types such as `ThreatSignal`, `RiskVerdict` and health findings |
| [domain](../core/domain/) | Pure Kotlin use cases, policies and contracts grouped by capability |
| [data](../core/data/) | Android, Room, DataStore, Keystore and networking adapters. `di/DataModule.kt` binds them to contracts |
| [ml](../core/ml/) | Detector implementations. `di/DetectorModule.kt` selects implementations |
| [security](../core/security/) | Reusable security transformations such as host-only URL redaction |
| [designsystem](../core/designsystem/) | Theme, icons, motion and reusable Compose components |
| [ui](../core/ui/) | Shared content and result presentation built on the design system |
| [testing](../core/testing/) | Fakes and coroutine helpers used by tests |

The app assembles the features and adapters. A feature uses shared UI, domain and model modules.
The domain uses model types. Data, detector and security implementations use domain contracts.
Cross-feature routes go through the app. These rules are enforced by the
[Gradle architecture guard](../build-logic/convention/src/main/kotlin/com/securex/buildlogic/ArchitectureGuard.kt).
The tradeoffs are recorded in the [architecture decision](adr/0001-architecture-and-modules.md).

## Prepare for the defense

- **Trace a URL end to end.** Show `SharedAnalysisIntake` or the QR screen, `UrlScannerViewModel`,
  `AnalyzeUrlUseCase` and `RiskVerdictPolicy`. Explain what happens when online reputation is unavailable.
- **Explain why App Lock spans three modules.** The app handles Android entry points, the feature
  handles input and countdown state, and the repository verifies the credential and persists the deadline.
- **Pick evidence that matches the claim.** Unit tests cover policy, Robolectric tests cover simulated
  Android behavior, and instrumented tests cover runtime behavior. See the [security report](audits/2026-12-12-hardening-results.md).
- In Android Studio, switch the project pane to **Project** for physical folders. Use **Navigate → File**
  to find a named file and open its matching test.
