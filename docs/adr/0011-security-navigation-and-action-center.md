# ADR-0011 — Security categories and a shared Action Center

## App review from Security · 20 December 2026

Place a single App security review row after the decision summary and its
priorities on the full Security report. Show a session count only for an app
inspection completed at or after the start of the saved assessment. The review
page shows its own observation time. It may have been refreshed independently.
Use a route without arguments and the existing Settings handoffs. On return
refresh visible apps only. Keep permission categories in Tools. The device-only
report, durable history and the five security decisions remain unchanged.

## Compact tabs and scan history · December 2026

Home keeps the scan control and one report action. Signal urgent or unresolved
findings there and show their details in the report. Device and Network open
their results after a requested assessment. Keep saved readings off their hubs.
Settings groups the latest shared phone and network assessment, the existing
change timeline and optional link history under Scan history. The timeline is
a change record, not a copy of each assessment. No new storage or consent.
Technical versions and raw counts stay available in the report on request.

## Phase 9 field repair · 20 December 2026

All results opens Security first. Details presents observations and the technical
record. Tools provides app reviews and manual settings shortcuts. These are local
views of the same report. Changing views does not rescan. A new saved assessment
returns to Security. Preserve direct issue, manual recovery and verification routes.

First-use setup offers camera, Usage Access, firewall and App Lock in one list.
Phone and passive network checks can start without these grants. Internet blocking
opens the rule editor directly. Its Overview link still owns activation and explicit
VPN consent under ADR-0015. Skipping access remains possible and an Android denial
cannot count as consent. No new global destinations or new stored app selections.

## Stage 4B · 18 December 2026

The owner requested a scan that makes existing reviews easier to act on. Home can open connection help and optional reviews by the existing issue ID, preserving original times for unconfirmed observations. Explicit Back to results opens the complete report, reusing its entry when immediately below detail. System Back still returns to the opener.

All results and the All and Device filters in Findings can open the existing app inspector at a permission group or its reported-enabled filter. The alternate entry carries only a permission category or the enabled filter. No new tab or user-facing screen. Back unwinds the app detail and group to the report. The latest in-memory inspection has its own label and lifetime. It cannot establish who appeared in an older snapshot or turn a capability into a finding. ADR-0010 and health-coverage-5 still apply. See the [review guide](../engineering/phase-9-graduation-stage-4b.md).

## Stage 4A · approved B2 presentation · 15 December 2026

The B2 owner decision replaces the warm contour with a continuous illustrated Home header and
plain root headers. Preserve the physical-left wordmark and locale-aware Back. Home’s four tools
open their existing Content-owned flows. All tools opens Content. Changes opens the existing
timeline. All results opens the existing coverage breakdown. Device and Network links open
their tabs consistently. Only explicit finding actions open the prioritized detail by stable ID.
Keep the full scope beside every scan action. The five tabs, focused screens, Back behavior,
saved assessment and domain rules remain unchanged.

## Graduation Stage 4 · 15 December 2026

Settings links to existing camera, app access, network and App Lock tools through app callbacks. Home and Device read the same saved check. Live connection facts and editable internet rules stay separate from that check. A message result can open a link draft on request. Its contents travel in memory outside navigation arguments and saved state. See the [workspace guide](../engineering/phase-9-graduation-stage-4.md).

## Graduation Stage 3 · 15 December 2026

A finding route carries only its stable ID and optional category. Next replaces the current detail and preserves the opening entry. A verification request must own a fresh scan, match its baseline under the existing save lock and receive the committed result. The comparison lives only in the detail ViewModel. Opening Settings, returning or restoring a route cannot prove resolution. See the [implementation and device checklist](../engineering/phase-9-graduation-stage-3.md).

## Graduation Stage 2 · 14 December 2026

The shared assessment filters by scope before choosing the lead and next action. Current actions, previous concerns, connection help and optional reviews stay separate. The return from Settings and run-specific verification flow remain Stage 3 work. See the [implementation guide](../engineering/phase-9-graduation-stage-2.md).

## Graduation Stage 1 · 14 December 2026

Adopt the [decision table](../graduation/decision-rules.md) for the upcoming shared projection.
Until the implementation lands the existing app uses the older ordering below. Keep five
destinations and current share ownership. The category filter precedes every count, gap,
lead and Next selection. Within each scope first show a reconfirmed missing lock, then
open/WEP Wi-Fi. Order by check ID priority explicitly. Existing severity remains evidence.
A global severity/time tie previously sent Home and results to different details.

Keep retained concerns separate from fresh actions, then show missing decision evidence,
connection help (portal before validation) and optional Device review (USB before developer
options). Group related routes once while keeping individual outcomes. Informational app
access never competes for the lead. Technical coverage and legacy records stay accessible.

Disclose the full shared scan scope at every entry. Navigate by check code and originating
scope through app callbacks. Back restores the opener, filter and scroll. Opening or returning
from Settings proves nothing. Offer an explicit recheck of the full assessment. Compare the
target against its prior observation only after that requested run commits. An unrelated
in-flight run, changed baseline, deletion or lost target cannot confirm it. On failure offer
retry. On unknown retain the old time. On unchanged show guidance. On confirmation show
both observations and recompute Next without the current item. Recreate only nonsensitive
routes after process loss. A rollback may remove the shortcut but must keep manual recheck
and the original evidence. Never introduce a second findings store.

## Navigation motion — 9 December 2026

Switching workspaces uses a short fade-through. Opening a detail page moves it in from the
reading end of the layout. Back reverses that movement, including in Arabic. Pages presented
inside a route share the same motion. The bottom bar and expandable sections animate their
height over a short interval. These transitions follow Android's animation duration setting.
See the [Phase 9 motion guide](../engineering/phase-9-navigation-motion-2026-12-09.md).

## Shared root header and first-use sequence — 7 December 2026

Home, Device, Network, Content, and Settings share the same warm header contour. The standalone
wordmark sits on the physical left and the title sits on the physical right in Arabic and English.
Welcome has one Next action. It opens Set up access, where each setup action is optional and
Continue to Home saves completion. Opening either page requires no Android permission prompt.

Each saved Device or Network reading on Home opens its prioritized finding when one exists.
Otherwise, it opens the category. Coverage remains available from Assessment details. The result
banner names the assessment state, reports unassessed coverage, and uses existing finding
severity to choose status colors.

## Restored first-use access choices — 6 December 2026

The optional Set up access screen restores the QR camera illustration, the original explanations,
and the individual setup actions. Camera and Usage Access open Android controls on an explicit tap.
App internet blocking and App Lock open their existing setup flows. Welcome and Set up access
both offer Continue to Home, and the same access controls remain available from their features.
This follows the owner's request to restore the earlier setup design and actions.

## Contextual access on first launch — 6 December 2026

Welcome leads directly to Home. A secondary action opens an optional overview of QR scanning,
app traffic totals, app internet blocking and App Lock. Both pages can complete the introduction
without opening Android permission controls. The overview describes what each feature enables.
Camera access is requested in the QR scanner, Usage Access in Network Activity, VPN approval when
starting internet blocking, and Accessibility access during App Lock setup. The existing feature
disclosures and recovery paths remain in those flows. This supersedes the access actions on the
5 December setup page.

## First-use access choices — 5 December 2026

First use explains Camera, Usage Access, the local firewall and App Lock on a single
optional setup page. Each action is independent. Camera and Usage Access launch Android controls after an explicit tap.
App Lock uses the existing native setup. The firewall setup opens a focused Network
destination inside the introduction graph. Existing rule selection, disclosure and VPN
authorization run there. Back returns to the introduction. Finishing or skipping still
removes the introduction graph and opens Home.

## Root wordmark — 4 December 2026

The owner requested the standalone SecureX wordmark on Home, Device, Network, Content, and Settings. The wordmark stays on the physical left in both languages. Focused screens and first-run steps use their own page controls and titles. This updates the placement specified in the earlier gallery decisions below.

## Content gallery — 3 December 2026

The owner requested the November Content boards in Android. The Content root keeps the existing five labeled destinations and shows Link and QR above Message and APK. Link opened from Home or a share, QR, Message and APK are focused children with Back to Content. An in-place Link check temporarily uses the focused progress and result layout. Back from a result restores its draft, and Back from a nested Message link restores the Message result. Only the tool route is restorable. The Content boards use the physical-left wordmark above the page title and Back control. Settings continues to use its dedicated bottom destination.

## Settings on Home — 30 November 2026

Home provides Settings through the existing root navigation destination. The Home header contains the physical-left wordmark and the localized page title.

## Settings at the end of the bottom bar — 27 November 2026

The owner revised the order to Home, Device, Network, Content and Settings. Settings appears at the left edge in Arabic and the right edge in English. It uses an outlined gear.

## Focused headers — 26 November 2026

The owner approved the SecureX wordmark for Home and onboarding. Feature roots use their section title. Focused pages use the title and Back control. Home keeps the physical-left wordmark and gold X.

## Settings restored to the bottom bar — 26 November 2026

The owner requested Settings first in reading order, then Home, Device, Network and Content. In Arabic, Settings is at the right edge. Home remains the initial route and back-stack anchor. Network places its title opposite the wordmark and drops the redundant Settings gear. Existing Settings children use their established Back paths. Network subtabs retain the root bar, with focused tools using Back.

## Network gallery implementation — 23 November 2026

The owner requested a direct port of the approved November gallery with Network first. Overview, Activity and Tools share the Network root bar. The physical-left wordmark, Settings gear, Network title and three subtab labels follow the approved boards. Settings also remains reachable from Home. The Network gear opens the existing Settings route on the navigation stack. Focused Network children return to their originating subtab. The five redesign phases cover Home, Device, Network, Content and Settings independently of bottom-bar membership.

## Network suite navigation amendment — 14 November 2026

The owner approved four primary destinations: Home, Device, Network and Content.
Home exposes a labeled Settings and Data Controls entry that opens the existing Settings
destination as a child. Back from Settings returns Home. The existing Settings subroutes,
Action Center and Content share ownership remain as before. Network tool details are
focused children with Back to the Network tools page. The Network header pairs its title
with the Wi-Fi icon opposite the SecureX wordmark.

## Owner-pinned Network flow — 2 November 2026

The owner supplied the Network/app-access/scan/manual references and requested their
actual implementation and user journey. Network retains the five-destination root bar;
app access, scanning, activity and manual-security workspaces are focused children with
a visible Back control and system Back to the Network hub. The shell receives only a
transient presentation-focus callback; leaving the destination restores root navigation.
No inventories, input or selections are saved into navigation state. This extends the
existing focused-flow rule; real-device Back/share/restoration acceptance remains pending.

## Owner-approved consumer navigation amendment — 21 October 2026

22 October fidelity clarification: the App access/category workspace is owned by
Device and retains the five-destination bar, like the approved consumer reference.
The Home privacy shortcut enters that workspace with Device as its Back parent.
Inspection details still expand within it; genuinely focused findings/system
authentication views retain their focused behavior. No inventory is saved or
inspection silently started by this navigation change.

The owner explicitly requested applying the achieved consumer design to Android,
including the earlier instruction to merge Actions into Settings. The five primary
destinations are now Home, Device, Network, Content and Settings. Remove the duplicate
Settings utility row. Settings contains the entry to the existing Action Center;
its findings still project the health repository and are not copied or auto-resolved.
Appearance and language choices operate inline with existing save/error handling.
Content tools share a labeled workspace and in-place input/result states; route codes
may identify modes for share handling without requiring an intermediate landing page.
Back from a workspace returns Home, while focused findings/privacy/history retain Back.
No raw content is added to saved state and no detector, consent, storage or risk policy
changes. The fixed-left wordmark exception and adaptive labeled navigation remain.
This supersedes the old Actions-tab/Settings-utility placement below. Android/device
and participant validation are still acceptance gaps.

Date: 2026-10-08. Status: accepted for remaining-phase planning by the owner's request.
Owner-approved UI implementation amendment: 2026-10-14 (Phase 9).
Phase 8 implementation added 2026-10-10. Device and participant validation remain pending;
see the implementation record for code choices and verification evidence.

## Context and authority

The owner authorized research and integration of three changes into the remaining roadmap:
Device / Network / Content navigation, preservation of current policies, and a unified Action Center.
The owner explicitly deferred an overall health score and the difficult online/network extensions.
This updates Phase 8's former score-presentation commitment and the brand proposal's three-tab shell.
Phase 0/0.5 PDFs remain unavailable: their compatibility cannot be independently rechecked. Preserve
the recorded requirements and ADRs; flag any conflict if the originals become available.

Inspected: roadmap Phases 8–10 and ML handoff, ADRs 0001/0008/0009/0010, existing app navigation,
health calculation and issue models, brand navigation/content rules, and the existing study protocols.

## Assessment and decision

Adopt the three changes incrementally in Phase 8, harden them in Phase 9, and document evidence in
Phase 10. They improve the opportunity to find a tool and understand a next step without requiring
a new detector or backend rewrite. These are engineering/design judgments; improved task success,
comprehension, speed, performance or a rating above 8 has not been measured.

Use five labeled primary destinations in logical order: Home, Device, Network, Content, Actions.
Mirror placement appropriately in Arabic RTL while keeping the logical hierarchy consistent.
Settings is a labeled neutral utility row immediately above root navigation. Focused tools, findings
and Settings subpages hide root navigation and retain localized Back plus the physical-left wordmark.
At narrow widths or large fonts, a labeled Navigation control opens the five destinations and
Settings; it does not shrink or clip labels. The same 64 × 32dp gold indicator is shared by regular
navigation and destination selection. History and Data Controls remain reachable from Settings.
This replaces the earlier toolbar placement by explicit owner approval of the final v3 reference
and implementation request on 14 October. Do not use six tabs. Real-device validation is pending.
The five-destination shell is the implementation baseline subject to formative validation; if its
Arabic labels or accessibility fail, revise layout/labels before acceptance rather than hide text.
Evaluate a navigation rail on wider windows with the same destinations; choose supported components
against the project's existing dependency versions, not an automatic navigation-library migration.

| UI area | Existing responsibilities exposed | Policy/storage boundary |
|---|---|---|
| Home | Health coverage/time, explicit refresh, category shortcuts, Actions shortcut | No new overall score or implicit assessment |
| Device | Device protection, permission/privacy review, application-trust observations | Preserve DEVICE_PROTECTION, PRIVACY, APPLICATION_TRUST as distinct internal domains |
| Network | Passive default-network facts, coverage, limitations and related findings | Preserve NETWORK and ADR-0009; historical findings do not identify the current network |
| Content | Existing URL, QR-to-URL and pasted/shared SMS/text tools | Individual RiskVerdictPolicy results; never alter device health |
| Actions | Recorded health findings and separately labeled temporary content guidance | Reuse source facts; no combined risk score or new durable content history |

Candidate short labels: الرئيسية / الجهاز / الشبكة / المحتوى / الإجراءات, and Home / Device /
Network / Content / Actions. Content landing copy explicitly says links, QR and messages; Device
explains settings, permissions and app indicators. These are draft translations to test, not approved
participant outcomes. Preserve quick URL/QR/SMS entry points on Home so grouping adds no mandatory hop.
No label promises traffic protection, nearby-device discovery, malware detection or inbox scanning.

## Preserve policy and module boundaries

- Keep existing health check ownership, domain codes, verdict thresholds, severity/confidence,
  coverage rules, recorded policy versions, timestamps and retention behavior. UI grouping does not
  rename persisted enums, change Room schemas, resolve findings or bump the security-policy version.
- Use a small explicit mapping for presentation categories. It is not a new security classification.
  Test that each existing health check appears once and that grouping preserves total/pass/review/
  unassessed counts, including old snapshots with absent checks. Content is outside that denominator.
- Continue feature → domain ← adapter dependencies. Put reusable action projection/ordering in pure
  domain code only if it contains shared nonvisual rules; localized text stays in UI resources.
  The app shell wires navigation callbacks. No feature-to-feature calls, duplicate rule engine,
  direct feature-to-database access, giant SecurityCore, or module renaming solely for the new labels.
- Reuse existing feature destinations and shared health/result presentation. The Action Center can
  start in the existing health presentation feature; decide a new feature module only if real cohesive
  responsibilities justify it, with the existing allowed-edge guard. Do not prescribe new modules now.
- Keep raw URLs, message text and detailed app inventories out of saved navigation arguments,
  SavedStateHandle, saved back stacks, persistence, logs and analytics. Route IDs/coded filters only.
  Preserve nonsensitive navigation position; process recreation may require content re-entry.

## Action Center contract

The durable source is the latest health snapshot and its retained open findings. Project it, rather
than copy findings into another database or maintain a second mutable status. Identify items by stable
source/check/issue identifiers; deduplicate shortcuts to the same finding. Domain/category filters are
presentation filters, not security reclassification. Show severity, observation time, current coverage,
the reason, scope limits and a safe next step. Stable default ordering: existing severity descending,
then observed time descending, then stable ID. This orders work without inventing risk weights.

Retained findings after an unknown refresh must say that the finding was previously observed and is
not reconfirmed now. A prior network finding cannot claim to describe today's network. Show missing
coverage separately as assessment opportunities, not invented risk findings. Zero open findings means
no recorded open findings in assessed scope; it never means the entire device is safe. No assessment,
loading, read error/retry and successful empty results are distinct states.

Actions open existing validated app/settings destinations or show safe verification guidance. Explain
what the action can accomplish; launch failure is recoverable. Opening Settings, returning to the app,
or tapping a button never marks a finding resolved. Only a confirming assessment can establish that a
finding has cleared; unknown/error cannot do so. No new dismiss/snooze/mark-fixed state, automatic
revocation, uninstall, notification permission, background worker or automatic rescan in this phase.

Content guidance is a separate optional session section sourced from the currently available result,
without retaining raw content or creating another history. Avoid expanding ViewModel lifetimes merely
to populate it. If no current result is available, provide a tool shortcut and re-entry explanation.
Do not resurrect content actions from redacted host-only URL history: it lacks full result context.
QR shares URL guidance. No malicious-content count contributes to device health, and no action silently
opens a suspicious URL. Critical advice remains visible in the original result screen as well.

## Phase allocation and bounded timeline

Phase 8 proceeds in reviewable steps: 8A mapping/navigation and label validation; 8B Action Center;
8C redacted health timeline and existing optional awareness work. These are steps within one phase,
not permission to start Phase 9 automatically. Favor navigation/actions over timeline/awareness extras.

For the already planned timeline, use a bounded latest 100 coded health events, local only, generated
by successful explicit health refreshes. Do not log navigation, taps, raw content, package identities,
network identifiers or background observations. Define events as changes between recorded assessments,
not proof of the time a setting actually changed. First assessment establishes a baseline; unknown
does not generate a resolution; identical refreshes do not duplicate change events. Commit snapshot
and events atomically. Before coding, specify the real Room migration and field allowlist; preserve
old snapshots and test rollback/failure. Health deletion clears snapshots and these health events under
the existing serialization, without touching URL-history consent. Explain local retention before use.
If safe transaction/migration/deletion cannot be verified, defer timeline persistence, not these gates.

Phase 9 executes device/navigation/accessibility/privacy/performance and participant checks in the
roadmap and study protocol. Phase 10 reports actual results, unresolved limitations and diagrams.
Neither phase adds a score by default. Future scoring needs a separately approved calibrated policy
and evidence; a preference or comprehension study alone cannot validate numerical risk.

## Validation and evidence limits

Use [the dedicated protocol](../testing/navigation-action-center-study.md). Before phase acceptance,
test mapping parity, old/partial snapshots, deduplication, timestamps, action launch failure,
refresh/delete races, session expiration, restoration without sensitive state, repeated shares,
back/up/tab ownership, settings/history discoverability, and AR/EN theme/font/window/TalkBack behavior.
Run build, focused tests, lint and release shrinking after implementation. This documentation-only
decision establishes no new build result, device result, participant result or detection accuracy.

## Research informing the decision

- [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations):
  retain separated UI/data responsibilities and reusable domain behavior. This supports reuse of the
  existing architecture, not a special new security framework.
- [Android adaptive navigation](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation):
  primary destinations can share a navigation bar/rail across window sizes. It does not prove that
  five SecureX destinations or our particular labels outperform the present shell.
- [Android multiple back stacks](https://developer.android.com/guide/navigation/backstack/multi-back-stacks):
  preserve a user's place across flows. Save only nonsensitive state within SecureX's privacy boundary.
- [Material navigation bar](https://m3.material.io/components/navigation-bar/overview): primary navigation
  is a destination selector; refresh/scan remain explicit actions inside destinations.
- [NN/g tree testing](https://www.nngroup.com/articles/tree-testing/): test category labels and findability
  independently of visual polish. Apply this to the overlapping privacy/app/device concepts.
- [NN/g usability heuristics](https://www.nngroup.com/articles/ten-usability-heuristics/): visible system
  status, recognition and user control inform timestamped findings, labeled routes and explicit actions.

## Alternatives and trade-offs

### Phase 8 implementation choices (2026-10-10)

- Reuse `feature:analyze` for small Device/Content landings and `feature:securityscore` for Actions,
  timeline and finding details. No new module or security-policy version is necessary.
- The existing Compose primitives provide the same five destinations in a bar below 600 dp and
  a scrollable rail on wider windows. Label/RTL/device usability acceptance is still pending.
- Switching a category returns to its root and releases detail sessions rather than saving a
  ViewModel containing text or inventories in a per-tab stack. Nonsensitive current route/tab/filter
  state restores; tool input requires re-entry after expiration. This trades detail-place retention
  for bounded transient lifetimes and must be included in the formative review.
- Actions does not retain other features' results to populate its optional content section. It
  explains session expiry and offers Content re-entry; original tools retain critical advice.
- Health Room schema v2 adds only an autogenerated local event sequence, check ID, change code,
  assessment timestamp and recorded policy version. The v1-to-v2 migration preserves old facts;
  first assessment is baseline, unknown is never clearance, retention is latest 100 insertions.
  Snapshot/event/retention writes are atomic; full health clear shares the existing refresh mutex
  and preserves URL history and consent. See the phase guide for actual migration/rollback tests.

Retaining Home/Analyze/Settings with only category cards changes less but keeps Device/Network one
level deeper. The five-destination baseline makes these areas and Actions persistent, at the cost of
label space and reduced primary prominence for Settings. Explicit Settings access and bilingual
large-text testing address that cost. Replacing Home with Actions loses the neutral assessment/start
state; adding all six destinations crowds the shell. A backend rewrite, merged health/content score,
new online analysis or a general action execution framework adds risk without serving this request.

## Owner-directed repair amendment — 23 October 2026

The owner’s installed-device review supersedes the earlier placement of security review groups inside Settings. Contextual Device findings belong under Device and network findings under Network; Home retains a compact next step. Settings contains appearance/language, privacy/data, history and help. This changes presentation ownership only, not stored codes, policy, severity or resolution. Existing issue detail routes remain reachable from contextual findings. Settings handoffs must describe a meaningful supported destination; opening them never resolves an issue.

## Owner-approved Device navigation refinement

The Device root offers the basic device result, App Lock, permission review and
manual additional protection. App Lock opens its existing authenticated picker.
Permissions, scan details and manual guidance use focused screens. App rows
expand in the permission list and offer the existing Android Settings action.
Manual steps do not add coverage. Visible app names and icons remain transient,
and selected lock apps come from the existing encrypted App Lock configuration.
The current permission observations, finding retention and refresh policy
continue to govern the displayed results.
