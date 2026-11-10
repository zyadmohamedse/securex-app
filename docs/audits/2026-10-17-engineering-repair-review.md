# Third-cycle engineering repair review

17 October 2026; validation resumed 18 October. Repairs were authorized for all nine findings in the
[16 October assessment](2026-10-16-engineering-audit-cycle-3.md), within existing phases.
The [learning guide](../learning/engineering-repairs-cycle-3.md) explains the implementation,
tradeoffs, failed attempts and reproduction commands. No new scan capability or risk policy was added.

## Finding disposition

| Finding | Repair and evidence | Remaining limit |
|---|---|---|
| C3-01 | Shared feature-scoped health controller; independent read/save failures; retry repeats the failed operation; four direct controller regressions plus existing feature suites | Device lifecycle acceptance pending |
| C3-02 | Explicit observations and checked construction of new policy facts; contradictory legacy records still normalize conservatively; two construction regressions | Raw storage constructor intentionally remains tolerant |
| C3-03 | Literal persisted-code and check-domain compatibility fixtures freeze current contracts | Future vocabulary changes still require a migration/compatibility decision |
| C3-04 | Cooperative provider-budget and parent-cancellation regressions; synthetic 50/200-app interaction cases; main-safety contract documented | **Partially closed:** current-build latency, frame and memory measurements pending |
| C3-05 | Correct configuration name in guard diagnostics; seven positive/negative TestKit contracts; CI gate | Does not prove every possible future Gradle plugin is safe |
| C3-06 | Handwritten Kotlin/Gradle formatting and explicit imports; empty style baseline; style gate passes | Readability remains a review judgment, not a formatter score |
| C3-07 | Strict dependency locks/checksums, pinned Actions, independent official-origin review of 1,280 artifact entries and isolated bad-checksum rejection | Checksums do not establish vulnerability freedom or publisher identity |
| C3-08 | Domain branch reporting; instrumented/benchmark build gate; configured API 30 CI smoke job | **Partially closed:** remote CI execution and current-build device/release acceptance pending |
| C3-09 | Bounded repeatable verification scripts, portable reports, dated evidence links and this repair guide | Original planning PDFs remain unavailable |

All identified code repairs are implemented. C3-04 and C3-08 retain evidence work, as the owner
explicitly requested host checks with device checks pending. This review does not claim that every
possible bug has been eliminated or that Phase 9 is fully validated.

## Revised engineering judgment

The original rubric and weights are retained. These scores assess engineering, not security-health
verdicts, detection accuracy, measured quality percentages or release approval.

| Aspect | Before | After /10 | Weight | Basis and limit |
|---|---:|---:|---:|---|
| Architecture and layer organization | 8.5 | 8.8 | 20% | Shared presentation orchestration; unchanged dependency direction; automated forbidden-edge contracts |
| Scalability and extensibility | 7.5 | **7.5** | 15% | Bounded work and new cancellation/scale regressions improve confidence; no measured current-build latency, memory or frame budget |
| Code hygiene and readability | 7.0 | 8.6 | 10% | No style exemptions; explicit imports and clearer constructors/control flow; formatter success is not universal design proof |
| Maintainability and technical debt | 7.0 | 8.6 | 15% | One refresh state machine, checked policy output, frozen compatibility vocabulary and repeatable verification |
| Reliability and data evolution | 8.0 | 8.5 | 10% | Error races/retry covered, cancellation preserved, real native migration passes, legacy tolerance retained |
| Testability and automated assurance | 8.0 | 8.4 | 10% | 238 host tests, guard contracts, domain coverage and negative integrity/privacy probes; device/remote execution remains open |
| Privacy and security engineering | 8.5 | 8.6 | 10% | Existing offline/storage boundaries preserved; release privacy probes plus dependency integrity checks; no signed-delivery claim |
| Build reproducibility and delivery | 7.0 | 8.5 | 5% | Locked dependencies, verified artifacts, pinned Actions and repeatable host/release gates; cross-host CI and signing acceptance pending |
| Documentation and explainability | 8.0 | 8.5 | 5% | Code tour, repair register, portable evidence, historical/current links and visible pending checks |

The weighted total is **8.435, rounded to 8.4/10** (previously 7.775 → 7.8).
Every other aspect now exceeds 8 under this rubric. Scalability remains 7.5 because its missing
measurements cannot be supplied by source review or synthetic interaction assertions.

## Remaining evidence plan

1. On the repaired build, measure repeated explicit refresh with cooperative slow/failing providers,
   actual platform-service delays and repeated cancellation. Record timing distributions and device conditions.
2. Measure 50/200-item inspection search/details and bounded history/timeline journeys: frames,
   retained memory and response time. Synthetic fixtures must remain isolated from real inventories.
3. Complete AR/EN, light/dark, large-text, narrow/landscape, TalkBack, real permissions/Settings,
   default-network/VPN transitions, rotation/process-death and repeated-share checks as applicable.
4. Observe the configured CI/emulator run; complete separate signing, delivered update/backup and
   OEM/API acceptance. Preserve the older phone observations as historical evidence.

Define acceptance budgets before measuring; use the evidence to choose targeted fixes. Re-rate
scalability only after those results. No background scan, sensitive permission or policy change is
authorized merely to improve a rating.

## Verification record

The [portable host reports](../testing/engineering-repairs-host.json) and
[coordinated validation record](../testing/2026-10-17-engineering-repairs-validation.json)
record gate outcomes, artifact identity and limits. The guide retains failures including the long
native-test path, missing initial locks and disk exhaustion during APK construction.
