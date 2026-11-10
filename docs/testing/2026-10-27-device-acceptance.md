# 27 October 2026 — installed-device acceptance

The owner reconnected the phone and authorized installing the new version and completing postponed
checks. Existing Phase 9 only. No application code, credentials, selected apps, accessibility grant,
health results or consent preferences were reset. The update used `adb install -r`.

## Installed artifact

Samsung SM-A155F (Galaxy A15), Android 14 / API 34. Installed the packaged visual-scan candidate,
`output/visual-scan-feedback/SecureX-visual-scans-2026-10-25-debug.apk`, with matching test APK.
The installed base APK checksum was read back and matches:
`544ed5b8747da1a1bb2d59b78819419871c1ff2fadaf9a6cd2b5a73f70d2a996`.

This is the combined candidate containing the earlier rotation/theme/scan repairs, rather than the
older rotation-only candidate referenced by the original checklist. Its prior host evidence remains
335 tests and release/static privacy gates; those tests were not all rerun on the phone.

## Executed checks

Only the two targeted postponed test classes were run; **2 passed, 0 failed**:

* `AppLockRotationDeviceTest`: the real private lock host reached landscape and portrait, retained
  the same activity and did not finish. This opens management authentication without selecting a
  personal app or entering an owner credential. It does not establish interception/biometric
  behavior for an actual selected app.
* `AppLockRepositoryDeviceTest`: the production adapter with a test-owned isolated file verified
  synthetic PIN/pattern, session handoff, stale biometric challenge rejection after re-lock,
  independent recovery-code reset and clearing of the test code buffer. Owner configuration was
  not used. Six verification samples each: PIN 13, 11, 20, 35, 22, 15 ms; pattern 15, 22, 15, 13,
  12, 14 ms. These are repository verification timings, not complete app-opening latency or an
  authentication benchmark across devices.

Instrumentation can leave the live accessibility service disconnected on this phone. The final
action was an ordinary replacement with the **same APK**, followed by launching SecureX. No more
instrumentation was run afterward. SecureX-only checks found **enabled=true, bound=true,
crashed=false**. The agent did not toggle the grant. Only booleans and own APK checksum were saved;
no raw accessibility dump, owner screen, notifications, app inventory or secret input was recorded.

Machine evidence: `output/device-acceptance-2026-10-27/summary.json`, `final-state.json` and
`rotation-repository-tests.txt`.

## Owner follow-up and remaining confirmation

The owner reports that the real locked-app rotation problem is fixed when turning the phone up/down
and left/right. Record this as owner-confirmed rotation acceptance, separately from the automated
private-host test. Do not infer that every wrong-entry/biometric rotation edge case was tested.

The owner again requests physical fingerprint-sensor recognition after dismissing the native prompt,
without tapping SecureX's retry icon. This behavior is **not implemented**. The current BiometricPrompt
session ends when its system dialog is dismissed; a new request is needed. This is not fixed by
changing the retry button callback. See the [feasibility note](../audits/2026-10-27-biometric-cancel-feasibility.md).

The owner was also asked to run a real phone assessment, switch to Network and return Home, checking
that stages and saved card states update. This real interactive scan-to-dashboard acceptance is
pending. Camera/QR, TalkBack and the full configuration matrix were not retested in this bounded
session. No model accuracy, active network attack detection or complete security certification is
claimed.
