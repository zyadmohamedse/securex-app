# SecureX usability redesign — research and concept plan

Date: 12 October 2026. Status: proposal for review; no production implementation or usability winner claimed.
This is repair planning within Phases 8–9, not the start of Phase 10 or a new security engine.

## Outcome

Replace the reading-first experience with an observation → meaning → action experience. A person should
recognize the tool, understand the relevant result and find the next step without interpreting a
package inventory or reading a policy essay. Retain essential safety, scope and time information.

## Evidence and limits

Inspected production screen structures across Home, Device, Content, permission inspection, Network,
assessment, Actions, issue details, timeline, URL/SMS/QR, Settings and subpages, awareness, onboarding
and startup recovery; shared masthead, health and verdict components; navigation shell; app inspection
model/policy and Settings adapter. Reviewed ADRs 0008–0011, roadmap, brand kit, regression audits dated
7/8 October, the 12 October UI audit and its local catalogue. Directly inspected representative
Arabic Home/Network/URL captures, English app inspection, Arabic large-text Data Controls and the brand board.

The existing catalogue lists 760 synthetic capture/JSON pairs across ten configurations. It is prior
layout evidence, not 760 usability tests. I did not manually inspect every image, exercise every live
journey or rescan the owner's phone. The reported 155-app experience is owner evidence; the older audit
records a similar 156-row report. Neither is a count of malicious apps. No participant research was
conducted in this task. Phase 0/0.5 master PDFs were not found; only learning PDFs are available.
Their independent compatibility check remains pending.

The working tree already contains extensive phase changes. This task adds a proposal and concept
artifacts only. Build/test/lint are not rerun for this documentation/image task; past results are not
claimed as verification of a redesign.

## Confirmed causes

1. The shell adds a Settings toolbar above a separate masthead. Masthead.kt then adds a small text
   brand row, sometimes an eyebrow, a large title and subtitle. These compete with the page task.
2. Home places health explanation and storage prose before refresh; quick URL/QR/message actions sit
   farther down. The inspected first viewport does not expose those quick tools.
3. PermissionInspectorScreen puts limits and five generic special-access links before every app.
   InspectorAppRow joins grants, capabilities, enabled observations, installer, date and action into
   one paragraph. Package IDs are the primary identity. There is no filter/search/detail hierarchy.
4. The app list is a forEach inside a vertically scrolling Column, not a lazy list. Presentation
   work grows with the full inventory. This is a structural observation, not a measured frame-time defect.
5. Network and health checks repeat status plus explanation in large notes/rows. Review, informational
   observations and missing coverage are difficult to distinguish quickly.
6. Actions concatenates severity, time, reconfirmation, reasoning and details into supporting text;
   actionable findings compete with the overall summary and missing coverage.
7. URL results show destination/full URL, then verdict/reasons, then advice. Advice can require
   scrolling. SMS multiplies this pattern for extracted links. Recommended actions are often prose.
8. Five navigation labels collide at Arabic 2x font in an inspected capture. Keeping the same fixed
   arrangement and shrinking the font would preserve the defect.
9. Device offers two differently named rows that open the same inspection page. Content is a vague
   category label unless link, QR and message tasks are visible. Settings introductions and locale
   recreation reduce continuity. History and health timeline need distinct names and scope.

## Research informing the proposal

These sources inform design hypotheses; they do not prove outcomes for SecureX.

- [NN/g recognition and recall](https://www.nngroup.com/articles/recognition-and-recall/): pair recognizable
  icons with task labels and app names; avoid requiring users to interpret package names or recall paths.
- [NN/g progressive disclosure](https://www.nngroup.com/articles/progressive-disclosure/): expose common
  tasks and clear entry points to secondary details. Our inference is to keep result/action/scope/time
  visible while moving technical metadata and extended reasoning into labeled details.
- [Material app bars](https://m3.material.io/components/app-bars/): supports a compact page context with
  essential actions. Header Settings is a valid design pattern; its present oversized composition and
  discoverability are the relevant SecureX problems. The owner's preference to relocate it is adopted.
- [Android adaptive navigation](https://developer.android.com/develop/ui/compose/layouts/adaptive/build-adaptive-navigation):
  adapt navigation to available space. Prototype large-font layouts explicitly; standard width classes
  alone do not fix narrow screens with large Arabic labels.
- [Android accessibility](https://developer.android.com/guide/topics/ui/accessibility/apps): meaningful
  control labels and at least 48dp touch targets. Decorative icons must not replace visible meanings.
- [Android Settings API](https://developer.android.com/reference/android/provider/Settings#ACTION_APPLICATION_DETAILS_SETTINGS):
  documented per-app details route accepts a package URI and may have no handler. It does not promise
  a direct permission subpage. The current adapter correctly targets details; the UI should say so.
- [AOSP permission revocation API](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/java/android/content/pm/PackageManager.java):
  revocation of another package's runtime permission is a SystemApi requiring REVOKE_RUNTIME_PERMISSIONS.
  [Android self-revocation](https://developer.android.com/training/permissions/requesting#remove-access)
  applies to the calling app. SecureX cannot provide ordinary one-tap revocation for other apps.

## Proposed experience and assumptions

Assume the current offline-first scope, black/gold/garnet identity and Arabic default remain. Preserve
all domain decisions, severity/confidence distinctions, consent, timestamps and health coverage.
Use concrete counts, not a fabricated protection percentage, overall grade or malware count.

### Shell and identity

- One compact light-surface header: provided SecureX wordmark at a legible size beside a modest page
  title. No tall decorative black block or repeated slogan. Use the existing mark, not a replacement logo.
  In dark theme use the supplied dark wordmark. At large text allow the title to reflow below the
  identity group; never force a long Arabic title into a narrow fixed row.
- Keep the five labeled root destinations: Home, Device, Network, Content, Actions. Under Content,
  immediately show the concrete tasks: Check link, Scan QR, Check message.
- Prototype a labeled 48dp Settings utility row above primary navigation, with Data Controls reachable
  inside Settings and directly from Home. It is a secondary utility, not a sixth tab. Measure its
  space cost on 320dp/landscape before adoption. Remove the top Settings toolbar in this proposal.
- For large text, prototype a clearly labeled navigation menu exposing all five destinations and
  Settings, rather than clipping five tabs or shrinking user text. Use a rail where space permits.
  Preserve selected state and a visible navigation entry; this fallback needs device validation.
- Dedicated tool/detail/Settings flows use Back and the owning category; prototype hiding the tab bar
  there to recover action/input space. Preserve share ownership and nonsensitive restoration.

Moving Settings changes ADR-0011's explicit toolbar placement. Adaptive fallback and hiding navigation
in details also change the implementation baseline. Update ADR-0011 and navigation/brand documentation
in the first implementation step, after the owner reviews this proposal. This document does not silently
supersede those requirements. A four-tab alternative (Home, Tools, Actions, Settings) could be studied
later, but would reopen approved five-destination findability and is not the recommended baseline here.

### Shared result language

Every result unit has a short title, text/icon state, observed fact, one-line meaning, visible critical
limit/time and one primary action. Expand “Why this appears” for explanation and “Technical details”
for versions/raw codes. Use fact-specific action labels instead of “Show details” everywhere.

Keep unknown, not assessed, informative and review-needed visually distinct. Never use green for a
missing observation. Count labels state their units and scope. Icons/chips carry words, not color alone.
At ordinary portrait size put the verdict/fact, essential limit and action together in the first useful
viewport; at large text keep their reading order and allow scroll, not a fixed-height cropped card.

### Permission inspection

- Start with explicit “Review app access.” Before scan show what is inspected and one clear button.
  After scan show “155 visible apps reviewed” only if the actual report has 155 readable app entries;
  incomplete/capped reports show their limits. Counts are not a whole-phone inventory guarantee.
- Default “For review”: apps with observed granted permission clusters OR declared special capability
  OR positive reported enabled access. Hide apps with no such observed signal from this default list.
  Optional All/Search lets users find a specific app. Empty means “No review signals in visible apps,”
  never “All apps safe.” This is a presentation filter over existing observations, not a new verdict.
- Distinct facets: sensitive grants, reported enabled special access, declared capability only. Display
  per-facet counts; facets overlap, so do not sum them as unique apps. Show a deduplicated overall count.
  Use neutral ordering with a documented grouping and stable app label/package tie-break, not risk scores.
- Cards: transient app label/icon (new platform presentation metadata), one concise signal, one or two
  labeled permission chips and “Review access.” Retrieve labels/icons in bounded main-safe adapter work;
  no durable inventory, no SavedStateHandle package/label/icon persistence. Fallback to isolated package
  text and a generic icon. Lazy rendering avoids composing all 155 records together; measure afterward.
- App detail: permission name + observed granted state + concrete consequence (“Can access microphone”).
  Explain “May be needed for voice recording; review if you do not use that feature.” Do not claim it
  is unnecessary based on permission/name/installer alone. No app-purpose inference or new ML.
- Separate declared capability from positively observed enabled access. Unknown access remains unknown.
  Installer and install date are secondary facts, never trust indicators. Newly visible is not newly installed.
- Always offer a per-app guided action. Baseline label: “Open app settings”; helper: “Then tap Permissions.”
  Show three short steps (Permissions → named permission → choose available access option), with a
  warning that changing access can disable an app feature. Return offers explicit “Check again”; do not
  auto-rescan, resolve a finding or show “Fixed” just because Settings opened.
- A direct permission subpage is a feasibility spike, not a promise: prove an accessible supported route
  on targeted APIs/OEMs first. No hard-coded OEM components, hidden APIs, accessibility automation or
  elevated privileges. If there is no supported route, retain the guided per-app details fallback and
  state the extra tap honestly. Special-access actions use their separate supported Settings pages.

### Screen-by-screen specification

| Area | First useful content and action | Secondary content / preserved limits |
|---|---|---|
| Home | Compact coverage/finding counts and recorded time; explicit refresh; equally visible Link/QR/Message shortcuts | Category cards, assessment detail, timeline; local coded storage explained before refresh |
| Device | “Check device settings” and “Review app access” with verbs/icons and distinct roles | Avoid two identical destinations presented as different tools; app trust/permissions facets in the shared inspector |
| Health assessment | Labeled assessed/review/unassessed counts and segmented coverage; refresh beside them | Domain details, recorded/current policy versions; no score or invented thresholds |
| Network | Fact tiles for observed connection/link protection/VPN/private DNS; review and unavailable sections; Refresh and relevant Settings | Default network only; VPN is not whole-traffic protection, no router trust or attack detection; historical network warning visibly dated |
| Actions | Action cards with source title, existing severity, observation time, confirmation state and specific Settings action | Missing coverage separate; existing projection/dedup/order; no dismiss/fixed store or content-health merging |
| Issue detail | Short consequence + source evidence + target action + explicit recheck | Reason/limits/technical fields; recoverable launch error; historical/unknown limits visible |
| Content hub | Three concrete tiles: Link, QR, Message; one-tap entry | Rules available, models unavailable; paste/share is explicit, no inbox access |
| URL input | Labeled field, Paste and Analyze; clear inline validation/busy/error | Full original URL preserved; no automatic suspicious-link opening |
| URL/QR result | Verdict + canonical host LTR + uncertainty/coverage + safe next step in one unit | Submitted URL and evidence disclosure; categorical confidence separate from severity; engine/policy details expandable |
| SMS result | Message finding first, then distinct link cards with destination hosts and per-link advice | Omitted/failed link coverage visible; temporary text, no raw history |
| QR camera | Clear permission request or camera viewport, cancel/back and denial recovery | Scan extracts a URL and requires its result review; no automatic navigation to that URL |
| Settings | Compact grouped Language/Appearance, Privacy/Data, History, About; current values shown | Nonsensitive focus/route continuity; save busy/error/retry; navigate only after successful writes |
| Language/appearance | Explicit current choice; saving/error state; short explanation | Preserve AppCompat locale and both token palettes; recreation must not persist sensitive tool data |
| Data controls | One labeled OFF/ON/busy switch; clear delete buttons with distinct scopes | URL opt-in/health storage distinction, confirmation, cancellation, shared health deletion serialization |
| URL history | “Saved link summaries”; host/verdict/time rows, empty scope explanation | Future opt-in only; redacted host-only records cannot recreate full results |
| Health timeline | “Changes observed during checks”; short coded entries with recorded assessment time | No exact setting-change time claim; bounded local events, explicit-refresh origin |
| Privacy/capabilities/About | Short capability/retention sections; current/planned visibly separate | Full technical/legal explanation discoverable; models unavailable stated plainly |
| Awareness | Short task-related advice and a route back to the relevant tool | No sprawling tutorial as prerequisite to using a result |
| Welcome/setup | One clear next action and explicit choices; concise honest capabilities | Save failure/retry, no automatic consent or unimplemented promises |
| Startup/read/launch errors | Plain failure with retry or safe Back; previous result visibly stale if retained | Failed read cannot produce a reassuring empty result; cancellation propagates |

Quick actions must match capability. Some observations warrant information or guided verification,
not a settings change. Do not force a “Fix” button for every tile or disable VPN/DNS merely because
SecureX cannot establish trust. Safe content action may be advice to use a known official app; SecureX
does not invent a trusted destination or open an arbitrary suspect URL to make the button functional.

## Implementation order after concept review

1. Phase 8/9 shell repair: update ADR-0011 and brand/navigation docs; compact header; prototype/test
   Settings utility and large-font fallback; validate tab/back/share/locale ownership. Keep module edges.
2. Phase 7 regression repair within current Phase 9 work: permission summary, transient display metadata,
   facets/filter/search/lazy cards/detail and guided action. Public-route feasibility spike first.
3. Phase 5/6/8 presentation repair: shared coverage/fact/action components, Home, Device, Network,
   assessment, Actions, issue/timeline; preserve exact existing policy/storage.
4. Phase 3/4 presentation repair: URL/SMS/QR input/results and content hub; retain extraction/host,
   engine-unavailable, negative/error/cancellation and session limits.
5. Phase 2/8 finish: Settings/subpages, onboarding/awareness; concise bilingual copy and continuity.

Each step is reviewable and remains within the existing repair phases. Do not bundle a backend rewrite,
navigation dependency migration, database change or model integration into visual cleanup. Extend
core:designsystem/core:ui components; presentation-only UiState in each feature; navigation/actions
wired by app callbacks. Add focused regression tests to changed behavior, then build, unit tests,
lint and release shrinking using existing low-memory tooling when needed. Update phase learning guides
with why each change exists, actual verification and remaining gaps. Do not begin the next phase automatically.

## Acceptance and study plan

Use docs/testing/navigation-action-center-study.md with matched synthetic tasks, balanced order,
predefined interpretation rubric and local anonymous observations. Compare equally complete variants.
Measure unassisted tool/Settings discovery, identifying an observed permission, selecting a safe action,
understanding unknown/historical state and effort/time. A small formative pilot identifies failures;
it does not establish a winner or a numerical security/usability grade.

Required tasks: find link check without scroll on ordinary Home; find Settings/Data Controls; review
a synthetic 155-app list without manually reading 155 records; distinguish grant from misuse and
declaration from enabled access; follow supported per-app Settings path and return/recheck; interpret
VPN/private DNS/unknown facts; find URL verdict/host/safe action; understand SMS failed/omitted links.

Automated checks: filter/deduplicated count parity; all/empty/error/partial/capped/busy reports;
repeated taps; missing/uninstalled package; launch failure; no resolution on return; cancellation;
policy/storage parity; source mapping/old coverage; transient restoration; consent semantics;
actual component color pairs in both themes; expanded detail semantics/focus; nav/share/back ownership.

Device matrix: Arabic/English, light/dark, 200% font, 320dp/narrow, landscape/rail, keyboard, TalkBack,
rotation/process death, real camera/grant/denial/reentry and repeated shares; permission routing on
API 26/28, 30 and 31+ and multiple OEMs/work profiles. Participant, OEM and complete matrix evidence
remain pending. Concept images do not validate implementation, contrast or text-scale behavior.

## Concept boards

Four generated boards illustrate eight screens: Home/Settings; permission review/app detail;
Network/Actions; Content/link result. All app names, counts, dates and observations are synthetic.
They show information hierarchy, not live results. App label/icon and detail views are proposed work.
The exact supplied wordmark and resource strings must be used in implementation; generated typography
and logos may differ slightly. At review, judge content prominence and actionable flow as well as style.
