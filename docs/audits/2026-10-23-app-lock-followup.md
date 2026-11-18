# Phase 9 — App Lock follow-up

The owner confirmed real fingerprint unlock succeeds immediately and PIN/pattern auto-submit,
but credential verification still takes 3–4 seconds. Management/search and reset need redesign.
The earlier combined release gate ended with a disappeared Gradle daemon, not a pass.

## Planned changes and assumptions

1. Measure a synthetic Android Keystore HMAC verifier on the connected phone, then replace repeated
   PBKDF2 verification with a device-bound version 2 credential. Retain version 1 reading and migrate
   atomically only after successful legacy authentication. Keep throttling and session cancellation.
2. Remove phone-credential reset entirely. Strong biometric reset uses a fresh target/generation
   challenge; an independently generated 128-bit recovery code is the alternative. Store only its
   verifier, display the code transiently, and require authenticated management to create/replace it.
   Existing installations must enroll recovery after authenticating; no invented recovery for old data.
3. Compact app selection with a search icon, selected count, consistent rows and grouped settings.
   Reset becomes a brief choice between biometrics and the recovery code, with explicit consequences.
4. Test migration, failure/cancellation, throttling, recovery replacement and stale biometric callbacks;
   build, lint, unit/device checks and release/privacy gate. Update learning/evidence honestly.

The lock is an additional UI gate, not encryption or protection against root, uninstall, data clearing
or someone modifying the app. Keystore hardware backing is device-dependent. No new permissions,
network access, detector or durable inventory is needed. Physical user authentication remains private.


## Implementation and measured status

The planned changes are implemented in the existing modules. The complete final debug/unit/lint/style
and architecture gate passed (300 tests, 81 suites, no failures/errors/skips). The production repository
phone test passed for PIN, pattern and recovery in an isolated synthetic configuration: PIN 15–21ms,
pattern 17–23ms. These do not include owner input or Activity transitions. Four bilingual/theme phone
fixture runs and three startup/navigation checks passed. The repaired APK was installed preserving data.

Management and recovery were split into stateless presentation files. The repository remains cohesive
around one mutex/atomic file and synchronized runtime grant state; its size reflects that shared
transaction boundary, not separate mutable stores. Keystore verification is isolated behind a small
internal adapter for host doubles. Existing tests exercise the legacy path rather than replacing it
with an assumed migration.

Release build/R8 and the static release privacy gate passed. Current end-to-end owner acceptance
after migration is pending. USB authorization recovered; the installed APK hash matches the final build. Broader accessibility/OEM/lifecycle
coverage is explicitly pending in the learning guide. No invented security rating or all-device claim.
