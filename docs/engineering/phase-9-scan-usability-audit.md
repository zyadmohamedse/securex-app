# Phase 9 — scans, results and dashboard feedback

Started 24 October, continued 25 October 2026. Existing Phase 9 repair, requested by the owner.
[Audit plan](../audits/2026-10-24-scan-usability-audit.md). Physical verification remains postponed
because the owner's phone is unavailable. No next roadmap phase, new permission or ML work began.

## What a scan does today

| Entry | Actual operation | What the result can establish | Saved/Home behavior |
|---|---|---|---|
| Home / Device refresh | Existing Android protection, scoped app and passive default-network providers | Coverage and coded observations, with unknown/error kept separate from passing | One explicit refresh commits one bounded health snapshot; Home observes that repository |
| Network refresh | Same complete health refresh, including default-network Android flags | Reported Wi-Fi security type when exposed, connectivity/portal flags; VPN and system private DNS are informational | Network and Home show the same saved assessment and actual in-flight progress |
| Visible apps / app access | Bounded launcher-visible inspection, in foreground, labels and grants/declarations distinguished | Observed grants or declared/reported capabilities; absence does not establish disabled access or absence of abuse | Report stays transient for the process session; separate explicit **Update phone overview** runs the existing full assessment and saves coded aggregates |
| Link | Parse destination and apply local evidence rules; production model is unavailable | Suspicious evidence when present, otherwise uncertain; no reputation or page-content check | Canonical destination remains visible/LTR; optional host-only history still obeys existing opt-in; never changes device health |
| QR | Decode camera luminance, review decoded destination, explicitly analyze as a link | Decode is not a risk verdict; non-URL/permission/camera errors are distinct | No automatic navigation to a decoded site, no health contribution |
| Message | Local message evidence, bounded URL extraction and per-link analysis | Partial/local-rule summary, each destination and failed/omitted work; no model accuracy claim | No raw message persistence; content never contributes to phone health |

The network feature is a passive posture check, not an attack scanner. It sends no probes and does
not verify router identity, VPN-provider trust or every app's traffic. Android version and patch age
remain information without invented support cutoffs. Permission grants prompt review; they are not
proof of malware. These limits stay visible rather than being hidden to make results look decisive.

## Confirmed defects and repairs

* The Home app-access tile omitted APPLICATION_TRUST. Its presentation now combines the existing
  PRIVACY and APPLICATION_TRUST domains, including retained open findings. Stored domains and policy
  are unchanged. Zero assessed checks look unassessed; partial readings do not acquire a green
  whole-phone or network safety verdict.
* Busy/progress was screen-local although the refresh runner was shared. The runner now exposes
  transient progress and coalesces concurrent callers into one assessment/save. All health view
  models consume it. A joining caller can cancel without cancelling the owner; cancellation of
  the owner cancels joined work without a save. The latest attempt's failure also follows the user
  across tabs, so finishing on an older saved result is explained. Explicit deletion retains the
  existing mutex.
* Summary review counts could omit an older open issue when a newer read was unknown. Shared
  presentation now includes open retained findings. Home next-step guidance shows the finding's
  observation time and routes app findings to App Access. A previous network finding is not
  attributed to a newly connected network.
* A user could inspect apps and expect that transient list to update saved Home. ADR-0010 says
  inspection itself does not save health. A separate, explicitly scoped update action now runs
  the existing full assessment; ordinary app inspection still performs no health write. Android
  inspector reads are serialized to avoid competing session-report publishers.
* While reads run, their values are provisional. Save failure now says the last attempt was not
  saved and any displayed assessment is the previous saved one. Read and save errors are distinct.
  Coverage, retained review, observation time and retry stay visible.
* Link/message view models now check cancellation and request generation after analysis and before
  publishing. A late completion after editing, clearing or accepting another input cannot restore
  a stale result; link history is not invoked for an already cancelled analysis.

## Why this structure

The repository remains the single durable health truth. The new shared flow describes execution,
not a second mutable finding store. Provisional values never replace the saved snapshot until
repository.replace succeeds. A fresh PASS may resolve a finding; an unknown, timed-out or failed
read may not. Cross-tab navigation does not change these rules. Content verdicts stay independent.

All new copy is in AR/EN resources. Shared components/palette tokens keep theme geometry identical.
Native fixture wrappers accept state only in debug source sets; they do not run detectors or add
production module edges. The audit does not change verdict policy, storage schema, consent, inventory
retention, network permissions or background-monitoring capabilities.

## Regression evidence

Focused tests cover shared refresh/joiner cancellation/owner cancellation/save retry; Home projection
of trust findings and zero coverage; retained issue counts; noncooperative content completion after
edit/clear; actual Home/Network/App Access view models sharing one repository; ordinary inspection
versus explicit saved update; failed save preserving Home; unknown refresh retaining a finding and
fresh pass clearing it. Compose interactions cover busy CTA, visible retained/save-failure feedback
and direct app-access routing. Existing policy, storage, QR buffer, parser/extraction, permissions,
verdict, semantics and theme tests remain part of the full host gate.

Final stable-source host verification passed: 331 tests across 91 suites, zero failures/errors/skips;
debug and instrumentation builds, lint and ktlint passed. Release/R8 and the selected static privacy
invariants passed. Evidence package (`../../output/scan-usability-audit/index.html`) contains 20 native
AR/EN light/dark renders, final gate records and APK hashes. Captured baseline images are copied to
`captured/` so subsequent visual refinement cannot silently change this evidence.

Debug candidate SHA-256: `8f0ea4a3ff8ad6f6834ec09f158bb8c19f04ed7da44a5509cb6a37a8c8ca9b23`.
It was not installed. These are synthetic deterministic tests and native host renders, not real
phone scans or human usability research. The owner's numerical-coverage comprehension concern is
tracked in the [visual follow-up](../audits/2026-10-25-visual-scan-feedback.md); this functional
checkpoint is not a claim that the existing presentation is a usability winner.

## Remaining acceptance work

Real phone: runtime facts/OEM restrictions, QR camera and permission recovery, TalkBack, touch,
rotation/process death, narrow/landscape/large text throughout expanded flows, scan-to-Home after
changing a real setting, and repeated cross-tab refresh. App Lock rotation acceptance remains
postponed from the previous repair. Native BiometricPrompt cancellation still requires explicit
retry; always-listening hardware after cancellation has not been added.

Model accuracy and real-world threat detection remain unevaluated because production URL/SMS
models are unavailable. A participant comprehension study has not run; no numerical usability,
security, coverage-quality or A/B winner score is assigned. Host success cannot certify that every
device configuration or every scan detects every threat.
