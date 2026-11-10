# Phase 9 — App Lock rotation continuity

Owner confirms service now works after replacement without toggling access. Reports rotating the
phone closes enforcement and returns away from the selected app; also reiterates physical sensor
listening after cancelling BiometricPrompt (distinct from tapping SecureX fingerprint control).

Root inspection: AppLockActivity.onStop calls backgrounded(), which revokes the session and clears
pendingPackage. On configuration recreation onCreate restores enforcing=true but sees no pending
target and deliberately leaves to Home. Retain no secret or identities in Bundle/SavedState.

Plan: Compose host handles orientation/screen-size changes directly; add safe fallback for actual
configuration recreation. Capture a transient target only if this is genuine configuration change,
not finishing, enforcing, and current repository pending equals this activity target. Revoke old
session/input first; request a fresh lock for that target (repository revalidates selected/config).
No carryover grants; stale async/biometric completions must still be rejected. Normal background,
process death, target switch and unreadable setup remain fail closed. Test lifecycle gating and
isolated production adapter cancellation/relock, then debug/unit/lint/release and device rotation.
Finish instrumentation with ordinary package replacement and verify own service binding, as prior
repair discovered Android marks it crashed after instrumentation. Do not toggle the owner grant.

BiometricPrompt authenticate ends when its native dialog is dismissed. No deprecated direct sensor
API, immediate re-prompt loop or hidden background listener is added. Clearly report this requested
interaction unavailable under current supported biometric flow.
