# SecureX

Privacy-first, offline-first Android security-health companion (graduation project).

- **Checks links and messages** for phishing on the device.
- **Explains** device protection, privacy, network and app-trust findings in plain Arabic and English.
- **No internet permission:** nothing leaves the phone.

| | |
|---|---|
| Status | Phase 2 (platform: onboarding, settings, language, dark mode, CI) complete. ML models are integrated later behind detector interfaces. |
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
```

The ML training work lives in a separate repository (`SecureX-ML`).
