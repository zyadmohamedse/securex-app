# Physical fingerprint after cancelling the prompt — 27 October 2026

The owner confirms rotation is fixed, but reiterates the desired interaction: dismiss the automatic
system biometric prompt to enter PIN/pattern, then change their mind and touch the physical sensor
without tapping any SecureX control.

## Verified current behavior

AppLockActivity uses framework BiometricPrompt with strong biometrics on supported APIs. Its negative
button/error callback clears the transient prompt session. The platform itself terminates biometric
scanning when the dialog is dismissed. Leaving a local boolean active cannot keep hardware scanning,
and deleting the cancellation callback would not make the sensor continue authenticating.

Android's documented cancellation flow is alternate authentication and an explicit way to return to
biometrics. Starting a new BiometricPrompt request brings its system dialog back. Automatically
reopening it on cancellation would obstruct the owner's requested ability to enter PIN/pattern.

## Boundary and alternative requiring separate evaluation

The exact interaction is not available through the current BiometricPrompt flow. Do not describe it
as universally impossible across all legacy/vendor APIs: FingerprintManager is a separate deprecated
API, with authenticate deprecated at API 28. A custom foreground fingerprint path would be a different
authentication implementation needing explicit architectural review, device/API compatibility,
lifecycle/cancellation, target/challenge binding, biometric strength and negative-path validation.
Deprecation alone does not prove whether it works on this Samsung phone; no such compatibility test
was performed and no result is invented.

No legacy adapter, automatic prompt loop, background sensor listening, changed permission or new APK
was introduced for this follow-up. The installed artifact and its checksum remain the same. The
supported current interaction remains the explicit SecureX retry icon after cancelling the prompt.

Primary documentation rechecked 27 October 2026:

* [BiometricPrompt authenticate and cancellation](https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt)
* [FingerprintManager API 28 deprecation](https://developer.android.com/sdk/api_diff/28/changes/android.hardware.fingerprint.FingerprintManager)

## 28 October research and attempted compatibility probe

The owner cannot currently name an example app. Installing another app is not a prerequisite
for investigating the platform API, and no example app has been installed or inspected.

The official [Android biometric history](https://android-developers.googleblog.com/2019/10/one-biometric-api-over-all-android.html)
confirms that FingerprintManager originally provided authentication without UI. This supports
the feasibility of the interaction on some implementations, not compatibility on every phone.
The Android 14 r1 FingerprintService source, saved under
`output/research/biometric-2026-10-27/FingerprintService-android14-r1.java`, routes ordinary
legacy requests to authenticateWithPrompt for side and under-display sensor classifications.
Samsung firmware behavior and its actual sensor classification have not been established by
this AOSP source. There is no justified single Android-version cutoff for this interaction.

A manual-only synthetic foreground probe was drafted, with no unlock grants, owner repository
access, screenshots or biometric identities. Compilation failed: the project's installed
compile SDK 37 does not expose the imported android.hardware.fingerprint API. This is a
compile-time observation, not evidence that Android 14 on the owner's phone rejects it.
The unfinished probe source and resources are retained outside all Gradle source sets in
`output/research/biometric-2026-10-27/probe-source/`. They are not a runnable test artifact.
The failed build evidence remains in the adjacent `build/` directory.
After staging the draft outside source sets, `:app:assembleDebugAndroidTest` and `ktlintCheck`
passed (`restored-build/Focused.json`). This verifies the normal test build only; the legacy
probe did not compile or run, and no hardware compatibility result follows from that pass.

ADB reported no connected devices on 28 October. No instrumentation, permission change or APK
installation was performed in this follow-up. The last verified installed artifact remains
the 27 October record; current device/service state cannot be verified while disconnected.

Next physical experiment requires a separately prepared legacy-API-compatible test harness
and an authorized connected phone. Observe the native UI and an actual authentication callback;
neither a JUnit pass nor window-focus loss alone proves dialog-free compatibility. After any
instrumentation, restore the ordinary archived APK and verify the service without toggling
its accessibility grant. A production adapter still requires an explicit architecture and
security review, including challenge binding, strength, cancellation and recovery separation.
