# Device, permission and passive-network audit — 16 October 2026

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](../learning/platform-scan-audit-cycle-2.md).

This is an audit and repair of existing functionality in Phases 5–8 and its Phase 9 gates.
It does not start Phase 10. The owner's walkthrough is
[the investigation and repair guide](../learning/platform-scan-audit-and-repairs.md).

## Scope and authority

Inspected all production files in `core/data/.../health`, `core/domain/.../health`, health
models and shared health UI; Home health state; device protection, Permission Inspector,
Network, health breakdown, finding details, Actions and timeline; Settings preferences,
privacy/data controls and history consent boundary; DI, manifests, Settings navigators,
app navigation wiring, related tests, CI and release/privacy checks. The permission
inspector includes application metadata and reported special access, not just runtime grants.

Excluded the separate ignored ML repository, detector implementation/integration, and new
URL/SMS/QR detection work. Those are separate content flows; their tests still participate
in the broad regression gate. No ML artifact was implemented, downloaded, trained or simulated.

Read AGENTS.md, roadmap, ADRs 0008–0011, the October 7 audit and October 8 repair review,
existing phase guides and v3 design rules/reference sources. Original Phase 0/0.5 PDFs were
not found in the app planning files; independent PDF traceability is unverified. Existing
uncommitted work was preserved. `output/platform-audit-before.csv` records a pre-repair
inventory of 127 Kotlin/resource files in the principal audited directories; its count is
not the complete repository size or a coverage percentage.

## Findings and repairs

| ID | Priority | Defect and trigger | Repair and regression evidence |
|---|---|---|---|
| S01 | P2 | Home's restarted storage observer could clear a failed refresh/save error when an older snapshot arrived later. | Observer emissions preserve the operation error. Explicit retry/success clears it. `HomeViewModelTest.delayedSavedSnapshotCannotHideARefreshWriteFailure`. |
| S02 | P2 | Refresh used last-entry-wins for duplicate provider check IDs. Conflicting FAIL/PASS could clear a previous finding. This is a latent boundary defect, not output produced by current adapters. | Duplicate owned results become unavailable/READ_ERROR, preserving the finding. Both orderings tested in `HealthRefreshIntegrityTest`. |
| S03 | P2 | An unavailable provider result had its outcome sanitized, but retained an enabled/disabled observation and numeric fact that the UI could display. | Unsupported/unavailable facts lose unsupported detail and numbers, while meaningful READ_ERROR/NO_CONNECTION reasons survive. `HealthRefreshIntegrityTest`. |
| S04 | P2 | Health deletion confirmation survived reload; confirming while the new read failed could still delete. | Reload invalidates confirmation; confirmation rechecks loading, failure, busy and presence of data. `HealthDataViewModelTest.reloadingInvalidatesAnEarlierDeletionConfirmation`. |
| S05 | P2 | Denying the API 31 Wi-Fi security field discarded independent readable network capabilities. | Restrict failure to that optional Wi-Fi fact. API 31 `NetworkFactIsolationTest` injects a denial and requires connectivity observations to survive. This establishes fault handling, not a claim about how often an OEM denies this field. |
| S06 | P2 | Nested app/permission views omitted the scope and partial-read warning visible on the list. A display label also replaced the visible target package in permission guidance. | Shared scope notice on all three views; permission guidance exposes the isolated package target. Compose regression checks these disclosures. |
| S07 | P3 | Zero readable apps used the same message as a nonempty report filtered to no matches. | Reuse the existing localized empty-observation disclosure; retain the filtered-list message for actual filtering. Compose regression. |
| S08 | P3 | An assessed aggregate count change with unchanged outcome/observation produced no timeline event. | Compare the numeric fact as well; save only the existing coded CHECK_CHANGED event. Repeated identical observations remain silent. `HealthRefreshIntegrityTest`. |
| S09 | P3 | A default-network action always opened Wi-Fi Settings, even for cellular connectivity findings. | Use public wireless/network controls; fixed intent, no input payload. `HealthSettingsNavigatorTest` asserts the action and existing failure recovery. |
| S10 | P2 | Finding detail gave only a generic retention explanation, without explicitly distinguishing reconfirmed and previous findings. Network finding shortcuts lacked their check name/time. | Reuse a shared domain projection predicate for explicit detail status; expose network shortcut name/time. Projection and Compose tests cover current/previous states; existing network UI action test remains. |
| S11 | P2 | An app disappearing between package metadata and installer-source reads left `incomplete` false, despite the caught NameNotFoundException. | Mark the observation partial while retaining unknown source metadata; an API 31 PackageManager shadow tests the mid-read disappearance. |
| S12 | P2 | The style gate captured the Gradle script through `file(...)` in `doFirst`, causing the otherwise completed host gate to fail when storing its configuration cache. | Resolve the baseline File during task configuration, then capture that serializable value in the execution callback. Verify cache storage and reuse without disabling the cache or regenerating the style baseline. |

Eight failing regression cases were captured before their production fixes: S01–S08.
S06's regression combines disclosure/identity assertions; it initially failed on the missing
scope. S09–S11 are source/UI contract findings with post-fix regression assertions, not
device reproductions. Failing XML is preserved under `output/platform-audit-red/`.
S12 was reproduced by the final host command's configuration-cache failure and repaired as
part of making the scan validation gate usable.
An initial API 31 test-harness compile error was corrected to use Robolectric's
`ShadowNetworkCapabilities.setTransportInfo`; it was not an application defect.

## Architecture, privacy, hygiene and scale

The provider → domain policy → explicit serialized refresh → repository structure remains
appropriate. The direct permission-inspection session does not write health results. No
feature-to-feature edge, model runtime, new permission, risk weight or overall score was added.
Storage remains Room v2; current coverage policy remains `health-coverage-3`.

Inspected adapters keep Binder/metadata work on IO. App metadata reads are capped at 200
distinct packages; presentation/search is bounded by that cap and the query by 120 characters.
The launcher query's OS-allocated result and platform Binder calls are not hard memory/time
bounds; coroutine timeouts are cooperative. The timeline stays at 100 events with atomic
snapshot/event writes. Unknown reads retain findings; only a confirming PASS clears them.
Actual Room migration/rollback tests remain in the regression suite.

No sensitive logging, persisted inventory, network identifiers, active network probes,
background monitoring, broad package visibility, or new runtime-permission flow was found
in the inspected scan paths. Health deletion remains separate from URL history/consent.
Cancellation is explicitly propagated through providers' callers and ViewModels. No shared
preference corruption reset was introduced. Settings targets use fixed public actions;
app-specific targets remain package-validated.

Kotlin formatting was applied only to the edited audit files, with the existing style
baseline left intact. File/function length was reviewed as a responsibility question:
the inspector's stateless mutually exclusive views and shared UI helpers do not justify
a new module or scan framework. The bounded timeline's eager rendering remains a profiling
opportunity, not a demonstrated performance bug. No new benchmark or coverage percentage
was fabricated.

## Verification and limits

The pre-repair focused baseline passed in 1m 41s. Some tasks were up-to-date; this was not
a forced clean rebuild. The full post-repair results and exact commands are recorded in
the guide, `output/platform-audit-final-host-verified.log`, cache-reuse log and separate release
log. The earlier `output/platform-audit-validation.log` preserves failed/interrupted attempts.
Results must be read with that record;
this report does not certify an absence of undiscovered bugs.

Final gates: debug assembly passed; **200 tests in 57 suites, zero failures/errors/skipped**;
**15 Android lint reports, zero issues**; Kotlin style passed with unchanged baseline;
configuration cache stored and reused successfully. The separate unsigned release build
passed with R8 executed in **4m 5s**. Selected release privacy invariants and six negative
privacy-checker probes passed. Exact artifact hashes and evidence are in the
[validation record](../testing/2026-10-16-platform-scan-validation.json).

ADB started successfully, but reported no connected devices/emulators on 16 October.
Consequently this audit cannot certify real settings changes, OEM filtering, work profiles,
network transitions, TalkBack, rotation/process death or the complete bilingual layout matrix.
Historical Phase 9 device results are prior evidence, not validation of this repaired build.
No justified >8/10 rating is assigned: physical-device, platform and usability evidence is
incomplete. Host tests establish specific contracts, not whole-device safety or detection accuracy.

Primary API references checked during this audit:

- [WifiInfo security type and unknown state](https://developer.android.com/reference/android/net/wifi/WifiInfo#getCurrentSecurityType()).
- [PackageInfo grant flags](https://developer.android.com/reference/android/content/pm/PackageInfo#requestedPermissionsFlags).
- [Public Settings destinations](https://developer.android.com/reference/android/provider/Settings#ACTION_WIRELESS_SETTINGS).

## Remaining acceptance work

Use the device procedure in the guide on API 26/28, 30 and 31+ and at least one restricted
profile/OEM. Keep unsupported/redacted capabilities unassessed; do not solve missing evidence
by requesting unrelated sensitive permissions. Repeat locale/theme/font/window/TalkBack and
refresh-versus-delete scenarios on the repaired build. No participant comprehension result,
model quality, numeric security grade or release approval is established by this audit.
