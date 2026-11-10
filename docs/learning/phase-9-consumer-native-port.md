# Phase 9 — consumer design port to Android

The owner's fidelity recheck found presentation gaps in this first port. See the
[22 October correction and fresh comparison evidence](phase-9-consumer-fidelity-correction.md).
The earlier gate below validates that earlier build, not universal visual parity.

Started 21 October, continued 22 October 2026. Owner request: apply the achieved `icon-lock-7` consumer design to
the application. This is a refinement of Phase 9, not the start of Phase 10.

## Scope and assumptions recorded before coding

The reproducible consumer journey supersedes the old v3 presentation. Existing
coverage, risk policy, storage, consent and feature capabilities remain authoritative.
Real observations replace illustrative counts/names/results. Android system dialogs
remain Android dialogs. Permission revocation for another app requires a user action
in Android Settings; SecureX does not display a working-looking fake switch.

The physical-left wordmark in both languages follows the explicit repository rule;
the browser's experimental English logo-right variant is not copied. Native system
insets, font scaling, keyboard and accessibility reflow replace fixed exported pixels.
No claim of universal pixel equality or device validation is made from browser images.

The design contract and ADR-0011 were amended before implementation to document
Home / Device / Network / Content / Settings, with Actions merged into Settings.
The Action Center still projects the same health repository. No schema, ML runtime,
network permission, package-visibility permission or detector behavior was added.

## What changed and where to learn it

| Area | Native implementation | Source |
|---|---|---|
| Visual system | Consumer light/dark palette, Almarai Arabic, retained Plex English, shared geometry | `core/designsystem/.../theme/Color.kt`, `Type.kt`, `Theme.kt` |
| Header | Open canvas, fixed-left original wordmark, localized start-aligned title and framed Back | `component/Masthead.kt` |
| Scan controls | One asymmetric gold silhouette and centered icon frame; dashboard uses a freestanding phone orb | `component/ConsumerControls.kt`, `feature/home/.../ConsumerDashboard.kt` |
| Home | Direct Link/QR/Message tools, four visual areas, existing coverage/retained findings and recorded time | `feature/home/.../HomeScreen.kt` |
| Device | Collapsed protection, visible-app and special-access sections; App Lock entry remains explicit | `feature/analyze/.../DeviceScreen.kt`, app-wired content slots |
| App access | Permission categories, real transient icons, inline expansion, search, bounded batches, direct OS management | `feature/permissioninspector/.../PermissionGroups.kt` |
| Network | Connection scope diagram, existing facts, actual busy feedback and shared scan action | `feature/wifianalyzer/.../WifiAnalyzerScreen.kt` |
| Content | Link/QR/Message segments share page chrome; existing input/progress/result/QR flows stay in place | `app/.../ui/ContentWorkspace.kt`, `SecureXApp.kt`, `SecureXNavHost.kt` |
| Settings | Fifth tab; theme/language choices inline, review/data/history/help expand in place | `feature/settings/.../SettingsScreen.kt`, `SettingsScaffold.kt` |
| First launch | Four visual steps, opposite-side Skip, approved illustrations, restrained motion, contextual permission hints and save-before-exit | `feature/onboarding/.../OnboardingFrame.kt`, Welcome/Setup screens |
| App Lock | Existing native full-screen PIN/pattern/biometric/reset implementation receives the shared palette/font | [App Lock guide](phase-9-app-lock-extension.md) |

Shared rows can render real app icons in a reserved frame. Metadata/icon reads remain
transient and off the UI thread. Fallback labels use a human-readable application label;
technical package identity remains in explicitly expanded source details only.

Expandable sections use one border and a directly clickable header, removing the old
card-inside-card framing. Permission-category expansion and search do not open app-detail
pages. Home opens App access and the default Link workspace directly.

Permission categories show an unassessed marker before inspection, not a zero count.
Search filters the displayed apps without rewriting the observed category total. Routine
scope copy uses a small visible caption; failed reads and important warnings retain their
notes. Feature-specific resource names prevent Android merging from replacing a Home
tool label or a Network busy caption with another module's copy.

To review the new introduction on an existing installation, use **Settings → Help & limits
→ Replay introduction**. This does not clear health data, URL-history consent or App Lock
choices. Completion returns to one Home entry. The bundled Almarai font license accompanies
the existing Plex license in `core/designsystem/src/main/assets/licenses/`.

## Why composition slots instead of feature dependencies?

Device and Settings own presentation areas, while the app shell supplies the relevant
independent feature panels. `feature:analyze` does not import `feature:securityscore` or
`feature:permissioninspector`; the app wires their composable callbacks. Shared inline
and workspace chrome lives in the design system. There is no second findings store.

Only route codes, section expansion and mode selection are saveable. URL/message input,
inventories, app icons and live foreground identities are not added to saved navigation.
Changing a content tab releases the old child route; leaving Content releases its tool
session. The main Content workspace's Back returns Home; camera Back can first stop
capture. Existing external-share consumption and process-restoration tests remain gates.

## UI changes must not change security meaning

- Home formats existing domain coverage and retained findings. Positive Device presentation
  requires complete assessed passing Device coverage and no retained finding. Partial or
  absent coverage never becomes a whole-phone safety claim. Content stays outside health.
- Network artwork describes the default-connection scope, not a discovered router or
  provider. Passive facts do not become a network vulnerability scan.
- Animation appears during actual busy state; no fabricated phases, percentages, artificial
  delay or success timer. Decorative onboarding movement follows the system animator setting.
- Preference controls preserve loading, busy, error and retry states. A failed read disables
  writes. Data deletion retains existing confirmation and serialization; the UI relocation
  does not imply new consent or change deletion scope.
- App inventories are still partial launcher visibility, not a complete malware or spyware
  inventory. Permission presence is not a threat verdict. Opening Settings is not resolution.

## Verification record

Final source gate passed on 22 October 2026: `output/consumer-native-complete/Focused.json` records debug and release/R8 builds, all host unit/UI tests, domain/model/testing/security/architecture tests, lint and formatting (13m 28s; 391 tasks executed, 10 from cache, 1,175 up-to-date). Current XML reports contain **280 tests in 79 suites, zero failures/errors/skips**. This total includes up-to-date reports, not 280 newly executed tests in a single task. Eight Python privacy regression tests passed separately. `output/consumer-native-port-locks/LockState.json` records successful offline strict dependency-lock verification for the added onboarding UI tests. No new production dependency or runtime permission was introduced.

Earlier failed compilations and cancelled intermediate runs are diagnostic history, not successful validation. Final APK hashes and packaging/privacy results are recorded in `output/consumer-native-summary.json` and the delivery evidence below.

Focused regressions cover inline theme/language selected/disabled states, collapsed data
controls, permission grouping/search/direct package callbacks, Arabic large text, the five
navigation labels, share ownership and nonsensitive restoration. The native render tests generated **20 PNGs** for Home, Settings, App access, Network and Welcome in Arabic/English and light/dark. Home and Welcome check theme geometry. The images were inspected and are available in `output/consumer-native-renders/index.html`; they exclude the real app shell/system bars and are not physical-device screenshots. The introduction tests cover in-place steps, delayed completion, busy controls and failure retry; navigation tests cover replay returning to one Home. Permission regressions cover unassessed counts and direct OS management.

### Final delivery evidence

The final packaging gate (`output/consumer-native-packaged/Focused.json`) passed after
including the Almarai license asset. Both debug and release APKs contain the original
Almarai and Plex font licenses. The release privacy checker passed its selected static
manifest, schema, backup, logging and R8 checks; its output is saved in
`output/consumer-native-packaged/privacy-check.log`. This is not runtime certification.
`tools/build_native_consumer_review.py` verified all three successful gates, zero consumer
resource-name collisions, 20 render dimensions and packaged licenses, then recorded APK
sizes/hashes and current test totals in `output/consumer-native-summary.json` and built
the native review gallery. Replay the introduction from Settings → Help & limits →
Replay introduction; completion returns to the existing Home without resetting data.

## Remaining acceptance work

No connected phone or installed AVD was available for this port. Validate the installed APK
on the owner's device: Arabic/English, both themes, large fonts, narrow/landscape windows,
system insets/IME, TalkBack, rotation/process death, repeated shares, camera permission and
real capture, Android settings return/failure, App Lock interception/biometrics and OEM
behavior. Compare against the approved HTML at equivalent logical size. Host Compose tests
and the browser's prior geometry checks do not replace that matrix or prove novice usability.

Legal/privacy documents and complex security findings retain focused views or confirmation
dialogs where needed; simple appearance, language, permission categories and routine content
states no longer need those extra navigation steps.
