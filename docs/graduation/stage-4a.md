# Stage 4A · Phone design and usability

15 December 2026 · [Stage 4 work order](README.md) · [Full design assessment](../audits/2026-12-15-stage-4-design-assessment.md) · [Decision rules](decision-rules.md)

**4A.1–10 implemented and reviewed on host.** [Integrated evidence and device gaps](../engineering/phase-9-graduation-stage-4a.md#final-review) · No-install gallery (`output/graduation-stage-4a/final/SecureX-4A.html`). [Device and app protection review](../engineering/phase-9-graduation-stage-4a.md#device). [Results, recheck and timeline evidence](../engineering/phase-9-graduation-stage-4a.md#results). The owner approved the [revised B2 stills](../../new%20designs/stage-4a/art-direction/README.md) on condition that the same craft carries through every inner page and section. [4A.4 native Home evidence](../engineering/phase-9-graduation-stage-4a.md) distinguishes implementation, host checks and remaining device work. [4A.1–2 baseline](../../new%20designs/stage-4a/README.md). Stage 5 remains paused within roadmap Phase 9. No release or model work.

**Success means a person can tell what happened, what remains uncertain and what to do next by reading the first screen.** After changing a setting, they can tell whether SecureX actually verified it. They can also find a tool, understand a permission and leave without submitting anything accidentally.

## How we will work

| Order | Deliverable | Review question |
|---|---|---|
| [4A.1](#a1) | Screen inventory, task map and baseline | Can someone find each task? |
| [4A.2](#a2) | Visual language, component specifications and bilingual copy | Can someone understand the decision without a paragraph? |
| [4A.3](#a3) | Interactive phone preview and design review | Does it work across the whole journey before we change Android? |
| [4A.4](#a4) | Native shared controls, Home and scan states | Is a failed or partial check unmistakable? |
| [4A.5](#a5) | All results, finding, recheck and changes | Can someone verify a change and find their way back? |
| [4A.6](#a6) | Device, permissions and App Lock | Can they distinguish access, choice and enforcement? |
| [4A.7](#a7) | Network, protection controls and diagnostics | Can they tell what is current, saved or merely configured? |
| [4A.8](#a8) | Content, individual results and external shares | Do they know what will be sent and when? |
| [4A.9](#a9) | Welcome, access setup, Settings and privacy | Can they decline, retry or delete the intended data? |
| [4A.10](#a10) | Integrated review and evidence record | What is proven, blocked or still confusing? |

Complete one increment at a time in order. Each depends on the previous review. **Stop after each increment** with the artifact, evidence, unresolved issues and recommended next step. Record owner feedback alongside the relevant screen. Keep the previous working route until its replacement passes. No automatic advance to Stage 5.

- For 4A.1–3 produce design artifacts only. Keep reproducible sources and design decisions in a dedicated Stage 4A folder under [new designs](../../new%20designs/). Put generated captures in output/graduation-stage-4a. Preserve Stage 4 captures for comparison.
- For 4A.4–9 inspect current files, show intended edits and assumptions, implement the smallest complete journey, test and document it. Use the [per-increment checks](#checks). Add evidence and unresolved device checks to a Phase 9 Stage 4A learning guide as implementation begins.
- Each checklist item below has one owner. Mark it complete only with a linked artifact or test and a matching capture where visible. Use **blocked** for unavailable evidence. Keep handset and participant status separate from host checks.
- If the deadline tightens, cut extra artwork, motion variants and optional comparison concepts first. Keep all existing tools reachable. Carry incomplete items forward visibly. Never cut truthful results, consent, accessible controls, error recovery or review of the main journey.

## Fixed boundaries

Keep the five tabs, established brand, shared assessment, policy versions, severity, stable IDs, eligibility, consent, storage, timestamps, external entry and Back ownership. No extra score, permission, service, network request, database, monitoring, detector work or new destination by default. Preserve current URL and SMS interfaces. No production simulations or detector assessment.

The [design rules](../../new%20designs/DESIGN-RULES.md), [ADR-0011](../adr/0011-security-navigation-and-action-center.md) and [decision rules](decision-rules.md) govern implementation. Record any proposed exception and resolve it explicitly before coding the affected route. Use the original [Stage 4 guide](../engineering/phase-9-graduation-stage-4.md) for baseline limitations.

**Shortening must preserve meaning.** Unknown decision checks stay named and visible with the result. Put their longer reasons, informational counts, unavailable context and policy history in accessible details. Show the lead and its action before the list. Test the full list on a standard phone. At large scale reflow and scroll without clipping, auto-hiding or shrinking. If a first-screen requirement proves incompatible with accessible sizing, record the example and seek an explicit decision before changing it. Date saved evidence and avoid wording that implies a live observation.

<a id="a1"></a>
## 4A.1 · Map the user’s tasks

- [x] Inventory every route, nested panel, sheet, confirmation, permission prompt, error and external entry. Record current label, user question, entry, primary action, exit, Back, focus, saved state, evidence and proposed change. Add current captures for source-only findings, especially repeated share, message link handoff, capabilities and history. Mark unavailable cases.
- [x] Capture identical synthetic examples for before/after comparison. Include the long Device button, Home refresh over a prior success, failed save, thirteen unanswered checks, narrow QR disclosure and large Arabic deletion. Record app revision or working-tree state, locale, size, theme, scale and fixture.
- [x] Draw the five root journeys. Home owns the last result and shortcuts. Device owns phone settings and app access. Network separates Overview, Activity and Tools. Content offers Link, QR, Message and App file. Settings owns preferences, access setup, saved data and help. Retain existing tab names while testing clearer in-page cues.
- [x] Map every shortcut to one owning screen. Keep the finding action distinct from category navigation. Show All results with the saved summary, above Quick checks and guides. Separate current findings, past changes and data controls. Document filter, scroll, focus and caller restoration for each route, including external entry.
- [x] Review the map against all 49 page rows below. Record any owner notes, conflicts and disposition before visual work.

**Exit** — a route diagram, baseline index and a task table let a reviewer trace every tool from first use and from a saved check. All results is one tap from a saved Home result. Nothing useful disappears to simplify a page.

<a id="a2"></a>
## 4A.2 · Specify visual hierarchy and wording

Start from the open Wi-Fi outcome and the focused App Lock tasks. Borrow their clarity while preserving the actual state of each feature. Prepare a component sheet with normal, pressed, focused, selected, disabled, busy, error, expanded and long-text examples as applicable.

- [x] **Typography.** Compare the current scale with 22–24sp short outcomes, 15–16sp explanations and 13sp metadata. Test Arabic weight, baseline and line height separately. Make the condition more prominent than the page category. Treat measurements as candidates until rendered.
- [x] **Spacing.** Try 4–6dp from title to reason, 10–12dp inside groups and 20–24dp between tasks. Map to shared tokens. Eliminate nested frames and repeated separators. Check how the primary action moves when text wraps.
- [x] **Icons and illustration.** Use one coherent icon family, one clear subject or status per simple row, navigation cues only where actionable. Reserve illustrations for orientation, progress and meaningful outcomes. Preserve the warm header, physical-left wordmark and gold X.
- [x] **Surfaces and color.** Separate saved evidence from active status. Pair color with words and symbols. No green area containing missing evidence or failure. Preserve one geometry in both themes, 17/11dp corner targets, 64 × 32dp selected indicator and 48dp minimum touch targets.
- [x] **Buttons and hierarchy.** Define one dominant decision, quiet alternatives, Android handoff, destructive confirmation and retry. Use a short verb and object. Keep navigation selection distinct from a primary action.
- [x] **Motion and focus.** One progress treatment per operation. Define reduced-motion behavior, focus on entry and return, and one announcement per meaningful outcome. Avoid decorative completion, percentage estimates or repeated announcements.
- [x] **Arabic and small phones.** Start in Arabic, then English. Preserve Latin digits, LTR hosts and addresses, logical Back and mirrored reading order. Plan wrapping for long hosts, timestamps, keyboard, bottom insets, landscape and large type.
- [x] **Premium quality.** Evaluate reference components for result, progress, finding row, before/after, disclosure, mode selector, chart and confirmation. Record source, reuse rights, native feasibility, accessibility and why each helps. Prefer existing Compose components when they meet the need. No web runtime or new dependency by default.
- [x] Write a bilingual copy table for each visible state with subject, evidence, outcome, action, limitation and optional explanation. Include plurals, errors, empty states and accessibility names. Remove repeated titles and local-processing boilerplate. Keep the following distinctions through every screen.

| Placement | Content |
|---|---|
| At first glance | Real subject and observation, time, strongest supported reason, action, decision gaps and attempt failure |
| Before commitment | Data and recipients, external tests, VPN conflict, sensitive access, recovery or deletion consequences |
| On demand | Full technical evidence, counts, manual instructions, prior policy, stored observation context |
| Settings and Help | General privacy, processing, storage, retention, terms and educational examples |

| Candidate English | Candidate Arabic | Use |
|---|---|---|
| Screen lock was off | كان قفل الشاشة غير مفعّل | Dated last check only |
| Couldn’t save this check | تعذّر حفظ الفحص | Show previous check separately when present |
| All results | كل النتائج | Same label at entry and destination |
| Check again | إعادة الفحص | Short action, separate from guide instructions |
| Couldn’t verify the screen lock | تعذّر التحقق من قفل الشاشة | Keep the earlier observation visible |

**Exit** — a reviewer can identify each outcome, its main action and its uncertainty from the hierarchy. Compare the same content in both themes and languages. Document accepted tokens and wording before building the preview.

<a id="a3"></a>
## 4A.3 · Preview before Android changes

[Interactive review record](../../new%20designs/stage-4a/preview/README.md) · The first layouts were too similar. The owner rejected pale surfaces, generic symbols and repetitive containers. The [six revised B2 stills](../../new%20designs/stage-4a/art-direction/README.md) are the approved visual reference. Preserve the sculpted artwork, Solar icons, Cairo and Manrope hierarchy, color depth and task-specific components. The original interactive preview remains useful for behavior and state coverage.

- [x] First show two compact Home result arrangements using the same lock, incomplete and failed-save fixtures. Compare where the eye lands, reading order, missing evidence, accessibility and reachability. Choose one with the owner and record the reasons. Do not declare a usability winner from preference alone.
- [x] Build a locally viewable, interactive phone preview of the chosen design. Include all five roots and the primary paths in 4A.4–9. Give each remaining state a named frame or link in the inventory. Include Back, reset, locale, theme, narrow and large-text controls. Show matched current/proposed screens. Label synthetic data and concept-only behavior. No live permissions, submissions or secret inputs.
- [x] Walk through first use → scan → All results → finding → Android return unchanged → recheck → verified or unknown → Next → history. Branch to failed save after a previous success. Include blocked shortcuts and manual fallback.
- [x] Walk through permission review, App Lock selection versus challenge, inactive VPN with saved rules, draft undo, message link review without submission, QR disclosure, unreadable APK and independent deletion. Check the [six comprehension tasks](#a10).
- [x] Record the owner’s design decision, remaining risks and changes in the [art direction record](../../new%20designs/stage-4a/art-direction/README.md), [design rules](../../new%20designs/DESIGN-RULES.md) and [ADR-0011](../adr/0011-security-navigation-and-action-center.md). See the integrated review for nested walkthroughs and handset gaps.

**Exit** — the owner can inspect the complete design direction without installing an APK. Every inventory entry links to a proposed view or a documented retained view. The preview cannot be presented as Android validation.

## Native implementation checklist

**Acceptance condition for 4A.4–9.** Compare each inner page, expanded section, confirmation, empty state and recovery path against the [B2 requirements by journey](../../new%20designs/stage-4a/art-direction/README.md#native-implementation-contract). Include native captures, readable contrast, bilingual reflow and the correct action. A shared palette or typography change alone cannot close an inner-page item.

Numbers 01–49 follow the assessment’s page rows in source order. The work is grouped by implementation dependency. Onboarding ships with access setup in 4A.9. The shared shell is defined in 4A.2 and implemented in 4A.4.

<a id="a4"></a>
### 4A.4 · Shared controls, Home and the scan

[Host evidence, test and capture index, and pending handset checks](../engineering/phase-9-graduation-stage-4a.md). Checkmarks here refer to host evidence only.

**Owners** — core:designsystem, core:ui, feature:home, app and the two modules sharing the Device string. Reuse HealthStateController and existing projections. Put state selection outside composables. Do not change stored outcomes.

- [x] Write regressions against the current app before changing presentation. Reproduce a failed save over a reassuring snapshot, progress over old green rows, and both language versions of the merged device_recheck collision. Separate the tutorial and action resource names. Verify the short action and the intact manual instruction in app-level tests.
- [x] Implement only the shared components required by this journey. Exercise their variants in previews and tests before replacing other callers. Keep previous evidence visibly subordinate to the current attempt.
- [x] **03 · Root header and bottom navigation** — Shared header styling, localized Back, tab selection, visible labels and adaptive menu covered by host checks.
- [ ] **03 · Handset follow-up** — Check physical insets, parent focus after Back, TalkBack and enlarged text with actual device settings.
- [x] **04 · Quick checks and guide** — Place All results with the saved outcome. Keep Link, QR and Message immediately usable. Drop the caption repeating their names, then show Guide and App access. Category taps open their category consistently. The finding has its own action.
- [x] Exercise every state below with no scrolling required to identify the primary decision at standard size. At large scale verify reading order and reachability. Apply the same localized All results label to the existing breakdown title when wiring the shortcut. Keep that route in place for 4A.5.

| Home fixture | Required visible behavior |
|---|---|
| First visit | Loading settles before Start appears. One scope line names phone settings, visible app access and default connection. No score or duplicated empty labels. |
| First read failed | Retry loads saved data without starting a scan. No fake first use. |
| Running | One truthful stage through save. Previous result dated and subordinate. Double tap shares one operation. Cancellation restores the committed state. |
| One urgent finding | Dated lock observation leads, with consequence and Review lock. Remove the generic severity headline and repeated issue text. |
| Multiple issues | Lock plus open Wi-Fi yields two actions, one in each scope. Show one lead and one other action. USB review and camera access do not inflate it. |
| Limited evidence | Name missing decision checks, give useful recovery and separate context-only gaps. With no decisive outcome say no checks could be assessed. Never render an overall green success. |
| No actionable findings | Scope the statement to completed checks. Separate missing evidence from any positive styling. Remove “All good”. |
| Earlier issue unconfirmed | Preserve original observation time and current limitation. Link to its gap without counting a second issue. |
| Save failed | Failure owns headline, icon and Retry. Clearly date the prior result if present. With no baseline show no result. No new success, event or proof. |
| Verified change | Render the committed observation and remaining limits. Verification feedback belongs to the requested detail run. Never replay it on Home. |

**Exit** — capture first use, progress, previous result, incomplete, urgent and failed states. Assert role, text, ordering, color pairing and action target. During refresh or failure the first heading and accessibility announcement must describe this attempt. Earlier evidence has its own date and label. A failed save must show neither a success icon nor success styling in the attempt panel.

<a id="a5"></a>
### 4A.5 · Results, action and proof

**Owners** — feature:securityscore, core:ui and app navigation. Keep stable check IDs, existing scoped projections and the Stage 3 verification contract.

- [x] **05 · Assessment details / Coverage breakdown** — Make All results the matching title. Order action, earlier concern, unanswered, connection help, optional review, completed and contextual information. Group technical counts, storage and previous policy details under expandable evidence. Keep reasons available for each gap.
- [x] **06 · Device assessment / protection detail** — Each row names the setting and dated observation with one expandable reason. Keep permissions informational. Check the saved Device route and the all-domain view separately.
- [x] **07 · Findings / filters** — Count after filtering. Show All, Device and Network. Distinguish zero actions from optional USB review and missing coverage. Explain an empty filter. Preserve scroll and selection.
- [x] **08 · Finding details / Android handoff** — Put the consequence and Android shortcut together. Offer manual steps on demand and after shortcut failure. Distinguish opening Settings from confirming a change.
- [x] **09 · Recheck / Next / Back** — On return require a fresh explicit tap. Show old and new values, saved time and remaining limits. Match this run and ID. Handle unchanged, unavailable, changed baseline, unrelated scan, process death and deletion. Next excludes the current item and keeps scope. Back returns to the opener.
- [x] **10 · Device changes / timeline** — Lead with subject and observed change. Group older-policy explanations once per assessment. Retain original times and neutral legacy events. Never infer exact change time or a router fix.

[Host checks and native gallery for 05–10](../engineering/phase-9-graduation-stage-4a.md#results). Handset and participant acceptance remain open.

**Exit** — all 14 IDs reconcile once in coverage. Verify 6 assessed / 8 informational / 0 unanswered and 5 / 8 / 1 with PERSONAL. Exercise lock off → unknown → enabled and open Wi-Fi → PERSONAL → WPA3. Old access warnings generate no synthetic improvement. A failed or cancelled save cannot advance proof.

<a id="a6"></a>
### 4A.6 · Device and app protection

**Owners** — feature:analyze, feature:securityscore, feature:permissioninspector, feature:applock, feature:awareness and app wiring.

- [x] **11 · Device landing** — Keep first-use artwork and manual tools before scanning. After a check lead with the dated concern or limitation. Group phone settings, app access, optional protection and changes. When review is needed make recheck secondary.
- [x] **12 · App permissions entry** — Put By app, By permission and Special access together. Avoid a detached primary action at the bottom of an empty screen.
- [x] **13 · Visible apps / search / filters** — Retain app and group search, enabled-only filter, explicit reload and visibility limits. Give separate states to no matches, no visible apps, no reported access and failure. Counts are observations.
- [x] **14 · Permission groups / app detail** — One row per permission with status and detail affordance. Distinguish requested, granted and unavailable. Keep declaration details reachable.
- [x] **15 · Camera or microphone detail** — Identify the app, access and consequence of revocation. Lead with Android settings and keep manual instructions expandable.
- [x] **16 · Special access / installation source** — Use the Android term alongside plain language. Distinguish declaration from observed enablement. Missing evidence cannot prove disabled access. Installer source does not certify trust.
- [x] **17 · Additional protection / Safety guide** — Choose one guide name. Lead with tasks and one useful example. Keep manual update and development-setting instructions separate from findings.
- [x] **18 · App Lock disclosure / activation** — Keep service access, notification exposure and bypass limits adjacent to consent. Allow decline. Move routine storage explanation to privacy details.
- [x] **19 · PIN / confirmation / pattern / error** — Distinguish create, confirm, unlock and retry. Offer an accessible PIN alternative to tracing. Pair error color with text. Keep real inputs out of evidence.
- [x] **20 · Recovery code / reset / biometrics** — Separate unlock, fallback and destructive reset. Explain one-time recovery display and loss consequences before confirmation. Use synthetic evidence only.
- [x] **21 · Manage apps / challenge / disable** — Label selected apps separately from service connection. Preserve search, filters and refresh. Show the challenged app and fallback. Explain removal scope and authentication before disable.

[Implementation and host evidence for 11–21](../engineering/phase-9-graduation-stage-4a.md#device). Hardware enforcement, accessibility and participant review remain open.

**Exit** — find a camera grant without a warning, reach the same detail by app and group, and distinguish a chosen app from a challenged app. Check denial, interruption, rotation, recovery and disable. Record real challenge behavior as pending until observed on hardware.

<a id="a7"></a>
### 4A.7 · Network

**Owner** — feature:wifianalyzer with existing app callbacks. Work through overview and scan, then controls and activity, then tools. Verify each group before moving on.

- [x] **22 · Overview / connection details** — Keep the top scan and compact protection row. Label Last check with time and Connected now separately. Collapse three unavailable fields to one message only when all are absent. State full health refresh scope before starting.
- [x] **23 · Scan options / consent** — Separate basic checks from optional router and HTTPS tests. Name contact and timing by the opt-in. Saving options must not launch a test.
- [x] **24 · Scan progress / cancel** — Use one live verb for a single stage. Preserve actual multi-stage progress, supported Cancel and recovery. Avoid redundant counters.
- [x] **25 · Result / open Wi-Fi / sign-in** — Preserve the clear symbol, outcome, reason, time and action. Treat sign-in as connection help. Avoid claims about other networks.
- [x] **26 · Limited / offline / save error / earlier concern** — Give distinct next steps for offline, uncertain strength, failed save and an older concern. A known connection type cannot prove encryption strength.
- [x] **27 · Router / certificate / proxy / expanded facts** — Present practical advice first and facts on expansion. An HTTP response or proxy alone cannot establish compromise.
- [x] **28 · App blocking / VPN consent / stopped / denied** — Differentiate configured, stopped, starting, changing, active, denied and failed. Explain conflict before VPN consent, offer recovery and keep Stop accessible while active.
- [x] **29 · Manage apps / modes / draft** — Explain each selection mode and its switch meaning. Separate drafts from applied rules. Keep Save and Undo together. Undo discards unsaved edits only. Prevent conflicting shortcuts.
- [x] **30 · Activity / permission request** — Separate device rate, permission-dependent totals and foreground observations. Show missing access beside affected data and keep unrelated measurements usable.
- [x] **31 · App activity / chart / blocked view** — Give units, period and text equivalent. Present blocking as a choice. Explain blocked edits when a draft exists. Volume alone is neutral.
- [x] **32 · Tools / network devices** — Keep shortcuts consistent with Tools and preserve return context. Qualify visible-device counts and partial visibility.
- [x] **33 · Speed / public IP** — Label unavailable service first. Distinguish Wi-Fi link rate and local addresses from internet speed and public IP. Give long values a whole row.
- [x] **34 · DNS / sign-in / test results** — Lead with lookup outcome, action and default connection scope. Put answer counts and latency in details. Avoid every-app claims.
- [x] **35 · Private DNS setup / extra security** — Provide complete copyable hostnames, readable numbered steps and separate optional setup from health findings.

**Exit** — change live connection without changing saved time. Test a saved rule while stopped, a denied start, draft conflict, undo, mode reversal, failure and absent diagnostics service. Confirm no unintended network requests. Actual enforcement and restored access require handset evidence.

<a id="a8"></a>
### 4A.8 · Content and shared items

**Owners** — feature:analyze, feature:urlscanner, feature:smsscanner, the existing QR and APK routes and app navigation. Use existing result codes and stateless fixtures only.

- [x] Give Link, QR, Message and App file visible entry points. The approved B2 puts the compact link form above the other tools. Large text may require scrolling. Keep direct entry from Home and shares. Reuse one result hierarchy with a subject, supported advice, strongest reason, next step and limitation.

- [x] **36 · Link / paste / shared input** — Remove repeated prompts. Preserve the full exact input and isolated canonical host. Disclose the full URL, parameters and actual recipients before explicit submission.
- [x] **37 · Shared entry / repeated shares / Back** — Replace stale input, keep the active item obvious and restore the correct caller. No automatic open, submission, navigation from extraction or persistent raw draft.
- [x] **38 · Link progress / risk / no match / offline** — Use one progress treatment. Lead with supported advice, host and reason. Keep unavailable reputation visible and avoid safety claims on no match.
- [x] **39 · QR permission / camera** — Keep viewfinder, manual alternative and concise rationale. Handle denial, revocation and helpful settings recovery.
- [x] **40 · Decoded / unsupported QR** — Keep decoded destinations closed. Separate host and path, preserve full input and disclosure. Unsupported content gets a short explanation and Scan again.
- [x] **41 · Message entry / loading** — Keep text entry generous. Explain the provided-text boundary once where needed. Avoid repeating extraction details.
- [x] **42 · Message result / embedded link** — Put reason next to advice. Never authenticate a sender. Show the exact link handoff into a separate draft, then a separate submission. Capture the integrated flow.
- [x] **43 · APK choice / publisher / progress** — Explain Android app file once. Keep publisher comparison optional with scope at selection. Preserve progress and cancel where supported.
- [x] **44 · APK match / no match / unreadable** — Prioritize the supported warning on an exact match. Keep uncertainty visible on no match. Expand fingerprint counts and references. Offer another file after read failure.

**Exit** — compare direct, shared, QR and message-derived hosts in Arabic and English, including long URLs and query variants. Test unavailable lookup, unsupported QR, repeated share, Back, process recreation and unreadable file. Confirm health is unchanged and no raw input appears in navigation or logs.

<a id="a9"></a>
### 4A.9 · First use, Settings and privacy

**Owners** — feature:onboarding, feature:settings and app callbacks. Reuse existing data controls and access routes.

- [x] **01 · Welcome** — Keep the illustration and short promise. Signal optional setup and make the path to Home obvious.
- [x] **02 · Set up access** — Avoid implying a camera grant is required. Explain traffic, blocking and App Lock separately at point of use. A first phone check must work without optional access.
- [x] **45 · Language / appearance** — Keep efficient inline controls. Retain separate views only for meaningful previews or additional choices. Show busy, error and retry near the affected setting. Guard repeated taps and preserve locale navigation.
- [x] **46 · Permissions and capabilities** — Group access setup by task. Label the destination and open the owning camera, app access, Network or App Lock control. Never imply access is granted.
- [x] **47 · History / detail / empty state** — Distinguish history off, empty, loading and failure. Show host, outcome and time first. Explain retention once and make deletion discoverable.
- [x] **48 · Data controls / confirmation** — Default to off on unreadable consent. Distinguish Clear link history and Delete phone check data. Name what remains, support cancellation and retry, and keep Arabic confirmations scrollable.
- [x] **49 · Help / Privacy / full policy / About / replay** — Keep sharing, processing, retention and deeper explanations discoverable here. Preserve replay, About and full policy. Recheck consequential disclosures in context.

**Exit** — start with all optional access declined. Test failed reads and writes, retry, restart, cancelled deletion and independent deletion in both directions. Health deletion preserves link preference. No accidental opt-in or success navigation after failure.

<a id="checks"></a>
## Checks for each implementation increment

Use the same synthetic fixture and viewport for each comparison. Suggested host baselines are 360 × 800dp portrait at 1.0× text, 320 × 640dp at 1.6× and 800 × 360dp landscape. Exercise critical consent, results and deletion at 2.0× too. These are test inputs, not device measurements. For narrow Home, record which decision-gap labels fit before scrolling. For pinned actions, scroll to the final disclosure line and verify the entire line clears the footer and keyboard.

1. **Behavior.** Add focused regression tests for changed paths, errors and cancellation. Exercise disabled states, semantics, disclosure expansion and duplicate taps. Test integrated app resources, not just isolated modules. Preserve module guardrails, privacy defaults and production boundaries.
2. **Layout.** Render Arabic and English in light and dark at reference phone width. Include narrow, landscape and large text for the affected journey. Check real color pairs at 4.5:1 for text, target sizes, clipping, RTL, focus, scroll, keyboard and fixed actions. Test the QR warning and long Arabic deletion at enlarged text. A reachable button must never obscure essential copy.
3. **Interaction.** Check TalkBack labels, roles, state and order, reduced motion, Back and return focus, rotation and recreation as applicable. Record which were tested on host versus device. No handoff with a known misleading claim or an inaccessible primary path.
4. **Build.** Run debug assembly, affected JVM and Compose tests, lint and ktlint. Use repository low-memory tooling when needed. Record commands, failures, reruns, warnings and blocked checks. Compare fresh native captures to the accepted preview using identical data. Update the learning guide and relevant documentation.
5. **Review.** For every item record ID, fixture, expected outcome, observed outcome, test or capture, host status, handset status and next action. Mark retained designs with rationale. If a shared component changes, rerun previous consumers. Revert the affected presentation slice if it loses privacy, a tool, scoped evidence or recovery.

<a id="a10"></a>
## 4A.10 · Review the whole application

- [x] Reconcile all 49 page items, ten Home cases, five entry questions and eight visual craft topics with the assessment. Check route reachability from a clean start and a saved state. Resolve inconsistent words, buttons and headers across modules.
- [x] Run the full debug build, all host suites, lint and style checks. Replay the [graduation regression cases](README.md#regression-cases-to-make-executable) and inspect the final merged resources. Compare the earlier failed-save, stale progress, unknown checks, buried results, Device label and narrow disclosure examples side by side.
- [x] Produce one updated no-install gallery from the implemented Android captures. Identify sample data and untested hardware states. Keep the concept separate. Link tests and remaining limitations in the Stage 4A learning guide.
- [x] Reassess status visibility, everyday language, control, consistency, error prevention, recognition, efficiency, simplicity, recovery and help against the same examples. Record evidence for improvement and unresolved weaknesses. Do not optimize for a numerical rating.
- [x] Rehearse these prompts internally and prepare them for the [participant study](../testing/navigation-action-center-study.md). Record real observations only. Internal walkthroughs cannot establish participant success.

| Prompt | Evidence of understanding |
|---|---|
| What happened, what is uncertain and what would you tap? | Identifies the actual finding, remaining limitation and next step without opening technical details. |
| Which check was saved and when? | Distinguishes failure or progress from the dated previous result. |
| Show every result and return to the original finding. | Finds All results directly, distinguishes previous concern from optional review, returns to the right filter. |
| Which app is blocked now and what would Undo do? | Distinguishes selection, VPN status and unsaved edits. |
| When would this message link leave the phone? | Identifies the separate URL submission and recipients before proceeding. |
| Repeat the tasks with a different language, theme, width or access method. | Same decisions remain reachable and understandable. Record actual limitations by configuration. |

**Exit and stop.** Record implemented, host-verified, device-verified and outstanding items separately. Any verified false reassurance, privacy leak, unreachable task or hidden consent blocks acceptance. Carry pending hardware checks forward explicitly. No full validation claim without applicable device evidence. Stage 5 remains a separate owner decision for candidate freeze, release shrinking, installation checks, participant evidence and rehearsals.

## Plan review record

Planning coverage is distinct from completion. The audit’s six highest-priority problems have explicit regression owners.

| Problem | Owner | Required proof |
|---|---|---|
| Failed save or refresh looks like an earlier success | 4A.4 | Running and failed-save tests with and without a baseline |
| Positive styling obscures missing evidence | 4A.4, 4A.5 | Mixed coverage and no-decision examples |
| Urgent issue hidden by report text | 4A.2–4 | Matched first-screen comparison and lead ordering |
| All results buried behind inconsistent labels | 4A.1, 4A.4–5 | One tap, matching title and restored Back |
| Device action receives the guide sentence | 4A.4, 4A.6 | Both merged locales and native captures |
| Long text displaces actions or conceals disclosure | 4A.2–3, 4A.8–9 | Narrow Home, QR and Arabic deletion captures plus scroll tests |

The [Home evidence log](../engineering/phase-9-graduation-stage-4a.md) covers the initial native increment. The [integrated evidence](../engineering/phase-9-graduation-stage-4a.md#final-review) covers the remaining workspaces. Checked boxes refer to implementation and internal review. Hardware and participant acceptance remain open. The assessment is the source for the numbered page labels. The existing decision contract takes precedence over illustrative copy and layout suggestions.

### Stage 4A refinement · 16 December 2026

The [49-task review](../audits/2026-12-16-stage-4a-refinement.md) and [verification record](../engineering/phase-9-graduation-stage-4a.md#refinement-review--16-december-2026) cover the design and output refinements within 4A. Device and participant checks remain open.
