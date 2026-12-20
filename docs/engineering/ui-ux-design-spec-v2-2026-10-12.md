# SecureX design specification v2 — from attractive pages to understandable journeys

12 October 2026. Owner requested refinement of the four first concepts and design of the screens
inside each tool. Status: complete design proposal for review; production remains unchanged.
This supplements [the original research plan](ui-ux-redesign-plan-2026-10-12.md). It does not claim
a perfect experience, participant results, device verification or model accuracy.

## Vision and decisions

SecureX should feel like a calm guide: choose something to check, see an honest observation, understand
why it matters, and take a useful next step. People should not need to learn our architecture or decode
a security report to use it. The experience must remain equally honest when information is missing.

The owner endorsed the general v1 UI/UX direction, while asking for better color discipline and deeper
flows. Preserve compact headers, visible quick tools, concise result cards and the filtered app list.
Refine these choices rather than substitute another decorative dashboard.

### Visual review of the four v1 boards

The review below is my design judgment from direct inspection, not user-study evidence. It accounts
for visible images as well as their source prompts and the current application's capability boundaries.

| Element in v1 | Why it was introduced | What the image reveals | v2 decision and intended benefit |
|---|---|---|---|
| Logo beside page title | Return content space and show identity once | Better hierarchy, but logo/back placement changes between boards | One alignment grid; supplied wordmark/mark; Back at RTL start on the right; concise titles and flexible reflow |
| White compact header | Remove competing dark header and Settings toolbar | Page task is visible immediately | Keep light surface header; dark theme follows paper/canvas rather than adding a second black region |
| Large Home start card | Make the first assessment obvious | Helpful before any assessment; permanent gold block would overpower actual results | Small gold identity accent; before-check invitation becomes timestamped coverage after assessment |
| Three Home shortcuts | Avoid vague categories and scrolling to find content tools | Equal task prominence helps; supporting text is too small in the generated image | Icons plus verb labels; no tiny paragraph in each tile; single-column rows at large text |
| Category rows | Expose Device/Network/Actions responsibilities | Could repeat the bottom tabs without adding useful context | Show status or purpose per row; don't add two different names for the same inspector route |
| Bottom Settings row | Honor the owner's preference and preserve five approved tabs | Clearly visible but adds chrome; gold styling competes with main task | Neutral labeled 48dp utility strip on roots, no gold priority treatment; disappears in focused tools/details |
| Five bottom labels | Preserve ADR-0011 categories | Fits these normal-font mockups only | Keep baseline; menu/rail fallback must solve real Arabic/narrow/large-font overflow |
| App counts 155 / 12 | Explain why the filtered list is smaller than inventory | Red/burgundy count can suggest 12 dangerous apps | Ink-colored counts labeled visible apps / apps for review; grants alone do not mean misuse |
| For review / All filter | Reduce unnecessary scrolling and keep specific-app discovery | Good scope choice; facet types need clearer meaning | Deduplicated review filter plus three distinct facets: granted permission, reported enabled access, declared-only capability |
| Friendly app names/icons | Help recognition instead of package-ID decoding | More approachable; unsupported trailing menus add noise | Keep proposed transient labels/icons; no overflow menu unless it has concrete implemented actions |
| Red microphone grant chip | Make access easy to spot | Red incorrectly suggests a dangerous or unnecessary grant | Neutral grant chip; amber is reserved for a review outcome and coral for actual existing-policy high-risk/failure outcomes |
| Full-width button on every app | Make action discoverable | Repeated filled buttons become visually loud and dominate the list | One compact outlined Review control per card; filled primary belongs on app detail |
| App detail question | Teach how need depends on usage | Useful without claiming misuse; numbered sequence omits explicit microphone selection | Show fact, one question, and complete Permissions → Microphone → available access choice sequence |
| Network fact grid | Replace paragraphs with recognizable facts | Better scanability, but generic globe/wording can imply tested internet access | Wi-Fi icon for Wi-Fi facts; Android-reported wording; information-only VPN/DNS stay informational, not PASS |
| Historical network card | Preserve time and uncertainty | Essential warning remains visible | Keep recorded time and not-reconfirmed text together; never imply it is today's Wi-Fi |
| Actions severity card | Put action beside meaning | Burgundy CTA and red card can blur action color with risk | Graphite primary on coral/amber surface; severity comes only from existing source finding |
| Three Content cards | Make link/QR/message concrete | Three equally filled burgundy buttons imply three primaries | Whole tile is one labeled tap target; restrained garnet icon accent, no redundant inner CTA |
| Unified URL result | Co-locate conclusion, host and advice | Good hierarchy; red low-confidence icon wrongly reads as threat | UNCERTAIN uses information tone; categorical confidence is quiet text; not a risk percentage or error |
| Clear text action | Give control over transient data | Could compete with the useful result action and look destructive | Secondary text control; clears current input/result only, does not delete saved summaries |
| Expandable reasons | Reduce initial reading | Three undifferentiated chevrons can feel like more navigation | Inline expanders with heading/state, one depth; technical metadata separate from plain reasons |
| Settings groups | Recognition by purpose | Useful; short history labels must still communicate storage scope | Current values plus explicit saved-link summaries vs health changes; Data Controls stays easy to find |

## Palette: restore roles, preserve identity

Use the existing LightSecureXColors / DarkSecureXColors values. This proposal changes where color is
used, not the project's hue family. Do not sample colors from raster mockups into production screens.

| Role | Light | Dark | Usage |
|---|---|---|---|
| Canvas / surface | #F5F4F1 / #FFFFFF | #111315 / #1B1E21 | Quiet background and cards; no giant dark masthead in light theme |
| Primary text / secondary | #262A2E / #646B70 | #ECEDEE / #A3A9AE | Body, fact values, timestamps; never low-opacity unreadable text |
| Primary action / on action | #2B3034 / #FFFFFF | #FFC629 / #17191C | One dominant action per screen or focused state |
| Identity gold | #FFC629 | #FFC629 | Approved mark/tile, selected-tab shape and tiny identity accents; not warning color |
| Garnet / soft / text | #A83C58 / #F5E3E9 / #A83C58 | #A83C58 / #3A1E28 / #EE9DB3 | Content-tool identity, occasional accent; not every button, not risk severity |
| Positive text / surface | #23755E / #E2F0E8 | #6FCFAE / #16302A | Existing confirmed PASS or NO_SIGNIFICANT_RISK only, with its scope |
| Review text / surface | #8A5E10 / #FFF0D3 | #F0C266 / #3A2C12 | Existing review-needed context; never color every sensitive grant amber by itself |
| Serious finding text / surface | #A8463B / #FBE4DE | #F2A096 / #3D2421 | Existing FAIL/high-severity or phishing presentation; no invented escalation |
| Information text / surface | #3A6672 / #DEECEE | #91C6D2 / #182D33 | Informational facts and UNCERTAIN verdict; never reassuring PASS styling |
| Unavailable / not assessed | ink/muted on paper or canvas | ink/muted on paper or canvas | Neutral icon plus explicit words; no green check, zero-score ring or error triangle |

Keep informational observation availability distinct from assessed security coverage. VPN observed
and Android version displayed can be useful facts while their policy outcomes remain NOT_ASSESSED.
They do not increase assessed coverage or pass counts.

Calculated contrast for selected solid token pairs is recorded in
`new designs/redesign-v2-2026-10-12/contrast-pairs.json`. Light primary is 13.33:1; dark primary 11.21:1.
The lowest selected status-text pair is light greenText/mint at 4.73:1. These are mathematical token-pair
checks, not rendered component or raster-image validation. Light navActive on white is 4.80:1; use ink
for selected labels on gold-tinted pills rather than assuming that ratio holds on every gold tint.
Essential outline/track/focus contrast needs component-specific checks; decorative dividers need not
be mistaken for control boundaries. Text on camera preview sits on an opaque #17191C panel, not directly
on an unpredictable live image (white/panel contrast 17.61:1).

## Layout and visual language

- Arabic default and RTL; English is equivalent, not a mechanically mirrored paragraph. Use IBM Plex
  Sans Arabic 400/600, Android sp and content-driven height. Proposed normal body 15sp, supporting
  13sp, section 18sp, page title 22sp, metric 28sp; validate against available content and both scripts.
  These deliberately replace v1's small tile paragraphs, not the user's system font scale.
- Compact header: approximately 64dp at normal font plus system inset; allow growth. Consistent Back
  at RTL start, clear content title, identity alongside. Use approved light/dark wordmark assets.
  Logo may reduce within a legible range at large text before page title reflows; no clipped heading.
- 16–22dp page margins; spacing 4/8/12/16/22/28; 17dp cards and 11dp controls from the brand kit.
  Same stroke-weight icon family throughout. App icons are app identities, not colored risk labels.
- One clear action hierarchy: filled primary, outlined secondary, labeled text tertiary. Avoid a
  nested clickable card with an independently clickable duplicate CTA. Permission card expansion
  and its explicit Review action must have distinct targets without overlapping hit regions.
- Minimum 48dp targets; main buttons target 52dp height at normal text and grow with wrapped labels.
  Fixed bottom actions appear only when they fit and respect system/keyboard insets; otherwise flow
  beneath content. At large text it is better to scroll than obscure evidence with a sticky panel.
- Two-column facts are an ordinary-font option. Collapse to a single column based on available width
  and measured text needs. Do not squeeze four facts into a grid at 200% font.
- Canonical hosts and complete URL fields use LTR isolation even in Arabic. App package IDs, API
  values, technical versions and timestamps receive suitable bidi treatment. Never truncate a host
  to hide a deceptive suffix. Give long hosts a dedicated wrapping/selectable region and spoken label.
- Decorative chevrons do not communicate status. Use chevrons for navigation, expand/collapse icons
  for disclosure and an external-action icon only for leaving SecureX.

## Interaction and smoothness contract

Smoothness means predictable state and response, not long animations or fake scanning theatrics.

| Event | Required response | Guardrail |
|---|---|---|
| Tap a tool | Immediate pressed feedback, then its input/camera-preparation view | No hidden inspection or health refresh on category entry |
| Start analysis / refresh | Busy state on the initiating control; reject duplicate taps | No timer-driven progress, invented percentage or mandatory minimum duration |
| Busy content analysis | Keep input in the current ViewModel; clearly labeled indeterminate indicator and Cancel if wired | Cancel propagates, stale completion cannot replace edited/new input; cancellation is not an error |
| Busy health refresh | State that device, apps and default network are read; storage stage only if really observable | Existing orchestrator returns at end; no fabricated per-provider checklist events |
| Stop health operation | Allow cancellation only before atomic save begins; during commit show Saving and finish the transaction | Never promise cancellation succeeded after a snapshot committed; no partial event/snapshot write |
| Back during a tool | Return to its owning route; cancel/release transient tool work on exit as specified | No raw input or app inventory in saved navigation state |
| Tab change | Select destination immediately, navigate once; roots remain explicit | Existing transient session boundaries remain; returning may require re-entry |
| Tap selected root tab | Predictable root behavior, no refresh | No silent clear/rescan tied to reselection |
| Paste / share | Paste only after explicit user action; show editable input before analysis | No passive clipboard read or auto-open URL; preserve original URL forms |
| Scan QR | Use actual camera grant, one decode delivery, then destination review | Stop/release camera before result; no automatic URL visit; no arbitrary QR actions |
| Open Settings | Show accurate target label and short path before departure | Launch/return does not resolve a finding or revoke permission |
| Return from Settings | Same finding/context in current transient session; offer explicit recheck | If session expired, say so and offer new inspection; do not retain package IDs to improve continuity |
| Refresh fails / storage fails | Inline recoverable explanation and Retry; retain prior result visibly dated if available | Do not relabel prior result as fresh, reset unreadable preferences or show empty success |
| Expand why/details | Open inline without route change; keep heading and focus context | Essential uncertainty/time/safety never lives only in the expander |
| Language/theme save | Show selected value, busy/failure/retry; successful recreation keeps nonsensitive route/focus | No navigate-before-save, no raw-content resurrection |
| Delete data | Explicit scoped confirmation and busy/result states | Health deletion serialized with refresh; URL-history consent unchanged |

Motion targets for later implementation: approximately 150ms pressed/selection response and 240ms
ordinary transition, consistent with existing brand tokens. These are tunable design values, not
timing measurements. Use native/predictive Back where available; avoid simultaneous opposing slides,
full-screen flashes on locale change, pulsing warning cards and decorative security radars. Respect
system animation/reduced-motion behavior; a static text status must convey the same state without
animation. Do not delay fast local results to display a spinner. On longer work, explain the actual
operation and permit safe exit/retry; show progress counts only if the domain/adapter exposes real counts.

No invented background jobs, notices, remote telemetry or broad permissions. Torch and QR-image import
are not drawn as active controls because they are not presently implemented; add them only as separately
reviewed bounded capabilities. Successful scan/analysis may announce its state once through TalkBack;
do not read a full host/message automatically or announce every progress frame.

## Complete feature journeys

### Home, navigation and Settings

Before a check, Home offers one honest invitation and quick Link/QR/Message entry. After a check,
replace the invitation with recorded time, assessed/total coverage, review and unassessed counts.
Content verdicts never contribute to those counts. Device exposes two distinct tasks: device settings
assessment and transient app-access inspection. Network exposes default-network facts. Actions
projects existing source findings. Settings has Language/Appearance, Data/Privacy and About groups.

Five labeled root destinations remain the baseline. The neutral Settings utility is visible on roots
without top-header clutter. For narrow/large-font combinations use a labeled navigation entry opening
all five destinations plus Settings, rather than clipping labels or shrinking text. Detail/tools use
Back with root ownership, no redundant five-tab bar. A rail handles wider windows. Do not hide critical
tools in an unlabeled three-dot menu. Update ADR-0011 before implementing this placement/fallback.

Settings Data Controls: one labeled consent toggle with OFF/ON/busy/error semantics; separate URL
summary clear and health-data clear; full scope in confirmation. Saved link summaries are future
opt-in, host-only, not a general analysis archive. Health changes are recorded during successful explicit
refresh and are not exact setting-change times. Preserve all existing migrations and deletion rules.

### App-access inspection

Flow: Device → Review app access → explicit inspection → filtered apps → selected app → system Settings
→ explicit inspection again. Idle, busy, failed, empty, partial/capped and complete-scoped are distinct.
The proposal uses readable transient app labels/icons; production must retrieve them bounded/main-safe.

Counts: unique visible apps and unique apps with an existing review signal. Facet counts overlap.
Default filter includes observed granted clusters, declared special capabilities and positive reported
enabled access; zero observed signal is hidden by default, never pronounced safe. A legitimate app
may appear simply because it has a needed grant. This may still be a large list; no unsupported
promise that 155 entries become exactly 12. Search and facets help without changing policy.

Card: app name/icon, strongest concise observation label, one/two chips and explicit Review action.
Detail separates three states: Granted permission; Reported enabled special access; Declared capability
only. Unobserved special access is unknown. Each statement includes what SecureX actually knows.
No malware ranking, app-purpose inference, inferred unnecessary permission or trusted-installer badge.

Microphone example: “Observed microphone grant” → “May be used for recording” → “Do you use recording
in this app?” → Open app settings → Permissions → Microphone → choose an available option. Explain
that changing access can affect a feature. Exact available OS choices vary; do not guarantee While
using, Ask every time or Don't allow on every app/API. Other permission groups get their own resource
copy and icons. Declared-only capability shows an informational explanation, not a fake enabled switch.
Special access uses the appropriate existing public Settings category; OEM route limitations remain.

### QR scanner

1. From Home/Content, check current CAMERA grant. If granted, enter live preview without another
   rationale gate. If not granted, show camera icon, “Camera is used to read QR codes,” a Request
   camera permission button and a clearly labeled alternative “Enter a link instead.” OS grant is
   requested only on button tap. No claim that the OS dialog can be restyled by SecureX.
2. Denial: no coercive loop. Offer retry only when appropriate; permanent denial offers Open SecureX
   settings with guidance. Camera unavailable/in use is a separate Retry state, not another permission request.
3. Live camera: preview is the main content, with a restrained gold corner guide, one sentence
   “Point the camera at a QR code,” and short “No link opens automatically.” Instruction sits on an
   opaque panel. Guide is alignment help, not a claim that decoding is restricted to a cropped ROI.
   Back/cancel remains reachable. No fake scan percentage, raw camera-frame persistence or gallery control.
4. Recognized supported URL: stop preview/analysis delivery and show destination host LTR, optional
   submitted-URL details, “Check link,” “Scan again” and Back. Decoding is not a threat assessment.
5. Unsupported QR payload: “This code does not contain a supported link”; Scan again / Enter link.
   Do not execute Wi-Fi credentials, payment intents, phone calls, app installs or arbitrary schemes.
6. Check link → normal URL busy/result contract. Rotation/back/background must release/rebind camera
   safely. Real grant/denial/reentry and buffer bounds remain physical-device/test gates.

### URL input and result

One visible label, LTR input, Paste control, Clear control and Check link button. Empty/invalid/too-long/
unsupported scheme failures appear beside the field with a practical correction, never a threat verdict.
Keyboard action can submit exactly once. Busy feedback is within the tool and blocks duplicate starts;
Cancel restores editable session input if cancellation is implemented. No synchronous heavy parsing in
composables and no changes to normalization/extraction rules for visual reasons.

Result: verdict, canonical destination host, categorical confidence, one-line coverage limitation and
safe advice in the same first content region. Expand why to see exact evidence codes mapped to plain
resources; technical engine/policy versions are separate. UNCERTAIN is blue/info, not red; no observed
indicator without a model does not mean safe. Existing NO_SIGNIFICANT_RISK retains its scoped wording.
PHISHING/SUSPICIOUS styling is supported only when the real unchanged policy returns those codes.

“Edit link” returns to current transient input; “Check another link” explicitly starts a clean field.
“Clear current text” removes session input/result only. Never silently open the analyzed URL; safe
advice can direct the person to a known official app/address without inventing or storing one.
Optional host-only history failure is distinct from successful analysis and does not discard its result.

### Pasted/shared message analysis

Input clearly says Paste or share message text; no inbox scan, sender lookup or READ_SMS. Multiline
field, explicit Paste, Clear and Check message. Privacy helper states local/transient handling. Limits
come from existing use case; do not create a pretend text-analysis percentage or new message detector.

Result separates Message observation from Links extracted. Each link has a canonical LTR host and
its own verdict/advice. Link count labels distinguish found, checked, failed and omitted; no “2 links
safe” headline. Synthetic result board intentionally includes one failed link so recovery is visible.
Failed links remain unassessed and their hosts appear only if the existing parser has a canonical
destination; do not invent a host for extraction failure. Omitted links remain visible coverage gaps.

Open a link's detail inside SecureX, not in a browser. Message detail/URL detail retain independent
evidence and limits. No incoming message/result becomes device compromise, health score or durable
content guidance. Edit preserves input only in the current session; process death explains re-entry.

### Device/health check

The existing refresh reads device settings, visible apps and default network together and writes a
bounded coded snapshot. “Check device” alone could falsely imply device-only work. v2 uses concise
“Update check” with an adjacent plain scope line “Device, visible apps and default network.” Explain
local summary storage before starting, with no raw inventory/network identifiers stored.

Prepare → indeterminate actual refresh → successful saved result. No provider tick list/percentage
until actual progress events exist. “Saving” appears only when exposed by the implementation; never
show “Complete” before snapshot/event transaction succeeds. Safe cancellation is a proposed UI contract
requiring ViewModel/job work and commit-boundary verification, not already implemented functionality.

Result uses exact coverage arithmetic: assessed = PASS + WARNING + FAIL in available/limited scope;
informational API/patch/VPN/DNS/installer facts remain outside assessed count when policy says so.
Synthetic example: 5 assessed of 13, comprising 3 without finding and 2 for review, with 8 unassessed.
One plausible sample: lock FAIL, developer-options WARNING, USB PASS, portal PASS and connectivity
PASS; Wi-Fi unavailable, API/patch/VPN/DNS/installer informative and both app observations unknown.
This example is a design fixture, not an assessment of the owner's device or a policy simulation in
production. Permission boards depict a different independent synthetic inspection session.

Show count labels and text, not a circular score that looks like protection percentage. Recorded
observation time remains visible. Review-needed rows appear first; All observations includes the
informational Android/patch facts without inventing support status or patch-age cutoffs. Explain
that unavailable coverage is not a failed or passed check. Earlier findings after unknown refresh
remain in Actions visibly not reconfirmed; current warning count and retained open count may differ.

### Network check and action detail

Network is the default network only. Use “Android reports…” for link type, portal and connectivity
observations; show VPN/system-private-DNS as information. An observed validated flag is not an
independent probe by SecureX. Unknown Wi-Fi under VPN is not permission to infer the underlying Wi-Fi.

Update check uses the same disclosed global refresh; no dedicated Wi-Fi attack scan. Facts become
cards with one useful value, status and per-fact limit. Example: Wi-Fi link type unavailable; VPN
observed; private DNS unknown; Android connectivity validation reported. No network name, IP, router,
provider-trust badge, meter or invented exact cipher. Evidence details expand in place.

Action detail offers appropriate existing Settings and explicit recheck. Preserve prior network
warning's timestamp plus “Previously observed; not reconfirmed now. May not concern current network.”
No all-app traffic-protection claim, attack detection, probing or extra location/nearby permission.
When refresh/storage fails, show the old snapshot as old and Retry; no new timestamp or false resolution.

## Content and accessibility rules

- Use plain verbs and factual nouns: observed grant, review access, check link, update check. Avoid
  “clean phone,” “full scan,” “fix all,” “safe Wi-Fi,” “unnecessary permission” and “malware found” without evidence.
- Information order: observation → one-line consequence/limit → action → why. Keep advice and canonical
  host visible even when reasons collapse; technical versions may collapse separately.
- Neutral empty states have a useful next step. Error states say what did not complete and how to retry.
  Unavailable evidence is not an app error and should not be dramatized with danger iconography.
- Announce meaningful state changes politely, identify selected filters/tabs, expose expanders as
  expanded/collapsed, and associate field errors/labels. A permission-grant chip is noninteractive
  unless it actually opens an explanation; distinguish it from the tappable filter chips.
- Keep one labeled consent toggleable row; test disabled/busy/OFF/ON. Camera preview is not a traversable
  list of visual objects; focus its instruction/actions. Host/result can be explored deliberately.
- Real system font scaling, RTL/LTR isolation, TalkBack, keyboard and landscape matter more than fitting
  all mockup content into a phone frame. Generated images do not validate these properties.

## Research and evidence

Sources were checked for this refinement. Their recommendations inform the proposal, not a proven
SecureX winner. No new participant or device observations were collected.

- [Android contextual runtime permission requests](https://developer.android.com/training/permissions/requesting):
  connect permission to the user's task and recover from denial; QR flow uses this principle.
- [Android semantics](https://developer.android.com/develop/ui/compose/accessibility/semantics): control
  meaning/state is part of the UI contract, not inferred from a nearby icon or screenshot.
- [NN/g progress indicators](https://www.nngroup.com/articles/progress-indicators/): immediate feedback
  and meaningful busy states inform our process UI. We do not import fabricated time/progress estimates.
- [W3C text contrast](https://www.w3.org/WAI/WCAG21/Understanding/contrast-minimum.html) and
  [non-text contrast](https://www.w3.org/WAI/WCAG22/Understanding/non-text-contrast.html): selected token
  ratios support legibility goals; interactive boundaries need their own rendered checks.
- Recognition/progressive disclosure/adaptive navigation/platform Settings references from v1 remain
  applicable. Model interfaces and ADRs 0008–0011 continue to constrain content and action claims.

## Deliverables and implementation handoff

Eleven concept boards in `new designs/redesign-v2-2026-10-12/` cover revised main pages plus QR, URL,
messages, health/device processes, network details/recovery, dark mode and large-font navigation.
There are 29 illustrated screen/state panels. All facts and counts are synthetic. Exact generation
prompts and contrast-pair calculations accompany the images. Use them for layout intent; resource
strings, exact logos/tokens and component behavior in this specification are authoritative over
generation artifacts. Native OS dialogs are not SecureX-designed UI.

Proposed features needing actual implementation are explicitly called out: transient labels/icons,
filters/search/lazy detail cards, cancellation controls, camera destination-review stage, larger preview,
structured fact/action components and adaptive navigation. Existing backend policies/storage/module
edges remain. No active torch/import/automated revoke, malware evaluation or system capability is implied.

Follow the original phase repair order; update ADR-0011 for navigation/Settings and brand sizing docs
for typography before coding. Build, focused regression tests, lint, release shrinking, physical-device
matrix and synthetic participant study follow implementation. A polished concept is not a release gate.
No application build/test/lint run is claimed in this design-only task. Original Phase 0/0.5 PDFs and
full participant/OEM/accessibility matrix remain evidence gaps.

Open design validation questions: Does the Settings utility's space cost remain acceptable? Is Content
understood when its concrete tasks are present? Does a normal grant look neutral? Can a novice follow
the actual OEM permission steps? Can they distinguish completion from coverage and unknown from safe?
Use observed task failures to refine this proposal; no numerical usability score is invented.
