# Phase 9 · Graduation Stage 1

14 December 2026 · [Plan](../graduation/README.md) · [Decision table](../graduation/decision-rules.md)

## What the tests teach

A **reading** is something Android reported. An **outcome** applies the policy to one reading.
A **finding** is a stored issue that can survive a missing reading. An **action** is the subset
worth asking someone to address now. Their counts answer different questions.

Consider a scan with a camera grant, USB debugging and open Wi-Fi. At the same severity and
time, Home currently uses ID order and selects the grant. The actual scan result button opens
USB debugging because its sort preserves input order on ties. The target is one dated Wi-Fi
action. USB remains available for voluntary review. The camera grant belongs in app details.
The test uses a real Compose click, so it checks which route would open even if the title looks right.

Similarly, removing an app grant changes a count. It cannot prove that access was revoked,
because an app can disappear from the visible set. In contrast, a fresh, saved secure-lock
reading can demonstrate improvement. Opening Android settings, losing visibility, or changing
some other setting cannot. The new tests explicitly exercise a failed save followed by an
unknown lock observation while USB changes.

## What changed

The [coverage](../adr/0008-health-coverage-and-storage.md), [network](../adr/0009-passive-network-posture.md),
[app inspection](../adr/0010-scoped-application-inspection.md) and [navigation](../adr/0011-security-navigation-and-action-center.md)
decisions now specify v5. The [design rules](../../new%20designs/DESIGN-RULES.md) distinguish the
first-use illustration from saved Device evidence. Android behavior remains on v4.

[GraduationHealthFixture](../../core/testing/src/main/kotlin/com/securex/core/testing/GraduationHealthFixture.kt)
feeds synthetic facts into the real policies and RunSecurityHealthRefresh. The shared fake
repository keeps a bounded event history rather than only the last transition. The
[original exercise](../audits/2026-12-14-health-exercise.md) is now covered by independent
scenarios so previous cases cannot hide a failure. No production projection is copied.

| Test owner | Input and observable expectation |
|---|---|
| [Domain](../../core/domain/src/test/kotlin/com/securex/core/domain/health/GraduationHealthTest.kt) | Baseline, personal and enterprise Wi-Fi, camera and removal, declaration, enabled listener, lock off/on, open → personal → WPA3, mixed ordering, scoped counts, combined reviews, failed save, incomplete older policy |
| [Home](../../feature/home/src/test/kotlin/com/securex/feature/home/GraduationHomeTest.kt) | Never checked vs unreadable, global and category lead |
| [Shared UI](../../core/ui/src/test/kotlin/com/securex/core/ui/health/GraduationNetworkTest.kt) | Validated internet with uncertain Wi-Fi strength |
| [Device and Findings](../../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/GraduationFindingsTest.kt) | Actual result callback and the Network-filtered headline for a lock plus Wi-Fi pair |
| [Room](../../core/data/src/test/kotlin/com/securex/core/data/health/GraduationStorageTest.kt) | Hand-seeded old v4 warning, original timestamp and codes, then a real refresh to zero, no synthetic clearance |

## Reading old records

The exported health [schema 1](../../core/data/schemas/com.securex.core.data.health.HealthDatabase/1.json)
and [schema 2](../../core/data/schemas/com.securex.core.data.health.HealthDatabase/2.json)
have identical snapshot, checks and issues definitions. Only health_events is added. The
[existing migration test](../../core/data/src/test/kotlin/com/securex/core/data/health/HealthTimelineStorageTest.kt)
creates a database using the v1 export, inserts a lock issue, upgrades through MIGRATION_1_2
and checks that the history begins empty. It also covers atomic event failure and retention.
Policy v2 missing app/proxy observations, v3 missing proxy and v4 stored grants are separate
compatibility cases. Display version and recorded version must stay distinguishable.
A version bump does not require a database migration here.

The October audit and repair review informed the test boundaries. Preserve unknowns, fail closed
on unreadable consent, propagate cancellation, keep database failures recoverable, and never
silently reset a file. No raw app identity, content or network identifier is stored by the new tests.

## Historical diagnostic

Stage 1 ran the same inputs against v4 and the proposed v5 expectations. [Stage 2](phase-9-graduation-stage-2.md) retired the temporary init script, property and alternate assertions. Run the ordinary tests linked there to verify v5. The results below describe the earlier v4 implementation.

## Diagnostic against the unchanged app

16 cases across five test classes. Five met the target and eleven exposed differences.
These are failing test cases, not eleven independent product defects. Each test stops
at its first failed assertion. The data case ran separately after isolating an old Gradle
test report. No expected failures are ignored in the ordinary suite.

| Area | Cases that differ | Current result → target |
|---|---:|---|
| Domain | 6 | Camera, declared overlay and enabled listener trigger warnings → context. Mixed evidence produces three actions → one. Lock plus mixed evidence produces four → two. Four related readings → zero priority actions with review and help still accessible |
| Home | 1 | Camera leads → dated open Wi-Fi leads |
| Network | 1 | PERSONAL with validated internet gives OK → incomplete strength assessment |
| Device result and Findings | 2 | Result opens USB → Wi-Fi. Network filter reports two open findings → one |
| Storage | 1 | Legacy grant appears in priority list → dated detail only |

The five unchanged expectations cover initial and uncertain Wi-Fi coverage, old v2 missing
IDs, the lock and connection sequence, failed save with unknown lock, and first use versus
read failure. A coded network clearance only describes the next observed connection.

## Host verification · 14 December

The final Gradle run passed assembleDebug, Android and JVM unit tests, convention tests,
the domain JaCoCo report task, lintDebug and ktlintCheck. The ordinary XML reports contained
550 cases in 130 suites with zero failures, errors or skips, including all 16 new cases.
The 16 Android lint reports had zero errors, 24 warnings and three hints. None named the
new graduation files. The historical diagnostic used different expectations.

Two local tooling problems affected reproduction. Gradle ran out of heap deserializing
previous data-module failures before executing tests. The old generated binary results
were moved to output/tmp/stage1-previous-data-binary. The normal Room suite then passed,
including migration, retention and rollback. No app database was moved.

The existing output/tmp/home-release-build junction has an unavailable target. ktlint
walks that directory even though its patterns select source trees. For this run only,
output/tmp/stage1-style.init.gradle directed the existing ktlintCheck task to an isolated
copy of the Kotlin and Gradle inputs, editor configuration and existing baseline. All
519 copied files matched their original hashes. No style rule or baseline was changed.
The junction remains untouched, so a plain Host invocation here can still hit that path.
The final local log is output/tmp/graduation-verified.log. These output files are ignored
and are not prerequisites on a clean checkout.

## Additional regression boundaries

- HealthPolicyTest, HealthRefreshSharingTest, HealthRefreshBudgetTest and HealthStateControllerTest
  cover double taps, joining, cancellation, serialized deletion, retry and conflicting read/write state.
- PermissionInspectorViewModelTest and PermissionInspectorScreenTest cover the enabled-only filter
  and ordinary grants. Keep that session list distinct from the combined saved count.
- NetworkPresentationTest and NetworkPostureViewModelTest guard old and unavailable observations.
  Transition test for the next UI change: save an open Wi-Fi reading, change the live transport,
  leave the scan untouched and confirm that the two sources remain separately dated and no event is added.
- FirewallRulesTest covers saving while stopped. On a device, start and stop a selected rule,
  restore access and observe the effect independently. A saved configuration alone proves nothing.
- NavigationShellTest exercises repeated share and coded route restoration. On a device,
  compare health before and after two synthetic shares and process loss. Confirm no payload
  reappears. No model integration or evaluation is part of this stage.

Stage 1 does not implement action groups, new coverage sections or the run-bound verification UI.
Tests of those new APIs and transitions belong with their implementations. No handset, TalkBack,
camera, live VPN, participant, release or recording readiness claim follows from host tests.
