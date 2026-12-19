# Phase 9 design handset verification

8 December 2026. The debug build uses GitHub `main` at `ba5ab2f` and the owner's local design
edits for the shared root header, Home, first-run screens and SMS result copy. The edits were
integrated in an isolated checkout. Where the previous Kotlin formatting overlapped a design
change, the design change was applied and formatted again. Git status and content checks
verified all 34 original local edit paths and the original index.

## Verification on the Galaxy A16

The first debug APK installed as an update on Android 14 (API 34). The installed package hash
matched `a8ebb478502c91da0f6cdf1b958a3c6431fe90babb6c3e1db4cea3a2008794c1`.

- Fourteen instrumented app tests passed. They covered startup, installed permission scope,
  five-tab navigation and Settings recreation, APK chooser entry, QR re-entry, repeated shares,
  isolated migration/data controls, on-device URL results, and App Lock repository, rotation,
  pattern and synthetic timing checks.
- Ten debug fixture runs passed on the handset. Each rendered Home, Device, Network, Content,
  Settings, URL result, SMS result, QR permission, Welcome, and Set up access. The runs covered
  Arabic and English in both themes, with large text, narrow, and landscape cases.
- The external camera-permission test passed against the installed app. It denied the real
  Android prompt, opened Settings, granted permission, and checked recovery on resume. The
  original Camera grant and user permission flags were restored.
- A cold-link task exposed replay of a synthetic link after process death. The activity now
  discards external intake on saved-state or history restoration. The fixed debug APK installed
  and matched `2f4ae8df67bcef1639636c4047e576dab165da4736d24ee12cd04cea81956a2f`.
  A repeat on the phone verified that fresh synthetic URL and SMS shares opened, that both
  processes exited, and that their content stayed absent after relaunch.
- The owner scanned the physical test QR and reported the expected `example.com` destination
  and an unavailable online reputation check. The handset had no pilot transport provisioned.
  The on-device URL test passed. Lighting coverage for the owner's QR check was not reported.

The changed feature suites passed 21 host tests across Home, onboarding, and SMS. Seven app-shell
render tests and three share-intake tests passed. Eleven privacy regression tests and eight
dependency-origin regression tests also passed locally. App debug lint and the repository's
Kotlin style gate passed on the final combined checkout.

## Further acceptance

TalkBack spoken feedback, additional QR lighting conditions, and the Android biometric prompt
require user-observed handset evidence. Full VPN enforcement and reboot restoration require a
controlled connection and a confirmed restart window. The live quota check needs an enrolled pilot
account and its isolated backend fixture. The release and other OEM gates are listed in the
[Phase 9 release ledger](../release/phase-9-gates.md).

## App Lock activation follow-up

The owner saved a PIN and selected an app, then opened it without seeing a PIN prompt. The
phone reported that Android had not enabled the SecureX App Lock accessibility service. Selecting
an app saves the rule. Foreground interception starts once the owner enables the service in
Android Accessibility and the service connects.

The management screen now uses selection labels and counts in both languages and puts the Android
activation action above the list. A disabled grant takes precedence over a stale connection signal
in management and in the service guide. The screen regression verifies saved selections, the
inactive status, and the path to Android access. No test reads or changes the owner's PIN or
selected app list.

All nine App Lock screen tests, App Lock debug lint, and the repository Kotlin style check
passed. The updated debug APK was installed in place and matched
`a21096c7fd628958aaea8dc59069becdb0289cce2c88e148895438c3e7d3381c`. The app launched on the
Galaxy A16. The owner enabled the service in Android Accessibility and confirmed that the PIN
prompt appeared when opening the selected test app after leaving SecureX.

## PIN and pattern cooldown

The fifth incorrect credential starts a 30-second cooldown. The repository retains the absolute
deadline in the existing encrypted record and rejects credential submissions until it expires.
Each elapsed cooldown starts a fresh group of five attempts, including for records saved before
this change. A successful credential clears the current failure group.

The ViewModel rounds remaining time up to a whole second and refreshes it against the stored
deadline. The existing Arabic and English validation note displays the remaining time. PIN and
pattern controls are disabled until the countdown ends. Opening the lock screen during a cooldown
shows the remaining time from the same deadline.

The 36 focused host tests covered the failure count, reopened lockout, second-by-second state,
and disabled PIN and pattern controls. Four handset tests passed on the Galaxy A16, including
both credentials before and after expiry in test-only storage. The installed APK matched
`fb23d7bebd975b17a13befc28fcda1b6d4d37dbe556ba8426d817ab07efbb4d6`.
Instrumentation interrupted the service binding. Reinstalling that same APK restored the
connection with the owner's Android permission still enabled.
