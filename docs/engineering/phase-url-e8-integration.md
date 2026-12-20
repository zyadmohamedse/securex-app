# URL local-model integration

## Current Android package · 19 December 2026

The application ships Cycle 19, identified as `url-local-4`. The [manifest](../../core/ml/src/main/assets/e8/manifest.json) lists five assets and their SHA-256 digests. Each matched the packaged bytes in the debug APK installed on the Samsung SM-A155F. The learned policy is included in the repository. No training checkout or external API key is required for local inference.

[DetectorModule](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) binds the URL interface to [E8UrlThreatDetector](../../core/ml/src/main/kotlin/com/securex/core/ml/e8/E8UrlThreatDetector.kt). The detector uses the [policy reader](../../core/ml/src/main/java/com/securex/core/ml/e8/E8Policy.java). Domain code combines evidence with the outcome of an optional reputation lookup. [The integration test](../../app/src/test/kotlin/com/securex/E8MobilePolicyTest.kt) checks the packaged detector and reputation states without a live service.

The historical measurements below apply to earlier versions. Asset verification establishes which model shipped. It provides no estimate of population accuracy.

## Original integration · 17 November 2026

The validated local E8 engine is connected through UrlThreatDetector in core:ml and is installed in the Galaxy A15 debug build. Arabic and English coverage labels describe the local URL-text assessment. The real scan-screen test passed on Android 14 in Arabic/light mode with public and reserved synthetic inputs.

The APK build, 103 existing focused unit regression tests, and Android lint completed successfully. Touched Kotlin files passed style checks. Repository-wide style violations in other files remain. The existing typed APK-check route needed the app module's Kotlin serialization plugin to fix a navigation startup crash found by the device test.

The full implementation guide (separate research workspace) records the objective, detector and asset files, decisions, reproduction commands, screenshots, package-size figure, test receipts, and remaining limitations. Live Web Risk, end-to-end latency, peak app memory, battery, release shrinking, and remaining device UI configurations are pending.

## December 17, 2026 | url-local-3 debug pilot

The user requested integration of the extended URL model cycle. Training and selection stayed in SecureX-ML. E8UrlThreatDetector now uses the local E8Policy Java scorer and a 69,988-byte binary containing two decision forests. HTTP uses the new structure-aware classifier and HTTPS uses Improved Standard. The scan UI, domain verdicts, existing online configuration and daily limit remain unchanged.

The APK was assembled and signature-checked. Domain and ML tests, ML lint and three focused Robolectric tests passed. The Android host replay returned an explicit correct verdict on 10,644 of 11,244 saved hybrid cases and 6,676 of 8,000 local cases. The phone was unavailable for physical verification. Earlier device screenshots belong to the previous engine. The full experiment report (separate research workspace) includes source changes, reproduction commands, measurements, chart, limitations and rollback location.
