# Phase 7 — Permission Inspector and Application Trust

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](platform-scan-audit-cycle-2.md).

Repair follow-up, 16 October 2026: the [scan audit guide](platform-scan-audit-and-repairs.md)
covers nested scope/partial-read disclosures, visible permission-action package targets and
distinct empty observations. Its verification record supersedes no earlier device result.

## What you can now do

Open Permission Inspector and explicitly inspect up to 200 visible launcher apps in the current
Android profile. Each row shows its package ID, observed granted permission clusters, declared
special capabilities, separately reported enabled accessibility/admin/notification access,
Android first-install timestamp, and API 30+ reported installer when readable.
Tap the row to review its permissions in Android Settings. Five separate actions open accessibility,
overlay, device-admin, notification-listener and unknown-app-installation Settings for manual review.
Device-admin review opens the public security Settings landing page; choose device administrators
there. Settings failures have an honest fallback message.

Opening the screen never scans automatically. Repeated refresh taps are guarded. Failure retains
older details with a warning and allows retry. Cancellation is propagated; a cooperative timeout
becomes a recoverable failure. Package metadata disappearing mid-read marks coverage partial.
Arabic is the default, English is provided, and package identifiers are isolated for LTR reading.

This phase deliberately implements a scoped inspector. It does **not** establish comprehensive
enabled special access or a whole-device inventory. The roadmap adjustment is documented in
[ADR-0010](../adr/0010-scoped-application-inspection.md). Original Phase 0/0.5 PDFs remain unavailable;
existing roadmap, ADRs and repository instructions were used rather than inventing their contents.

## Android concepts to learn

1. **Package visibility:** Android filters package queries. A MAIN/LAUNCHER `<queries>` intent
   enables the selected launcher workflow, without QUERY_ALL_PACKAGES. Hidden services, profiles,
   disabled/non-launcher apps and OEM behavior limit coverage. Empty results never imply safety.
2. **Requested versus granted:** `requestedPermissions` names requests; corresponding
   `requestedPermissionsFlags` must contain REQUESTED_PERMISSION_GRANTED before a cluster is shown.
   The explicit allowlist groups camera, microphone, location, contacts, calendar, messages, phone
   and media. Groups do not express precise/approximate, selected-media, foreground or AppOps scope.
3. **Special access differs from runtime permissions:** a service/receiver declaration or overlay/
   installation request indicates a capability, not that it is enabled. Caller-only APIs such as
   `canDrawOverlays(context)` and `canRequestPackageInstalls()` do not audit arbitrary other apps.
   This version leaves overlay/install grants unassessed and routes the owner to system Settings.
   Separately, public AccessibilityManager, DevicePolicyManager and AndroidX NotificationManagerCompat
   APIs provide positive reported observations for the other three categories. Only facts intersecting
   inspected visible apps are shown; an absent or restricted observation never means disabled.
4. **Installation source is metadata:** API 30+ `getInstallSourceInfo` may report an installer package.
   It can be missing/invisible/removed; neither presence nor absence establishes trust or malware.
5. **Newly visible is not newly installed:** the ViewModel compares two successful observations in
   one session. It labels additions as newly visible; Android firstInstallTime is shown separately.
   The first scan has no baseline. Screen closure/process death clears it. Rotation normally retains
   the destination ViewModel. No background detection or WorkManager is added without a need.

## Read the code in this order

| File | Responsibility |
|---|---|
| `core/model/.../AppInspection.kt` | Pure observation vocabulary; transient package facts |
| `core/domain/.../health/AppInspectionPolicy.kt` | Inspector port and aggregate review policy |
| `core/data/.../health/PermissionClassification.kt` | Explicit grant-bit cluster mapping |
| `core/data/.../health/AndroidAppInspector.kt` | Main-safe, bounded Android metadata adapter |
| `core/data/.../health/AndroidSpecialAccessReader.kt` | Positive public service/admin/listener observations; no absence inference |
| `core/data/.../health/AndroidApplicationHealthProvider.kt` | Aggregate health-provider adapter |
| `feature/permissioninspector/.../PermissionInspectorViewModel.kt` | Explicit reads, busy/error/retry and session baseline |
| `feature/permissioninspector/.../InspectorAppRow.kt` | Resource-based presentation of observations |
| `app/.../navigation/InspectorSettingsNavigator.kt` | Fixed actions and validated package URI targets |

The feature depends on domain/model/UI, never data or another feature. Hilt binds the adapter in
core:data. Security decisions stay out of composables. Package settings URI construction accepts
only bounded package-name syntax and handles missing/denied Settings activities. No app is launched,
uninstalled, granted/revoked permission, or disabled automatically.

## Health integration and privacy

The separate explicit **health refresh** reads the inspector independently and saves aggregate
codes/counts only. The inspector screen's refresh saves no health data. There is no shared retained
inventory cache, and the two screens can reflect different read times.

- Privacy: visible apps with observed sensitive grants produce a review finding.
- Application Trust: visible apps declaring special capabilities or with reported enabled access
  produce a review finding.
- Reported installer count is informational and unassessed, not a trust score.
- Zero observations remain unassessed; partial visibility cannot establish a pass. Previous open
  findings survive absent/unknown observations. Generic system Settings is the saved finding action.

Policy is now `health-coverage-3`. New checks absent from older snapshots remain unassessed; the
recorded policy and timestamp remain visible. No Room table change or destructive migration is
needed for new enum codes. Refresh/deletion serialization and independent URL consent remain.
Detailed package and installer IDs are never persisted or logged, including during failures.
No INTERNET, sensitive runtime permission, broad package permission, telemetry or ML was added.

## Validation evidence

Local verification on 2026-10-08:

- Debug APK assembly completed against the final sources.
- **144 tests in 43 suites: zero failures, errors or skips.** Includes the earlier phase regressions
  and the new public special-access observations. JUnit XML reports provide the counts; no code
  coverage percentage or model-detection metric is inferred.
- Root `lintDebug` passed in 3m 29s: **zero errors, seven dependency-update notices** (Gradle,
  three CameraX dependencies and three Kotlin plugins). The patch-age wording warning was fixed by
  showing an explicit unit label before the exact number in both languages.
- Arabic/English resource keys and format arguments match.
- The merged release manifest contains MAIN/LAUNCHER queries and CAMERA/ACCESS_NETWORK_STATE plus
  AndroidX's signature receiver permission. No INTERNET, QUERY_ALL_PACKAGES, READ_SMS, location or
  NEARBY_WIFI_DEVICES permission. MainActivity is the only exported activity; the existing AndroidX
  ProfileInstallReceiver remains exported with `android.permission.DUMP` protection.
- Root `assembleRelease` **passed in 7m 23s**, including fresh R8 shrinking, application packaging
  and every library resource-verification task (656 tasks). The unsigned release APK is
  **3,059,092 bytes**; the final-source debug APK is **17,827,477 bytes**. No signing for publication
  or upload was performed. Local logs: `output/phase-7-complete-validation.log` (debug/tests before
  splitting the remaining gates), `output/phase-7-final-lint.log`, and
  `output/phase-7-release-verified.log`. JUnit XML remains under each module's `build/test-results`.

The host ran out of native memory and disk space during earlier attempts. Only regenerable project
intermediates, task-local temporary files, Gradle task-cache entries and project configuration cache
were reclaimed. A truncated binary test-results file from the disk-full run was removed, preserving
source and XML reports; the affected tests then passed. Final validation was split into fresh
processes. Debug/tests/lint use a 512 MB build heap and the existing low-memory test helper; R8 was
successfully completed with a 1 GB build heap after diagnostics showed pressure at 512/768 MB. No Windows memory
settings, SDK dependencies, user data or source were deleted. Local build temporary files are ignored.

The regression suite covers domain review semantics, missing grant flags, metadata disappearance,
ViewModel repeated taps/error/retry/cancellation/timeout, scoped actions and Compose Arabic dark
large-text reachability. Public-access tests distinguish positive observations, empty observations,
per-category denial and cancellation. API 28 Robolectric doubles are not package-visibility/OEM or API 30+
installer validation; real Android behavior remains pending.

On 2026-10-08 ADB started successfully but found no devices; no installed AVD was returned.
The owner explicitly chose to continue with device checks pending. See
[device validation record](../testing/device-validation-2026-10-08.md).

| Manual scenario | Expected result | Status |
|---|---|---|
| Arabic/English × light/dark; large text; narrow/landscape | Limits, refresh and Settings actions readable/reachable | Pending device |
| TalkBack focus/roles, back navigation and busy state | Meaningful labels and predictable traversal | Pending device/human |
| Denied versus granted permission on synthetic app | Only observed grants appear; no malware claim | Pending device |
| Toggle each special access in Settings | Declarations stay declarations; reported service/admin/listener positives remain scoped; overlay/install/unknown states use manual review | Pending device/OEM |
| API 26/28, 30 and 31+ installer facts | Unsupported/unknown preserved; source not called trusted | Pending devices |
| Hidden, work-profile, disabled or non-launcher test app | Coverage remains explicitly limited | Pending device |
| Install/uninstall or enable launcher component between reads | Newly visible label, not proven new installation | Pending device |
| Rotation/process death/re-entry | No persisted inventory; process restart loses baseline | Pending device |
| Inspect then health refresh then delete health | Only aggregate snapshot survives refresh; deletion preserves URL consent | Automated components; device pending |

No A/B winner or numeric health grade is claimed. The existing synthetic-task study protocols still
need participants; [Phase 7 comprehension tasks](../testing/app-inspection-usability-study.md) cover
declarations, sources and limited visibility. No arbitrary score was assigned to declare all aspects above 8/10.

## Exercises

Trace a requested-but-ungranted camera permission through classification. Explain why a declared
accessibility service is not necessarily enabled. Compare an old health-coverage-2 snapshot with
current coverage without changing its timestamp. Simulate an app disappearing mid-read and explain
why incomplete coverage cannot resolve an old finding. Explain why a newly visible package may
not be a new installation, and what extra privacy/release review a durable baseline would require.

## Remaining roadmap after Phase 7

- **Phase 8 (planning updated after Phase 7, ADR-0011):** Device / Network / Content navigation,
  a shared Action Center, bounded redacted health timeline and awareness content if retained.
  Overall scores/grades remain deferred. See `remaining-phase-design-plan.md`; no Phase 8
  implementation was started.
- **ML track:** owner-supplied URL/SMS model packages, preprocessing specs, golden vectors and model
  cards; later authorized adapter/parity/on-device benchmark integration. Production models remain
  unavailable. No ML is trained, downloaded or simulated here.
- **Phase 9:** navigation/action comprehension and device/instrumented validation, OWASP MASVS/exported-component review, baseline profile,
  accessibility/RTL/low-end testing, privacy policy, Play Data Safety, signing and internal/closed tracks.
- **Phase 10:** graduation report, architecture diagrams, experiment metrics, prepared demo and defense.
- **Carried evidence/capability gaps:** physical-device Phases 3–7 checks and participant studies;
  broad visibility, comprehensive enabled-special-access reads and durable new-install monitoring
  remain deferred rather than promised. Phase 0/0.5 source PDFs still need recovery for final traceability.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
