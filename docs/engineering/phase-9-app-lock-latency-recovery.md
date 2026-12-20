# Phase 9 — App Lock latency, selection and recovery follow-up

23 October 2026. This is a repair of the authorized App Lock extension, not a new roadmap phase.
See [ADR-0013](../adr/0013-app-lock-capability-proposal.md) and the
[follow-up plan](../audits/2026-10-23-app-lock-followup.md).

## What the owner confirmed

On Samsung SM-A155F / Android 14, fingerprint authentication now opens the protected app immediately.
PIN and pattern also submit automatically, but still took 3–4 seconds before this follow-up. The earlier
600,000-iteration PBKDF2 measurements explain that delay; it was not fixed by removing Continue alone.

## Credential change

New version 2 records use a random 32-byte salt and domain-separated HMAC-SHA256 with a separate,
non-exportable Android Keystore key. Verification remains off the main thread with constant-time
comparison, persisted five-attempt/30-second throttling, and target/session generation checks.
This does not derive an encryption key from the PIN. It is appropriate to the documented additional
UI gate and depends on Android's app/Keystore isolation. Hardware backing varies; root or code
execution inside SecureX can bypass a UI gate. No assertion of vault security or universal protection.

Old version 1 records retain their exact PBKDF2 verification. A correct legacy credential is checked
once, then an atomic version 2 write preserves the chosen apps and biometric preference before a
grant. Wrong credentials or failed migration writes do not migrate or grant access. The first legacy
PIN/pattern entry can therefore still take seconds; subsequent verification uses version 2. Biometric
login alone does not reveal the PIN and cannot perform that migration.

The whole configuration remains AES-GCM encrypted in no-backup storage. There is no plaintext PIN,
unkeyed fast PIN hash, new permission, network request or new third-party cryptographic dependency.

## Recovery and management

- Phone PIN/password confirmation has been removed from reset. An explicit native Class 3 biometric
  prompt without DEVICE_CREDENTIAL can reset on API 30+. Earlier devices use the independent code;
  the UI does not promise strong-biometric reset where its strength cannot be selected reliably.
- Authenticated management can generate a separate random 128-bit recovery code. Only its salted,
  device-bound verifier is stored. The code is displayed transiently, never put in saved state, logs or
  clipboard, and cleared from the displayed state on acknowledgment/background. Temporary UI strings
  are garbage-collected; this is not a claim that JVM strings can be deterministically wiped.
- Creating a new code invalidates the previous one. Existing users must enroll one after authenticating.
  Unknown/unreadable records do not get a fabricated recovery code. Recovery failures throttle separately.
- Reset deletes lock credentials and selected apps only after successful authentication and deletion;
  it does not erase health records or change URL-history consent. Protection requires setup again.
- Management has a compact status/count, integrated expanding search, consistent labeled app rows and
  grouped protection/recovery controls. Expired management authorization returns to authentication.
  App identities remain transient except the explicitly opted-in encrypted selected package choices.

An Android screen-lock owner can still clear app data, uninstall, disable the service or change enrolled
biometrics. This feature cannot guarantee protection against someone controlling those OS actions.

## Verification evidence and limits

The isolated Keystore primitive test passed on the connected phone: **11, 10, 11, 10, 9, 7, 10, 7ms**.
These are synthetic primitive timings, not end-to-end unlock latency. The test creates and removes only
its own key. A separate production-repository device test uses a temporary file and synthetic credentials;
it does not authenticate, reset or read the owner's actual configuration.

Host tests cover successful/failed legacy migration, preservation of choices, wrong-attempt throttling,
recovery replacement/reload, stale biometric reset, transient recovery display and search interaction.
One initial UI test selected both the search icon and field by the same accessible label; the selector
was narrowed to the button rather than changing the accessible field label.

The prior combined full gate failed because its Gradle daemon disappeared. It is retained as failed
evidence. Final build/unit/lint/style/release/privacy and device results are recorded below. Pending broader acceptance includes TalkBack, large text/narrow/landscape and OEM lifecycle
coverage; representative renders do not prove universal pixel parity or every device's performance.

Sources: [Android Keystore](https://developer.android.com/privacy-and-security/keystore),
[biometric authenticators](https://developer.android.com/identity/sign-in/biometric-auth).


## Recorded final host / phone results

- Complete debug build, all unit/UI/architecture tests, Android lint and ktlint: **PASS**.
  `output/app-lock-followup/final-host/Focused.json` records exit 0. XML totals: **300 tests,
  81 suites, 0 failures/errors/skips**. The earlier interrupted gate and search-selector failure
  remain historical failures, not passing evidence.
- Isolated production Android repository test on the phone: **PASS**. PIN samples
  **15/18/21/20/17/19ms**; pattern samples **20/22/20/19/23/17ms**. These include repository
  verification and runtime grant, not Activity rendering or owner-input latency. Recovery across
  repository reload and incorrect-code rejection also passed. The owner's real lock was untouched.
- Installed-app startup/manifest and five-tab/inline-privacy/recreation tests: **3 PASS**.
- App Lock management/reset/code fixtures: **4 PASS**, AR/EN × light/dark, on the physical phone.
  Only the three explicitly captured states per mode are current evidence. Fixtures use synthetic
  app labels and a visibly synthetic example code, not the owner's app choices or recovery secret.
- Debug APK installed successfully with `adb install -r`, preserving user data. USB authorization
  recovered after a later ADB-server restart. The installed APK SHA-256 matches the final tested build
  (`output/app-lock-followup/installed-apk.json`). Owner confirmation of actual post-migration unlock
  speed was requested; end-to-end acceptance remains pending until their reply.
- Release build including R8: **PASS** (`output/app-lock-followup/final-release/Release.json`).
  Static release privacy/permission/schema/backup/logging/R8 invariants: **PASS**
  (`output/device-feedback-repair/release-privacy.txt`). This is not runtime security certification.
- Native review (`../../output/device-feedback-repair/index.html`) packages 68 explicitly labeled host
  and phone fixture images plus the exact tested debug APK. Fixture code/examples are synthetic.


## Owner acceptance and later input refinement

The owner subsequently confirmed that PIN/pattern now open fast and accepted the app-selection
page. The remaining smoother pattern drawing, precise red errors and rejection motion/haptics are
tracked in [the input-feedback repair](phase-9-lock-input-feedback.md). Its APK is a newer build;
the owner has no phone available for its installation/physical acceptance yet.
