# Phase 8 — Navigation, Actions, local changes and awareness

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](platform-scan-audit-cycle-2.md).

Repair follow-up, 16 October 2026: see the [scan audit guide](platform-scan-audit-and-repairs.md)
for shared finding reconfirmation, numeric assessed-observation timeline changes and verification.
The phase narrative below records the original implementation, including historical navigation.

Implementation date: 10 October 2026. This guide explains the code and choices made in Phase 8.
Phase 9 has not started. Physical-device and participant acceptance remain pending.
Build/test/lint/release results are recorded in the verification section below.

## 1. Read this first

You now have five primary destinations: **Home, Device, Network, Content, Actions**.
Arabic uses الرئيسية، الجهاز، الشبكة، المحتوى، الإجراءات. Settings is a labeled toolbar action
on every primary destination and a visible row on Home. Its History and Data Controls screens
still use the existing preferences, consent and deletion flows.

Home shows saved coverage and observation time. Refresh is explicit and explains local storage
before it runs. Quick link, QR and message entry points open their existing tools directly.
Device exposes device protection, privacy and application indicators separately. Network reuses
the existing passive default-network screen. Content contains link, QR and pasted/shared text tools.
Actions shows existing open health findings, missing coverage separately, and a content re-entry
shortcut. Recent health changes and a bundled offline awareness guide are also implemented.

The security decisions are unchanged. There is no overall score, new detector, model simulation,
network request, package visibility expansion, background scan or new permission. A content result
cannot lower device health. A settings button cannot resolve a finding.

Authority: [ADR-0011](../adr/0011-security-navigation-and-action-center.md),
[ADR-0008](../adr/0008-health-coverage-and-storage.md),
[ADR-0009](../adr/0009-passive-network-posture.md),
[ADR-0010](../adr/0010-scoped-application-inspection.md), the roadmap and repository rules.
The original Phase 0/0.5 PDFs were unavailable; independent PDF traceability is still an evidence gap.
The large existing uncommitted Phase 1–7 working tree was preserved.

## 2. Why UI categories do not change the architecture

There are still four stored health domains. Device groups DEVICE_PROTECTION, PRIVACY and
APPLICATION_TRUST for navigation; Network groups NETWORK. Content is outside this mapping.
Changing a tab name does not rename a database enum, alter coverage denominators or change thresholds.
The current coverage policy remains `health-coverage-3`. Database schema v2 is a storage version,
not a new security policy.

```mermaid
flowchart TD
    App[app: navigation and settings launch] --> Home[feature:home]
    App --> Tools[existing tool features]
    App --> Health[feature:securityscore: Actions / changes / details]
    App --> Categories[feature:analyze: Device / Content landings]
    Home --> Domain[core:domain: refresh / coverage / projection / change comparison]
    Health --> Domain
    Domain --> Model[core:model: coded health vocabulary]
    Data[core:data: Room adapter] --> Domain
    App --> Data
```

No new module was needed. Actions and the timeline are cohesive with the existing health presentation
feature. The legacy `securityscore` name does not mean a score exists. The `analyze` module holds small
category landings and callbacks; it does not call another feature. The app wires those callbacks.
The convention dependency guard continues to enforce module edges.

## 3. Follow a complete action flow

The main source files, as links you can open while reading:

- [Shell](../../app/src/main/kotlin/com/securex/ui/SecureXApp.kt),
  [primary destinations](../../app/src/main/kotlin/com/securex/navigation/TopLevelDestination.kt),
  [feature callback wiring](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt).
- [Category mapping](../../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthPresentationCategory.kt),
  [action projection](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt),
  [timeline comparison](../../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthTimelineChanges.kt),
  [coded event vocabulary](../../core/model/src/main/kotlin/com/securex/core/model/health/HealthTimelineEvent.kt).
- [Room schema/migration](../../core/data/src/main/kotlin/com/securex/core/data/health/HealthDatabase.kt),
  [transactional repository](../../core/data/src/main/kotlin/com/securex/core/data/health/RoomHealthRepository.kt).
- [Action state](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterViewModel.kt),
  [Action UI](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterScreen.kt),
  [timeline state/UI](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/HealthTimelineScreen.kt),
  [finding details](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/IssueDetailScreen.kt).
- [Device landing](../../feature/analyze/src/main/kotlin/com/securex/feature/analyze/DeviceScreen.kt),
  [Content landing](../../feature/analyze/src/main/kotlin/com/securex/feature/analyze/AnalyzeScreen.kt),
  [Home state](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeViewModel.kt),
  [Home UI](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeScreen.kt),
  [offline guide](../../feature/awareness/src/main/kotlin/com/securex/feature/awareness/AwarenessScreen.kt).
- [Bar](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/BottomBar.kt),
  [rail](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/NavigationRail.kt),
  [toolbar](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/ToolbarAction.kt),
  [actual color mapping](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/component/NavigationColors.kt).

1. Open Actions. Its ViewModel observes the stored snapshot; it does not run platform checks.
2. `ProjectHealthActions` selects open findings, removes duplicate IDs and orders severity descending,
   observation time descending, then ID ascending. This is a work order, not a calculated risk score.
3. Each row shows its check reason, severity, observation time and whether it was reconfirmed in the
   latest recorded assessment. Missing/unknown checks appear separately as assessment opportunities.
4. Tap a finding. The app navigates using its stable coded ID, not its text, inventory or a URL.
5. Details reuse the linked check explanation, current observation and timestamp. Network findings
   carry a visible warning that an old observation cannot describe or identify the current network.
6. Open system settings. A typed `HealthAction` maps to an existing allowlisted Android Settings
   intent. Launch failure offers manual fallback; retrying the button attempts the same safe action.
7. Return to SecureX. Nothing is automatically marked resolved. Explicit refresh is required.
8. If a fresh check passes, the existing refresh policy clears that finding. If the read is unknown
   or fails, it stays open. Room commits the snapshot and eligible change events together.

An Actions read error is different from a successful empty list. An empty list means no recorded
open findings in the selected view and assessed scope; it never means the whole device is safe.

## 4. Code tour: domain and model

Paths below are relative to the repository root. Every new production file is accounted for here.

### `core/model/.../health/HealthTimelineEvent.kt`

`HealthChange` is an enum of three codes: FINDING_OPENED, FINDING_CLEARED and CHECK_CHANGED.
`HealthTimelineEvent` is immutable vocabulary containing a check ID, change code, assessment time
and recorded policy version. It contains no sentences or raw platform data. `data class` gives
value equality, which makes assertions and immutable UI state straightforward.

### `core/domain/.../health/HealthPresentationCategory.kt`

`HealthPresentationCategory` has Device and Network only. `SecurityDomain.presentationCategory()`
is an explicit exhaustive `when`: adding a domain forces a compilation decision. `checkIds()`
returns the existing checks in that category. Tests prove that this is a partition: every check
appears exactly once. Old snapshots still use current coverage with absent checks unassessed.
Content deliberately has no health category or denominator entry.

### `core/domain/.../health/ProjectHealthActions.kt`

`HealthActionItem` pairs an existing issue with a `reconfirmed` flag. `HealthActions` contains
findings and unassessed check IDs. Neither class is a database record or mutable status store.
`ProjectHealthActions.invoke()` performs selection, deduplication, deterministic ordering and
coverage interpretation. A finding is reconfirmed only if its check is available/limited, currently
FAIL/WARNING, and its observation time matches the saved assessment. Old timestamps and unavailable
reads cannot look freshly confirmed. The UI only maps these outputs to resources and category filters.

`@Inject` lets Hilt construct the projection; it has no Android dependency. `operator fun invoke`
allows `project(snapshot)` syntax while retaining an ordinary testable class. `groupBy` creates
groups by stable source ID; the newest observation wins, with severity as a deterministic tie-breaker.
The repository already enforces check-linked stable IDs on persisted findings.

### `core/domain/.../health/HealthTimelineChanges.kt`

`healthTimelineChanges(previous, current)` compares saved assessments. A null previous snapshot
returns an empty list: the first assessment establishes a baseline. Open-finding sets prevent a
retained unknown finding from being recorded as newly opened again. Only an explicit available or
limited PASS can emit FINDING_CLEARED. Unknown outcomes are excluded even if an invalid caller dropped
an issue. A known assessed outcome/observation change can emit CHECK_CHANGED without inventing a threat.
Unchanged results and timestamp-only changes produce no event. Raw numbers are not stored in events.

The private `HealthCheck.hasAssessment()` reuses the existing assessed-outcome definition and checks
availability. This is event eligibility, not a change to verdict or health policy. An unknown gap does
not reconstruct what happened while observation was unavailable. The algorithm is bounded by the
small known check set and requires no CPU dispatcher or background worker.

### Existing `HealthPorts.kt` and `FakeHealth.kt`

`HealthRepository` gains a read-only timeline Flow. `replace(snapshot)` now promises an atomic
snapshot/change commit; `clear()` removes all health data. The refresh use case still serializes
refresh and confirmed deletion with its mutex. There is no second action repository.
`FakeHealthRepository` mirrors event comparison and the 100-event cap for tests, and clears its
events with the snapshot. It is test infrastructure, not production simulation or model evaluation.

## 5. Code tour: storage and migration

### `core/data/.../health/HealthDatabase.kt`

`HealthEventRow` is a Room entity. Here is the complete new-table field allowlist:

| Field | Meaning / reason |
|---|---|
| `id` | Local autogenerated integer for insertion order; no device or person identifier |
| `checkId` | Existing enum name, such as SECURE_LOCK |
| `change` | One of the three HealthChange codes |
| `assessedAtMillis` | Successful assessment timestamp; not exact system-change time |
| `policyVersion` | Policy recorded by that assessment |

No event includes app identity, installer, message, URL, network name/address or raw setting values.
`observeEvents()` returns newest insertion first, at most 100 rows. `insertEvents()` appends coded
changes. `trimEvents()` deletes older rows after the same successful transaction. Insertion order
is used for retention so a backwards wall-clock adjustment does not defeat the cap.

`HealthDao.replace()` clears only snapshot/check/issue rows, then inserts their replacement.
It must not call the public full clear, because that would erase the timeline on each refresh.
`HealthDao.clear()` deletes events and all snapshot children in one transaction.

`MIGRATION_1_2` creates the new table and leaves existing tables unchanged. It creates no imaginary
past history. The exported `1.json` remains the source for migration testing; Room generates `2.json`.
No destructive migration fallback exists.

### `core/data/.../health/RoomHealthRepository.kt`

`timeline` maps enum strings back into typed events. An unreadable row fails the read visibly;
it is not silently discarded or translated into an empty successful history.
`snapshot` rereads revision and children in the same transaction. `readSnapshot()` is the shared
transaction-scoped mapping helper, so an assessment timestamp cannot be paired with another revision.

`replace()` validates unique check/issue IDs and valid check-linked issue domains, starts a Room
transaction, reads the previous snapshot, derives changes, replaces the snapshot, inserts events
and trims retention. Any failure rolls everything back. It never reports a successful refresh after
an event failure. `clear()` delegates to the full transactional DAO clear.

The separate health database remains separate from URL history and DataStore consent. The existing
refresh/delete mutex means confirmed deletion waits for a running refresh and then removes its
snapshot and timeline. Nothing changes URL consent as a side effect.

### Existing `DataModule.kt` and `core/data/build.gradle.kts`

Hilt's database provider registers the real migration. The Gradle file supplies the exported schema
directory as a test-only system property. The migration test reads the actual v1 JSON from there.
This avoids reliance on a handwritten approximation of the old schema or a new testing dependency.

## 6. Code tour: navigation and design

### `app/.../navigation/TopLevelDestination.kt`

The enum contains exactly five route/icon/localized-label combinations. Settings is a detail route
reachable from the shell. `navigateToTopLevel()` returns to a category root with `launchSingleTop`.
Repeated selection cannot stack category duplicates. This implementation releases previous detail
sessions when switching categories rather than saving ViewModels holding raw text/app inventories.
The current nonsensitive route/selected tab can restore after recreation; returning to a tool may
require re-entry. Restoring every tab's old detail stack is deliberately not provided in this phase.
This privacy/usability trade-off needs the planned device and formative study review.

### `app/.../ui/SecureXApp.kt`

`SecureXApp()` remembers the NavController and the once-decided onboarding start flag, then wires
the real feature graph into `SecureXNavigationShell`. The internal shell owns bar/rail/Settings and
share navigation. Splitting it makes the real shell testable without replacing production Hilt modules.

The primary root updates the selected tab. URL/QR and SMS routes explicitly own Content, including
Home quick entry and shared input. Detail screens otherwise keep their initiating tab selected.
The share effect uses the share event ID and graph readiness, rather than every destination change.
It waits for onboarding, routes a new kind to Content and its tool, and reuses the current tool for
repeated shares of that kind. Returning with Back cannot replay a consumed share.
Only event IDs and route codes are saveable; shared text is passed as transient memory to existing tools.
Navigation also stores its own synthetic route intent internally. The restoration test checks that
this contains the coded scanner route and no incoming EXTRA_TEXT or synthetic secret-bearing URL.

`BoxWithConstraints` chooses a rail at 600 dp available width; smaller windows use a bottom bar.
This is a layout choice against the installed Compose components, without a navigation dependency
migration. The rail scrolls vertically. Labels can wrap and selected semantics accompany color.
Scaffold padding is consumed before screen content to keep insets and keyboard handling consistent.

### `app/.../navigation/SecureXNavHost.kt`

The app wires Home quick callbacks through Content before opening URL/QR/SMS. Device opens existing
health and inspector screens. Actions opens coded issue details, assessment controls and the timeline.
Network reuses the existing passive screen as a primary destination with no misleading Up button.
Device protection uses the existing breakdown with a coded boolean route filter, so network findings
do not appear inside its protection list. Full assessment controls remain available from Home/Actions;
even a filtered protection refresh still refreshes all existing health providers, as the storage note says.
Settings, onboarding removal, QR-to-URL and existing tool route arguments remain typed.
The existing `HealthSettingsNavigator` stays the allowlisted platform-action boundary.

### Design-system bar, rail, toolbar and color mapping

The bar uses a selectable group and each labeled item exposes Role.Tab and selected state.
Icons are decorative because the text supplies the label. Text is centered and can wrap.
`SecureXNavigationRail` provides a bounded-width scrollable column; each rail item uses the same
role/selection semantics. `navigationColors()` selects actual foreground/surface pairs: selected
rail uses garnetText on garnetSoft; unselected items use faint on paper. Both palettes are tested
against these actual component mappings at 4.5:1, not just unrelated palette constants.
`SecureXToolbarAction` keeps Settings labeled and uses deep/onDeep, matching the masthead and the
existing light status-bar icons. Its background includes the status-bar inset. `toolbarColors()`
is consumed by both the component and its contrast test. This corrected a light-surface mismatch
found in final code review; the final build/tests/lint/release are rerun after that change.

### `feature/analyze/.../DeviceScreen.kt` and existing `AnalyzeScreen.kt`

Device's landing is stateless and exposes separate protection, privacy and application-indicator
rows. It reads no app inventory and starts no scan. The Content landing reuses the existing link
lead card, QR and message rows; network and app tools have moved into their appropriate categories.
The legacy Analyze route name remains a harmless implementation detail, avoiding module/route churn.

### Existing Home files

`HomeViewModel.refresh()` invokes the existing refresh use case, guards loading/busy taps, propagates
cancellation, exposes save failure and clears busy in `finally`. Home observation remains separate
from explicit assessment. `HomeScreen` receives state and callbacks, explains storage, disables refresh
while loading/busy and retains coverage/time above shortcuts. The app owns all cross-feature decisions.
The existing version/patch/app metadata limits remain visible through shared coverage presentation.

### Existing Settings and Network files

Settings now has a working Up callback because it is reached from primary destinations. Its original
subroutes remain intact. The network wrapper accepts a nullable Up callback for use as a primary route.
No network observation, permission or policy changed. `HealthScaffold` accepts the same nullable callback
for shared primary/detail layouts.

## 7. Code tour: Actions, timeline and awareness UI

### `feature/securityscore/.../ActionCenterViewModel.kt`

`ActionCenterUiState` pairs shared health presentation state with an optional action projection.
`retry()` cancels the earlier observer, starts in loading, observes snapshots and calls coverage and
action projections. Read error exposes a recoverable failed state with no misleading successful
empty projection. Cancellation is rethrown. Opening Actions writes nothing and performs no assessment.

### `feature/securityscore/.../ActionCenterScreen.kt`

The route wrapper collects state with lifecycle awareness and remembers only the coded category
filter. The screen itself receives state, filter and callbacks. Filter chips expose selection;
filtering only changes visible rows. Finding rows preserve domain/check reasons and observed time.
Missing coverage gets its own section and no risk severity. Content guidance is separately labeled.
The current tool result remains its source of advice; Actions does not prolong that tool's ViewModel
or resurrect advice from redacted URL history. The safe fallback is a re-entry shortcut.
`Severity.actionLabel` maps domain enums to localized UI resource IDs, without changing severity.

### Existing `IssueDetailScreen.kt`

Details now include severity, the settings-not-resolution explanation and historical network scope
warning. Failed reads offer retry and cannot display the successful missing-finding message.
An action launch failure stays in UI state only and offers manual fallback. It does not mutate findings.

### `feature/securityscore/.../HealthTimelineScreen.kt`

`HealthTimelineDestination` has no raw arguments. `HealthTimelineUiState` distinguishes loading,
failure and successful events/empty results. `HealthTimelineViewModel.retry()` follows the same
cancel/observe/rethrow-cancellation pattern. Opening history only reads coded local events.
`HealthTimelineScreen` translates event codes, isolates formatted timestamps and shows the recorded
policy. It explains baseline, retention, assessment-time meaning and where deletion lives.
The bounded 100-event scroll is sufficient here; low-end-device performance remains unmeasured.

### `feature/awareness/.../AwarenessScreen.kt`

The former placeholder becomes bundled bilingual notes about host interpretation, message urgency,
coverage, permissions and passive network limits. It is stateless, offline and explicitly not live news.
These notes explain current limitations; they do not promise automatic protection or a trained model.

### Resources and tests

New `phase8_strings.xml` files hold app labels, Home shortcuts and Device copy. `actions_strings.xml`
contains action/timeline states and `guide_strings.xml` contains awareness notes. Arabic is in values,
English in values-en. Shared health storage/deletion copy now explicitly includes the 100-event timeline.
Existing Content title/subtitle explain links, QR and messages. No user-facing text is hard-coded in code.
Test labels and synthetic samples are fixtures, not production strings or detector evaluation.

Functions with long declarative layouts remain cohesive screen descriptions. Domain comparison,
storage transactions, navigation and observing jobs live outside those layouts. Files stay below the
300-line review prompt; long screen functions are reviewed for responsibility, not split arbitrarily.

## 8. Kotlin/Android ideas you should be able to explain

| Construct | What it does here |
|---|---|
| enum + exhaustive when | Stable coded vocabulary and explicit mapping; prevents silent new-domain handling |
| immutable data class | Value state that can be compared and safely copied |
| extension function | Adds mapping syntax without modifying persisted domain enums |
| Flow / StateFlow | Repository observations become current screen state |
| viewModelScope / Job | Screen-owned observation; retry cancels the previous observer |
| CancellationException | Cooperative stop signal; must not become an error or a result |
| suspend / withTransaction | Database work can suspend while the whole operation stays atomic |
| @Entity / @Dao / @Database | Room schema, queries and versioning boundary |
| Migration(1, 2) | Upgrades installed data without resetting it |
| @Inject / @HiltViewModel | Constructors and scope chosen by Hilt, still directly testable |
| @Serializable route | Typed coded navigation addresses; raw user content excluded |
| rememberSaveable | Saves only onboarding/tab/filter codes in the shell; not tool input |
| collectAsStateWithLifecycle | UI observation respects the screen lifecycle |
| selectable / Role.Tab | Accessible destination label, role and selected state |

## 9. Regression evidence and limits

Current verified results: debug assembly passed; **172 tests across 50 suites, zero failures/errors,
zero skipped**, including the final expanded shell/Home tests. **Lint passed: zero errors, four
warnings**, all Gradle/Kotlin dependency-update notices. **Release assembly and R8 shrinking passed**
in 1m 43s (660 tasks: 60 executed, 600 up-to-date), producing the unsigned APK and mapping file.
Changed suites executed; unrelated tasks also used
up-to-date/cache results. This is not a forced fresh execution of every historical suite.

The first command failed before compilation because PowerShell split Gradle arguments.
A later 768 MB build compiled modules but its JVM crashed committing native metaspace. The retry
uses the existing low-memory test script and a smaller process; system memory settings were untouched.
An Android Gradle source-set cast issue in test-schema wiring was corrected to a test system property.
The first release attempt at 512 MB filled the JVM heap during R8 and reported Java heap exhaustion.
Only the identified build daemon was stopped; its diagnostics are preserved in
`output/phase-8-release-low-heap.log`. The 768 MB retry also showed heap pressure; its log is
`output/phase-8-release-768m.log`. Phase 7 already documented a 1 GB R8 heap on this machine.
The final successful release uses that proven setting, one processor/worker and the same existing
low-memory helper. This is compiler/build-host memory, not measured app memory or a
phone performance requirement. No system memory settings or project dependency versions changed.

ADB started successfully on 2026-10-10 and reported **no connected device**. No physical-device,
TalkBack, camera, performance or participant result is claimed. Acceptance gaps are also tracked in
[the phase validation record](../testing/phase-8-validation.md).

Reproduce the Windows engineering checks from the repository root:

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
./gradlew.bat assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test lintDebug --offline --no-daemon --no-configuration-cache --max-workers=1 --no-parallel '-Dorg.gradle.jvmargs=-Xmx512m -XX:ActiveProcessorCount=1 -XX:+UseSerialGC -XX:ReservedCodeCacheSize=64m -Xss512k' '-Pkotlin.compiler.execution.strategy=in-process' -I tools/low-memory-tests.init.gradle.kts
```

Quote the entire `-D`/`-P` argument in PowerShell. The existing low-memory helper limits test process
heaps; these command flags do not change production behavior or the user's system memory settings.
`--offline` uses this machine's existing dependency cache; omit it on a new machine that needs the
approved project dependencies. Pure model/testing test tasks currently have no test source; that is
not a coverage claim. Final-source evidence: `output/phase-8-toolbar-checks.log` for debug, tests and
lint (7m 52s; 889 tasks), and `output/phase-8-release-verified.log` for release shrinking.
Earlier passing logs remain in `output/phase-8-checks.log` and `output/phase-8-final-checks.log`.
The unsigned release verification does not publish or sign a Play build.

For release verification, use the same command flags with `assembleRelease` in place of the
debug/test/lint task list and change the command-line heap to `-Xmx1g`.

New tests cover category partition/old coverage, action ordering/deduplication/reconfirmation,
timeline baseline/identical/unknown/confirmed-clear behavior, actual v1 migration, transaction rollback,
100-event retention and full health deletion, read/retry/cancellation, Home repeated refresh/save failure,
action fields/filter selection/launch failure, and the real shell with a synthetic navigation graph.
The latter tests shell behavior without replacing or simulating security detectors.

The existing phase suites still cover URL/SMS extraction, result hosts, consent, storage failures,
platform scope, refresh/delete serialization and architecture/color regressions. No test fixture is a
real-device result or a model metric. No rating or usability winner is claimed to satisfy a target.

Read the new/extended tests alongside the implementation:

| Test file | What to learn from its assertions |
|---|---|
| `core/domain/.../Phase8ProjectionTest.kt` | Partition parity, mixed coverage, deduplication, severity/time/ID order and retained-unknown meaning |
| `core/domain/.../HealthTimelineChangesTest.kt` | Baseline versus a change, no duplicate changes, explicit PASS clearance and unknown gaps |
| Existing `HealthPolicyTest.kt` | Shared refresh/delete mutex now also removes the event produced by an in-flight refresh |
| `core/data/.../HealthTimelineStorageTest.kt` | Build v1 from its real exported schema, validate migration, force SQL failure and verify rollback, cap retention |
| `feature/securityscore/.../ActionCenterViewModelTest.kt` | Error versus empty versus no assessment, retry, cancellation and deletion observation |
| `feature/securityscore/.../ActionCenterScreenTest.kt` | Accessible filter selection, visible historical scope/time/severity, retry and launch-failure advice |
| Existing `HealthScreenTest.kt` | Filtered protection excludes network while leaving its source snapshot intact |
| Existing `HomeViewModelTest.kt` | Repeated taps and failed storage cannot claim a successful Home refresh |
| `feature/home/.../HomeScreenTest.kt` | Refresh is disabled while loading/busy; QR, message, Actions and Settings dispatch direct labeled callbacks |
| `app/.../NavigationShellTest.kt` | Real shell behavior with typed synthetic routes, pending onboarding shares, repeated shares, coded state restoration and wide/Arabic labels |
| Existing `ToneContrastTest.kt` | Tests the actual new navigation component color mapping in both palettes |

The app Compose test host is registered in Robolectric's package manager through an outer test rule.
It is never added to the debug/release app manifest. The UI-test libraries remain test dependencies.
The Home feature enables Android resource-aware unit tests and uses the same test-only Compose setup.
The expanded shell tests initially exposed fixture issues: a test-defined route lacked the app-module
serialization compiler plugin, and the saved-argument assertion omitted Navigation's synthetic route
intent. The fixture now reuses a serialized feature route and verifies the synthetic intent contains
no shared payload. These repairs change tests, not production security behavior.

Pending acceptance evidence:

- Arabic/English visual fit in both themes, large text, narrow/landscape and wide windows on devices.
- Real TalkBack labels, selected state, focus order and touch targets.
- Camera permissions/lifecycle, QR back behavior, repeated shares and rotation/process death.
- Actual Settings launch/failure on supported API/OEM devices and work-profile visibility limits.
- Installed v1-to-v2 migration/deletion on a physical device, including interrupted refreshes.
- Startup/tab/list performance compared with a recorded low-end-device baseline.
- Settings/Data Controls findability and navigation/action comprehension with consenting participants
  using the [predefined synthetic-task protocol](../testing/navigation-action-center-study.md).
- Independent comparison against the missing original planning PDFs and eventual real-model handoff.

These remain visible gates for Phase 9, which starts only when you request it.

## 10. Defense questions and exercises

**Why did you not build a new security engine for the new tabs?** The grouping is presentation.
Changing storage domains or thresholds would make UI work redefine security decisions and invalidate
old results. We reuse the existing assessment and verdict contracts.

**How is an Action different from a finding?** A finding is a stored observation. Actions projects
it into a work list with a next step. It does not create another status or a mark-fixed button.

**Why can an open finding survive a failed refresh?** Unknown is missing evidence. It cannot prove
that an earlier issue cleared. The row shows that it was previously observed and not reconfirmed.

**Why is timeline writing inside the snapshot transaction?** Otherwise the UI could show a new
assessment with no associated changes, or changes for an assessment that failed to save. Rollback
keeps them consistent. The trigger-failure test proves this particular failure path.

**Why not show exact setting-change time?** We only observe at explicit refreshes. The event records
a difference between assessments, not continuous monitoring of system changes.

**Why does changing the schema not bump the coverage policy?** Schema versions describe storage.
The checks, thresholds and coverage rules did not change, so the security-policy version remains.

**Why can a tool require re-entry after navigation or recreation?** Raw text and app inventories are
transient. We restore nonsensitive route position, and explain session-only advice rather than saving
input solely to make restoration convenient.

Try these exercises on a temporary branch:

1. Trace a SECURE_LOCK finding from refresh through Room, Actions and the Settings callback. Name
   which layer owns each step and explain why opening settings cannot resolve it.
2. Predict timeline events for PASS → FAIL → unknown → FAIL → PASS. Run the focused tests, then write
   a test for your prediction. Explain why baseline and repeated FAIL do not create change events.
3. Add a new UI-only label and its Arabic translation. Explain why no Room migration is required.
4. Read both exported Room schemas. Circle only the new fields; describe why no raw identifiers fit.
5. Change a rail foreground mapping to a fill shade temporarily and run the contrast test. Explain
   how testing the mapping catches a wiring mistake that a palette-only test would miss.
6. Explain the share-effect keys and draw Back behavior after Home → QR and an incoming message.
7. Use synthetic tasks to inspect Settings discoverability at 180% font size. Record observations
   honestly; a successful task by one person does not establish a population-wide usability winner.

Teach-back: explain the entire explicit refresh → atomic save → Actions → Settings → confirming
refresh flow in your own words. Then explain what happens on read failure, cancellation and deletion.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
