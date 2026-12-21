# ADR-0010 — Scoped application inspection without a stored inventory

## App security review · 20 December 2026

For each visible launcher package, use the [debuggable flag](https://developer.android.com/reference/android/content/pm/ApplicationInfo#FLAG_DEBUGGABLE)
from the same bounded package read. Exclude SecureX, system packages and updated
system packages from this flag check. A missing ApplicationInfo is incomplete
evidence. The flag allows debugging under suitable conditions. It cannot establish
a connected debugger, an exploit or a malicious app.

Group this observation with positive reports of enabled Accessibility services,
notification listeners and active device administrators by visible package.
An installed service declaration, permission to post notifications, installer
name or an ordinary runtime grant cannot trigger the review. The user decides
whether the capability fits the app. Android controls any changes.

Keep the last successful read time and the app observations in process memory.
The existing explicit refresh, inspection limit and storage policy are unchanged.
The optional session view contributes no findings, resolutions or passes to
health-coverage-6. No new package query, permission, probe or background work.

## Android grant groups · December 2026

The app page and category list use the same Android grant flags. Manifest
requests never count as access. Missing flags stay unknown. Returning from
an explicit app settings handoff refreshes the transient report only. Include
notification posting from Android 13, nearby devices, call logs, physical
activity, body sensors, photos and video, and audio. Separate notification
listener access from posting. Groups express at least one observed grant,
not actual use, notification delivery or full access to all files.
Expanded group coverage can change the aggregate after a new check.
Earlier snapshots stay untouched.

## Graduation Stage 2 · 14 December 2026

Readable app aggregates are limited observations, including zero. Earlier warnings remain dated evidence only. Reclassification never creates a resolution or an action. Visibility and storage boundaries are unchanged. See the [implementation guide](../engineering/phase-9-graduation-stage-2.md).

## Graduation Stage 1 · 14 December 2026

For health-coverage-5 this supersedes the December 9 decision to retain aggregate review
warnings. Production stays on v4 during Stage 1. A grant, declaration or enabled capability
cannot establish misuse. A count cannot identify which app or feature needs attention.
Use LIMITED / OBSERVED_COUNT / NOT_ASSESSED for readable grant and combined special counts,
including zero. Unknown counts remain unanswered. Installer information remains contextual.
Do not split the combined number or infer disabled access from absence. Keep the enabled-only
session filter and app-specific Android controls.

Previously saved aggregate issues remain dated legacy evidence in details only. Exclude
them from actions, reviews, Next and improvement counts both before and after a new scan.
No resolution event for a policy change or disappearing app. Retaining a neutral legacy
record avoids silently deleting evidence or fabricating a PASS. A rollback to v4 can
resume aggregate warnings. No new inventory, permission, app identity or schema is required.

**21 October 2026 amendment:** [ADR-0013](0013-app-lock-capability-proposal.md) authorizes a separate opt-in App Lock capability: bounded encrypted selected-package choices and transient foreground package events. The inspection feature itself still persists no inventory and keeps all requested/granted/declaration/observation distinctions below.

Date: 2026-10-08. Phase 7. This deliberately limits the original roadmap scope.

Phase 9 UI refinement, 15 October: an optional bounded OS display label accompanies the transient
package identity for readable cards/search. It is never stored in health/history/navigation/logs.
The original review-only filter projected grants, reported enabled access and declarations. The
December repair below replaces that filter. Individual cluster guidance describes possible feature uses,
then links to the selected app Settings with fallback steps. No new visibility or privileges.

## Decision

Declare only a MAIN/LAUNCHER intent in `<queries>`, in the platform adapter module.
Inspect visible launchable packages, including system launchers where returned, in the current
profile. Do not request QUERY_ALL_PACKAGES. Broad visibility is sensitive and Play eligibility
requires a separate justification and release review; describing SecureX as a security app alone
does not establish approval. This release makes no whole-device inventory or malware claims.

Read metadata on Dispatchers.IO, at most 200 distinct packages, in stable package-name order.
Check cancellation between reads. Missing/uninstalled/denied packages mark the report partial;
top-level failures fail the inspection and allow retry. Android may filter packages without an
error, so every report is explicitly scoped even when all returned packages were readable.
The platform query itself returns a system-allocated list; the application bounds subsequent
metadata work and presentation, not that system allocation. Binder reads cannot be forcibly
cancelled mid-call; coroutine timeout bounds cooperative work only.

## Meaning of observations

- Permission clusters use an explicit allowlist and REQUESTED_PERMISSION_GRANTED bits. Requested
  but ungranted permissions are excluded. A grant is not evidence of use or misuse; permission
  flags cannot describe all one-time, approximate, selected-media, AppOps and foreground scopes.
- Accessibility and notification-listener services, device-admin receivers, overlay permission
  and installation permission are **declared capabilities** only. They do not establish enabled
  special access. Separately read positive enabled-service observations from AccessibilityManager,
  active administrators from DevicePolicyManager, and reported listener packages from a fresh read
  of the secure-setting backend used by AndroidX (see the 16 October amendment below).
  Intersect these transient results with inspected launcher
  packages; never display or persist an extra inventory from these APIs. Missing/denied/unsupported
  observations do not establish disabled access. APIs may filter or restrict observations;
  reported state is not a whole-device guarantee. Public overlay/install checks apply to the caller;
  SecureX does not create another application's context or infer other apps' grants from these APIs.
  All five categories
  have manual Settings actions. Device administrators uses the public security Settings landing
  page rather than an undocumented intent. OEMs may lack an action; show a recoverable fallback message.
- API 30+ installingPackageName is shown as reported metadata, not provider trust. Missing,
  invisible, removed or unsupported installer metadata is unknown. No store allowlist or score.
- Android firstInstallTime is shown as a timestamp, without an invented recency cutoff.
  A successful session-to-session comparison detects newly **visible** packages only. It does
  not prove installation: visibility, profiles and enabled launcher components can change.
  No baseline survives process death or screen closure. No background monitoring, receiver,
  WorkManager dependency or notification is justified for this explicit foreground workflow.

## Storage and health

Detailed reports/package IDs/installer IDs/timestamps stay in the destination ViewModel's memory,
never SavedStateHandle, Room, DataStore, logs or analytics. Opening the screen does not scan.
Its explicit inspection does not save health. The separate existing explicit health refresh
performs its own read and saves only aggregate counts and coded findings: permission-grant
review in Privacy, declared/reported-enabled capability review in Application Trust, installer count informational.
Zero observations never pass because visibility is partial. Positive review counts do not imply
compromise. Previous findings survive an unknown/empty observation rather than silently resolving.
The health detail explains these limits; it offers generic system Settings, not a stored app target.

Policy becomes health-coverage-3. Old snapshots retain their recorded policy/time; new missing
checks are unassessed. Room tables/schema do not change; no destructive migration. Refresh/delete
serialization and URL consent remain intact. No new sensitive/runtime permission or INTERNET.

## Release gates and primary references

- [Android package visibility](https://developer.android.com/training/package-visibility)
- [Scoped queries](https://developer.android.com/training/package-visibility/declaring)
- [Play broad visibility policy](https://support.google.com/googleplay/android-developer/answer/10158779)
- [PackageManager permission flags and caller-only installation check](https://developer.android.com/reference/android/content/pm/PackageManager)
- [InstallSourceInfo](https://developer.android.com/reference/android/content/pm/InstallSourceInfo)
- [Settings and caller-only overlay check](https://developer.android.com/reference/android/provider/Settings)
- [Enabled accessibility services](https://developer.android.com/reference/android/view/accessibility/AccessibilityManager)
- [Active administrators](https://developer.android.com/reference/android/app/admin/DevicePolicyManager)
- [AndroidX enabled listener packages](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat)

Before release, verify actual package filtering, installer behavior and Settings routing on API
26/28, 30 and 31+ devices, including OEMs and a work profile. Play/privacy review must describe
scoped visibility accurately. Comprehensive enabled-special-access detection and durable new-install
monitoring remain explicitly deferred capabilities, not completed security checks.

## Second audit amendment — 16 October 2026

The installed AndroidX Core 1.19.1 helper caches listener packages process-wide and retains
that older set when the secure setting becomes null. A regression reproduced a stale positive
observation after the current setting was removed. This also retained an inventory beyond
the explicit destination session. The owner authorized a deeper repair audit; this implementation
adjustment was disclosed before coding and preserves the existing capability/privacy boundary.

Read the same `enabled_notification_listeners` secure-setting backend afresh on each explicit
inspection. Parse component names transiently and intersect package observations with the same
bounded launcher report. The key is an AndroidX compatibility detail, not a guaranteed SDK
capability. Missing, denied, unsupported or malformed data produces no positive observation;
it never establishes disabled access. SecureX keeps no parsed process-wide package cache and
does not persist the raw setting; this does not make a claim about Android's internal caches.

The public framework `NotificationManager.isNotificationListenerAccessGranted` is caller-only
and must not be used to certify another app's state. No reflection, another-app Context, extra
permission, broader visibility or background observation is introduced. Manual notification
Settings review remains available. Real OEM/profile behavior still needs device validation.
See regression `SecondCyclePlatformFaultTest`.

Public API constraint:
[NotificationManager](https://developer.android.com/reference/android/app/NotificationManager#isNotificationListenerAccessGranted(android.content.ComponentName)).

## Session continuity repair — 23 October 2026

The permission UI may share its explicitly refreshed, bounded report in process memory across Device and app-access routes. Process death discards it. The platform inspector and health provider still perform fresh reads on explicit refresh; this is presentation session reuse, not a durable inventory or background cache. Show partial scope and direct users to refresh after changing permissions. Do not serialize identities into navigation or disk storage.

## Per-app list repair — 9 December 2026

The former review-only count included each visible app with any allowlisted grant, special-access
declaration or reported enabled access. The Permissions screen now uses **Enabled special access**
for the count and filter. Membership requires a positive Android observation of enabled accessibility,
notification access or device administration. Each listed app names the reported access. Ordinary
grants remain browsable by app and permission group. Declarations remain available as app metadata,
and Android Settings links cover access the inspector cannot observe. Deciding whether access is
appropriate requires knowing the app and which features the person uses.

The saved Device assessment continues to use the aggregate policy in this ADR. This repair concerns
the transient per-app list. See the [Phase 9 engineering record](../engineering/phase-9-permission-traffic-2026-12-09.md).
