# SMS classification · Desktop research

20 December 2026 · [Benchmark index](README.md) · [Aggregate counts and metrics](sms-results.csv)

The app currently uses [message rules](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsEvidenceRules.kt) and link evidence. Its [SMS model binding](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) reports unavailable. The results below describe offline research candidates only.

## Cycle 116 · Completed review

The main historical replay used 2,637 phishing and 4,348 routine English messages, and 748 phishing and 484 routine Modern Standard Arabic messages. The comparison baseline is Cycle 114.

| Language and method | Accuracy | Precision | Recall | F1 | Caught | Routine false alerts |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| English baseline | 92.41% | 93.26% | 86.12% | 89.55% | 2,271 | 164 |
| English agreeguard0.8 | 92.43% | 93.30% | 86.12% | 89.57% | 2,271 | 163 |
| Arabic baseline | 87.74% | 99.34% | 80.35% | 88.84% | 601 | 4 |
| Arabic conservative | 87.82% | 99.50% | 80.35% | 88.91% | 601 | 3 |

Each candidate removed one routine false alert. Neither language consistently met both proposed recall and false-alert targets across evaluation panels. The research retained the comparison baseline.

The main table excludes ordinary spam. With the 765 English spam messages included as negatives, agreeguard0.8 raised 306 warnings on spam. Its accuracy was 89.23% and precision was 82.88%. The Arabic main panel contained no spam.

## Cycle 117 · Provisional grouped evaluation

These are internal grouped results available during development. The [CSV](sms-results.csv) includes every grouped variant, the baseline and separate spam counts. The evaluation uses historical examples. It does not establish performance on fresh incoming messages.

| Language and method | Accuracy | Precision | Recall | F1 | Routine false alerts | Spam warnings |
| --- | ---: | ---: | ---: | ---: | ---: | ---: |
| English retain | 92.04% | 92.35% | 86.04% | 89.09% | 188 | 115 |
| English inbox | 88.09% | 96.40% | 71.10% | 81.84% | 70 | 53 |
| English routine | 92.40% | 94.06% | 85.25% | 89.44% | 142 | 304 |
| English spam | 91.78% | 93.32% | 84.26% | 88.56% | 159 | 105 |
| Arabic retain | 90.99% | 99.23% | 85.83% | 92.04% | 5 | — |
| Arabic inbox | 90.67% | 99.22% | 85.29% | 91.73% | 5 | — |
| Arabic routine | 87.58% | 99.34% | 80.08% | 88.68% | 4 | — |
| Arabic spam | 87.74% | 99.34% | 80.35% | 88.84% | 4 | — |

Arabic retain caught 41 more phishing examples than baseline with one additional routine false alert. English inbox reduced routine false alerts from 164 to 70 but missed 396 more phishing examples. No deployment decision follows from these comparisons.

### Measurement notes

Source records in the separate SMS workspace are `phase-sms-coverage116.md`, `figures/coverage116-scores.csv` (main) and `figures/reliable117-review.csv` (grouped). Language codes are en for English and msa for Modern Standard Arabic. Percentages in the main columns use phishing and routine messages. Columns beginning with all_ include spam as a negative. Recall uses all phishing examples in the panel.
