# Phase 9 — App Lock rotation continuity

24 October 2026. Owner accepted that the service reconnects after updating without toggling access.
The remaining report: rotating the phone closes the lock host, plus a repeated request to touch the
physical sensor after cancelling native authentication without pressing SecureX fingerprint retry.

## Root cause and repair

Rotation recreated AppLockActivity. Its old onStop revoked the repository session and cleared the
transient pending package. The replacement restored only the nonsensitive enforcing flag and saw
no pending package, so the deliberately fail-closed branch navigated Home. The underlying app did
not receive an authentication grant; nevertheless, this was a broken lock-screen experience.

The Compose host now handles orientation/screenSize/smallestScreenSize configuration changes and
reflows its existing scrollable content without destroying the activity. No portrait restriction.
For genuine configuration recreation, capture only a matching existing pending enforcement target
when changing configurations, not finishing, and in enforcement mode. Clear input/cancel jobs/revoke
authorization first, then request a fresh lock for that transient target. Repository checks readable
setup and current selected membership; it grants no access. Old biometric/challenge completions
remain invalid. No package identity or credentials go into Bundle/SavedState/preferences. Normal
backgrounding, finish, changed pending target and process death retain existing fail-closed behavior.

## Biometric request boundary

The owner means the physical sensor, not SecureX icon. BiometricPrompt ends scanning when its native
dialog is dismissed. Reopening it automatically after cancellation would block choosing PIN/pattern.
We did not add deprecated FingerprintManager, hidden/always-listening authentication or a prompt loop.
Physical touch after cancel is **not implemented** under the current supported native prompt path.
The existing explicit retry remains available. No new biometric behavior should be claimed here.

Sources: [BiometricPrompt lifetime](https://developer.android.com/reference/android/hardware/biometrics/BiometricPrompt),
[activity configuration lifecycle](https://developer.android.com/guide/components/activities/state-changes).

## Verification plan and limits

[Plan](../audits/2026-10-24-lock-rotation.md). Test the recreation gate's negative cases, old challenge
rejection after transient re-lock with an isolated production repository, and actual private lock
host portrait/landscape/portrait transitions. The real-host device test opens management authentication
without injecting an enforcement target, reading owner's secret or selecting personal apps; full
real enforcement/biometric rotation acceptance is therefore still a separate owner check.

Build/unit/lint/release gates and phone results will be recorded below after completion. End physical
instrumentation with ordinary package replacement and verify own accessibility binding, because
prior testing established Android marks this live service crashed after instrumentation teardown.
No accessibility grant or owner data is reset. This remains the existing Phase 9 repair, not a new phase.


## Recorded computer results

- Debug build, unit/UI/architecture tests, lint and style **PASS**
  (`output/app-lock-rotation/host/Focused.json`): 316 tests / 85 suites at this gate, no failures.
- Corrected synthetic biometric-test setup rebuilt with AndroidTest + ktlint **PASS**
  (`output/app-lock-rotation/test-apk/Focused.json`). It explicitly opts the isolated repository
  into biometrics before testing stale challenge rejection; owner's configuration is untouched.
- Release/R8 and static privacy invariants **PASS** (`release/Release.json`, `release-privacy.txt`).
- Candidate APK/test APK packaged under `output/app-lock-rotation/`; hashes/status in `status.json`.
- **Not installed / device tests not run:** phone disconnected and owner confirmed unavailable,
  explicitly postponing physical rotation acceptance. Previous service-entry APK remains installed.
- Owner authorized other existing-phase repairs while waiting; [shared theme contrast](phase-9-default-icon-contrast.md)
  tracks the next small batch. The combined candidate will include this rotation repair.

## 27 October installed-device follow-up

The newer combined visual-scan candidate was installed on the owner's Samsung A15 / Android 14.
Both targeted postponed tests passed: private real-host orientation continuity and isolated
production-repository PIN/pattern/recovery/stale-challenge checks. Final ordinary same-APK
replacement left SecureX enabled/bound and not crashed without toggling the grant. See the
[device record](../testing/2026-10-27-device-acceptance.md) for hashes and limits. Actual selected-app
enforcement rotation and physical biometric interaction still await owner confirmation.

Later owner feedback on 27 October confirms that turning the real phone no longer closes the lock
screen. Rotation acceptance is now owner-confirmed for that interaction; the full configuration
matrix is not implied. Physical sensor authentication after dismissing the native dialog remains a
separate unimplemented request; [current-path feasibility](../audits/2026-10-27-biometric-cancel-feasibility.md)
records why a BiometricPrompt callback change cannot supply it.

## 28 October compatibility research follow-up

Dialog-free fingerprint authentication existed through the legacy API; its deprecation alone
does not establish universal impossibility. Android 14 AOSP can redirect legacy calls to a
system prompt for side/under-display sensors, so firmware and sensor routing matter as well.
The drafted manual probe did not compile against this project's SDK 37 and was moved outside
Gradle source sets into the research folder. No production authentication code was changed.
The phone was absent from ADB, so no new physical result or installation is claimed.
See the [feasibility record](../audits/2026-10-27-biometric-cancel-feasibility.md) for evidence,
the build limitation and the remaining isolated-harness/device experiment.
