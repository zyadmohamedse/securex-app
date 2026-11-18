# Next phone acceptance — existing Phase 9 repair

**27 October update:** owner reconnected the phone. The newer combined visual-scan APK was installed
with data preserved; both targeted test classes passed. Ordinary same-APK replacement restored own
service flags to enabled/bound, not crashed. [Device record](../testing/2026-10-27-device-acceptance.md).
Steps 1–4 below are the executed historical sequence, not a request to repeat instrumentation on
the final owner installation. Step 5 and real scan-to-dashboard acceptance await owner feedback.

Historical 24 October context: owner postponed physical verification because phone unavailable. Do not keep requesting
USB connection during computer work or claim current candidates installed. Current phone baseline
is the service-entry repair (owner confirmed no access toggle needed); rotation + theme candidate
is separate. See guides phase-9-lock-rotation.md and phase-9-default-icon-contrast.md for gates/hashes.

When owner says phone is available:

1. Verify authorized ADB; install the combined rotation/theme debug APK with -r, preserving data.
2. Install its matching packaged `output/shared-theme-polish/SecureX-rotation-theme-2026-10-24-androidTest.apk` (hash in summary.json). Run only AppLockRotationDeviceTest and
   AppLockRepositoryDeviceTest for this pending acceptance. These use real private UI host and
   isolated synthetic credentials respectively, not owner secrets/selected personal apps.
3. Record actual results without claiming these tests exercise personal-app interception or a
   physical biometric touch. Verify installed artifact hash; retrieve only synthetic captures if
   needed. Never bypass FLAG_SECURE, dump live screens, inventory or notifications.
4. Instrumentation previously leaves this service in Android's crashed-service set. Finish with
   ordinary same-APK replacement (no permission toggling), verify SecureX-only enabled/bound/crashed
   flags and leave it connected. Do not run instrumentation again on the final owner installation.
5. Ask owner to open a selected app privately, cancel prompt/use PIN or pattern as desired, and
   rotate landscape/portrait while locked and after a wrong entry. It must stay protected/reflow,
   require fresh valid authentication, and never close merely because of rotation. Owner confirms
   biometric behavior during rotation separately. Do not request or record secret input.

Physical sensor reading after dismissing native BiometricPrompt remains unimplemented. Be explicit:
this is not the same as an explicit SecureX fingerprint retry control. Do not introduce deprecated
sensor handling, repeated prompt loops or system-grant automation during this acceptance check.
