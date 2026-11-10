# Phase 9 follow-up — visual scan feedback

Owner request, 25 October 2026: complete the current functional audit first, then make scan progress,
results and Home domain cards understandable and appealing to a nontechnical user. The owner read
"6 of 13 assessed" as "6 successful checks". This is a concrete comprehension failure, not evidence
of a participant-study score or a reason to change risk policy.

## Planned presentation changes

1. Replace the number-first strip with a shared visual journey for actual device/network/app reads.
   Icons show pending, reading, completed/partial/review/unavailable based on real progress, then
   saving. A completed read is not necessarily a passed security check. No staged timers or fake
   scan percentages. Keep counts secondary and explicitly describe reads/coverage.
2. Make the result lead with a clear icon and plain-language state: needs review, no findings in
   the assessed scope, or not assessed. Keep incomplete coverage and earlier findings visible;
   do not collapse them into an overall safe score. Retained review counts are not a partition of
   the latest checks.
3. Redesign Home's four domain cards around the domain icon, a short state and a recognizable visual
   status badge. Counts mean review observations, not apps, successful scans or an invented score.
   Keep the action discoverable and text concise. App privacy still aggregates existing domains;
   content remains a separate on-demand tool.
4. Reuse the shared result presentation in Device, Network and saved-overview feedback. URL/message
   tools keep canonical destination, conclusion, next action and explicit local-rule limits.
   Short work states must reflect actual running work; no simulation of model inference.
5. Validate AR/EN, both themes, meaningful accessible state, real component interactions and selected
   narrow/large-text result states on the host. Build/test/lint/release/privacy after implementation.

## Assumptions and boundaries

Continue Phase 9 only. Existing reference geometry/wordmark/palette/font rules apply unless this
owner-requested component refinement replaces a presentation detail. No stored-domain, verdict,
provider, consent, permission, network probe, model or architecture change. Native tests/renders do
not replace phone camera/OEM/TalkBack/rotation testing or a human usability study. Those remain
pending with the phone unavailable. Follow the existing single-source health repository and explicit
refresh rules; user-friendly graphics must not turn unknown results into passing checks.

Implementation started after the functional audit's host/release/privacy evidence was packaged.
Final result: 335 passing host tests in 92 suites, zero failures/errors/skips; debug/instrumentation
builds, lint (zero errors, nine documented warnings), ktlint, release/R8 and static privacy checks
passed. Fifty-four native frames include AR/EN light/dark and selected Arabic 160%/320dp states.
The frozen baseline's 20 image hashes were preserved. See the learning guide and output package;
phone installation/acceptance and human comprehension checks remain pending.
