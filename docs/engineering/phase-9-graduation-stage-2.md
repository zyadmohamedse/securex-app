# Phase 9 · Graduation Stage 2

14 December 2026 · [Checklist](../graduation/README.md) · [Decision table](../graduation/decision-rules.md) · [Stage 1 baseline](phase-9-graduation-stage-1.md)

## What the user sees

A saved check now answers two separate questions. What needs attention? What could SecureX actually assess? A camera permission alone creates zero priority actions. A missing secure screen lock takes priority over a supported Wi-Fi warning. Device shows the lock, Network shows the Wi-Fi finding, and Home can show both in that order.

If a later check cannot read the lock, the earlier concern keeps its original date. It moves to previously observed and the lock remains unanswered. A current Wi-Fi action can still lead. Opening Android Settings proves nothing about a change.

## Follow a check through the code

1. [RunSecurityHealthRefresh](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) records health-coverage-5 on an explicit refresh. The three readable app counts are limited observations, including zero. No app inventory is saved.
2. [HealthEvidence](../../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthEvidence.kt) validates which observations and outcomes belong together. Identical duplicates count once. Conflicts, absent IDs and unsupported evidence cannot earn a pass. A warning without a matching current issue cannot create a route or an all-clear.
3. [CalculateSecurityHealth](../../core/domain/src/main/kotlin/com/securex/core/domain/health/CalculateSecurityHealth.kt) keeps the technical outcome totals. [ProjectHealthActions](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) interprets the same snapshot for display. A historical app warning can appear in the recorded totals while contributing zero current actions.
4. [HealthActions](../../core/model/src/main/kotlin/com/securex/core/model/health/HealthActions.kt) holds the ordered results in memory. Filtering by domain preserves order. The first current action leads and Next excludes the selected check. Connection help lists portal before validation. Optional review lists USB debugging before developer options. Neither group increases the priority count.
5. [HealthStateController](../../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthStateController.kt) publishes the saved snapshot and summary together. Screens share the coded sections and supply localized labels. A failed read can be retried without scanning. A failed save cannot supply new proof.

## How to read coverage

Each of the 14 check IDs belongs to one display group. A complete test fixture has six assessed checks, eight informational observations and zero unanswered. Replace a known Wi-Fi assessment with a personal security label and those numbers become five, eight and one. Android reported a type but did not establish strength. A validated connection cannot fill that gap. These numbers describe evidence and give no overall score.

## Compatibility and privacy

Opening a v1–v4 record preserves its policy and observation time. Missing newer IDs stay unanswered. Room remains at schema v2. A prior app warning can survive as historical detail. A count falling to zero does not produce an improvement event. Network events describe observations at successive checks without assuming the same router. Refresh and deletion share serialization. Health deletion leaves URL consent and its separate history alone.

The assessment uses existing platform observations and the existing detector boundaries. No new permission, background collection, detector work or model evaluation is included.

## Verification

Run the host gate from the project root with the project JDK and Gradle home configured.

```powershell
./tools/verify.ps1 -Gate Host -HeapMB 1024
```

The Stage 1 diagnostic has been retired. Ordinary tests now require v5. Domain fixtures exercise ordering, scopes, legacy readings, inconsistent evidence and missing checks. Room tests cover baseline creation, rollback, retention, refresh racing deletion and unrelated consent. Host rendering exercises Arabic and English layouts with saved results.

The final debug build, host tests, convention tests, domain JaCoCo report task, ktlint and Android lint passed. XML reports contained 558 tests with zero failures, errors or skips. Android lint reported 23 warnings and three hints, with no errors. The two initial warnings about the English coverage labels cleared after putting each label before its count.

### Local verification environment

The first full run exposed outdated render assertions and a native memory failure in the Settings test worker. The rerun used one worker, a 1024 MB Gradle heap and the existing low-memory test script. System settings were unchanged.

On this Windows checkout, native warning output interfered with the PowerShell wrapper. The equivalent Gradle host tasks ran directly, offline with strict dependency verification. A pre-existing junction under output/tmp points to an unavailable drive. To keep ktlint from traversing it, a temporary init script changed the style task's working directory to an isolated copy. All 522 selected inputs matched by SHA-256, including the existing baseline and editor configuration. The build and tests used the normal source tree.

## Remaining evidence

The Stage 3 journey still needs a Settings handoff, a recheck tied to the requested save, and navigation back to the original scope. Host rendering cannot establish handset behavior, TalkBack, rotation, process death or usability with participants. Release shrinking and physical-device testing were outside this host run.
