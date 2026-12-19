# Device tab review and improvement plan

14 December 2026 · Gallery phase 3, iteration 2 · Proposed for review

**Recommended direction A, a status-led dashboard.** Keep the illustrated scan entry for first use. After a saved assessment, give that space to the most useful next action. Someone returning from Android Settings should be able to finish the task they started.

## Seven work stages inside Gallery Phase 3

This revision expands the original five stages. The numbering below is local to this iteration. Work through one approved stage at a time. All seven are planned. No change to the running app or measured usability improvement is claimed.

| Stage | Deliverable | Evidence needed to close it |
|---|---|---|
| 1 | Approved screen hierarchy, navigation map and bilingual reference boards | Every old entry has a destination and every state has a next action |
| 2 | Consistent findings, coverage, counts and timestamps | The same saved evidence produces matching scoped counts on every screen |
| 3 | Device landing, scan, saved results and review list | A person can find the priority issue and all remaining findings without rescanning |
| 4 | Finding detail, Android Settings return and verification | Each verifiable check has tested outcomes including unsuccessful verification |
| 5 | Device details, history, permissions, guidance and focused navigation | Existing capabilities are reachable and Back returns to the expected caller |
| 6 | App Lock management, settings and stage-specific Back behavior | Setup, enforcement, recovery and removal preserve authorization on device |
| 7 | Whole-journey validation and correction | Regression, accessibility, physical-device and comprehension evidence is recorded and blocking failures are retested |

Stages 2–4 cover the urgent assessment journey. Stage 5 completes the supporting screens. Stage 6 isolates the authentication-sensitive changes. Run relevant accessibility and regression checks during each stage, then repeat across the complete journey in stage 7.

## What the evidence supports

I compared the Android fixture captures with the gallery boards and traced the Kotlin routes, presentation logic and refresh policy at `72ba007`. This is a native design and source review. No live device session, participant study or new performance measurement took place. The supplied 5.8/10 is one reviewer’s judgment. There is no measured baseline or basis for declaring an 8.5/10 outcome.

| Finding | Evidence and consequence |
|---|---|
| The scan dominates even with an open finding | The first-use capture (`output/device-phase-3/native/en-light-device-root.png`) and finding capture (`output/device-phase-3/native/en-light-device-root-finding.png`) give the same large gold button to scanning. A dated status **does exist**. The compact USB row opens Device protection, adding a step. Findings and changes is fourth in the tools list. This follows the [9 December design rule](../../new%20designs/DESIGN-RULES.md). Changing the hierarchy requires revising that reference. |
| Different screens answer different questions | [DeviceAssessmentReading](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityScoreScreen.kt) checks the Device protection review count and three basic checks for its clear state. A separate permission caption covers Privacy and Application trust. “No action needed” can therefore appear while an app-related finding remains open. The [combined result](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceAssessmentGallery.kt) chooses one finding across all domains, including Network. |
| Filtered counts can disagree with the list | [ActionCenterScreen](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterScreen.kt) starts on All. Its headline counts every finding before filtering the rows and incomplete checks. With one Network finding and none for Device, selecting Device can leave a positive headline above an empty list. Fix this even if the visual redesign is deferred. |
| A scan can finish without establishing the outcome | Progress (`output/device-phase-3/native/ar-light-connection.png`) follows provider activity and has a saving state. Results (`output/device-phase-3/native/ar-light-result.png`) reverse the last two groups. Read status describes availability. A completed read can reveal a concern. A retained finding sits below the latest scan time without its own date on that screen. |
| The repair loop is incomplete | [Issue details](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/IssueDetailScreen.kt) already explain how to return and rescan for USB, provide a fallback and handle launch failure. Retry reloads saved data. There is no in-place action to run a new assessment and explain the outcome for that check. |
| Navigation varies by route | [The shell](../../app/src/main/kotlin/com/securex/ui/SecureXApp.kt) explicitly includes permission inspection and Additional protection in the root bar. [Top-level navigation](../../app/src/main/kotlin/com/securex/navigation/TopLevelDestination.kt) deliberately releases the previous tool session. [App Lock](../../app/src/main/kotlin/com/securex/applock/AppLockActivity.kt) has a general exit handler and a nested service guide can handle Back. A device walkthrough is needed before diagnosing individual Back failures. |
| Several requested controls already exist | The [phase guide](phase-3-gallery-device.md) records visible-app count, search, review filter, permission browsing and special access. [Lock management](../../feature/applock/src/main/kotlin/com/securex/feature/applock/LockManagement.kt) already offers search and All / Locked / Unlocked. Improve their placement. The guide capture (`output/consumer-fidelity/native/ar-light-device-safety-guide.png`) leads with a website example because Device opens shared awareness content. |

## Proposed experience

Keep Home, Device, Network, Content and Settings. Device owns device settings, Privacy and Application trust. A combined assessment still checks the default connection. Network owns its findings. Label the two scopes wherever both appear. Keep the assessment time separate from each finding’s last observation.

### Device root in reading order

1. **Recorded assessment.** Compact illustration, state, last saved time, highest-priority Device finding in plain language and a single primary action. Show incomplete coverage independently, including alongside a serious finding. Keep Scan again visible as a secondary action after a saved scan.
2. **Review.** Device settings and App access rows show their own finding and incomplete counts. Each opens the corresponding evidence. A separate connection row links to the recorded Network review with its time and scope. Keep All device findings reachable even when the primary action opens a single detail.
3. **Protection tools.** App permissions and App Lock keep their illustrated identities. Use a compact list that grows with translated labels. Show service or selection information only where the existing authorization boundary allows it. Selected apps alone cannot establish effective protection. Keep Changes history as a quieter dated link under Review.

**Example with synthetic data**

“ملاحظتان تحتاجان إلى مراجعة” / “2 device findings to review”

“قفل الشاشة غير مفعّل” / “Screen lock is off”

“آخر فحص ١٠:٣٠ · تعذّر إكمال فحص واحد” / “Last checked 10:30 · 1 check incomplete”

“مراجعة الملاحظتين” / “Review both findings” · “إعادة الفحص” / “Scan again”

Draft copy only. Use Arabic plural resources and locale-aware dates and numbers. Never display a timestamp alone when the date could be ambiguous.

### State and action rules

| Evidence | Lead and primary action |
|---|---|
| Loading or unreadable storage | Show loading or a recoverable read error with Retry. Never infer first use from a failed read. |
| No saved assessment | Keep the existing scope illustration and Start device scan. Tools remain available. |
| Running or saving | Display real stage or Saving and View progress. Guard repeat taps. Keep prior evidence visibly dated. |
| One open Device finding | Name it and show severity in words. Review opens its detail directly. |
| Several open Device findings | Show the scoped count and first priority. Review all opens the Device list in priority order. |
| Previously observed finding without fresh confirmation | Keep it open with its own date and “Couldn’t recheck”. Offer an explicit rescan. Avoid present-tense claims. |
| Incomplete coverage without open findings | Show the limitation and Review incomplete checks. Explain which checks can be retried and which Android cannot expose. |
| No Device findings, Network finding present | Name the Network concern and its time. Open Network review is primary. Keep Device coverage and details visible separately. |
| No findings in either scope | Say “No findings in the checks completed” with date and View details. |
| Older policy or missing checks | Identify the earlier assessment and missing coverage. Offer Scan again. Never infer a fixed expiry period. |
| Save failed | Show failure and retry the scan explicitly. Keep any previous record labeled with its original time. No success or resolution confirmation. |

Apply loading, failure and active-operation states first. Within saved evidence, prioritize open Device findings, then Network-only findings, then incomplete coverage, then the no-findings state. Keep a serious Network warning visible alongside Device findings. Retained evidence and older policy qualify the wording and dates in every state. Preserve severity and observation order within each scope. Use text and icons alongside color. A completed read alone never earns a green success mark.

### A complete journey

1. **Scan.** Keep the dial, reduced motion, actual progress and separate save step. Use Device settings → Current connection → Visible apps throughout. Back to Device should keep an active Device-owned scan accessible. Explain the behavior before leaving. Test what happens when its owner is removed by a tab switch.
2. **Saved result.** Show the combined count split by owner, incomplete coverage, saved time and leading finding. Give direct access to every finding through a counted list and provide Done to Device. With only Network findings, name Network in the action. For each group separate what was read from what needs review.
3. **Review.** Reuse the existing filtered list. Device entry selects Device, combined entry selects All and Network entry selects Network. Keep history a distinct chronological destination. Avoid another layer of tabs unless testing shows a benefit. Each row names severity, observation time and whether the latest assessment confirmed it.
4. **Detail.** Show evidence, why it matters, when it was observed, the supported Android destination and manual fallback. Keep guidance available for people who intentionally use a setting. Returning from Settings restores the detail and offers “Scan again to verify”. Explain that this runs the full assessment and updates saved results. Never trigger it on resume.
5. **Verify.** Associate the explicit operation with the originating check, even if its issue disappears from the new snapshot. Only a successful save with a fresh assessed PASS for that check permits “Change confirmed”. A fresh matching concern means “Still needs review”. Missing, unknown, unavailable, cancelled or failed work supplies no confirmation. Preserve the earlier observation where policy retains it. Cancellation propagates without an error verdict. A missing issue, deletion or unrelated refresh alone proves nothing.
6. **Continue.** Keep the outcome visible even after the issue row disappears. Offer Next finding from the refreshed scope or Done. Rebuild the list, root and result from the same saved evidence. For aggregate application observations and changing networks, describe only the new observation. Never claim a specific app or a previous connection was fixed.

## Design decisions to test

### How the dashboard handles the hybrid layout

The visual treatment borrows the illustrated summary from option C. The action hierarchy follows A. A permanent scan-first layout (B) fits first use. Two equally prominent actions after a scan would leave the original priority question unanswered.

| Situation | First visible content | Secondary action and fallback |
|---|---|---|
| First use | Scope, illustration and Start device scan | Keep tools and manual guidance accessible without a scan |
| Findings and coverage gaps together | Highest-priority finding, severity, scoped count, dated evidence, gap indicator and Review | Scan again is a quieter control in the same section. The gap indicator opens missing checks directly |
| Only Network has findings | Device scope and a clearly labeled Network finding with its observation time | Open Network review directly. Avoid a global reassurance banner |
| No findings and limited visibility | Name what was checked and what remains outside coverage | Offer details and any meaningful retry. Avoid suggesting every app was inspected |
| Narrow, landscape or enlarged text | Place text and primary action before decorative artwork | Reduce or omit decorative art first. Let text and controls grow and scroll. Keep warning and action together |

Use one primary button per state. Avoid repeating the leading finding as an identical card below it. Group rows summarize evidence and open details. The tools section starts tasks. Use the existing gold action style, status text tokens on compatible surfaces and icon plus text for severity. Reserve red for an existing serious severity. Use neutral wording for unavailable data. Keep active protection status separate from saved scan results. If the authorized service status is unavailable, offer Open App Lock without guessing a count or protection state.

### Assessment coverage checklist

| Original concern | Planned decision and test | Stage |
|---|---|---|
| Scan dominates, too many competing destinations | Compare the first viewport for first use and an existing finding. Review is the prominent action after a concern | 1, 3 |
| Dashboard scope and Network ownership | Test an app-only issue, Network-only issue and mixed results. Each count opens the matching list | 2, 3 |
| Seriousness, partial reads and old observations | Show severity, coverage and dates independently. Test a high-severity retained issue alongside fresh lower-severity evidence | 2, 3 |
| Scan motion, stage order and Back | Match group order on progress and results. Test Back during a read and while saving with motion disabled | 3 |
| Results bury other findings | Make all findings and incomplete checks reachable in one action each. Test zero, one and many | 3 |
| Fix journey ends in Settings | Restore the originating detail, offer explicit verification and handle next finding or Done | 4 |
| Device protection overlaps Additional protection | Put the evidence and available action together for each check. Retain manual help before first use | 5 |
| Findings versus changes | Separate the prioritized list from dated events. Test whether a user looking for an earlier change can find it without opening a current issue | 3, 5 |
| Permissions and special access are buried | Test app-first and permission-first lookup, partial visibility and a manual special-access handoff | 5 |
| Off-topic guide and excessive explanations | Put relevant advice at the decision point. Keep critical scope and privacy limitations visible and expand optional technical detail | 5 |
| Inconsistent navigation and session continuity | Exercise every caller, system Back, Up, tab change and recreation. Preserve only approved nonsensitive context | 1, 5, 6 |
| App Lock actions compete with app management | Put selection first, isolate settings and test cancelled authentication and every setup transition | 6 |
| Small type, visual consistency and accessibility | Inspect matched Arabic and English captures, both themes, large text and TalkBack. Review plain-language comprehension with participants | 1–7 |

## Delivery sequence

### 1 · Agree on the reference before coding

- Reproduce the filtered-count case, an apps-only finding, a retained USB observation and a failed save using synthetic fixtures. Capture the existing journey from Home as well as Device. Record taps and wrong turns separately from participant evidence.
- Draft revisions to [ADR-0011](../adr/0011-security-navigation-and-action-center.md) for scoped review entry, focused children, Back and removal of standalone guidance. Reconcile the latest Settings placement with historical Actions references. Update the December design rule only after approval. Keep the existing gallery as baseline.
- Prepare paired boards extending [01 and 03–09](../../new%20designs/app-journeys-2026-11-22/index.html) and the [Device supplement](../../new%20designs/app-journeys-2026-11-22/device-addendum/README.md). Start with first use, mixed findings plus gaps, Network only, and the return from Settings with each outcome. Include a narrow Arabic large-text version before approving geometry.
- Complete the board set with a single serious issue, no findings, incomplete-only, retained evidence, older policy, progress, saving, failed save, review, history, permission views and App Lock setup and management. Include loading, empty and retry states as variants. Mark fixture data clearly.
- Compare a status-led and an equal-weight hybrid sketch using the same illustration, copy, data and viewport. Ask what needs attention and what action to take first. Treat the recommendation as provisional until reviewed. Resolve the ADR and reference changes before implementation.
- **Exit** when every action has a named destination, scope and Back target, and the proposed references and navigation decisions are approved.

### 2 · P0 · Make the numbers agree

- Reuse [ProjectHealthActions](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) for deduplication, severity, recency, stable ordering and reconfirmation. Apply the category filter before counting. Keep missing coverage separate from findings and preserve existing limited-visibility semantics. Distinguish counts of checks from counts of apps.
- Map evidence to immutable UI state outside composables. Keep strings in resources. Use the existing [app navigation callbacks](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt) and Device-owned assessment model. Do not add feature dependencies, another findings store or a new scoring policy.
- **Exit** when headline, list and result totals reconcile on zero, one, many, mixed, retained, limited and older-policy fixtures. Include a Network-only case where Device shows zero and All shows one.

### 3 · P0 · Redesign the root, scan, results and review list

- Implement the state table and shared group ordering. Show waiting, checking, read, partial, unavailable and saving as distinct states. Use the available reason and action for partial coverage. Never offer retry as a solution to a permanent platform limit.
- Back from progress returns to Device with View progress while that owner is active. Reopening progress must attach to the existing operation. If the owner is lost, reload persisted evidence and check for actual active work before showing progress. Never restart on navigation. Done from a Device scan returns to Device without reopening progress.
- Provide the counted review action and a separate incomplete-checks action. Keep the leading issue directly actionable. Apply filters to titles, empty states, rows and incomplete counts together. Maintain original observation time for retained evidence.
- **Exit** when the first-use and saved-state priorities differ as designed, a single finding opens in one tap, every finding is reachable from results, and Back, retry and rapid taps never launch duplicate scans.

### 4 · P0 · Complete the finding and verification journey

- Wire the explicit full-refresh path from detail. Reuse [serialized refresh](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) and the existing deletion boundary. Handle duplicate taps and operation ownership across Home, Device and Network entry.
- Start with USB debugging and screen lock. Apply the pattern to other directly verifiable checks only after mapping each to a supported action and a meaningful confirmation. Keep manual advice clearly labeled.
- **Exit** when a single finding opens in one tap, every finding is reachable from results, returning from Settings alone changes nothing, and pass, repeated concern, unavailable evidence, cancellation and save failure all produce the correct outcome. Include rotation, competing refresh, deletion and process recreation.

### 5 · P1 · Consolidate details, history, permissions and navigation

- Move Additional protection instructions beside the matching Device checks. Keep system version and patch information factual. Preserve a manual route before first scan. Keep the shared guide reachable outside Device and route relevant help to permissions, Network and Content. Check old entry points before removing rows.
- Compare labeled Applications / Permissions / Special access controls with the current overview. Retain search, review filtering, app details, partial visibility and manual Settings routes. Allow stacked controls at large font sizes. Never equate a permission request with a grant, or a grant with misuse.
- Make focused children return to their caller. Retain only nonsensitive route and filter codes. Keep current session disposal on tab change unless an approved decision changes it. Test system Back, toolbar Back, locale changes and entry from Home.
- Use **Device security details** for screen lock, developer options, USB debugging, Android version, reported patch information and coverage. Each row gives the observed state, time, short explanation and a supported action or reason none is available. Opening update settings cannot establish update availability or OS support.
- Keep Changes history one tap from Review. Group stored events by assessment date and label their category. Explain the first-scan baseline, empty history and read failure separately. Describe changes between observations without inventing an exact change time. Keep a route back to the same review filter.
- Keep general learning in Home’s existing guide. Place link help with Content, Wi-Fi help with Network, permission explanations with app access, USB guidance with Device details and service limitations with App Lock setup. Preserve links to related help without duplicating the full guide. Coordinate any edits outside Device with the owning workspace before removing existing access.
- Show the visible-app count, search, review filter, permission icons with accessible names and a coverage explanation. Distinguish no search matches, no visible apps and unavailable reads. Treat missing special-access evidence as unknown. Keep manual checks clearly identified.
- Show the root bar on Device and focused Back on internal destinations once approved. Device → Review → Detail returns through the same filter. Home → Detail returns to Home. Combined result → Network evidence returns to the combined result. A deliberate switch to the Network root follows the standard tab rule. Test tab reselection, repeated shares and the large-text navigation alternative.
- **Exit** when every removed entry has a working replacement, permission tasks succeed from each entry mode, and system Back and toolbar Back agree for each caller without exposing sensitive session data.

### 6 · P1 · Separate App Lock management and settings

- Keep app selection, search, All / Locked / Unlocked and labeled switches on the authenticated management screen. Keep service problems visible above the list. Put unlock method, supported biometrics, service details, recovery and disable in Lock settings. Preserve the existing PIN, pattern and switch treatments.
- Specify Back for each [existing stage](../../feature/applock/src/main/kotlin/com/securex/feature/applock/AppLockViewModel.kt) before changing the activity. The proposed behavior is below. Preserve authorization and service behavior. Never restore credentials, selected app identities in navigation, or an authenticated session from saved UI state.

| Context | Back or cancellation behavior to verify |
|---|---|
| Disclosure and creation | Leave disclosure without enabling protection. From creation return to the preceding setup choice and clear unfinished input |
| Confirmation | Return to creation and clear both attempts. Never commit a partially confirmed method |
| Authentication and enforcement | Cancel management entry without opening protected settings. Preserve the existing enforcement exit path and its restrictions |
| Management, settings and service guide | Close the nested guide first, return from settings to management if still authorized, then leave management |
| Reset, recovery code and disable | Cancel pending actions without changing stored protection. Respect any already committed change and require fresh authorization when necessary |
| Unlocked or expired session | Follow the authorized completion path. Re-enter through authentication after expiry or recreation |

- Test rejected or cancelled biometrics, mismatch, lockout, failed storage, interrupted setup, unavailable service, duplicate taps and process death. Verify actual service state on return from Android Settings.
- **Exit** when every existing capability has a tested route, no sensitive state crosses recreation, and enforcement and recovery checks pass on a physical device.

### 7 · Required acceptance · Validate comprehension and visual quality

- Preserve the physical-left gold-X identity, shared theme geometry, status contrast, navigation indicator and current switches. Test Arabic and English in both themes, narrow and landscape layouts, large text, TalkBack, reduced motion, touch targets, disabled states and focus after return. Verify live progress announcements without announcing every animation frame.
- Extend the [study protocol](../testing/navigation-action-center-study.md) with matched, counterbalanced synthetic tasks. Before testing, define primary success as correctly identifying the priority concern, one limitation and the next action without assistance. Record false claims of resolution separately. Also observe first tap, time to find all findings, Back errors and App Lock settings discovery. Keep observations local and anonymous. A small pilot informs revisions and cannot establish a winner.
- Run focused ViewModel and Compose tests, debug assembly, the full project unit suite, Android lint and release shrinking after implementation. Record results, device/OEM limitations, participant gaps and unresolved issues in the [phase guide](phase-3-gallery-device.md). Update roadmap and documentation to match shipped behavior.

- Compare startup, tab switching and long application lists on the same physical device against the baseline. Review logs, saved state, manifest and storage for unintended collection. Check localized plural forms, actual rendered contrast pairs, physical-left gold X, shared navigation indicator geometry and touch targets. Test expanded explanations and disabled controls.
- **Exit** when each checklist item links to a result, critical misunderstandings and regressions have been corrected and retested, and remaining limitations are explicit. Missing device or participant evidence leaves acceptance pending. A numerical design target alone cannot close the stage.

**Scope boundary.** This plan stays in gallery phase 3. It proposes no new permissions, automatic scans, app inventory storage, raw telemetry, network measurements, ML, health grades or patch-age thresholds. Retain [health](../adr/0008-health-coverage-and-storage.md), [network](../adr/0009-passive-network-posture.md), [application inspection](../adr/0010-scoped-application-inspection.md) and [App Lock](../adr/0013-app-lock-capability-proposal.md) boundaries.
