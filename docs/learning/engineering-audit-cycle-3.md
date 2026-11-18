# Learn the third engineering audit and repair plan

Follow-up: [authorized repairs and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
and [implementation learning guide](../learning/engineering-repairs-cycle-3.md).
The assessment below remains the historical pre-repair record.

16 October 2026. This cycle is an assessment and plan, with no implementation repairs applied.
Read the [full assessment and finding register](../audits/2026-10-16-engineering-audit-cycle-3.md)
and [portable evidence record](../testing/2026-10-16-engineering-audit-cycle-3.json).

## What the rating means

**Overall: 7.8/10. Architecture/layers: 8.5. Scalability: 7.5. Hygiene: 7.0.
Maintainability/debt: 7.0.** The full register includes reliability, testing, privacy, delivery and
documentation ratings, weights and reasons. The total is a weighted engineering judgment.
It is not the app's device-health score, model accuracy or a percentage of code proven correct.

The foundation is good enough to improve incrementally. You do not need to replace MVVM,
Room, Hilt, Compose, the domain ports or the feature-module layout. The weakness is that some
cross-cutting behavior and verification practices have not caught up with the growing feature set.

Scalability has two meanings here. Architectural scalability means adding a check without breaking
other features. Runtime scalability means handling the largest allowed workload smoothly on a
real device. SecureX has good evidence for the first and incomplete evidence for the second.
There is no shared application server to capacity-test in the current offline design.

## How this investigation was performed

1. Read the development rules, roadmap, previous repair registers, ADR context and release evidence.
2. Inventoried handwritten Kotlin/build files, excluding generated sources and the separate ML repository.
3. Traced module dependencies, navigation ownership, domain policies, provider calls, state collection,
   refresh/deletion serialization, storage mapping and UI lists.
4. Compared the repeated Home/health/Network observer-and-refresh implementations with the races
   repaired in the earlier cycles. Repeated fixes made the maintenance cost visible.
5. Ran ktlint without the baseline in read-only mode. This intentionally fails while reporting active
   debt. No formatter or baseline writer was invoked.
6. Injected a forbidden `debugImplementation` dependency using an audit-only init script. The guard
   rejected it but misreported its configuration name. The initial probe assertion expected the
   correct name and failed; the retained log establishes both enforcement and the diagnostic defect.
7. Reviewed current official architecture, coroutine timeout and Gradle integrity guidance, linked
   beside the relevant conclusions in the register.
8. Reconciled measurements and evidence gaps. The cycle-2 code hashes matched; previous test/build
   results are dated evidence, not a claimed new execution in this documentation-only cycle.

The static inventory shows 143 shipping main Kotlin files and 9,660 lines, including comments and
blank lines. Their median is 50 lines. Twenty Gradle modules and a small average file do not by
themselves prove good design; responsibility and dependency direction matter more.

## How to recognize the important debt

Technical debt is a shortcut or design choice that makes future changes more expensive or risky.
It is not synonymous with every ugly line, missing future feature or unmeasured hypothesis.

| Example from SecureX | Kind | Why it matters |
|---|---|---|
| Same observer/refresh algorithm in three ViewModels | Design debt | Both earlier cycles required the same race repair in three places |
| `HealthCheck` can carry PASS with an UNKNOWN observation | Model-contract debt | New callers can recreate inconsistent evidence; normalization currently protects consumers |
| Enum source names are stored as database codes | Evolution debt | A source rename can change the persistence contract |
| 2,557 active style violations | Readability debt | Dense code is harder to inspect; these are not 2,557 security bugs |
| Guard reports `(data)` instead of `(debugImplementation)` | Confirmed diagnostic bug | It blocks the edge correctly but misleads the developer about where it came from |
| No 200-app refresh/device benchmark for the repaired build | Evidence gap | We cannot honestly claim runtime scalability from a bounded list alone |
| Real models intentionally not integrated | Approved deferred scope | It is not permission to add or simulate a model during cleanup |

The register has nine work items. They should not be advertised as nine new runtime bugs.

## Ordered repair plan

These are repair batches within existing phases, not new roadmap phases. Sizes are relative effort
(S: narrow change; M: several coordinated files/contracts; L: device/environment-dependent evidence),
not delivery-date promises. The intended outcomes and closure checks are concrete enough to review
before implementation. This assessment does not silently approve an architectural edge or risk-policy change.

| Order | Work and findings | Size | Completion evidence |
|---|---|---|---|
| 1 | Correct guard diagnostics and automate its contract (C3-05) | S–M | Forbidden variant edge names its real configuration; positive/negative TestKit matrix passes and runs in CI |
| 2 | Make new health construction explicit (C3-02) | M | Factories/explicit observations prevent accidental contradictory assessments; existing raw-code recovery and valid policy tests remain unchanged |
| 3 | Share health presentation orchestration (C3-01) | M | One tested controller, three thin ViewModels; both historical race directions, retry, cancellation, repeated taps and deletion recovery pass |
| 4 | Freeze and test persisted-code compatibility (C3-03) | M | Current stored strings documented and round-trip fixtures pass; no schema/data rewrite unless separately justified and tested |
| 5 | Make local verification reproducible and refresh evidence links (C3-09) | M | Reusable invocation script handles explicit temp paths/failures; compact reports available from the reviewed source tree; raw diagnostics ignored appropriately; ledger links dated results |
| 6 | Harden dependency/action integrity (C3-07) | M | Reviewed SHA-pinned actions, reviewed locking/verification scope, clean CI resolution and documented update procedure |
| 7 | Measure workload limits and complete changed-build acceptance (C3-04, C3-08) | L | Synthetic scale cases, slow-provider tests, representative device traces and signed/delivered gate evidence; no pending item relabeled passed |
| 8 | Reduce style debt in small behavior-neutral batches (C3-06) | M, incremental | Active violations decline, no baseline growth, reviewed diffs and appropriate build/test/style/privacy gates remain green |

Batches 1–3 offer the clearest immediate return: stronger architecture feedback, safer facts, and
less repetition in the code that has already needed multiple concurrency repairs. Device release
acceptance remains a P1 gate even while code repairs proceed; prioritizing small offline work does
not waive that gate. Formatting may accompany a touched area when it stays reviewable, but large
formatting sweeps should not be mixed with concurrency or policy changes.

### Batch 1: Keep the guard strict and make failures useful

Capture `configurationName` in the configuration callback before entering `dependencies.all`.
The nested `name` currently means the dependency name. The expected error should contain owner,
destination and the configuration into which the edge was added.

Test allowed domain/UI edges, a forbidden feature-to-feature edge, a feature-to-adapter edge,
production testing/benchmark usage and variant configurations. Include an allowed test fixture
dependency. A test must assert the intended diagnostic; merely asserting “Gradle failed” could pass
because of an unrelated missing SDK or dependency.

### Batches 2–3: Strengthen contracts before sharing behavior

Keep pure Kotlin evidence contracts in model/domain. Create assessed/unassessed construction helpers
with explicit inputs. Keep the conservative storage-read boundary: old contradictory codes must not
be silently rewritten, unknown codes must remain visible errors, and no constructor should reset data.

Then share the observer/refresh state machine through a small presentation helper. It can receive
`Flow<HealthSnapshot?>`, refresh/summary functions and the feature's scope. That preserves the current
`core:ui` dependency edges. Each feature ViewModel still owns its lifetime. Avoid a singleton UI cache,
cross-feature dependency or a base class that forces unrelated ViewModels into one abstraction.

Carry read failure and write failure separately. Successful refresh is not proof that the observer is
alive, and an observer emission is not proof that a save succeeded. Test both event orderings from
cycles 1 and 2, plus explicit reconnection after deletion. Actions must continue to project the repository.

### Batches 4–6: Preserve compatibility and repeatability

Treat existing enum strings as public storage identifiers. First add fixtures for what is already
stored. If no code rename is needed, a documented freeze plus compatibility tests may be sufficient;
do not introduce a migration solely for cleanup. Any codec must retain current strings and error behavior.

Promote only the reviewed verification workflow, not all files under `output/`. Use command-line
temp/cache options, explicit exit checks and compact machine-readable reports. Never change the user's
pagefile, persistent environment or delete unrelated caches to make the runner pass.

For dependency integrity, distinguish a pinned declared version, a locked resolved graph and verified
artifact bytes. The wrapper checksum already protects the Gradle distribution. Add the remaining
protections through reviewed changes; generating metadata is not independent verification of trust.

### Batch 7: Measure before optimizing

Use synthetic app identities/content and the existing privacy boundary. Test 0/50/200-app reports,
search and nested detail, full 100-event/history views, and slow/failed/cancelled providers. UI fixture
timing and actual PackageManager inspection are separate measurements; one does not validate the other.
Record device/API/build, workload, warm-up, iterations, median/tail latency, frame behavior and memory.
Choose acceptance budgets before comparing changes. Do not invent a universal performance threshold.

Coroutine timeouts are cooperative. A blocking Android service call may not stop exactly at five or
ten seconds. Preserve IO/main safety and check cancellation between bounded units. Keep refresh and
health deletion serialized. Consider bounded provider concurrency only if measurements justify it
and snapshot consistency remains tested; do not change it as a speculative “scaling fix.”

Recheck Arabic/English, both themes, large text, narrow/landscape, TalkBack, real Settings/permission
routing, network transitions, rotation/process death and refresh/delete/retry. Existing historical
one-device results remain dated. A missing device or signed-build gate must stay visible.

### Batch 8: Pay down readability debt without hiding it

The baseline has 6,134 historical entries; the active scan has 2,557. These numbers refer to different
sets and cannot be used interchangeably. Of the active entries, 1,250 are in shipping main Kotlin;
the rest are tests, build logic/scripts and development sources. Most are layout/wrapping violations.

Format one area at a time, manually review dense security constructors, and prune only resolved
baseline entries. Do not increase exemptions. Preserve Arabic/English strings and valid security
decisions. File-size prompts should trigger responsibility review, not arbitrary splitting: a cohesive
305-line camera lifecycle file can be safer than several loosely coordinated cleanup owners.

## Verification required when implementing

For each batch, preserve the dirty tree, show exact scope/assumptions, reproduce the changed contract,
apply the smallest repair, run the relevant focused checks, then the required phase gates. Use the
existing low-memory setup when needed. Full debug/unit/lint/style and unsigned release/privacy gates
are required before calling a coordinated implementation pass validated; device gates stay separate.
Write actual outcomes and failed attempts into this guide or a dated follow-up. Do not pre-fill passes.

This cycle ran static analysis, a reporting-only style scan, a negative Gradle probe and source checks.
It did not rerun the whole suite or modify application code. The latest full-build evidence remains
[cycle 2](../testing/2026-10-16-platform-scan-cycle-2-validation.json): 220 tests, 15 zero-issue lint
reports, debug/release/R8/style/privacy passes, with changed-build device acceptance pending.

## Explain it back

1. Why can good module boundaries coexist with mediocre maintainability?
2. Which duplicated behavior has already caused three-file repair work?
3. Why does a 200-app cap help without proving a fast initial platform query?
4. Why is a timeout not a guarantee that a blocking Android call stops immediately?
5. What is the difference between 6,134 baseline entries and 2,557 active violations?
6. Why can renaming an enum be a storage compatibility change?
7. Why should a negative architecture test check the error text as well as the exit code?
8. Which checks still need a device, and which need a reviewed signed/delivered artifact?

Exercise: trace one new health check from its ID through provider ownership, policy, explicit
observation, refresh, storage compatibility, coverage, Actions, localized explanation and tests.
List the files that change and the old facts that must remain unchanged. This is the practical
test of whether the architecture makes the next feature safe to add.
