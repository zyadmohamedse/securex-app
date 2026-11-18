# Understand the scan audit and repairs

16 October 2026. A walkthrough for the owner of SecureX.

The deeper [second-cycle walkthrough](platform-scan-audit-cycle-2.md) continues this workflow
with five additional findings and a separate validation record. This first-cycle guide retains
its original results; use the second guide for the latest repaired build and pending device checks.

The [third-cycle engineering guide](engineering-audit-cycle-3.md) adds architecture/scalability/
hygiene ratings and an ordered technical-debt repair plan. It is an assessment, not another repaired build.

Read this alongside the [finding register](../audits/2026-10-16-platform-scan-audit.md).
This guide explains the investigation, repairs, verification and remaining device work.
It updates the existing phases rather than creating a new phase.

## 1. What was investigated

There are two different workflows behind the device tools:

1. **Health refresh** reads device settings, the default network and aggregate observations
   of visible launcher apps. It persists a bounded coded assessment and changes.
2. **Permission Inspector** reads detailed visible-app observations for a foreground session.
   It keeps the app identities in memory and does not save the health assessment.

The audit followed both from the Android reader through policy, storage and UI. It also
reviewed the Home/dashboard, finding details, Actions, timeline, Settings navigation, health
deletion, preference failure handling, privacy disclosure, manifest/DI boundaries and tests.
URL/SMS/QR detection implementation and the separate ML repository were outside the repair
scope. Existing content tests still run in the broad regression gate.

The sources of authority are AGENTS.md, the roadmap, ADRs 0008–0011 and prior audit lessons.
The original Phase 0/0.5 planning PDFs were unavailable in the app repository. The UI changes
use existing localized resources/components and the v3 reference rules; no visual redesign,
new permissions, risk score, model or database migration was introduced.

## 2. Follow one health refresh

```mermaid
flowchart TD
    Tap[Explicit refresh] --> Mutex[Shared refresh and deletion mutex]
    Mutex --> Previous[Read previous saved assessment]
    Previous --> Readers[Device / network / visible-app providers on IO]
    Readers --> Policies[Pure policies produce typed checks]
    Policies --> Gate[Validate ownership, uniqueness and availability]
    Gate --> Findings[Current findings plus retained unknown findings]
    Findings --> Transaction[Commit snapshot and coded timeline changes atomically]
    Transaction --> Screens[Home / breakdown / Network / Actions observe storage]
    Inspector[Explicit Permission Inspector] --> Transient[Bounded app details in destination ViewModel memory]
    Transient --> AppSettings[Validated app Settings action]
```

`HealthCheckId` is the stable name of a check. `CapabilityAvailability` describes whether
Android exposed enough information. `CheckOutcome` describes what the policy established.
`HealthObservation` carries a typed fact such as enabled, disabled or open Wi-Fi. A number
can hold an aggregate count or patch age; it must not become a package or network identifier.

An unavailable check cannot pass. An informative OS version or VPN flag is not a security
score. Opening Settings does not resolve an issue. The next successful explicit assessment
must establish a confirming PASS before an earlier finding disappears.

### The thirteen implemented health checks

| Check | Source and actual meaning | Important limit |
|---|---|---|
| Secure lock | `KeyguardManager.isDeviceSecure`; missing lock yields a finding | Denied/missing service is unknown; no claim about password strength |
| Android version | API level information | No invented OS-support verdict |
| Patch age | Strict, nonfuture patch date relative to UTC date | Information only; no invented age cutoff |
| Developer options | Readable global setting | Enabled deserves review, not a compromise claim |
| USB debugging | Readable ADB global flag | Does not establish wireless-debugging state |
| Wi-Fi security | Exposed API 31+ default-network security type | No underlying Wi-Fi inference through VPN; unknown/vendor types stay unknown |
| Captive portal | OS capability flag | Connectivity review, not interception detection |
| Validated connectivity | OS capability flag | OS validation is not trust or website safety |
| VPN state | Default-network VPN transport | Information only; does not prove every app is routed or protected |
| Private DNS | API 28+ system private-DNS active flag | Information only; app/VPN DNS and provider trust are unverified |
| App permission grants | Count of inspected visible apps with allowlisted granted clusters | Requested is not granted; grant is not misuse; zero does not pass |
| App special capabilities | Count with declarations or positive enabled observations | Declaration is not enabled access; unreported is not disabled |
| App installation source | Count with reported installer metadata | Information only; installer metadata is not trust |

The permission-cluster allowlist covers camera, microphone, location, contacts, calendar,
messages, phone and media. It does not reconstruct every permission, AppOps, one-time,
approximate, selected-media or foreground restriction. The API mapping is deliberately scoped.
Accessibility/admin/listener APIs provide positive facts only. Overlay and unknown-install
access for other apps remain manual Settings review. No whole-device inventory is promised.

## 3. How the investigation was performed

The working tree already contained extensive uncommitted work. It was preserved. Before
repairs, 127 principal source/resource files were copied locally under
`output/platform-audit-before/` and hashed in `output/platform-audit-before.csv`.
Each copied filename has a `.before` suffix to keep source-scanning tools from treating it
as live application/test code. The first broad style gate caught unsuffixed copies; the
copies were renamed, and the gate was rerun without changing the style baseline.
These local audit snapshots do not contain inspected user app inventories or network data.
They are source-code evidence, not a replacement for committing your work.

The review checked:

- Android getters, API guards, grant-bit classification, current-network scope and per-field failures.
- Deterministic policies, coverage counts, missing checks, ownership and conflicting results.
- Retention, migration, transaction rollback, deletion serialization and separate consent storage.
- ViewModel loading/busy/error/retry paths, duplicate taps, cancellation and delayed emissions.
- Nested permission screens, empty states, findings/time/status, safe Settings actions and localization.
- Module dependencies, absence of models/permissions/logging, bounded work, style and existing CI.

The original focused tests passed. New tests were then written against production code before
its fixes. Eight regression cases failed, establishing the specific defects rather than
relying only on a reviewer impression. Three additional presentation/navigation/platform
contract findings were repaired and covered by post-fix assertions. Final validation also
exposed a configuration-cache defect in the build gate. See S01–S12 in the register.

Evidence files:

- `output/platform-audit-baseline.log`: successful original focused baseline.
- `output/platform-audit-reproductions.log`: first failing regression run.
- `output/platform-audit-reproductions-extra.log`: Home timing failure plus initial network-test compile error.
- `output/platform-audit-network-reproduction.log`: corrected API 31 network fault reproduction.
- `output/platform-audit-red/`: preserved failing XML reports.
- `output/platform-audit-format.log`: formatting result for this audit's edited Kotlin files.
- `output/platform-audit-validation.log`: broad post-repair gates.
- `output/platform-audit-final-host.log`: final-source debug, test, lint and style gate.
- `output/platform-audit-final-host-verified.log`: successful host gate after the cache fix.
- `output/platform-audit-final-release.log`: separate final-source release shrinking gate.
- `output/platform-audit-privacy-tests.log` and `output/platform-audit-privacy.log`: privacy checks.

The compile error used a hidden platform setter directly in a test. It was corrected to use
the supported Robolectric shadow setter. That failed harness attempt is preserved and is
not counted as an application bug.

## 4. Why each repair matters

### S01 — A successful read cannot prove a successful save

Home observes Room and also launches an explicit refresh. These are separate asynchronous
operations. Previously, a delayed observer emission cleared `failed`, even if the refresh
had just failed to save. The new timing test delays the observer while letting the refresh
read complete first. It verifies the error remains visible and that a later explicit retry
can recover. The observer now updates saved data without clearing the operation error.

Learn: a screen can display an older valid snapshot and a new operation failure at the same
time. A single coroutine finishing successfully does not establish that another operation succeeded.

### S02–S03 — Validate a provider before trusting its output

The orchestrator already rejected duplicate ownership between providers. It did not reject
duplicate results inside one provider response. `associateBy` kept the last result, so a
synthetic FAIL followed by PASS could clear a finding. Current adapters do not intentionally
produce this output; the bug was at the shared boundary future adapters also rely on.

Results are now grouped by check ID. A missing or duplicated result becomes READ_ERROR and
NOT_ASSESSED. Tests cover both FAIL/PASS orders and preservation of an existing finding.

Unavailable checks previously kept factual-looking observations/numbers after their outcome
was sanitized. Those details are now cleared, while READ_ERROR and NO_CONNECTION retain
their useful explanation. Availability, outcome and displayed facts must tell a consistent story.

### S04 — Confirmation belongs to the state the user reviewed

Health deletion confirmation previously survived a reload. A callback could still delete
while the new read was loading or had failed. Reload now closes the old confirmation, and
confirming checks current availability, busy/error state and presence of saved data again.
The existing shared mutex still serializes deletion with refresh; URL consent is untouched.

Learn: disabling a UI control is useful, but the ViewModel must also guard the operation.
Callbacks, retries and state changes can occur after the original button was shown.

### S05 — Preserve independent readable network facts

The optional API 31 Wi-Fi security getter could throw into a provider-wide error handler.
That erased readable captive-portal and validation observations. Its narrow handler now
returns UNKNOWN for Wi-Fi security while the rest of the passive snapshot continues.

The API 31 test injects a SecurityException at that getter and asserts that the independent
connectivity results remain. The default-network identity comparison still rejects a network
change during the read. No probes or sensitive Wi-Fi identifiers were added.

Learn: isolate failure where facts are independent. A top-level denied network read still
invalidates the provider, while a denied optional field invalidates that field alone.

### S06–S07 — Scope must follow users into details

The app list explained partial launcher visibility, but app and permission detail branches
did not retain that disclosure. `InspectorScope` now renders the same localized scope and
partial-read warning on every branch. Permission guidance also shows the isolated package
identity, because an app display label alone does not identify the Settings target.

An empty returned report now says that no readable launcher apps were observed. A nonempty
report hidden by filters/search retains the no-matches message. Neither implies a risk-free device.

Learn: a disclosure on a parent page does not automatically explain a nested screen.

### S08 — A changed count is still a changed assessed observation

The timeline compared outcome and observation code, but ignored `number`. For example,
two observed apps with granted clusters becoming three still produced WARNING/OBSERVED_COUNT,
so the timeline missed the change. It now compares the number too, only for assessed checks.

The event remains the existing CHECK_CHANGED code and assessment time/version. It does not
store the count, identities or exact time an app permission changed. Identical refreshes
remain silent; information-only/unavailable observations still cannot create a clearance.

### S09–S10 — Connect the action and time to the actual finding

A connectivity finding can concern a cellular default network. The network action therefore
opens public wireless/network controls rather than always opening Wi-Fi configuration.
It still has a fixed action, no analysis payload and recoverable launch failure.

Finding details now explicitly say whether the latest assessment reconfirmed the finding.
The existing Action Center predicate was extracted into a shared pure domain helper, so
the two screens use the same rule. Network shortcuts also expose the finding name and its
observed time. Previously observed network findings may concern another network; identifiers
are deliberately absent, so the app cannot claim that an old finding belongs to today's network.

### S11 — An app can disappear between two successful-looking stages

The adapter read package metadata and then tried to read its installer. If the app disappeared
between those calls, the caught NameNotFoundException made the installer unknown but did not
mark the report partial. It now sets `incomplete` for that disappearance. Previously read
metadata remains a scoped observation; it does not become proof that the app is still installed.
An API 31 PackageManager shadow exercises this exact read boundary.

### S12 — Build callbacks must support the enabled configuration cache

After the app tests and lint passed, Gradle failed to store the style task because its
`doFirst` callback invoked the build script's `file(...)` method. Gradle cannot serialize
that script reference. The callback now captures a File resolved during task configuration.
The style rules and baseline are unchanged. Successful cache storage and reuse are the
regression check; the cache was not disabled to hide the problem.

## 5. Read the repaired code in this order

| File | What to understand |
|---|---|
| `core/model/.../health/HealthAssessment.kt` | Availability, outcome, observation, check and snapshot vocabulary |
| `core/data/.../health/AndroidDeviceProtectionProvider.kt` | IO reads and unknown settings; existing strict date parsing |
| `core/data/.../health/AndroidNetworkPostureProvider.kt` | Default-network snapshot, API guards, isolated optional Wi-Fi read |
| `core/data/.../health/AndroidAppInspector.kt` | 200-app cap, granted clusters, declarations and transient metadata |
| `core/domain/.../health/RunSecurityHealthRefresh.kt` | Mutex, provider timeout, uniqueness/sanitization and retained findings |
| `core/domain/.../health/HealthTimelineChanges.kt` | Changes between assessments; number comparison and unknown rules |
| `core/data/.../health/RoomHealthRepository.kt` | Transactional snapshot/event writes; strict bounded coded storage |
| `core/domain/.../health/ProjectHealthActions.kt` | Shared reconfirmation predicate and action ordering |
| `feature/home/.../HomeViewModel.kt` | Observer state versus explicit-operation errors |
| `feature/permissioninspector/.../InspectorAppRow.kt` | Shared scope notice and app observations |
| `feature/permissioninspector/.../InspectorPermissionDetail.kt` | Scope, package identity, grant explanation and Settings action |
| `feature/settings/.../HealthDataControls.kt` | Fresh confirmation and deletion preconditions |
| `app/.../navigation/HealthSettingsNavigator.kt` | Fixed public Android destinations |
| `build.gradle.kts` | Configuration-cache-safe style baseline validation callback |

All paths above are relative to the repository; `...` abbreviates the package folders.
Keep the actual class names when searching. The complete changed-file inventory is recorded
under `output/platform-audit-kotlin-files.txt` and the final audit change record.

## 6. Verification

The original focused baseline passed in 1m 41s. Eight negative regression cases were then
captured. Post-repair results are recorded below after the broad gate completes.

On Windows PowerShell, use the project's existing runtime/cache and low-memory helper:

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
./gradlew.bat assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test lintDebug ktlintCheck --continue --offline --no-parallel --max-workers=1 -I tools/low-memory-tests.init.gradle.kts '-Dorg.gradle.jvmargs=-Xmx768m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8'
./gradlew.bat assembleRelease --offline --no-parallel --max-workers=1 '-Dorg.gradle.jvmargs=-Xmx1536m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8'
```

`--offline` uses existing Gradle dependencies. Robolectric may separately need its Android
test runtime for a newly exercised API. This audit extends passive provider cases to API
26/28/31 and adds an API 31 optional-field failure regression. These are JVM Android doubles,
not physical devices or network-security evaluations. The style baseline is not regenerated.

Initial execution required access to the configured Gradle cache outside the workspace;
the sandbox denied its lock file. The approved retry used the same existing cache. No
system memory settings were changed. ADB also required starting its local server; it then
reported no device/emulator. There are no new device results for this repaired build.

The first combined build's release optimizer saturated the 768 MB heap. A thread/heap
diagnostic confirmed active R8 work, 100% young-generation use and almost 100% old-generation
use. Only the audit's verified Gradle daemon was stopped; that intentional stop appears as
"daemon disappeared" in the first log. Final host checks and release optimization were run
separately, with 1536 MB for the release invocation. The project's Gradle properties and
the user's system memory settings were not changed.

Final host results on the repaired source:

| Gate | Recorded result |
|---|---|
| Debug assembly | Passed |
| Unit/Compose/Room tests | 200 tests in 57 suites; 0 failures, errors or skipped cases |
| Android lint | 15 reports; 0 issues |
| Kotlin style | Passed; existing baseline unchanged |
| Gradle configuration cache | Stored successfully in the 31-second verified gate; reused in the 12-second repeat |
| Release assembly and shrinking | Passed in 4m 5s; unsigned APK, R8 executed |
| Privacy checker negative probes | 6 passed |
| Final release privacy invariants | Passed: manifest, schema, backup, production logging scan and R8 mapping |
| Real device/emulator | None connected; no new device validation |

Some unchanged tasks were up-to-date or cached. This was not a forced clean rebuild or
coverage measurement. Warnings from deprecated test-fixture/toolchain APIs and Gradle's
future-version compatibility reporting are visible in the logs; zero lint issues does not
mean the compiler/toolchain printed no warnings.

The [machine-readable validation record](../testing/2026-10-16-platform-scan-validation.json)
contains the final debug/release APK hashes, counts, command-log references and open device
evidence. `output/platform-audit-final-source-hashes.csv` identifies the repaired code/resources.
The release APK is unsigned and was not installed or submitted to a store during this audit.

## 7. Device acceptance procedure still to run

Use a test device and synthetic fixture apps. Do not paste real inventories, messages,
network identifiers or full links into logs or screenshots shared for this study.

1. Open Home/Device/Network/Permission Inspector without refreshing. Confirm opening a screen
   never starts an assessment. Before the first refresh there must be no score or passing claim.
2. Explicitly refresh. Check observed time, assessed/unassessed coverage and storage disclosure.
   Change a test-device setting manually, return, and confirm that returning alone resolves nothing.
   Refresh explicitly to observe the new fact.
3. On test networks, check Wi-Fi, cellular, no connection, VPN default, portal indication and
   OS validation changes. Record which facts Android actually exposes. PSK/EAP, VPN and DNS
   information must not become a whole-network trust claim. Test network Settings from cellular.
4. Inspect visible apps, expand a selected app, open a granted-cluster detail and use Back.
   Confirm scope/partial warnings, package target, declared versus reported-enabled wording,
   no-observation versus filtered empty states, retry and Settings launch failure guidance.
5. Check repeated refresh taps and cancel a destination during inspection. Test an app
   disappearing during the read and return from Settings. Newly visible is not newly installed.
6. Start health refresh, request confirmed health deletion, then verify that snapshot and
   timeline disappear after the in-flight work is serialized. URL consent/history must remain.
   A failed/reloading read must not reuse old deletion confirmation.
7. Exercise Actions and finding detail after an unavailable refresh. Verify previous/reconfirmed
   wording and original observation time. For network findings, retain the historical-network limit.
8. Repeat the changed flows in Arabic/English, light/dark, 200% text, narrow/landscape and
   TalkBack. Check announced button names, disabled states, focus order and reachable warnings/actions.
9. Rotate and kill/recreate the app process. Restore only nonsensitive navigation; detailed app
   inventories must require re-entry/inspection. Repeat on API 26/28, 30, 31+ and an OEM/work profile.

Record date, build identity, model/API, scenario, expected result, actual result and gaps.
Previous Phase 9 device evidence does not automatically validate these new changes.
No >8/10 rating, performance result, A/B winner, coverage percentage or detection metric is
claimed without the evidence needed to justify it.

## 8. Explain it in your defense

- Why are availability and outcome separate? An unreadable check establishes no passing fact.
- Why retain a finding after a failed scan? Failure to observe does not establish resolution.
- Why can one denied Wi-Fi field leave connectivity facts usable? They are independent OS observations.
- Why reject duplicate provider results? Ordering must not select a security fact accidentally.
- Why can a Room observer show data while an error remains? Reading old data does not confirm a new save.
- Why clear a confirmation on reload? It belonged to state the user reviewed earlier.
- Why are app identities transient but aggregate counts persistent? They serve different workflows and privacy needs.
- Why is the timeline bounded and transactional? It should describe committed assessments without unbounded surveillance.
- Why do passing tests not prove the phone is secure? They verify specific app contracts under defined inputs.

For practice, trace a disabled secure lock through the provider, policy, refresh, database,
Actions and detail screen. Then replace its next observation with READ_ERROR. Explain why
coverage becomes unassessed while the earlier finding stays open and is not reconfirmed.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
