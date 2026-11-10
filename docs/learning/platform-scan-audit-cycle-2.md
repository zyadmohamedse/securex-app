# Learn the deeper second scan audit

16 October 2026. Follow-up to the [first walkthrough](platform-scan-audit-and-repairs.md).

Next: the [third-cycle engineering assessment and repair plan](engineering-audit-cycle-3.md)
rates maintainability, scalability, layers and debt without changing this validated implementation.

This guide follows the same investigation → failing tests → repairs → validation workflow.
It explains five additional findings in existing Phases 5–9. It does not start another phase
or integrate ML. The [technical register](../audits/2026-10-16-platform-scan-audit-cycle-2.md)
contains priorities, evidence and scope limits.

## 1. What went deeper

The first pass repaired individual errors and presentation gaps. This pass asked whether
independent operations and layers agree when inputs are incomplete or events arrive in
an inconvenient order. It checked actual dependency source, actual Room transactions,
Unicode code points and invalid health-state combinations.

Before editing production code, source hashes were compared with the first cycle's
validated manifest: no drift. A focused baseline passed. Source/resource/ADR snapshots
were preserved with `.before` suffixes, avoiding the first cycle's style-scanning problem.
The new adversarial tests then produced 12 failing methods across five findings.

## 2. A save and an observer have separate outcomes

Home, health breakdown and Network have two operations:

- The observer reads saved results and reacts to later refresh/deletion.
- Explicit refresh reads the platform, applies policy and saves an assessment.

An observer can fail while the refresh's own repository read and save succeed. Previously
the success handler set `failed = false`, hiding the observer failure. The screen could
then retain an apparently healthy snapshot while no longer receiving future deletion or
refresh results.

The repair removes that unconditional error reset from the successful save handler. Starting
an explicit operation or retry still clears the earlier error; a later independent error
stays visible. Retry recreates the observer. No second snapshot store, new ViewModel
lifetime or feature dependency was needed.

Read `aSuccessfulSaveCannotHideAFailedSnapshotObserver` in each of the three ViewModel test
classes. `FakeHealthRepository.snapshotReadFailures` makes the restarted observer fail and
the refresh's separate read succeed. The test verifies a real saved assessment, visible
failure, and recovery to the current deleted state after explicit retry.

This complements the first cycle's opposite race: a delayed read must not hide a failed save.
The important lesson is to identify which operation established success before clearing errors.

## 3. Inspect the implementation behind a convenient API

`AndroidSpecialAccessReader` used `NotificationManagerCompat.getEnabledListenerPackages`.
The installed Core 1.19.1 source keeps a process-wide parsed package set. When the current
secure setting is null, the helper returns the previously cached set. A second inspection
could therefore repeat an old positive observation instead of reporting no current evidence.

The regression first writes a synthetic listener setting, observes it, removes the setting,
then reads again. It failed before the repair. This is a dependency behavior integrated
incorrectly with SecureX's freshness expectations, not a measured OEM incident.

The replacement reads the same setting used by AndroidX afresh, parses components locally
and retains the existing intersection with visible launcher packages. It does not cache
the parsed inventory. Missing or unreadable data is unassessed, never a disabled-access claim.
No new permission or package query is introduced.

There is an important limit: the setting name is an AndroidX compatibility detail, not
a guaranteed SDK capability. If it disappears or becomes restricted, SecureX must degrade
to manual Settings review. The public framework notification-access query is caller-only;
using it on other apps would not solve this problem. This tradeoff is recorded in the
[ADR-0010 amendment](../adr/0010-scoped-application-inspection.md).

Do not describe this as eliminating every Android cache. It removes reliance on the helper's
parsed package cache. It also does not prove enabled access for every app or profile.

## 4. Availability alone cannot establish an assessment

A malformed check could say all three of these at once:

```text
availability = AVAILABLE
observation  = READ_ERROR
outcome      = PASS
```

Earlier guards trusted availability and outcome without checking the observation. That
could inflate coverage, clear an earlier finding, reconfirm a warning or record a timeline
clearance. Current valid policies do not produce these tuples; the issue was inconsistent
handling at shared boundaries and for recognized but contradictory stored codes.

`HealthCheck.normalizedForAssessment()` now enforces a common contract:

| Condition | Effective result |
|---|---|
| Unsupported/unavailable/permission-required | NOT_ASSESSED; unsupported factual detail removed |
| UNKNOWN, READ_ERROR or NO_CONNECTION | NOT_ASSESSED; numeric detail removed |
| INFORMATION | NOT_ASSESSED; legitimate informational number remains available |
| Readable, known assessment evidence | Existing outcome unchanged |

The function is used by refresh, coverage, Actions/reconfirmation, timeline and stored
snapshot reads. It does not decide whether a secure lock, Wi-Fi type or debugging flag is
good or bad; the existing policies still do that. There is no new threshold or risk engine.

`HealthEvidenceConsistencyTest` verifies the cross-layer cases, preserves valid device and
network policy outputs, and checks idempotence over coded states. Idempotence means applying
normalization twice has the same result as applying it once, so different consumers cannot
progressively alter the fact.

Older test fixtures that intended to represent a real PASS/FAIL but omitted their observation
now specify one explicitly. They must not accidentally teach that UNKNOWN can pass. These
are fixtures for app contracts, not model evaluation or evidence of detection quality.

Known contradictory stored tuples are interpreted conservatively without rewriting the
recorded row, policy version or timestamp. Unknown enum strings still produce a recoverable
read error. Nothing silently resets a database or grants permission to store content.
Already lost historical findings cannot be reconstructed from missing evidence.

## 5. Isolate independent platform reads

The first cycle isolated an optional Wi-Fi security failure. This cycle tested private DNS
and the secure-lock service. An UnsupportedOperationException from either could discard
otherwise readable facts or abort the provider.

The private-DNS catch now leaves that fact unknown while preserving OS connectivity flags.
The device reader's narrow handler leaves lock state unknown while preserving readable
debugging information. Neither handler catches CancellationException or logs platform data.

Read `unsupportedPrivateDnsDoesNotEraseIndependentConnectivityFacts` and
`anUnsupportedLockReaderCannotEraseReadableDebuggingFacts`. These inject a platform fault;
they do not demonstrate how often real devices behave this way. Real-device validation remains necessary.

## 6. Treat app labels as untrusted display input

The package name remains the canonical identity and Settings target. An OS app label is
optional text supplied through package resources. Three failures were reproduced: blank
labels, explicit direction overrides/line breaks, and truncation between the two UTF-16
units of a supplementary character.

`inspectionLabel()` now bounds processing to 512 input units and the existing 120 output
units. It removes formatting controls, collapses whitespace, preserves Arabic/emoji joining
controls, copies complete code points and falls back to package identity when no base
character remains. The fallback also covers invisible-only labels.

Arabic letters and joining are tested. The sanitizer is not a Unicode lookalike detector,
proof of app identity or verification of an app's display name. Two apps can choose the
same label; the separate package identity remains important. No source label is persisted.

## 7. Database hypotheses and what the tests establish

`HealthSecondCycleStorageTest` exercises actual Room rather than only an in-memory fake:

1. Observe changes when a replacement has the same timestamp and policy but different checks/issues.
2. Clear health and observe the deleted snapshot.
3. Abort deletion through a SQLite trigger and verify events, issues, checks and revision roll back together.
4. Insert an unknown enum code and verify a visible read error without a database reset.
5. Read a recognized contradictory tuple as unassessed while verifying its original stored code remains.

These scenarios are regression gates. Same-timestamp invalidation and deletion rollback
must not be called repaired bugs merely because tests were added. See the validation record
for their actual outcomes. The existing migration/retention/refresh-versus-delete tests also remain.

## 8. Verification and reproducibility

Baseline passed in 39 seconds with 262 tasks up-to-date. The adversarial run captured 12
failing methods before production repairs. Its XML is retained under
`output/platform-audit-cycle-2-red/`.

The first broad validation ran out of system-temp disk space. Native SQLite could not load,
then unrelated tests could not create their directories. That run also picked up a new
invisible-only label test after the preceding helper had compiled. These failed attempts
are preserved; they are not passed tests or additional app defects.

The final invocation redirects temporary test files into the workspace using
`output/platform-audit-cycle-2-temp.init.gradle.kts`, alongside the existing low-memory helper.
This is a per-run workaround. It does not modify persistent OS environment variables,
system memory settings, application preferences, Gradle properties or the style baseline.
No unrelated system-temp files were deleted.

The first separate release attempt then failed during R8 with a JVM native-allocation error
(`hs_err_pid3244.log`). The completed host Gradle daemon and the orphan Kotlin compiler from
that failed release were identified by command line, parent process and this cycle's temp path,
then stopped before retrying. Other Java processes were left running. The retry keeps the same
1536 MB invocation heap; no system memory/pagefile setting or project property was changed.

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
$env:TEMP = 'E:/Projects/SecureX/output/platform-audit-cycle-2-temp'
$env:TMP = $env:TEMP
./gradlew.bat assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test lintDebug ktlintCheck --continue --offline --no-parallel --max-workers=1 -I tools/low-memory-tests.init.gradle.kts -I output/platform-audit-cycle-2-temp.init.gradle.kts '-Dorg.gradle.jvmargs=-Xmx768m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Djava.io.tmpdir=E:/Projects/SecureX/output/platform-audit-cycle-2-temp'
./gradlew.bat assembleRelease --offline --no-parallel --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx1536m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Djava.io.tmpdir=E:/Projects/SecureX/output/platform-audit-cycle-2-temp'
```

Final results for this repaired build:

- Debug build passed; **220 tests across 61 suites**, zero failures/errors/skips. Some unchanged
  tasks were up-to-date. These include actual Room rollback/invalidation and conservative-read checks.
- **15 Android lint reports, zero issues**. Kotlin style passed with its baseline unchanged.
- Host gates completed in 3m 15s and stored configuration cache.
- Unsigned release assembly and R8 shrinking passed on retry in 2m 57s; configuration cache reused.
- Selected release privacy invariants passed; all six negative checker probes passed.
- All 187 final source/resource/ADR hashes matched after validation; 161 local links checked successfully.

The [machine-readable validation record](../testing/2026-10-16-platform-scan-cycle-2-validation.json)
records APK hashes, test/lint totals, preserved failed attempts and evidence gaps. Per-suite and
per-report details are in `output/platform-audit-cycle-2-test-results.csv` and
`output/platform-audit-cycle-2-lint-results.csv`. The source manifest and review diff are
`output/platform-audit-cycle-2-final-source-hashes.csv` and `output/platform-audit-cycle-2-review.diff`.

Important evidence files are `output/platform-audit-cycle-2-baseline.log`,
`output/platform-audit-cycle-2-reproductions.log`, `output/platform-audit-cycle-2-host.log`,
`output/platform-audit-cycle-2-final-host.log` and the separate release/privacy logs.
The first release attempt is `output/platform-audit-cycle-2-release.log`; its retry is
`output/platform-audit-cycle-2-final-release.log`.
The first-cycle results remain their own record, not validation of this changed build.

The gates still emit toolchain warnings about deprecated Gradle features, third-party
native/`sun.misc.Unsafe` access and a deprecated Robolectric package-manager fixture API.
Passing lint/style is not a claim that the toolchain is warning-free or already compatible
with a future Gradle major version. These warnings are retained in the host log.

## 9. What still needs a device

ADB started, but no device/emulator was connected for this cycle. Repeat the first guide's
device acceptance procedure on the repaired build, with particular attention to:

- Removing/restricting notification access and refreshing; absence must remain unassessed.
- OEM/work-profile restrictions and the documented listener-setting compatibility limit.
- Returning from Settings without treating that as resolution; explicit refresh is still required.
- Health deletion, rotation/process death and reconnecting after a read failure.
- Arabic/English, themes, large text, narrow/landscape and TalkBack with long/mixed-direction app labels.

No physical-device result, coverage percentage, security score, >8/10 rating, A/B winner or
model detection metric is invented. Host tests protect specific contracts under defined inputs.

## 10. Teach it back

- Why can a saved result coexist with an observer error?
- What happens after that observer dies and someone clears health data?
- Why did the public compatibility helper not guarantee a fresh observation?
- Why is the caller-only framework API not a replacement for inspecting other apps?
- Why must availability, observation and outcome agree before coverage can increase?
- How does normalization avoid changing the risk policy?
- Why do UTF-16 units differ from complete Unicode characters?
- Which database hypotheses passed without needing a production fix?
- Why must failed infrastructure tests remain separate from application regressions?

Exercise: trace AVAILABLE + READ_ERROR + PASS through refresh, storage read, coverage,
Actions and timeline. Then trace a legitimate disabled-lock FAIL through those same layers.
Explain why the first is unassessed and retains an earlier finding while the second remains a finding.

## 11. Where to read the implementation

| Concern | Start here |
|---|---|
| Shared evidence contract | [NormalizeHealthCheck](../../core/domain/src/main/kotlin/com/securex/core/domain/health/NormalizeHealthCheck.kt), [consistency tests](../../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthEvidenceConsistencyTest.kt) |
| Explicit refresh and finding retention | [RunSecurityHealthRefresh](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) |
| Coverage and Actions | [CalculateSecurityHealth](../../core/domain/src/main/kotlin/com/securex/core/domain/health/CalculateSecurityHealth.kt), [ProjectHealthActions](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) |
| Timeline and stored reads | [HealthTimelineChanges](../../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthTimelineChanges.kt), [RoomHealthRepository](../../core/data/src/main/kotlin/com/securex/core/data/health/RoomHealthRepository.kt) |
| Independent observer errors | [HomeViewModel](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeViewModel.kt), [SecurityHealthViewModel](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityHealthViewModel.kt), [NetworkPostureViewModel](../../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPostureViewModel.kt) |
| Transient special access | [AndroidSpecialAccessReader](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidSpecialAccessReader.kt), [platform fault tests](../../core/data/src/test/kotlin/com/securex/core/data/health/SecondCyclePlatformFaultTest.kt) |
| Bounded label handling | [InspectionLabel](../../core/data/src/main/kotlin/com/securex/core/data/health/InspectionLabel.kt), [boundary tests](../../core/data/src/test/kotlin/com/securex/core/data/health/InspectionLabelBoundaryTest.kt) |
| Room investigation hypotheses | [HealthSecondCycleStorageTest](../../core/data/src/test/kotlin/com/securex/core/data/health/HealthSecondCycleStorageTest.kt) |

Formatting was limited to edited Kotlin files. Existing fixtures were made explicit about their
observations, wildcard assertions were replaced with explicit imports where touched, and long SQL
was reflowed without changing its statements. The style baseline and module dependency rules were
preserved. The evidence contract is a small shared domain function; the platform-specific code
continues to live in `core:data`, and ViewModels remain presentation code.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
