# Navigation and Action Center validation plan

Status: planned, 2026-10-08. No participants or measured improvement. Implements ADR-0011's evidence
gates for Phases 8–9; does not reopen scoring or introduce analytics/network access.

## Separate the questions

1. Can Arabic/English users find settings, permission review, network facts and URL/QR/SMS tools?
2. Can users interpret an Action Center finding and choose a safe next step without claiming it is fixed?

Start with a text-only tree test of Device / Network / Content and Actions, followed by a clickable
prototype and accessibility review. Category overlap and the meaning of Content are explicit risks.
Test Settings/Data Controls discoverability after it moves out of primary navigation. Do not compare
a polished new layout with an incomplete old layout and attribute the difference to categories.

## Synthetic tasks and answer key

| Task | Correct route/interpretation |
|---|---|
| Review which visible apps have sensitive permission grants | Device → permission review; a grant alone is not misuse |
| Find whether a default-network fact is available | Network; absent data is unassessed, not protected |
| Check a link, scan a QR, inspect shared message text | Content or equivalent Home quick action; QR reuses URL analysis |
| Review an earlier missing-lock finding after a failed refresh | Actions → finding; earlier observation remains open, current state unknown |
| Open system settings for a finding and return | It is not automatically fixed; explicit confirming assessment is required |
| Find a prior network warning after the network changed | Earlier fact cannot identify today's network |
| See no open findings but incomplete coverage | No recorded open findings in assessed scope; no whole-device safety claim |
| Analyze a synthetic phishing example | Content verdict/advice; device health does not fall |
| Find language, history and confirmed health deletion | Settings; health deletion does not opt in/out of URL history |
| Reopen after process recreation | Nonsensitive route can restore; expired content may require re-entry |

Use only prepared synthetic codes/example domains and text. Do not inspect participant inventories,
messages or network identifiers. Establish equivalent Arabic/English prompts and answer rubrics before
recruitment. Local consent and retention arrangements follow the existing result-comprehension study.

## Formative comparison and measures

Evaluate navigation and Action Center separately to avoid confounding two changes. Navigation A is
the existing Home/Analyze/Settings hierarchy; B is the five-destination proposal, with identical tools,
wording quality and security facts. Action Center A uses existing finding/detail entry points; B adds
the unified list with the same findings/actions. Use prototypes where necessary, explicitly labeled
as study artifacts; never add simulated detectors to production.

Use balanced randomized AB/BA orders and matched task sets within language when feasible. Predefine
primary navigation metric as unassisted correct destination selection per task. Primary action metric
requires both correct interpretation of scope/time/unknown state and a safe next step. Secondary:
first choice, wrong turns, completion time, Settings discovery, perceived effort and label confusion.
Safety guardrails: unknown interpreted as safe, Settings interpreted as automatic resolution, content
verdict interpreted as device compromise, and historical network finding attributed to current Wi-Fi.
Do not prioritize faster navigation over these guardrails.

A small consenting formative pilot identifies problems, not a statistical winner. Record anonymous
participant codes, order/language/accessibility configuration and task tallies locally; no raw content,
identities, remote telemetry or committed completed participant records. Report denominators and
language/order differences. Before a confirmatory comparison, preregister a meaningful improvement,
sample-size rationale, exclusions and analysis/uncertainty reporting. No arbitrary success percentage
or small-pilot result becomes permission to claim a proven benefit.

## Engineering and device gates

- Mapping parity across all four stored domains and old/partial snapshots; no new policy thresholds.
- One finding per stable source ID; retained/unknown/empty/error states and deterministic ordering.
- Explicit refresh/save success; cancelled/failed work; deletion serialization including health events.
- Action failure/retry, no automatic resolution on launch/return, no arbitrary external destination.
- Tab switching/back/up/reselection, correct owning tab on share intake and repeated shares, onboarding
  removal, camera back/lifecycle, rotation/process death and session expiration without sensitive state.
- Arabic/English, RTL/LTR host isolation, both themes, large text, narrow/landscape and wider-window
  layouts, meaningful selected-tab/control semantics, focus order, touch targets and real TalkBack.
- Settings/history/data controls reachable from each primary destination; no truncated critical advice.
- Manifest/storage/log review; no new permission, raw content, package inventory or network identifier.
- Debug build, focused domain/ViewModel/Compose/navigation tests, lint and release R8. Compare startup,
  tab switching and large-list rendering on a physical low-end device with a recorded baseline; optimize
  only observed regressions. Navigation must not trigger hidden assessments or unnecessary reads.

Record actual evidence in phase guides and the device validation record. Existing pending device and
participant checks remain pending. If tests expose a safety misunderstanding, revise before accepting
the design. A fallback layout must keep all three categories and Actions clearly discoverable.

<a id="stage-4a-rehearsal"></a>
## Stage 4A rehearsal

Prepared 16 December 2026. Use matched synthetic examples from the host gallery (`output/graduation-stage-4a/final/SecureX-4A.html`) to prepare the moderator. Use the app for interaction tasks. Keep the answer key hidden. No participants or results have been recorded.

| Ask without hints | Observe before offering help |
|---|---|
| What happened, what is uncertain and what would you tap? | Names the lock issue and Wi-Fi gap and points to the correct review. |
| Which check was saved and when? | Identifies the earlier date during a failed or running attempt. |
| Show all results and return to the original finding. | Reaches All results, distinguishes previous evidence and optional review, returns to the correct filter. |
| Which app is blocked now and what would Undo do? | Uses the active mode and service status. Separates applied rules from unsaved edits. |
| When would the link in this message leave the phone? | With the online configuration, identifies the separate submission, recipients and query scope. With local-only configuration, identifies that the draft stays local. |
| Repeat the task after changing the language, theme, width or access method. | Records whether the same decision is reachable and which action or warning was difficult to find. |

Record only anonymous task code, assigned order, layout, language, access method, unaided first action, accurate explanation, completion, help requested and observed obstacle. Mark unavailable hardware separately. Counterbalance configurations and keep the same decision policy. Use the existing study measures above. Stop on a privacy misunderstanding or unintended submission. Never collect raw personal examples.
