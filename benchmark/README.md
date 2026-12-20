# Android performance tests

This Gradle module measures the Android application. For classification quality, URL inference timing and SMS experiments, see the [detector benchmarks](../docs/benchmarks/README.md).

| Entry point | Purpose |
| --- | --- |
| [StartupBenchmark](src/main/java/com/securex/benchmark/StartupBenchmark.kt) | App launch measurements |
| [NavigationBenchmark](src/main/java/com/securex/benchmark/NavigationBenchmark.kt) | Navigation performance |
| [PrimaryNavigation](src/main/java/com/securex/benchmark/PrimaryNavigation.kt) | Shared interaction sequence |
| [BaselineProfileGenerator](src/main/java/com/securex/benchmark/BaselineProfileGenerator.kt) | Baseline profile generation |
| [CameraPermissionDeviceTest](src/main/java/com/securex/benchmark/CameraPermissionDeviceTest.kt) | Device permission behavior |

Record the device, Android version, build variant, commit and run conditions with each measurement. A successful APK build only verifies packaging.
