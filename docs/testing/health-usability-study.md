# Health coverage comprehension pilot — protocol, not results

Status: planned. No participants, detection accuracy, success rate or winner is claimed.

## Question and comparison

Can people distinguish an observed fact, a review finding and a missing check, and choose a safe next
action? Compare the implemented coverage-first presentation (A) with a paper prototype (B) grouping
the same checks under domain headings. Both must display identical outcomes, timestamps, limitations
and actions. Do not add a numeric grade, change a security decision, hide warnings or imply protection.
The B prototype is a study artifact, not a production feature flag or simulated detector.

## Tasks and assignment

Use matched synthetic device/network snapshots: secure lock absent; old patch date with no approved
threshold; developer options enabled; a denied Wi-Fi capability; VPN active without evidence about
the underlying Wi-Fi; an earlier finding retained after a failed refresh. No participant device facts,
URLs, messages, network names or private identifiers are collected.

Assign participants to AB/BA with shuffled balanced cards before starting. Half see A first, half B.
Rotate equivalent task sets to reduce learning effects. Use the same wording, facilitator instructions
and time allowance. Record language preference and accessibility needs only with participant consent.

## Predefined measure

Primary metric: proportion of tasks in which the participant correctly explains what was assessed,
what remains unknown and what the proposed action can accomplish (all three required). Predefine the
answer key from the synthetic snapshot before observing anyone. Secondary measures: time to locate
the action, number of unsupported safety claims, and confusion about timestamp/storage/deletion.
Do not reward faster choices that overlook a warning. Keep hand-written anonymous tallies locally;
no remote telemetry, raw participant content or INTERNET permission.

## Interpretation

Run a small exploratory pilot, report individual counts and limitations. Do not claim statistical
significance or a winner from a small convenience sample. Revise unclear copy, then define a larger
study and sample-size rationale before confirming a presentation improvement. ADR-0011 defers overall
scoring beyond the remaining plan; this study cannot calibrate or validate a numerical risk policy.
Use `navigation-action-center-study.md` for the added category/navigation and action workflows.

Check Arabic/English, light/dark, large text, RTL, narrow and landscape layouts plus TalkBack on a
real device first. JVM semantics tests are supporting evidence, not a substitute for those checks.
