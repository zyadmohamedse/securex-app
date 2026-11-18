# Third-cycle engineering assessment

Follow-up: [authorized repairs and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
and [implementation learning guide](../learning/engineering-repairs-cycle-3.md).
The assessment below remains the historical pre-repair record.

16 October 2026. Current working tree, following the two platform-scan repair cycles.
Scope: whole Android app structure, with deeper tracing of settings/device/network/app inspection,
shared health, storage, presentation, build conventions and tests. The separate ML repository is excluded.
This cycle assesses and plans; it makes no application, test, dependency or build implementation changes.

**Overall engineering quality: 7.8/10.** The layers are organized well and support controlled growth.
The main weaknesses are repeated state-management logic, permissive health construction, historical
style debt, incomplete performance/device evidence and safeguards that need stronger automated tests.
Targeted repairs are justified; a rewrite or another layer/module framework is not.

These are reviewer judgments for the implemented scope, not measured quality percentages, app health
scores, security-detection accuracy or release approval. Real model integration remains intentionally
deferred and is not penalized as a missing implementation in this rating.

Read the [owner's learning guide and ordered repair plan](../learning/engineering-audit-cycle-3.md).
The [evidence summary](../testing/2026-10-16-engineering-audit-cycle-3.json) records measurements and limits.

## Ratings and rubric

5 means functional but costly/risky to change; 7 means a sound foundation with material remaining debt;
9 means strong design supported by broad regression and operational evidence. A 10 requires exceptional
evidence and very little material remaining debt. The ratings deliberately do not meet a target by assumption.

| Aspect | /10 | Weight | Evidence supporting the score | What limits it |
|---|---:|---:|---|---|
| Architecture and layer organization | 8.5 | 20% | Pure model/domain, adapter ports, app-owned cross-feature navigation, enforced module edges, Hilt swap points | Shared state orchestration repeats; guard has a diagnostic defect and no automated negative-test matrix |
| Scalability and extensibility | 7.5 | 15% | Bounded history/timeline/app inspection; lazy app list; provider interface and DI set; detector interfaces | Serialized refresh accumulates provider time; blocking platform reads are not a hard-deadline operation; no current inventory-scale measurements |
| Code hygiene and readability | 7.0 | 10% | Small files, explicit types, resource-based copy, most production imports explicit | 2,557 active style entries across 110 files; dense older constructors/control flow remain |
| Maintainability and technical debt | 7.0 | 15% | Useful conventions, shared design system, ADRs, focused policies | Same concurrency fixes repeated across three ViewModels; invalid model combinations and persisted enum-name coupling |
| Reliability and data evolution | 8.0 | 10% | Atomic health writes/events, tested real migration/rollback, serialized deletion, fail-closed consent, cancellation propagation | Construction relies on downstream normalization; enum renames can break reads; operation errors share a boolean |
| Testability and automated assurance | 8.0 | 10% | 220 passing reported tests; pure-domain, ViewModel, Room, Compose and privacy negative cases; CI gates exist | No branch-coverage report; negative architecture probes not in CI; host tests do not replace device evidence |
| Privacy and security engineering | 8.5 | 10% | No INTERNET, bounded coded health storage, transient inspection, opt-in redacted history, release privacy checks | Special-access compatibility backend and OEM scope need device evidence; signed/delivered acceptance remains open |
| Build reproducibility and delivery | 7.0 | 5% | Convention plugins, version catalog, wrapper distribution checksum, CI debug/release/style/privacy checks | No dependency verification/locking files found; Actions use version tags; local resource failures require ad hoc invocation setup |
| Documentation and explainability | 8.0 | 5% | Detailed ADRs, phase guides, two repair registers, explicit evidence limits | Release ledger's headline results are historical; raw supporting output is local/untracked; original planning PDFs unavailable |

The weighted total is 7.775, rounded to **7.8**. Weighting is an explicit assessment choice, not a
statistical model. Static architecture/readability judgments have stronger evidence than runtime
scalability and cross-device reliability. Scores can change after the planned checks; no future score is promised.

## Is it scalable?

**Structurally, yes, for the next planned features. Runtime scalability is only partially established.**

SecureX is offline-first. A larger user population does not create a shared SecureX server/database
capacity problem in this implementation. The relevant questions are device memory, UI responsiveness,
refresh latency, bounded storage and the cost of adding another check without changing existing policy.

| Dimension | Current evidence | Judgment |
|---|---|---|
| More users | Local processing/storage; no app-owned network backend | Server throughput is not applicable to this app's present design |
| More checks/features | Provider port, Hilt set, unique ownership guard, independent feature modules | Good extension points; adding a check still needs coordinated policy/resource/storage review |
| More local history | URL history and health events each retain the latest 100 rows | Bounded; no immediate reason to add paging or a remote database |
| Larger app reports | At most 200 inspected launcher packages; keyed lazy list | Sensible bound, not proof of smooth behavior on low-end/OEM devices |
| Slower platform services | IO adapters, cancellation checks between app reads, 5s provider and 10s inspection coroutine timeouts | Cancellation is cooperative; a blocking service call can outlast its nominal budget |
| More developers | Convention plugins, explicit module rules, phase ADRs | Good foundation; duplicated orchestration and untested guard branches increase coordination cost |

The three health providers are assessed sequentially under one mutex. Three cooperative 5s timeouts
could consume roughly 15s before repository overhead; this is a control-flow budget calculation,
not a measured refresh latency or guaranteed ceiling. PackageManager returns the candidate list
before the 200-package inspection cap is applied; that cap does not bound the initial platform query.

Existing macrobenchmarks measure startup and five-tab navigation. They do not establish refresh,
200-app search/detail, long timeline/history, memory, or matched Baseline Profile gains for this build.
The October 11–12 device measurements remain useful historical evidence, not measurements of cycle 2/3.

## Are the layers and code structure correct?

The intended dependency direction is present in the inspected source. No Android/AndroidX imports were
found in the 43 main model/domain Kotlin files. No feature imported another feature or `core:data`/
`core:ml` in the focused import scan. This is a source scan, not a complete compiled dependency proof.
The existing cycle-2 build passed, and a fresh cycle-3 negative probe rejected a forbidden variant edge.

| Area | Actual responsibility | Assessment |
|---|---|---|
| `core:model` | Typed facts, findings, verdict vocabulary | Correctly platform-independent; construction invariants need tightening |
| `core:domain` | Ports, assessment policies, refresh/use cases and projections | Security decisions stay here; no need to split each policy into another module |
| `core:data` | Android observations, Room/DataStore adapters and DI bindings | Correct adapter direction; no feature inventory persistence introduced |
| `core:ml` | Unavailable detector implementations and the future DI swap point | Correct isolation; no real/simulated model required for this audit |
| `core:security` | Redaction helper used by storage | Small cohesive privacy boundary, not a competing verdict engine |
| `core:ui` / `core:designsystem` | Shared result/health presentation and brand components | Valuable reuse; preserve the current allowed edges during any shared-state extraction |
| `feature:*` | Route, ViewModel, state and screen code | Feature boundaries hold; some files mix several presentation responsibilities |
| `app` | Composition, external input and cross-feature navigation | Appropriate composition root; 158-line NavHost is not a god object by size alone |
| `core:testing` / `benchmark` | Test-only fakes and external device harness | Must remain outside production dependencies |

General separation, single source of truth and state-driven UI align with the principles in the
[Android architecture guide](https://developer.android.com/topic/architecture). SecureX's approved
ports-and-adapters dependency direction remains the authority; this review does not replace it with
the exact dependency arrows used by another architecture example.

## Findings and debt register

Priority is scheduling guidance. P1 below is a release-evidence gate, not an invented observed exploit.
P2 items materially affect change safety or confidence; P3 items are lower-risk cleanup. Only C3-05
contains a newly reproduced diagnostic bug. The other items are confirmed structural debt or explicitly
identified evidence gaps/future risks, not nine newly discovered runtime failures.

### C3-01 — P2: Refresh/observer orchestration is duplicated

Evidence: [HomeViewModel](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeViewModel.kt),
[SecurityHealthViewModel](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityHealthViewModel.kt)
and [NetworkPostureViewModel](../../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPostureViewModel.kt).
The latter two have the same observer/refresh algorithm; Home varies names and ordering. Both earlier
cycles had to apply concurrency fixes to all three. This is concrete evidence of repeated maintenance cost.

Plan: extract a small shared presentation state holder, supplied with a scope, snapshot Flow,
refresh function and summary function. Keep thin feature ViewModels, feature-owned lifetimes, and
the repository as truth. `core:ui` can receive functions/model types without adding a domain edge.
Avoid a global mutable presenter or a ViewModel inheritance hierarchy. Separate read/write outcomes
so one operation cannot hide another's failure. Retain each feature's contract tests plus shared race tests.

### C3-02 — P2: Health construction permits contradictory states

Evidence: [HealthAssessment.kt](../../core/model/src/main/kotlin/com/securex/core/model/health/HealthAssessment.kt),
lines 28–34: outcome and observation are independent, with UNKNOWN as the default observation.
Cycle 2 proved why AVAILABLE + UNKNOWN/READ_ERROR + PASS is unsafe without normalization.
The consumers are now guarded; this is the remaining prevention debt, not a reopened claim that those fixes failed.

Plan: require explicit observation at new construction sites and add narrowly named assessed/unassessed
factories at the domain boundary. Keep tolerant raw storage decoding and conservative normalization.
Do not put Android or user-facing sentences in the model, or reject an old database by adding broad
constructor `require` calls. Preserve valid policy outputs, timestamps, coverage version and findings.
Test factory contracts and invalid raw tuples across refresh/coverage/Actions/timeline.

### C3-03 — P2: Persisted codes are coupled to Kotlin enum names

Evidence: [RoomHealthRepository](../../core/data/src/main/kotlin/com/securex/core/data/health/RoomHealthRepository.kt),
lines 30–31, 50–53 and 92–95; [RoomUrlHistoryRepository](../../core/data/src/main/kotlin/com/securex/core/data/history/RoomUrlHistoryRepository.kt)
also uses `.name`/`valueOf`. A future source rename can make an old row unreadable without changing a SQL table.
Current unknown-code behavior is deliberately recoverable and preserves data; no rename regression was observed.

Plan: freeze/document stored identifiers and add compatibility fixtures for the currently shipped codes.
Introduce explicit codecs or aliases when an actual rename/evolution is needed, retaining today's strings.
Any changed stored meaning/schema requires an ADR/migration and rollback tests. Never silently map an unknown
code to PASS, reset the database or drop an earlier finding to make a read succeed.

### C3-04 — P2: Runtime scale and cancellation budgets need evidence

Evidence: [RunSecurityHealthRefresh](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt),
lines 39–45; [AndroidAppInspector](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidAppInspector.kt),
lines 24–35; [StartupBenchmark](../../benchmark/src/main/java/com/securex/benchmark/StartupBenchmark.kt)
and [NavigationBenchmark](../../benchmark/src/main/java/com/securex/benchmark/NavigationBenchmark.kt).
Bounds and IO dispatch exist, but no current scale benchmark covers these workloads. URL/SMS rule work
also runs synchronously before/after detector suspension, bounded to 2,048/6,000 input units and five links.
This is not evidence of an ANR, memory leak or slow detector.

Plan: measure synthetic 0/50/200-app reports, search/detail, full 100-row history/timeline and refresh
on representative devices. Record latency, frames, allocation/memory and cancellation behavior. Set
acceptance budgets before comparison. Add deterministic slow-provider cancellation tests. The URL detector
already documents main safety; make the SMS detector contract equally explicit before future integration.
Optimize measured bottlenecks only; preserve serialized refresh/deletion and valid verdict policy.
Do not parallelize all platform reads or wrap blocking Binder work in a detached coroutine and call it cancelled.

The cooperative timeout limitation is documented by [Kotlin withTimeout](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines/with-timeout.html).

### C3-05 — P3 diagnostic bug; P2 prevention gap: Guard errors and tests

Evidence: [ArchitectureGuard.kt](../../build-logic/convention/src/main/kotlin/com/securex/buildlogic/ArchitectureGuard.kt),
lines 21–27. A new audit-only init script injected `:feature:settings -> :core:data` into
`debugImplementation`. Configuration correctly failed, but the error ended in **`(data)`**, not
`(debugImplementation)`: nested `name` resolves to the dependency name. The guard is enforcing the
edge; this diagnostic defect is not a bypass.

No convention-plugin TestKit test suite or CI negative-edge matrix was found. The existing manual
negative probe targets benchmark; the new probe verifies a normal forbidden adapter edge in a variant.

Plan: capture the configuration name before entering the dependency callback. Add focused TestKit
cases for allowed edges, forbidden feature/adapter edges, production testing/benchmark edges and variant
configurations. Assert diagnostic owner/destination/configuration as well as failure. Run them in CI.
Do not loosen the allowlist or the test-only boundary. The probe's raw failed Gradle run is expected;
its initial assertion also failed because it expected the correct configuration name. Both are retained.

### C3-06 — P3: Active style debt remains hidden behind a historical baseline

Evidence: a fresh read-only ktlint scan over 266 selected Kotlin/build files found **2,557 entries in
110 files**, including **1,250 entries in shipping main Kotlin**. The unchanged baseline lists **6,134
entries in 176 files**; it is a historical exemption set, not today's violation count. Most active rules
are wrapping/line length, not security bugs. Three shipping Kotlin wildcard imports remain.

Plan: format small cohesive areas in separate behavior-neutral batches, then prune resolved exemptions
without adding any. Review positional security/result construction and dense flow code manually.
Record active counts before/after; keep style and logic changes separate. Passing the baseline gate
does not mean all code is formatted. Do not mass-reformat the entire dirty tree in this assessment.

### C3-07 — P2: Dependency and CI action integrity has incomplete protection

Evidence: versions are centralized and the wrapper distribution has a SHA-256 checksum. No Gradle
verification metadata or dependency lock state was found. CI uses `actions/*@v4` tags. This is a
reproducibility/supply-chain hardening gap, not evidence of a compromised dependency or known CVE.

Plan: pin CI actions to reviewed commit SHAs with readable version notes. Evaluate locking of relevant
resolvable app/convention configurations and review verification metadata against trusted artifacts.
Do not trust freshly generated checksums solely because a download succeeded. Document controlled
updates and verify a clean checkout/cache path in CI. No blind dependency upgrades are proposed.
[Gradle locking](https://docs.gradle.org/current/userguide/dependency_locking.html) controls resolved
versions; [dependency verification](https://docs.gradle.org/current/userguide/dependency_verification.html)
addresses artifact integrity. They solve different problems; wrapper verification is already present.

### C3-08 — P1 before release: Changed-build acceptance evidence is incomplete

Evidence: [cycle-2 verification](../testing/2026-10-16-platform-scan-cycle-2-validation.json),
[device record](../testing/phase-9-device-record.md), [release ledger](../release/phase-9-gates.md)
and [CI workflow](../../.github/workflows/android.yml). CI builds instrumented/benchmark APKs but
does not run a device/emulator job. Historical one-device evidence exists, but no cycle-2 repaired-build
device run was completed. There is no branch-coverage report; 220 tests is not a coverage percentage.

Plan: automate a bounded emulator smoke suite for navigation/share/lifecycle/storage where practical;
retain manual OEM, real Settings/permissions, network, TalkBack, Arabic/English, theme and font checks.
Add branch reporting for critical domain/state/storage contracts if compatible with the toolchain;
use uncovered decisions to choose meaningful tests, not a fabricated universal threshold. Complete
signed/delivered acceptance under the existing release plan. Missing device evidence is a gate, not a pass.

### C3-09 — P2 reproducibility debt; P3 documentation debt: Audit workflow is local

Evidence: cycle-2 host/release logs record temp-disk exhaustion and native-allocation failure before
successful reruns. The test-temp init script lives in `output/`; `git ls-files output` returns no files.
The existing low-memory helper is reusable, but temp handling and report aggregation remain invocation-specific.
The release ledger still presents October 12 results (176/52 historical full suite, 6,134 historical style entries).
Newer guides distinguish dates, but no single latest-evidence link joins the ledger to cycles 1–3.

Plan: promote the reviewed temp/report orchestration into a parameterized development script under
`tools/` with explicit failure exits and no persistent OS changes. Keep concise portable results under
`docs/testing`; raw local diagnostics and snapshot/temp trees should have reviewed ignore rules.
Refresh the release ledger with dated links while retaining historical evidence. Validate referenced files
from a clean checkout; do not commit native temp binaries, raw inventories or another audit source tree.
The whole working tree contains substantial pre-existing uncommitted work; this audit does not attribute
that work to cycle 3 or claim remote CI has tested it.

## Cohesion, SOLID and complexity judgment

- Single responsibility is generally good across domain policies, adapters and small ViewModels.
  `QrScannerScreen.kt` is 305 lines and mixes permission UI, camera binding/analyzer and cleanup. Review
  those lifecycle responsibilities, but split only after lifecycle tests justify a useful boundary.
- Dependency inversion is a strength: domain ports are implemented by adapters, and DI chooses them.
  Feature independence is enforced. More interfaces around simple pure functions would add ceremony.
- Open/closed design is partial: providers/detectors are replaceable, but a new health check deliberately
  touches IDs, policy, resource mapping and persistence compatibility. A checklist plus exhaustive mapping
  tests is preferable to an untyped dynamic plugin registry for 13 fixed check IDs.
- DRY is weakest in shared health orchestration (C3-01). Similar button/row layouts are often harmless;
  consolidate behavior with repeated bug-fix cost first.
- KISS/YAGNI: bounded 100-row lists do not currently need remote storage, paging everywhere, event sourcing,
  microservices or a new module per check. Keep Actions as a projection, not a second findings database.
- In-memory raw content and transient app inventories are intentional privacy choices. Do not count their
  absence from saved state as missing persistence and then introduce durable sensitive state.

## Verification and boundaries

The inventory contains **264 selected Kotlin/Kotlin-script files**, plus two root scripts in the style
scan. Shipping app/core/feature main Kotlin: **143 files, 9,660 lines, median 50 lines**, including
comments/blank lines. Excluded from that shipping figure: six `core:testing` main files, five benchmark
harness main files, nine convention-plugin main files, tests/debug sources and build scripts.
There are **20 application-project modules** and **68 test-source Kotlin files** in the inventory;
neither count is a quality score. Only one shipping file exceeds 300 lines. No AST-based cyclomatic
complexity, duplication percentage, branch coverage or change-frequency metric was measured.

New execution: unbaselined read-only style scan (exit 1 expected), forbidden variant-dependency probe
(build failure expected; diagnostic mismatch confirmed), static import/inventory/source-hash checks,
and official-source review. All 187 cycle-2 source/resource/ADR hashes matched before this assessment.
No fresh full build/test/lint/device run was necessary for this documentation-only cycle; **220 tests,
15 zero-issue lint reports and debug/release/privacy passes are explicitly cycle-2 evidence**.
No remote CI result, new device result, performance metric or original Phase 0/0.5 PDF review is claimed.

Local detailed evidence: `output/engineering-cycle-3-inventory.json`, `engineering-cycle-3-style.xml`,
`engineering-cycle-3-style.log`, `engineering-cycle-3-forbidden-edge.log`,
`engineering-cycle-3-forbidden-edge-result.txt`, and `engineering-cycle-3-source-hashes.csv`.
The JSON under `docs/testing` retains portable totals; raw output files remain local.
