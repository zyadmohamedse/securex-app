# Phase 9 Device redesign

The approved visual reference is the v4 Device preview in
`output/device-tab-preview-v4/`. The Device root uses a scoped basic-check
result, direct App Lock and permissions actions, and an Additional Protection
route. The Device and Network manual guides share the accordion and connected
numbered step rendering in `core:designsystem`. Android controls, text scaling
and system insets determine the final geometry.

- Device details explain the USB debugging observation, provide steps to turn
  it off after development, and link to Android Developer options. Returning
  from Settings does not update the saved result. Re-run the explicit scan to
  confirm a change.
- The App Lock entry displays readiness from the existing service and up to
  four Android-provided icons for explicitly selected apps while the service is
  connected. It opens the existing authenticated picker. The PIN, pattern and
  biometric controls sit above the app list. An authenticated method change
  confirms the replacement credential and preserves the app choices, biometric
  preference and recovery state in one encrypted update.
- Permission review uses the existing visible-app observations. Expanding an
  app row keeps it in the permission group and exposes the Android Settings
  action. Aggregate permission and special-access observations have an entry
  from Device. These observations retain their existing semantics.

## Proposed permission suggestions

ADR-0010 currently scopes inspection to observed grants, excludes notifications
for that workflow and keeps package identities transient. Add a separate ADR
amendment before implementing app-function rules, notifications or remembered
decisions. A first slice could run only after an explicit review, use a small,
versioned local catalogue of verified package identities and supported
capabilities, and abstain when app identity or purpose is unknown. Do not
classify by display name alone. A user-confirmed app purpose could support a
separate, clearly labeled manual review.

| Granted permission and verified purpose | Suggested treatment |
|---|---|
| Location on a simple notes app | Ask whether the user uses location-linked notes or reminders. Offer Settings to review. |
| Microphone or location on a verified flashlight-only app | Ask the user to review the grant and explain the mismatch. |
| Camera on a flashlight app | Abstain from a blanket warning. Camera access may be related to the torch implementation. |
| Camera, microphone or location on Facebook | Explain uses such as video and location features. Suggest reviewing an unused capability rather than declaring a mismatch from the brand. |

In **Device → App permissions → Permission suggestions**, name the observed
grant and reason, and offer **Review in Android** and **Keep for this review**.
Only a fresh read after a user change confirms revocation. A session-only
acknowledgment keeps the Android grant intact. If the owner chooses to remember
decisions, specify an opt-in, bounded local record with expiry and deletion, and
invalidate an acknowledgment when its app, grant or rule version changes.

With separate user opt-in, send one generic notification after a completed
explicit review when suggestions are available. The notification should link to
the in-app section, carry no app names or grants, and remain optional when the
Android notification permission is denied. No background inventory collection
is needed. Use no detection metric before evaluating false positives and
abstentions on verified examples.

## Remaining acceptance

The updated Debug APK built successfully. Host verification recorded 33 App Lock
tests, 18 Security Score tests, 11 focused permission-screen tests, and 11
App Lock repository tests, all passing. The permissions retry removed two
truncated generated Gradle result files left by a disk-space failure. Android
Lint reported zero errors across the five affected feature modules, with two
warnings in Wi-Fi Analyzer.

ADB found no connected device. Visual parity with the approved preview,
physical interaction and the current signed Release remain unverified.

Run the installed screen on a phone in Arabic and English, both themes,
large text, narrow and landscape layouts, and TalkBack. Exercise Developer
options return, service disconnected/revoked, PIN-to-pattern and pattern-to-PIN
replacement, interruption, relock and biometric fallback. Validate release
shrinking, signing, delivery and the Play Accessibility declaration separately.
