# Phase 9 — Pattern input and rejection feedback

23 October 2026. The owner accepted the app-selection redesign and confirmed fast actual unlock.
This repair addresses the remaining pattern smoothness and feedback; it does not change credentials,
the verifier, stored configuration, recovery policy, permissions or security verdicts.

## Changes

- Pattern tracking begins on pointer-down rather than waiting for drag slop. A rounded live line
  follows the finger, historical samples are processed, and ordered segment/target intersection
  catches crossed dots between samples. Domain midpoint/repeat rules still belong to `LockSecrets`.
- The grid has more drawing space. Physical touch is handled at the initial pointer pass; node
  click semantics retain native accessibility/keyboard behavior. Consumed pattern strokes do not
  become page scrolling. Cancellation clears the temporary trail without submitting.
- Empty, short, wrong and mismatched input has separate Arabic/English copy for PIN and pattern.
  Pattern screens never tell the owner to enter six PIN digits. Short attempts clear the entry so
  the next drawing starts cleanly. Errors use the shared coral review/error palette and an accessible
  polite live region, not color alone.
- Each rejection emits a transient event, including repeated identical wrong attempts and native
  `onAuthenticationFailed` biometric callbacks. The UI requests a brief platform rejection haptic
  and a 280ms, 8dp shake. Disabled system animations suppress the shake; haptics follow platform
  touch-feedback preferences. No VIBRATE permission, forced vibration or authentication delay.
- Android continues to own the biometric prompt and its animations. SecureX does not modify that
  system window, declare a cancelled prompt to be a wrong fingerprint, or alter biometric retries.
  Failed biometric callbacks do not grant access or call credential verification.

Only a nonsensitive consumed event number survives UI recreation, preventing repeated feedback
from ordinary recomposition. Pattern positions and entered credentials remain transient.

## Validation

The focused checks cover immediate-down selection, rapid crossed targets, release once, cancelled
gestures, wrong/empty method-specific text, repeated rejection events, accessible nodes and haptics
with motion disabled. A private debug fixture supports a synthetic physical-phone gesture test and
error captures without reading or entering the owner's actual pattern. Human smoothness/haptic
acceptance remains separate from automated callback assertions.

Results are recorded below. The first compilation caught a missing semantics import; it was fixed.
Interrupted/failed logs must not be presented as passing evidence.

Sources: [Compose gestures](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures),
[platform haptic feedback](https://developer.android.com/develop/ui/views/haptics/haptics-apis).


## 23 October device availability and verification boundary (historical)

The owner no longer has the phone. Installation stopped before any update with `no devices/emulators
found`; the new input/feedback APK has not been installed or tested on the owner's hardware. The
previous installed repair and its accepted fast unlocking/app-selection design remain separate
baseline evidence. No owner credentials, selections or device haptic settings were changed.

A gesture-cancellation regression caught the first implementation submitting an ACTION_CANCEL.
Tracking the initial event pass and rejecting externally consumed/cancelled events fixed it; the
complete host gate subsequently passed. A timed-motion test was then added to check actual offset
movement and interruption by new input, beyond a haptic-callback assertion. Its result is recorded
below after completion; earlier failed attempts remain in the evidence folder.


## Recorded host results

- Complete debug build, all unit/UI/architecture tests, Android lint and ktlint: **PASS**
  (`output/app-lock-feedback/final-host/Focused.json`).
- Supplemental timed-motion/UI suite plus ktlint: **PASS**
  (`output/app-lock-feedback/animation-verification-2/Focused.json`). The test pumps the first UI
  frame/effect before sampling motion; its first earlier sample was taken before effect startup.
  It verifies nonzero shake motion and stopping on retry without another haptic pulse.
- Current XML aggregate after the supplemental run: **309 tests, 83 suites, no failures/errors/skips**.
  This is host evidence, not a physical haptic/smoothness claim.
- The debug APK and AndroidTest APK build successfully, including the synthetic phone gesture test.
  Installation and physical testing remain pending because the owner no longer has the phone.
- Release/R8: **PASS** (`output/app-lock-feedback/final-release/Release.json`).
- Static privacy verification: **PASS** (`output/app-lock-feedback/release-privacy.txt`).
- Final corrected error-state render fixtures plus App Lock tests and ktlint: **PASS**
  (`output/app-lock-feedback/render-verification/Focused.json`).
- Earlier failed logs remain historical failures; they are not included as passing evidence.

Review: native gallery (`../../output/device-feedback-repair/index.html`).
Installable artifact: feedback debug APK (`../../output/device-feedback-repair/SecureX-lock-feedback-2026-10-23-debug.apk`).
At that checkpoint this APK was not installed. See the 24 October update below for the resumed tests.


## 24 October — resumed physical-device verification

The same Samsung SM-A155F / Android 14 reconnected authorized. Installed the completed debug APK
and test APK with `adb install -r`, without clearing data or reading owner credentials/selections.
Pulled only the installed package APK and verified SHA-256 matches the packaged repair:
`ccccebafd0c3ae2420889b5b9b70346dafe6d23c44920450e56c37f90fdad5de`.

- **PASS, 3 tests:** rapid pattern gesture reaches the method-specific rejection UI; actual activity
  resumes; forbidden INTERNET/SMS/location/broad-visibility permissions remain absent.
- **PASS, 1 test:** isolated production repository PIN/pattern/recovery path. Synthetic PIN verifier
  samples 12–15ms, pattern 13–22ms. These exclude UI interception/end-to-end unlock and are not
  measurements of the owner's actual secret.
- **PASS, 4 capture runs:** AR/EN light/dark, normal pattern and incorrect pattern/PIN states.
  Twelve synthetic device screenshots and bounds files are retained. Reviewed Arabic light pattern
  error and English dark PIN error visually: specific red error and clear input remain visible.
- Evidence: `output/app-lock-feedback/device-2026-10-24/`. Review gallery includes the new captures.
- **Still pending:** owner assessment of drawing smoothness, felt vibration, wrong fingerprint and
  immediate correct retry. Android owns the biometric prompt. No genuine fingerprints can be
  injected by an automated test; screenshot fixtures do not prove haptics or real authorization.

No production source changed during this resume, so prior host/build/lint/R8 results still apply to
this identical APK. The current request stays within the existing Phase 9 repair.


Owner follow-up, 24 October: pattern is now smooth and error messages are appropriate; reported
working much better. The new request concerns service status after updates, redundant Continue/hint
and biometric retry after cancelling. See [service/entry repair](phase-9-lock-service-entry.md).
This acceptance does not imply automatic physical sensor scanning after native prompt cancellation.
