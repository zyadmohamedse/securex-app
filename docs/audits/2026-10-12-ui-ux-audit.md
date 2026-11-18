# UI/UX audit and Phase 9 device follow-up — 12 October 2026

Status: capture and verification in progress. This is evidence for a later redesign, not a redesign implementation or usability score. No Phase 10 work, publishing, model changes or verdict-policy changes are authorized by this audit.

## Owner observations

- QR reopening showed SecureX's own permission page after an earlier grant. This was not an Android permission dialog. Current granted-camera reentry test passed twice; the earlier report remains unreproduced, not closed.
- URL-history consent can be switched visually, but general checks did not appear in history. Code stores future opted-in URL analysis only, not device/network/application/SMS checks; empty-state copy should make this distinction clear.
- OFF switch appearance is confusing. Existing labeled toggleable row semantics are separate from its passive Material switch illustration; visual usability still needs review.
- AR/EN switching works, but Activity recreation feels abrupt. This is an observed continuity problem, not evidence that translations fail.
- Permission inspection reportedly returned 156 apps and required extensive scrolling to find items of interest. The owner could not discover a useful next action. No real inventory or app identities were retained.
- Results are presented as large text chunks with weak hierarchy. Owner considers current UI unsuitable for ordinary users. This is qualitative owner feedback, not a participant-study winner or a numerical rating.

## Capture method and limits

The debug-only nonexported UiAuditActivity renders the existing internal stateless screen functions through small per-feature debug bridges. No repositories, detectors, camera preview, background inspection or real stored data are used. The production navigation shell is reused with existing serialized destination types. Gallery callback actions are inert: these captures cannot prove production navigation, saves, deletion or OS routing.

Capture-to-image exports Compose content only, excluding phone notifications, camera frames and system status-bar identifiers. Visible semantics record bounding rectangles in pixels, text, descriptions, roles, selected/toggle state, disabled and clickable flags. These synthetic fixture records are layout evidence; semantics do not prove what TalkBack actually speaks.

Languages/theme/font/direction are overridden only within the gallery composition. Large text uses 2x LocalDensity font scale, narrow mode uses a 320dp content container, and landscape requests an Activity orientation. These are recorded test conditions, not proof of OEM display-scale or every global system-font configuration. Normal app preferences are preserved.

Every scroll viewport is captured with overlap, with an explicit 20-viewport bound. A bound failure remains a failed/incomplete capture. Screens and configurations only count when instrumentation reports success and files exist. QR permission/error UI uses no camera; live preview and real permission denial need separate evidence.

## Initial source findings for redesign

| Finding | Evidence | Redesign constraint |
|---|---|---|
| Permission inventory is a long undifferentiated stream | PermissionInspectorScreen renders all apps after many explanatory/special-access sections in one scrolling scaffold | Provide summary, grouping/filter/search and explicit per-app settings action; requested capability is not enabled access and no malicious-app ranking may be invented |
| Actions/findings have dense supporting paragraphs | ActionCenterScreen concatenates severity, observation time, confirmation scope, explanation and details prompt | Keep severity, time and uncertainty visible; structure remaining explanation progressively |
| Nested screens keep the five-tab shell | SecureXNavigationShell shows navigation on all non-onboarding destinations | Validate tool/back/tab ownership and visible action space, especially keyboard/landscape/large text |
| First screenful competes between mastheads, notes and primary actions | Shared mastheads and stacked notes used across features | Preserve safety/coverage warnings while giving the next useful action a clear hierarchy |
| URL-history scope is unclear to the owner | Report plus empty-state copy | Explain future URL-only summaries, explicit opt-in and no retroactive storage |
| OFF-switch perception differs from ON | Owner report; labeled row plus default Material switch | Keep one accessible labeled toggle; verify both themes and disabled states before changing thumb/track tokens |

## Functional/device evidence

- Real OS background process death: synthetic URL and SMS input present before kill, own process confirmed absent, new process on normal launcher restart, raw markers absent afterward. Initial SMS shell payload failed to arrive; a single-argument retry passed. See ../testing/phase-9-process-death.json and retained initial attempt.
- Five real-app tests passed with the public v2 custom Compose rule: resumed startup, four prohibited permissions absent, existing-camera-grant QR reentry, repeated shares/sanitization, and five-tab Settings/privacy/Back/recreation. No skipped camera-grant test was reported.
- Initial accessibility checks were visual only. After guidance on TalkBack gestures, the owner completed the manual spoken-feedback test and reported it works in SecureX. This is an owner-observed overall pass; no itemized transcript or full language/theme/state matrix was supplied. Recheck after redesign.
- Full capture matrix and final build/privacy verification are recorded after execution below.

## Completed layout baseline

All ten base matrix runs and ten supplemental runs passed. The final local catalogue contains
760 matching PNG/JSON captures, including overlapping scroll viewports, expanded sections and
separate dialog roots. This is not 760 independent tests. Normal AR/EN light/dark cover 49 fixtures;
six stress configurations cover 17 critical fixtures. Three additional ON/result-style fixtures
were captured in all ten configurations. Matrix records:
[base](../testing/phase-9-ui-capture-matrix.json),
[supplement](../testing/phase-9-ui-capture-supplement.json).

Local viewer: `docs/testing/private/ui-audit/2026-10-12/final/gallery.html`.
Each capture's JSON stores visible element rectangles, text/descriptions and interaction states.
Images remain ignored/local. No app inventory, notifications or camera frames were exported.
Read [the implementation guide](../learning/phase-9-ui-audit.md) to reproduce and interpret them.

## Screen-family review and redesign backlog

These observations combine inspected representative images and source structure. Capture success
alone does not prove absence of clipping, good comprehension or useful interactions. Callback
behavior in fixtures is deliberately inert. The table covers the fixture families, not every possible
production data combination or a participant study.

| Screen/state family | Current problem / inspected structure | Proposed later design and validation |
|---|---|---|
| Home: idle/loading/error | The masthead and two large explanatory blocks dominate the initial viewport. In English/light the Refresh label starts at y=1968 of 2340px; quick analysis is farther down | Put status/coverage and the next action first. Keep concise essential limitations visible and additional context discoverable. Test finding quick analysis without scrolling |
| Device hub | Tool choices repeat a large introduction and long notes | Compact category introduction; distinguish assessment, application review and recorded changes with clear verbs |
| Content hub | Entry choices compete with the shared decorative masthead | Make paste-link, paste-message and QR choices immediately recognizable; keep offline/unavailable detector disclosure accurate |
| Network: result/loading/error/settings failure | Passive facts, limits and guidance form a long vertical sequence | Summary of observed default-network facts, separate unassessed coverage, clear Settings action/retry. Never suggest Wi-Fi-under-VPN or all-app protection |
| Actions: empty/finding/error | Severity, observation time, scope, explanation and action compete for attention | Finding title, urgency, time, scope and safe next step as a clear unit; remaining reasoning expandable. Do not hide historical-network limitations or imply return resolves a finding |
| Assessment: empty/finding | Coverage and the assessment action can be pushed down by notes | Keep assessed/unassessed coverage and observation time near the action. No total score or implied passing unknown checks |
| Issue details | Long explanations demand reading before the user sees a concrete step | Visible next action and expected outcome, supporting evidence grouped; show error when Settings cannot open |
| Timeline: empty/error | Coded change history needs context and error recovery | Separate observed refresh time from inferred event time; bounded entries, concise change labels and recoverable errors |
| Application inspection: loading/error/list | Special-access explanations and five Settings rows precede inventory. Even the one-app synthetic row is a paragraph with a small chevron; 156-row owner report plausibly compounds this density | Aggregate summary, groups/filters/search, expandable app details and explicit “Review app permissions” action. Keep requested/granted/declared/observed distinctions; no fabricated critical ranking |
| URL: empty/input/loading/error | Large header precedes input/result; error and loading need a strong next step | Compact tool header, clearly labeled input, busy state, retry and cancellation. Preserve original URL forms and disclosed extraction limits |
| URL results: uncertain/phishing/no-significant-risk | In inspected English landscape, the first result viewport shows host/link while verdict and action need scrolling | Co-locate verdict, canonical LTR host, uncertainty/coverage and safe action. Keep submitted link secondary and technical fields expandable. Synthetic styles are not model evidence |
| SMS: empty/loading/error/result | Message assessment and extracted-link findings can become stacked result blocks | Summary followed by distinct message/link cards and visible destination hosts; keep temporary text transient |
| Expanded URL/SMS evidence | Details add more vertical reading and duplicate hierarchy | Consistent disclosure controls; verify expanded content and focus. Do not hide a critical warning behind an expander |
| QR: permission/error | Owner saw permission page after a prior grant; current reentry and deny/recovery journeys pass | Historical symptom remains unreproduced. Keep permission request, denial recovery and camera error distinct; no untested production workaround |
| Settings: normal/error | Rows are recognizable but page introductions take space; locale recreation feels abrupt to owner | Predictable Back/selected-tab ownership; preserve nonsensitive route/scroll continuity, use considered transitions and save-success gates |
| Language / appearance | AR/EN work visually; abrupt change is a continuity problem | Visible current choice and saving/error state; test route/focus restoration after recreation. No raw content persistence for smoothness |
| History: empty/list | Owner expected general checks here | Empty copy now explicitly says future opted-in URL summaries only. Separate health timeline terminology and explain no retroactive history |
| Data controls: OFF/ON/busy/error/confirmation | OFF switch looked faint. At Arabic 2x font, five bottom tab labels visibly crowd/clip | OFF illustration now has a clear thumb/outline in both themes. Redesign must adapt label/layout space while preserving five labeled destinations and user font size; capture completion is not a large-text usability pass |
| Privacy / capabilities / About | Policy and capability disclosures are lengthy reading screens | Readable sections, concise summaries and expandable technical versions. Preserve today's capability/retention limits and planned-feature labeling |
| Awareness | Educational body should help a concrete security task | Short sections and task-based entry points; test comprehension in both languages |
| Welcome / setup / setup error | Introductory content and option explanations need clear progression | One obvious next action, explicit choices and recoverable save error; only navigate after successful save |
| Shell: portrait/narrow/landscape | Landscape rail works structurally, but nested tools lose space to headers. Arabic large-text bottom labels collide in inspected capture | Audit available content space and adaptive navigation. Keep labels, selected state, RTL and meaningful touch targets; listener validation remains separate |

### Bounded repairs completed now

The OFF switch uses existing palette tokens with tested thumb/track and outline/track contrast in
both themes. The parent remains the single labeled toggleable row; no second switch interaction was
introduced. History empty-state copy now explains its exact scope in Arabic and English. These
changes address specific observations without claiming to solve the broader usability backlog.

The camera denial/recovery test passed after external harness launch/selector repairs. Seven final
real-app tests passed, including actual-phone isolated storage/migration checks. Real OS process
death passed for URL and SMS. Full evidence and remaining gates are in the device record.

## Priorities for the owner-authorized later redesign

1. Repair large-text navigation collisions and put primary result/coverage/safe actions in the first
   useful viewport. Validate actual content, expanded details, RTL, narrow and landscape.
2. Restructure application inspection into summaries, understandable groups and explicit actions,
   without changing security policy or mislabeling requested capabilities as enabled access.
3. Reduce repeated mastheads and dense prose; preserve essential warnings in concise visible form.
4. Improve nonsensitive navigation/focus continuity after settings/language changes.
5. Run guided manual synthetic tasks and actual TalkBack listener checks. Use the study protocol;
   record failures and comprehension rather than inventing a usability score or winner.

The major redesign is intentionally still open under the owner's instruction to finish checks now
and perform extensive manual usability testing later. Additional OEM/API/work-profile, signing,
backup/transfer, participant and public release details remain gates beyond this one-phone audit.
