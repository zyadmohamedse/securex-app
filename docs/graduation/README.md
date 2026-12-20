# SecureX graduation implementation plan

[Stage 4B](../engineering/phase-9-graduation-stage-4b.md) adds direct Home follow-ups and filtered entry into existing app inspection. Include these in the handset walkthrough before a candidate freeze.

14 December 2026 · Phase 9 consolidation · [Stage 1 evidence](../engineering/phase-9-graduation-stage-1.md)

**Make one improvement a person can verify.** In three minutes a viewer should see why a setting matters, watch the user change it, understand what SecureX confirmed, and see the limits of that confirmation.

[Decision rules and bilingual copy](decision-rules.md) · [Open the offline concept](preview.html) · [Source assessment](../audits/2026-12-14-product-assessment.md) · [Earlier experiments](../audits/2026-12-14-health-exercise.md)

This replaces the [Device-only plan](../engineering/phase-3-device-review-plan.md) as the work order. The two Device galleries remain exploratory. [Stage 2](../engineering/phase-9-graduation-stage-2.md) implements the shared v5 interpretation. Older records keep their original policy and time. [Stage 3](../engineering/phase-9-graduation-stage-3.md) adds explicit rechecks and saved comparisons. [Stage 4](../engineering/phase-9-graduation-stage-4.md) connects the five workspaces. The handset walkthrough remains open. Phase 10 and release readiness remain separate. Assume the URL and SMS detectors are integrated at their existing boundaries for planning. Model work, integration and evaluation are excluded. Existing disclosure, consent, offline and failure behavior remain product obligations.

## What to build and what to cut

Keep Home, Device, Network, Content and Settings. “Device” includes apps, so use “Device settings” and “App access” inside it. No new destination, permission, backend, service, database table or scoring system. Retain working search, filters, scan progress, protection controls, guides and history. Avoid a second redesign cycle before the first real journey works.

| Addition | Why it earns time | Boundary |
|---|---|---|
| Check again from a finding | Closes the gap between advice and proof | Existing full refresh, one target, no auto-scan |
| What changed with Next | Makes progress visible immediately | Inline previous and new observation, no new history store |
| Why couldn't we check? | Prevents false reassurance | Expand existing coverage reasons with a useful next step |
| Optional recovery shortcut | Helps restart a protection the user selected | Only if existing state proves interruption. Otherwise show status in its own workspace only |

Defer new checks, risk grades, continuous monitoring, gamification, extra network tests, new onboarding, bulk permission changes, a full illustration pack and Play submission. Cut the optional shortcut first. Then cut extra illustrations and the live secondary demo. Never cut truthful scope, evidence, error recovery, accessibility or privacy. No deadline was provided, so schedule by passing gates. Reserve the final two working days for rehearsal and fixes if available.

## Work order

Each stage is a reviewable increment inside Phase 9. Finish and validate one before the next. The owner can stop after any gate. Use separate commits for policy, consumers and visuals. Keep incomplete work off the demo build.

### 1 · Agree and test the rules first

- [x] Amend [ADR-0008](../adr/0008-health-coverage-and-storage.md) for policy v5 and coverage vocabulary, [0009](../adr/0009-passive-network-posture.md) for dated default-connection wording, [0010](../adr/0010-scoped-application-inspection.md) for informational aggregates and [0011](../adr/0011-security-navigation-and-action-center.md) for ordering, verification and return ownership. Record rationale, alternatives and rollback limits. The December 14 amendment supersedes the earlier aggregate rule for v5.
- [x] Review the proposed saved Device hierarchy against [design rules](../../new%20designs/DESIGN-RULES.md) and amend them before replacing the approved illustrated entry. Keep the first-use illustration, pinned Network scan and compact protection row. Keep existing root header, navigation and motion rules.
- [x] Port the [11 examples](../audits/2026-12-14-health-exercise.md) into normal domain tests using the real policies and shared fakes. Add the cases below. Put UI assertions in their owning modules. No copied production functions. Record which expectations fail on the baseline.
- [x] Check old database fixtures and schema exports, including Room 1→2, against the planned read interpretation. Review [October audit](../audits/2026-10-07-code-audit.md) and [repair review](../audits/2026-10-08-repair-review.md) before touching consent, normalization or persistence.

**Exit** — written policy decisions and reproducible tests specify the same lead, counts and proof conditions. No production policy switch yet.

### 2 · Implement one interpretation of a saved assessment

- [x] In core:domain change AppInspectionPolicy, bump RunSecurityHealthRefresh policy and keep old issues as defined in the decision rules. Validate normalized ID/outcome pairs. Keep CalculateSecurityHealth as the raw coverage breakdown.
- [x] Extend ProjectHealthActions and HealthPresentationCategory with scoped section lists, deterministic lead and Next. Return codes only. Preserve existing stored severity and check IDs. Add permutation, duplicate, missing-ID and mixed-version tests.
- [x] Test HealthTimelineChanges and RoomHealthRepository together. Verify first baseline, old grant → zero, missing → pass, rollback on write failure, concurrent refresh/delete, bounded events and unrelated consent. Preserve the existing serialization mechanism. No synthetic clearance.
- [x] Wire core:ui HealthStateController, HealthReviewProjection, HealthResultStatus, HealthCoverageStrip and NetworkCheckupProjection to shared output. Remove independent “OK” shortcuts. Compare old and new projections using the same fixtures before enabling all consumers together.

**Exit** — all supported versions load without rewriting. Same scope and snapshot produce identical lists regardless of entry point. A grant alone never creates an action.

### 3 · Ship one complete vertical journey

[Stage 3 host evidence and handset checklist](../engineering/phase-9-graduation-stage-3.md) · 15 December. The implementation is in place. Device validation remains open.

- [x] HomeAssessment, SecurityScoreScreen, DeviceAssessmentGallery, ActionCenterScreen, IssueDetailScreen, HealthTimelineScreen and NetworkHubScreen consume the same sections. Count after filtering. Preserve original observation time, latest scan time and explicit limits. Resolve links by stable code, never a list index.
- [x] In SecureXNavHost wire Home → finding → Android → return → Check again → evidence → Next or results. Preserve originating filter and scroll. Back unwinds to the opener. No feature-to-feature calls. If a setting cannot open, show a manual path and retain recheck.
- [x] Every health scan entry names Device, visible app aggregates and default connection before starting. NetworkPostureViewModel runs the shared save first. Optional network diagnostics remain separate, explicitly requested session work. Their failure cannot overwrite a saved check. Permission reload, content checks and opening a tab never refresh health.
- [x] Implement run-bound verification in the shared controller. Cover unchanged, confirmed, unknown, other issue changed, cancelled, save failed, double tap and lost context. Display the remaining unknown even on success. Show changed observations inline without a second screen of congratulations.
- [ ] Run the lock journey on a dedicated test phone early. Rehearse a benign development-setting review as fallback if device policy prevents a lock change. Do not weaken a personal device or expose unlock input.

**Exit** — a real saved change is visible across Home, Device, results and history. Returning without a scan never changes a finding. Record a short internal walkthrough before broader polish.

### 4 · Finish the five workspaces

[Stage 4 implementation and host evidence](../engineering/phase-9-graduation-stage-4.md) · 15 December. Checkmarks cover implementation and host checks. The exit gate still needs physical navigation, layout and TalkBack checks.

| Surface | First screen and routes | Required counterexample |
|---|---|---|
| Home | Last check and one action, coverage, Device and Network rows, quick Link / QR / Message. First use gives scope and Start | No saved check is distinct from no actions |
| Device | Saved result first, recheck, settings and app access, App Lock, changes. Manual tools work before scanning | Camera permission remains browseable without becoming a warning |
| Network | Scan at top, compact protection status, live facts separately labeled from saved result, Tools for diagnostics and traffic | A configured rule with stopped VPN is inactive. PERSONAL cannot produce an all-clear |
| Content | Link, QR, Message, APK. Results lead with subject, decision, reason and next step | Unsupported QR, unreadable APK and unavailable lookup cannot imply safety |
| Settings | Language, appearance, privacy/data deletion, access setup, help. Link to owning controls | Unreadable consent stays off. Health deletion preserves link choice and unrelated data |

- [x] Permissions retain app/group search, enabled-only filter, declaration details, explicit reload and partial-visibility explanation. App Lock separates selection, service readiness, authentication and actual challenge. Never expose protected names on Home.
- [x] Internet controls distinguish draft, starting, active, stopped, denied and failure. Disclose VPN conflict before consent. Allow stop and undo. Separate device rate, permission-dependent totals and foreground observations. Never call traffic volume suspicious.
- [x] Keep canonical host isolated LTR in direct, shared, QR and extracted-link results. Keep full input semantics and explicit external actions. A link in a message requires its own disclosed lookup. No automatic upload, navigation, extraction rewrite, invented sender authenticity or APK trust. Share enters Content and Back returns to the correct caller. Repeated share replaces transient input.
- [x] Mark optional diagnostics unavailable when prerequisites are absent. Keep Settings saves busy, retryable and guarded. Confirm destructive scope. Test corrupt reads, failed writes, cancellation, restart and independent deletion.
- [x] Use the existing design system. Warm header, physical-left logo, gold X, one primary gold action, quiet divided rows and contextual artwork. Use status text tokens and named icons. Reserve warning color for the actual concern. One tree across themes, 17/11dp radii, 64 × 32dp indicator and 48dp touch minimum. Focused pages have localized Back and scrollable content. No decorative security score.

**Exit** — each tab answers a distinct question and returns correctly. All retained tools remain reachable. Every tappable element has a meaningful role, name and state.

#### Stage 4A · Phone design and usability

[Detailed phased checklist](stage-4a.md) · [Stage 4 design assessment](../audits/2026-12-15-stage-4-design-assessment.md)

**Stage 4 extension.** The [task map and bilingual component specifications](../../new%20designs/stage-4a/README.md) underpin the [approved revised B2 artwork](../../new%20designs/stage-4a/art-direction/README.md). [4A.4](../engineering/phase-9-graduation-stage-4a.md) covers shared controls and Home. [4A.5](../engineering/phase-9-graduation-stage-4a.md#results) covers results and rechecks. [4A.6](../engineering/phase-9-graduation-stage-4a.md#device) covers Device, access and App Lock. [4A.7–10](../engineering/phase-9-graduation-stage-4a.md#final-review) cover Network, Content, first use, Settings and integrated host review. Offline Android gallery (`output/graduation-stage-4a/final/SecureX-4A.html`). Hardware and participant evidence remain open. Stage 5 remains paused.

**Exit** — complete the Stage 4A evidence review, record outstanding device checks and stop before Stage 5.

### 5 · Freeze and validate one candidate

- [ ] Run the repository debug build, JVM suites, lint, ktlint, release shrinking and privacy checks per [CI](../../.github/workflows/android.yml). Use [verification script](../../tools/verify.ps1) and low-memory settings if necessary. Record commit, APK hash, tools, failures and reruns. Test a previous installation and clean install.
- [ ] Add Compose interaction tests for lead, scope filter, proof, disabled controls, disclosure expansion, consent, deletion and retry. Check actual component contrast in both themes. ViewModel tests use MainDispatcherRule with lazy construction. Keep detector internals outside the suite.
- [ ] On identified Android hardware run AR/EN × light/dark, narrow, landscape, large text, TalkBack and reduced motion. Check RTL arrows, focus after return, rotation mid-scan, background, process recreation, offline, denied/revoked permissions, camera, repeated share and service interruption. Record pass/fail/blocked per combination. Prior handset evidence does not certify this build.
- [ ] Follow the [study protocol](../testing/navigation-action-center-study.md). Give matched synthetic tasks without coaching. Record whether the participant correctly names the concern, missing evidence and next action together on first attempt. Also note false permission alarms, mistaken success on return and rule-versus-enforcement confusion. Counterbalance variants if comparing. Keep aggregate observations only. Any misleading claim blocks recording pending correction. Missing participant evidence stays disclosed.
- [ ] Update README, roadmap, affected ADRs and Phase 9 learning notes with actual behavior, test evidence and gaps. Freeze on one build. After a demo-path change rerun the affected matrix and both rehearsals.

**Exit** — no known false assurance, privacy leak, crash, blocked primary journey or unverified success claim. Unrehearsed optional features stay out of the recording.

## Regression cases to make executable

| Fixture or action | Required result |
|---|---|
| Never checked / failed initial read | Start only for absent data. Retry for read error |
| Six decisive outcomes pass, eight context observations | Zero actions, scoped result, 6 assessed and 8 informational |
| Add camera, declaration, positive enabled listener separately | Zero new actions. Only positive enabled access joins enabled list |
| Old grant warning then zero or unknown | Dated legacy evidence, no pass, no clearance or improvement |
| Lock off + open Wi-Fi + USB + camera | All 2, Device 1, Network 1. Lock leads All. USB review remains visible |
| USB + developer options, portal + unvalidated | Two named groups, four underlying outcomes, zero priority actions |
| Open → PERSONAL → WPA3 | Historical exposure and gap at second check. New connection observation at third, no same-router claim |
| Lock off → unavailable → enabled | Original time retained, then one confirmed observation and clearance |
| Android return / same value / unrelated change | Await recheck / unchanged / no credit for target |
| Failed write, cancel, double tap, delete during refresh | No false success, cancellation propagates, one run, serialized final state |
| Saved network reading plus live transport change | Separate times and sources. No new history |
| Saved firewall rule, inactive service, then undo | No claim of enforcement. Restored state verified separately |
| Content result, repeated share, process death | Health unchanged. No durable raw payload or unexpected replay |

## Recording card · about three minutes

| Time | Show | What the committee can verify |
|---|---|---|
| 0:00–0:40 | Start a full check on a prepared test handset | Scope, one concern and what remains unknown |
| 0:40–1:35 | Open lock settings, cut away for private entry, return and explicitly check again | Before and after with observation times, history and remaining scope |
| 1:35–2:10 | On an isolated test app demonstrate existing internet control, observed effect, undo and restored access | A saved rule alone proves nothing. Use rehearsed App Lock challenge instead if VPN conflicts |
| 2:10–2:45 | Share a synthetic message or QR link. Read the actual host and choose independent verification | This item's decision leaves health unchanged |
| 2:45–3:00 | Show opt-in and separate deletion scopes, return to confirmed change | Explain what stayed local and any disclosed lookup |

Record two complete runs on the same APK and phone. Log build, Android version, locale, theme, starting state, prerequisites, branch, duration, final state and blockers. Use a clean demo profile, hide notifications and secrets, reset demo controls between takes. If neither control works reliably, use permission inspection and explicitly call it an observation. If the primary proof fails, postpone that take. Never present the concept as live footage.

## Trying the concept

Open the HTML locally. Choose the desired recheck outcome, follow the gold screen-lock action, open the example Settings step, return and check again. Compare the saved time, limitation and result. Reset before trying another scenario. Each example starts from the same 10:30 observation and uses a fixed 10:35 follow-up. Explore Device → App permissions, Network → Internet controls, the Content samples and Settings → Data & privacy. The example service toggle affects this page only.

This is a representative walkthrough with synthetic copy and static illustrations. First use, scanning progress, actual OS prompts, deletion, authentication, diagnostics and the complete screen inventory are outside the walkthrough. Its browser fonts and spacing are illustrative. Use the Android design system and localized resources for implementation.

**Preview evidence** — local Chromium smoke checks covered 320, 390, 728 and 860 CSS pixel widths in both languages and themes. All 64 recheck paths preserved the previous state on return and produced the selected example outcome after verification. The tested routes had no horizontal page or phone overflow. All 21 local links in this plan and the decision rules resolved in the workspace. See the Stage 1 guide for Android host verification. No device result, usability result or rehearsal is claimed here.
