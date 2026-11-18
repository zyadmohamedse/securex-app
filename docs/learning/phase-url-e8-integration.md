# URL local-model integration

17 November 2026.

The validated local E8 engine is connected through UrlThreatDetector in core:ml and is installed in the Galaxy A15 debug build. Arabic and English coverage labels describe the local URL-text assessment. The real scan-screen test passed on Android 14 in Arabic/light mode with public and reserved synthetic inputs.

The APK build, 103 existing focused unit regression tests, and Android lint completed successfully. Touched Kotlin files passed style checks. Repository-wide style violations in other files remain. The existing typed APK-check route needed the app module's Kotlin serialization plugin to fix a navigation startup crash found by the device test.

The [full implementation guide](../../SecureX-ML/docs/learning/e8-app-integration.md) records the objective, detector and asset files, decisions, reproduction commands, screenshots, package-size figure, test receipts, and remaining limitations. Live Web Risk, end-to-end latency, peak app memory, battery, release shrinking, and remaining device UI configurations are pending.