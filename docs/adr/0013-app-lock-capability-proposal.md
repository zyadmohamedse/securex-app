# ADR-0013 — App Lock capability proposal

**12 December 2026 clarification.** The fifth failed PIN or pattern submission
immediately returns the throttled state. Persist a 30-second deadline and begin a
fresh five-attempt window when it expires. A reopened screen derives its remaining
seconds from the stored deadline. Disable credential input during the countdown.
Biometric callbacks and recovery codes keep their own policies.

21 October 2026. **Status: authorized for native implementation; device/release acceptance pending.** The owner explicitly selected “Implement the Android feature too” and delegated design and reset decisions. This section supersedes the proposed-only decision history below.

**23 October current amendment:** the [latency and recovery decision below](#23-october--owner-requested-credential-latency-and-recovery-amendment)
supersedes the original PBKDF2-only verification and phone-credential-reset bullets. Version 1 remains
readable for migration. See [current follow-up evidence](../engineering/phase-9-app-lock-latency-recovery.md).

## Native implementation decision and scoped exceptions

- New `feature:applock` presentation module has explicit allowed edges to core:model/domain/ui/designsystem only. Domain owns repository and pattern vocabulary; core:data owns local cryptographic/storage adapters. App wires platform prompts and service. No feature-to-feature edge or new external dependency.
- Private full-screen `AppLockActivity`, excluded from recents with FLAG_SECURE, is an ADR-0001 single-activity exception for foreground interception. No external intent filter or credential input is accepted. Normal app navigation remains in MainActivity.
- User-enabled Accessibility service observes foreground package names from window-state events only. No window-content retrieval, text reading, gestures, automation of settings or durable usage history. Its exported BIND_ACCESSIBILITY_SERVICE-protected binding is an explicit exception to the prior launcher-only exported-component rule; release gates assert that exact exception and permission.
- Event subscription stays OFF until completed setup is readable, even if someone enables the Android service first. Disable/unreadable setup unsubscribes again. Package names are not inspected by the callback before this gate.
- ADR-0010 exception: explicitly selected package identities (max 200) persist encrypted in the no-backup directory. Full inventories, labels, icons and foreground events remain transient. Exclude SecureX, Settings, System UI and the resolved launcher from choices. No QUERY_ALL_PACKAGES, usage polling, overlay or INTERNET permission.
- PIN is six digits; patterns have at least four distinct nodes with Android-style midpoint inclusion. Setup requires confirmation. Credential input is never saved with Activity/Compose state and is cleared on background. Pattern coordinates/keypad stay physically LTR in both locales, with accessible node taps as a drag alternative.
- PBKDF2-HMAC-SHA256 (600,000 iterations, random 32-byte salt, 256-bit verifier and constant-time comparison) runs on IO. The whole configuration is AES-GCM encrypted with an Android Keystore key and replaced atomically before publishing success. This is a platform-supported dependency-free choice, not a claim of FIPS certification or resistance to every low-entropy-PIN attack.
- Storage key is deliberately not authentication-bound: the service needs to read selected identities. Native biometric success gates app UI via trusted private callbacks; it is not an encrypted-vault key-unwrapping design. API 28+ optional native biometric prompt; API 26/27 use PIN/pattern. API 28 capability detection is limited and the prompt may report enrollment/hardware failure.
- Five wrong submissions persist a 30-second throttle. Management authorization expires after two minutes and is cleared on leaving management. Clock changes, root, process/service bypasses are outside guarantees. Reopening after leaving a selected app or screen-off requests authentication again. Pending requests are cleared on foreground changes so pressing Home does not suppress the next interception.
- Entering ordinary SecureX UI also ends the previous app grant; the private enforcement activity preserves its own pending target. Backgrounding cancels in-flight credential authentication, and a late biometric callback is ignored unless the activity is started. Restored enforcement mode is a nonsensitive saved boolean; a missing transient target returns Home. App labels/icons load off the UI thread per target, and labels are bounded/control-filtered before display.
- Recovery explicitly confirms the phone screen-lock credential with Android, then clears the SecureX credential and selected choices. Protection is inactive until setup is repeated. Anyone knowing the phone credential can reset this lock; there is no security question or master PIN. Unreadable storage is preserved until explicit successful recovery, never silently reset. Failed save/delete never publishes success.
- Cross-app interception is not OS encryption. Force-stop, uninstall, safe mode, revoked service, process death, notifications/recents and pre-interception frames remain limits. OEM/API lifecycle and battery behavior need physical-device tests. UI and documentation must not claim universal confidentiality or Play approval.

The owner's explicit native authorization covers these bounded architecture/privacy changes, not unrelated monitoring or later roadmap phases. [Implementation and acceptance evidence](../engineering/phase-9-app-lock-extension.md) separates source implementation from device/release acceptance.

Authentication grants use a synchronized session generation/target stamp. Ending a session invalidates in-flight credential work even if its atomic write has already completed; a stale completion cannot recreate a runtime grant or management authorization. Reopening incomplete setup returns to disclosure, while persisted setup requires authentication. Focused regression tests cover these transitions.

### Sources for the selected approach

- [AccessibilityService](https://developer.android.com/reference/android/accessibilityservice/AccessibilityService), [activity launch restrictions](https://developer.android.com/guide/components/activities/secure-bal), [native biometrics](https://developer.android.com/identity/sign-in/biometric-auth).
- [OWASP password storage](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html): salted slow hashing; PBKDF2-HMAC-SHA256 work factor. This implementation does not claim memory-hard hashing or a measured phone KDF budget.
- [Accessibility Play requirements](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en): disclosure/declaration/review remain release requirements.

## Earlier proposal (historical)

The remaining sections document the earlier proposed-only stage. Current implementation and scope are defined above; older future-tense statements are not current status.

## Context and proposed split

SecureX currently has no cross-app locking service or credential store. ADR-0010 excludes background app monitoring without a justified capability/privacy decision. A biometric prompt authenticates inside the calling app; it does not itself lock Facebook or another package.

Two distinct capabilities must be named accurately:

1. **Lock SecureX itself:** foreground authentication using AndroidX BiometricPrompt plus supported device credentials. Recommended first implementation slice because it needs no other-app observation. This does not satisfy the owner's entire cross-app-lock request by itself.
2. **Lock selected other apps:** separate feasibility prototype and threat model before production. Determine a lawful, Play-compatible event observation/interception route, required privileges, foreground/background behavior and OEM support. Accessibility, usage access and overlays are distinct capabilities, not an interchangeable permission checklist. No broad package visibility or service is silently added.

The visual proposal shows the desired second experience with a persistent **not active / proposed preview** disclosure. No credential input, real system prompt, persisted app selection or lock enforcement exists in the browser.

## Concrete UI proposal

- Device → App Lock, one workspace for method, optional biometrics, app selection and capability status. Sensitive setup needs distinct confirmation of the chosen credential in a real implementation, not just one entry.
- Six-digit PIN or pattern; optional supported biometric method with a defined fallback. Android owns the biometric prompt and modality; do not promise fingerprint on every device or imitate successful recognition.
- A clear selected-app lock view, reduced-motion artwork, private input and accessible controls. Pattern-only input needs an accessible alternative; no essential information conveyed solely by tracing or color.
- Authentication required before changing the credential, removing selected-app protection or disabling the feature. Read/write loading, retry and failure states are part of the native specification.
- Retry throttling and recovery must be explicit. The browser lockout is a fixture, not a real timer. No master PIN, secret reset shortcut or cloud recovery claim.

## Requirements before accepting cross-app enforcement

- Explain exactly what foreground app/access events are observed and why; request privileges only in context after affirmative disclosure. Retain no durable app-use history. Any persistence of selected identities requires an explicit ADR-0010 amendment, bounded local storage and deletion design.
- Document bypasses and exposure: force-stop, uninstall, safe mode, reboot, disabled service, recents snapshots, notifications, deep links, split screen, picture-in-picture and the interval before an interceptor appears. Third-party interception is not OS encryption, device-owner enforcement or a guarantee of app confidentiality.
- Do not attempt anti-uninstall, concealment, unsolicited automated permission changes or impersonation of another app's login. Respect Android background-activity restrictions and OS user controls.
- No raw PIN/pattern storage, logging or analytics. Security design must specify salted credential derivation, tested verification, Keystore use and limits, retry persistence, process-death behavior and biometric enrollment/key invalidation. Do not invent a crypto scheme inside a composable.
- Prove foreground/interception behavior and battery/lifecycle impact on supported APIs/OEMs using test apps before adding release promises. Review Play eligibility/disclosure; a declaration is not a guarantee of approval.
- Keep model/domain free of Android; UI is stateless. New feature/domain ports, module edges and storage contracts require explicit review. No ML or network dependency is needed for authentication.

## Decision still required

Choose whether to implement own-app authentication first while conducting a separate cross-app feasibility phase, or prioritize the cross-app feasibility phase before shipping either. The recommendation is the former; the cross-app feature stays visibly proposed until its enforcement route is proven and approved. The existing roadmap is not automatically extended or marked complete by this proposal.

## Platform evidence, checked 21 October 2026

- [Android biometric authentication](https://developer.android.com/identity/sign-in/biometric-auth): system BiometricPrompt, supported authenticator classes, device credentials and API compatibility.
- [Android activity security](https://developer.android.com/guide/components/activities/secure-bal): background launch restrictions constrain interception UI; no universal cross-app locking API is established by this document.
- [Google Play Accessibility API policy](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en): declaration/review and prominent disclosure/consent requirements for apps that are not accessibility tools.

These sources support the platform constraints. The proposed implementation order and threat model are engineering judgments, not Google endorsements.

## Device-feedback repair — 23 October 2026

Keep the credential KDF at 600,000 iterations. Auto-submit completed authentication PINs and drag patterns; setup confirmation remains explicit. Avoid encrypted file rewrites after a correct PIN when no retry counter needs clearing. This removes avoidable IO, not the deliberate KDF work; actual phone latency must be measured.

Native biometric completion is bound atomically to its expected pending package. Samsung SM-A155F / Android 14 has a preinstalled `com.samsung.android.biometrics.app.setting` prompt; its window transition must not be interpreted as the user switching to a protected third-party app. One narrow package visibility query verifies its system-app flag. Ignore that exact verified surface only while our biometric request is active; other foreground packages still invalidate authorization, and background/target changes cancel the native request. This grants no permission and reads no screen content. Test same-target re-lock, cancellation and target-switch rejection.

The AOSP accessibility details intent with `Intent.EXTRA_COMPONENT_NAME` is best effort, with the public accessibility list as fallback. It is not a universal public SDK guarantee. On the connected Samsung Android 14 device the intent resolves to system Settings, but actually launching it is denied by the signature-only OPEN_ACCESSIBILITY_DETAILS_SETTINGS permission. The public list fallback and explicit Installed apps → SecureX → On guidance are required on this device. Android still requires the owner's explicit permission grant; no automation of that grant.

## 23 October — owner-requested credential latency and recovery amendment

The owner physically confirmed immediate biometric unlock, working automatic PIN/pattern submission,
and a remaining 3–4 second credential delay. This amendment supersedes the slow-verifier and
phone-credential-reset decisions above, subject to the validation recorded in the follow-up audit.

Version 2 uses a random-salted, domain-separated HMAC-SHA256 verifier with a distinct non-exportable
Android Keystore key. It is a device-bound UI authentication gate, not password-derived encryption.
Hardware backing is not guaranteed; a compromised SecureX process/root can bypass this gate. The
existing encrypted atomic file, attempt throttling and transient generation/target grants remain.
Version 1 keeps its 600,000-iteration PBKDF2 verification for one successful authentication before an
atomic migration; invalid/cancelled/failed writes must never activate a new grant. Losing the Keystore
key fails closed; it does not fall back to an unkeyed low-entropy hash.

Reset accepts an explicitly requested strong biometric prompt, without DEVICE_CREDENTIAL, or a
separate generated 128-bit offline recovery code. Codes are shown transiently after authenticated
management, stored as salted verifiers only, and replaced on regeneration. Existing users must create
one after authentication; there is no retroactive code for unreadable/old records. Reset clears selected
apps and credentials, and protection stays inactive until setup is repeated. Phone PIN confirmation is
removed from reset. The owner of the Android screen-lock credential can still uninstall/clear data or
alter enrolled biometrics; SecureX does not promise resistance to those OS-level actions.

Sources: [Android Keystore](https://developer.android.com/privacy-and-security/keystore) and
[Android biometric authentication](https://developer.android.com/identity/sign-in/biometric-auth).
