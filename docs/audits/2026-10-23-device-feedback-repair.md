# Phase 9 — installed-app feedback repair, 23 October 2026

Source: eleven owner-supplied device screenshots and the consumer HTML revision icon-lock-7.
The previous collapsed/unassessed renders did not validate populated, expanded or platform authentication states.

## Plan and acceptance criteria
1. Shared layout: inset disclosure bodies on every edge, separate Back from titles, preserve locale reading order and fixed physical-left wordmark. Test expanded content and large text.
2. App Lock: trace PIN and biometric authorization through foreground events; complete PIN automatically, submit drag patterns on release, automatically offer enabled biometrics once per challenge, retain retry/manual fallback. Preserve 600,000-iteration PBKDF2, cancellation and target-generation checks. Prefer the supported service-specific settings destination and handle unavailable OEM destinations. No latency claim without phone measurement.
3. Results: compact real check facts and short Arabic/English names, remove duplicated observation/outcome copy, show busy state on the scan control and connection diagram. Retain missing coverage, observation time, unresolved findings and network scope. No invented staged checks, green safety verdicts or active probes.
4. Ownership: contextual security findings belong in Device/Network; Settings owns preferences, data and help. Update ADR-0011 before changing composition. Health repository remains the only source of findings.
5. Application inspection: reuse an explicitly refreshed in-memory session across Device and permission navigation; an app restart still requires refresh. Do not silently create a durable app inventory. Use an expandable search control and compact scope/limits.
6. Audit content results and expanded Settings/data controls; reduce repeated prose while keeping destination host, uncertainty, consent and deletion boundaries visible.
7. Verify changed behavior with focused regression tests, expanded/populated render fixtures, build/unit/lint/style/release/privacy gates. Device-only checks (biometrics, OEM settings, unlock latency, TalkBack) remain pending unless actually run.

## Assumptions / boundaries
This is repair within Phase 9, not a new detection phase. Passive Android observations cannot establish router trust, interception absence or every-app VPN protection. Unavailable URL/SMS detectors stay uncertain. Security findings must not resolve merely on returning from Settings. Selected App Lock packages remain the existing encrypted ADR-0013 exception; general app inventories are not persisted.

## Confirmed source findings
- Disclosure bodies had bottom/horizontal padding but no top inset.
- Back/title row had no gap.
- Device and Network repeated coverage and long observation cards; generic action labels obscured purpose.
- App Lock PIN required a separate submit; PBKDF2 uses 600,000 iterations on IO. This is a plausible latency contributor, not a measured device attribution.
- Biometric completion clears the pending package; lifecycle and service foreground callbacks need coordinated regression coverage.
- Inspection state was owned by separate route ViewModels and lost across route recreation.

## Implementation status
Shared layout, compact check rows, real provider progress, contextual Device findings, transient inspector continuity and App Lock challenge/input repairs implemented. Final validation is in progress; no completed device biometric claim yet.

See `../engineering/phase-9-device-feedback-repair.md` for the per-feature functional audit, actual scope, Samsung settings restriction and pending acceptance matrix.
