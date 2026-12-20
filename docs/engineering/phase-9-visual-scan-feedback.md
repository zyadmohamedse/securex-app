# Phase 9 — visual scan journey and plain-language dashboard

25 October 2026. Owner requested this after the functional audit checkpoint was completed and
packaged. [Plan and boundaries](../audits/2026-10-25-visual-scan-feedback.md).

The owner interpreted "6 of 13 assessed" as six successful checks. That exposed a comprehension
problem in the numerical presentation. It does not change the health policy: a reading completing,
a check being assessable and a passing result are different things.

## Presentation changes

* Shared health feedback leads with an icon and a plain state: observations need review, no findings
  within assessed checks, no assessment from the readings, or not checked yet. Partial assessment
  stays visible beside the conclusion; it never becomes an overall safe score.
* During real refresh work, three visual stages show Device, Connection and Apps in actual provider
  order. Active stages animate; completed readings receive a status badge. Informational/unknown
  readings show a limited state, warnings show review, and pending stages remain waiting. Saving is
  distinct from reading and from a successfully committed snapshot. No artificial scan delay,
  percentage, detector simulation or invented result was added.
* Coverage counts moved behind the labeled, inline "What was assessed?" control. Its explicit
  explanation distinguishes coverage from successful checks. Old open findings and save/read errors
  stay outside that fold. Observation time remains visible.
* Home prioritizes phone-state cards after the scan/result area, with on-demand content tools below.
  Cards use larger domain symbols, short state labels and a visible review-count badge. Zero coverage
  has its own pending treatment. Partial clear results stay informative rather than whole-phone
  green. Paired cards share their row height; narrow/large text stacks them and lets text grow.
* Network result/progress is shown before the connection diagram and facts. Device assessment and
  saved-overview feedback reuse the same result components. The legacy summary card also delegates
  its primary output to them rather than showing another numerical-first result.
* Link/message work indicators use the matching symbol and a real indeterminate progress ring.
  Existing canonical destination, local-rule limitation, verdict and safe next action remain visible.
  The approved freestanding scan hero, physical-left wordmark, palettes and shared theme geometry
  remain in use.

The stage renderer is a cohesive stateless presentation function even though its layout exceeds the
usual 60-line review prompt: it formats one fixed group of existing check IDs, consumes actual
progress and maps existing outcomes to visual states. It performs no reads, persistence, risk
classification or health-policy calculation. No production module edges changed.

## Verification and evidence boundaries

New Compose checks distinguish limited completed readings from passed checks and verify that the
plain result/partial scope is primary, with coverage available through an explicit control.
Existing tests continue to cover direct result actions, busy controls, saved assessment integration,
unknown/retained/pass transitions, failure, cancellation, privacy and storage. Native captures use
actual components with synthetic review, clear-partial, unassessed, running and save-failure states.
They include AR/EN light/dark and selected Arabic 160% text at 320dp width. Those are still frames,
not a live-camera, touch-performance or animation-smoothness measurement on the phone.

Final host, focused wording/render, release/R8 and static privacy gates passed. Execution records,
54 captures and APK hashes are in the visual review (`../../output/visual-scan-feedback/index.html`)
and `output/visual-scan-feedback/summary.json`. The debug candidate SHA-256 is
`544ed5b8747da1a1bb2d59b78819419871c1ff2fadaf9a6cd2b5a73f70d2a996`; it was not installed at
the 25 October host checkpoint. It was installed and its device checksum verified on 27 October;
see the [bounded device record](../testing/2026-10-27-device-acceptance.md).
The preceding functional checkpoint remains frozen in
`output/scan-usability-audit/captured/`; its 331 tests and APK are historical baseline evidence for
this follow-up, not an automatic pass for the changed UI.

Host verification and the final wording/render gate passed. Current reports contain 335 tests in
92 suites with zero failures/errors/skips, and zero lint errors. Nine lint warnings are retained in
the evidence: an API-31 accessibility attribute on the supported older min SDK, a legacy unused
navigation string, and plural-candidate heuristics around existing count/age copy and the new
two-count coverage explanation. This is not a claim of a warning-free or fully localization-reviewed
application. The new review headline uses AR/EN plural resources; the count explanation distinguishes
assessed from successful checks. All 54 native frames and the 20 frozen baseline hashes were checked.

Phone installation and the two targeted lock-host/repository tests passed on 27 October. Actual
selected-app biometric/rotation and interactive scan-to-dashboard acceptance await the owner;
real camera/OEM behavior/TalkBack and the complete configuration matrix remain pending.
No participant usability study, numerical usability/security rating or A/B winner
is claimed. Owner review is still needed to assess how the new presentation feels to use. Production
URL/SMS models remain unavailable; local rules do not establish detection accuracy or a clean verdict.
