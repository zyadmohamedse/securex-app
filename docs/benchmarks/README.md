# Detector benchmarks

Updated 20 December 2026. These are recorded evaluations from the separate research workspace. Only aggregate measurements are included here. The [Android benchmark module](../../benchmark/README.md) covers startup and navigation.

| Capability | Android status | Evidence |
| --- | --- | --- |
| URL analysis | Cycle 19, `url-local-4`, verified on a debug handset | [App replay and phone performance](url.md) |
| Online URL reputation | Optional enrolled debug pilot | [Archived responses and live timing](url.md) |
| SMS text classification | Android uses phrase rules and link evidence. Model work continues on desktop. | [Cycle 116 and provisional Cycle 117](sms.md) |

The [detector bindings](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) identify the implementation used by the app. Desktop SMS scores cannot be attributed to the Android feature.

## Reading a result

Recall divides caught phishing examples by all phishing examples. Precision divides true phishing warnings by all phishing warnings in the stated evaluation. The false-positive rate divides false warnings by the number of negative examples. The treatment of spam, incomplete checks and uncertain results matters.

For each update, record the version, evaluation date, platform, label counts, exclusions and source report. Compare versions on the same examples. Keep raw inputs, keys, private datasets and per-message predictions outside the repository.
