# Phase 9 — lock service status and automatic entry repair

24 October 2026. Existing Phase 9 repair only. Owner accepted drawing smoothness and error messages
on the previous installed build, then reported service permission present but inactive status,
redundant authentication Continue/hint and fingerprint retry after cancelling Android prompt.

## What changed and why

`AccessibilityService.onInterrupt` interrupts accessibility feedback; it is not an unbind callback.
The old implementation cleared the ready flag there, with no later configuration emission required
to repair it. It could therefore stay falsely inactive until the owner toggled access. Keep session
revocation but preserve binding status. Unbind/destroy explicitly revoke readiness and cancel the
configuration observer. Repeated service connection cancels the old observer and registers the
screen-off receiver once. Readable completed setup still gates all foreground observations.

A failed activity launch is now a distinct transient warning, cleared only by a later successful
launch, rather than corrupting the service connection flag. Permission alone never proves a live
service. The activity reads only its own enabled-service membership on resume; management separates
access granted but disconnected from access missing. No accessibility enable/disable automation,
new receiver, capability, permissions, raw identifiers, inventories or durable state was added.

Authentication has no visible Continue button or long pattern hint. Drag release and sixth PIN
digit still submit as before. Setup/confirmation retain explicit Continue because that is a separate
credential-creation decision. Sequential accessible pattern nodes have a custom Confirm pattern
action; submitting at four nodes would incorrectly truncate longer valid patterns.

BiometricPrompt cancellation stops sensor authentication. There is no supported BiometricPrompt
mode that leaves the physical sensor scanning behind the PIN/pattern screen after cancellation.
Do not silently re-open the prompt on cancellation or introduce deprecated FingerprintManager.
The fingerprint icon/label remains one explicit retry control, enabled during partial credential
entry. A negative-button callback now clears the prompt session immediately, and stale callbacks
cannot cancel a later retry. Duplicate active requests are ignored. Success clears partial input;
existing target/session authorization and strong-biometric-only reset remain unchanged.

Sources: [AccessibilityService lifecycle](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService),
[BiometricPrompt authenticate/cancel](https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt).

## Evidence and remaining limits

Plan: [audit note](../audits/2026-10-24-lock-service-and-entry.md).
Host/build/lint/release and physical update results are recorded below.
A callback regression can establish the old sticky inactive bug. It does not establish that every
OEM enabled-but-unbound situation has the same cause or is programmatically recoverable. Test APK
replacement with the existing grant and distinguish actual Android binding from a retained grant.
Owner real fingerprint cancellation/retry acceptance is required; no synthetic fingerprint injection
or FLAG_SECURE bypass. No owner credentials, app selections or permissions are reset by this repair.


## Recorded checks (24 October)

- Host gate **PASS**: debug build + AndroidTest build, 315 tests in 84 suites, no failures/errors/skips,
  Android lint and ktlint (`output/app-lock-service-entry/host/Focused.json`).
- Callback regression reproduces the sticky readiness error and verifies real unbind still revokes
  it. Presentation tests cover permission granted/disconnected, no authentication Continue/hint,
  partial-entry fingerprint retry, and accessible sequential-node completion.
- On Samsung SM-A155F / Android 14, before replacement the existing grant and binding were true.
  `adb install -r` preserved both without toggling access (`device/before-update.json`,
  `device/after-update.json`). This validates this replacement, not every OEM/update scenario.
- **PASS, 7 device tests:** 3 gesture/startup/manifest checks plus 4 synthetic AR/EN light/dark
  capture runs (12 lock states). Test logs are in `output/app-lock-service-entry/device/`.

### Important instrumentation effect

After these instrumentation runs, Android reported this same service enabled but unbound and in
its crashed-service set. Four observations after ordinary app relaunch still had that state. The
initial replacement had kept the binding healthy. This correlates the blocked state with finishing
instrumentation on the owner's live installation; it is not proof of a new production exception.
No stack trace containing owner data was collected. Do not run instrumentation on the final owner
installation and leave it in that state. Finish with package replacement and check own binding,
without changing the accessibility grant. Use an isolated test installation/device for ongoing
instrumentation. Android exclusively controls service binding; SecureX cannot silently toggle its
own accessibility permission or promise recovery from every OEM crashed-service suppression.

The callback fix remains valid independently of this platform test effect. The new UI truthfully
separates enabled-but-unbound, missing permission and an activity launch failure.


## Final installed state

After the final same-APK replacement, own service flags were **enabled=true, bound=true,
crashed=false**, with the grant unchanged (`device/final-connection.json`). Installed APK hash matches
`1fd1104ef78af43eef3ea1ca0c18dc02644e6452dddaa7bdf99cfff1f5ac1779`.
No more instrumentation was run after restoring this final state.

Release/R8 **PASS** (`output/app-lock-service-entry/release/Release.json`); static privacy invariants
**PASS** (`output/app-lock-service-entry/release-privacy.txt`). These are scoped checks, not security
certification. The native fixture shows no authentication Continue/hint in both languages/themes.
The review contains 92 representative images, including 12 current phone lock-state fixtures.

Review gallery (`../../output/device-feedback-repair/index.html`) ·
Installed debug artifact (`../../output/device-feedback-repair/SecureX-lock-service-entry-2026-10-24-debug.apk`).

Pending owner acceptance on current build: management status and interception without permission
toggle, removed authentication controls, native biometric cancellation followed by partial input
and explicit fingerprint-icon retry. Touching the hardware sensor alone after cancellation remains
unsupported by BiometricPrompt; no hidden listener was added or claimed.

Owner follow-up: service now works after update without toggling access. Reported rotation closing the lock host; [rotation repair](phase-9-lock-rotation.md) tracks the next bounded correction. Native physical-sensor-after-cancel remains distinct from explicit icon retry.
