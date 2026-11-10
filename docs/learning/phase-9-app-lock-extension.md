# App Lock extension and icon alignment


23 October: credential latency, management UI and reset were superseded by the [follow-up implementation](phase-9-app-lock-latency-recovery.md). Historical device-credential reset descriptions below no longer describe the current reset flow.

21 October 2026. Owner explicitly requested Android implementation, not just the HTML design, and delegated reset/design decisions. This is a bounded extension; it does not mark the next roadmap phase complete.

## What changed

`Device → App Lock` opens a private, full-screen activity. Setup has an explicit Accessibility/data disclosure, PIN/pattern choice, confirmation, app search and a bounded selection list. Twenty rows are shown initially, with an explicit Show more action. Optional supported biometrics use Android's native prompt. The actual lock view has no bottom navigation; Close/Back returns Home during enforcement.

PIN is six digits; a pattern uses four to nine distinct nodes. Drag and accessible node taps use the same midpoint policy. The keypad/pattern's physical positions do not mirror in Arabic. No entered credential is placed in saved state or persisted raw. Confirm mismatch, wrong input, throttling, background clearing, save failure, read failure, retry, disable and reset are explicit states.

The browser proposal now includes full-screen lock, confirmation, mismatch, management, device-credential recovery, reset completion, disable and successful authentication states. These remain synthetic browser fixtures, separate from the Android implementation. Current scope: **61 visual states, 244 locale/theme exports, 92 boards**.

The reported icon defects came from inline SVG line boxes inside nested icon wrappers. Shared rules now make SVGs block elements and center wrappers without per-screen offsets. Navigation indicators, Back, scan marks and QR controls have measured center checks across AR/EN and light/dark. Wi-Fi artwork had uneven internal vertical space; both the source SVG and corresponding Android vector were corrected.

## Architecture and security decisions

Read [ADR-0013](../adr/0013-app-lock-capability-proposal.md). Its accepted implementation scope explicitly amends ADR-0001/0010. The new feature module has only allowed feature edges, enforced in build logic. App owns Android service/activity/prompt wiring; domain owns the repository port and pattern rules; data owns storage/credential verification. No health/verdict engine, model binding, URL consent or shared preferences file was changed.

```mermaid
flowchart LR
    D[Device entry] --> A[Private AppLockActivity]
    A --> F[feature:applock Screen + ViewModel]
    F --> P[core:domain AppLockRepository]
    P --> R[core:data encrypted local adapter]
    S[User-enabled Accessibility service] --> P
    S --> A
    A --> B[Android biometric / device credential prompt]
```

The service observes foreground package names from window-state events. It cannot retrieve screen content, execute gestures or read messages. Event identities are discarded; only selected package identities, credential verifier and bounded lock configuration persist. The file is AES-GCM encrypted with a Keystore key in the no-backup directory. Writes are atomic; failed operations do not publish success. PBKDF2-HMAC-SHA256 uses a random salt and 600,000 iterations on IO, with constant-time verifier comparison. The storage key is not auth-bound because the service needs selected identities; this is not an encrypted vault.

Subscription remains OFF before readable, completed setup, and turns OFF after disable or a read failure. Enabling the system service before completing setup does not start package inspection. Both the in-app bilingual privacy policy and the unpublished public-policy draft now distinguish encrypted App Lock choices from URL/health records and explain the new permission/reset boundary.

Native biometric success is accepted only through the private app-shell prompt callback. API 26/27 retain PIN/pattern. API 28 capability detection is limited and a prompt can still report enrollment/hardware failure. Android's prompt owns actual biometric verification; decorative artwork is not a fingerprint reader.

Recovery confirms the phone's screen-lock credential, then clears App Lock's credential and selected apps. Protection remains inactive until setup is completed again. Anyone knowing the device credential can reset it; there are no security questions or master code. Corrupt/unreadable data is preserved until explicit successful recovery.

Management mutations require recent authentication and reauthenticate after leaving management. Five wrong submissions persist a 30-second local throttle; clock/root/process bypasses are not excluded by this local design. Runtime grants end when leaving the selected app or turning the screen off. Pending interception requests clear when leaving, preventing the Home/reopen suppression bug. The nonsensitive enforcement-mode boolean survives rotation; secrets and identities do not enter Activity saved state. A restored enforcement activity without a pending target returns Home.

Opening ordinary SecureX UI ends the previous grant too. Credential authentication is cancelled on background, and late native biometric success is ignored outside an active started activity. Selected-app names/icons load off the main thread; names are control-filtered and bounded so metadata cannot distort the lock screen. PIN controls grow with font scale; pattern nodes have accessible descriptions without visible instructional labels over the dots.

SecureX, essential Android controls, permission controllers and known/resolved phone handlers are excluded from selection/interception. Narrow HOME/Settings/DIAL intent queries identify those handlers; no broad package permission is added. The service is the precise BIND_ACCESSIBILITY_SERVICE-protected exported exception. The authentication activity is never exported. `USE_BIOMETRIC` is the only new uses-permission; no INTERNET/overlay/usage permission.

## How to use the Android feature

1. Install the newly built debug APK and open **Device → App Lock**.
2. Review the disclosure. A secure phone screen lock is required so recovery is available.
3. Choose PIN/pattern, enter it twice, then choose apps using search/Show more.
4. Use the explicit Android Accessibility Settings action to enable **SecureX · App Lock** yourself. The UI reports disconnected/inactive until the service is connected.
5. Open a selected app, authenticate and verify that leaving/reopening or screen-off requests the lock again. Disable/reset clears App Lock's data only; health/history consent is separate.

Do not use personal apps/data as an acceptance fixture. Use test apps and a dedicated device/profile.

## Verification and practical limits

Final verification on 21 October 2026 passed. `output/app-lock-verified-current/Focused.json` records the final affected tests, forced debug compilation/code generation, debug build, lint, formatting and release/R8 build (5m 46s, 73 tasks executed, 1,319 up-to-date). The earlier full host gate and dependency-lock gate passed in `output/app-lock-host-confirmed/Host.json` and `output/app-lock-lockstate-final/LockState.json`. Current XML reports contain 261 tests across 71 suites, zero failures/errors/skips; these include up-to-date reports, not 261 newly executed tests in the final gate. Eight Python privacy regression tests and the release privacy checker also passed. Earlier failed compilation and cancelled low-memory lint attempts are diagnostic history, not successful validation.

The final session regression covers authentication completing after a session has ended: a synchronized generation/target stamp prevents late storage/KDF completion from restoring a grant or management authorization. ViewModel regressions also cover reopening unfinished setup and requiring authentication when setup persisted during backgrounding. Browser evidence records 61 states / 244 variants, 122 theme comparisons, 108 layout stress cases and 35 interaction checks, with no recorded failures, page errors or HTTP requests. Native/device acceptance remains separate below.

- Credential/policy tests cover PIN limits, pattern midpoint/duplicate handling, secret-buffer clearing, selection authorization expiry, wrong-attempt throttling/reload, pending Home/reopen requests, failed writes and unreadable-store recovery.
- ViewModel tests cover setup confirmation/mismatch, wrong/throttled credentials, clearing input, backgrounding, failed saves and cancellation propagation.
- Compose tests cover explicit setup consent, disabled busy submission and recovery access with unreadable storage. App regression tests cover restoring enforcement mode after the internal intent is cleared.
- Privacy negative probes reject new permissions/exports, an unprotected lock service, an exported lock activity, screen-content retrieval and gesture privileges. Debug and release/R8 gates remain distinct.
- Browser checks cover shared geometry, overflow, control labels, icon centers, reduced motion, full-screen takeover and reset confirmation. They do not validate Compose geometry or actual authentication.
- The host ADB inventory returned **no connected device**, and emulator inventory returned no AVD. No new physical-device/emulator enforcement, camera, TalkBack, biometric or timing evidence is claimed. These remain acceptance gaps.
- No overall score, guaranteed interception latency, battery improvement, security certification or usability winner is claimed. The main AppLockScreen remains a cohesive stateless state renderer despite exceeding the 300-line review prompt; secret input and ViewModel/platform/storage responsibilities are separate. Further extraction should preserve this single theme geometry and semantics.

## Device/release acceptance still required

Validate API 26/28/29/30/current and target OEMs: actual system authentication success/cancel/lockout/enrollment changes, encrypted-file/key failure, rotation/process death, Home/Recents/notifications/deep links, split screen/PiP, screen-off/unlock, service revoke/reconnect/force-stop, restart, app removal, repeated opens and small/large test inventories. Record AR/EN, both themes, narrow/landscape, large fonts and TalkBack. Measure KDF and interception time and UI responsiveness without logging identities or usage history.

Interception is bypassable by Android controls, service disable, force-stop, uninstall, safe mode and some lifecycle paths. It does not protect notifications/recents or prevent the pre-interception frame. It is additional privacy, not OS encryption or device-owner enforcement. Accessibility declaration/disclosure and Google Play release review are required; a successful local build is not Play approval.

## Explain it at the defense

- Why an exported service? Android must bind it; a signature-level bind permission protects the exact service. Exporting authentication would be different and is forbidden.
- Why a separate activity? It creates a private full-screen gate above a selected app while ordinary navigation remains in MainActivity.
- Why not save the PIN? A slow salted verifier checks input; Keystore-backed authenticated encryption also protects the configuration file. Low-entropy PINs and a compromised OS still have limits.
- Why no security questions? Android's existing device credential is the explicit recovery authority; it avoids a weaker hidden bypass and makes reset consequences visible.
- What have the tests proven? Defined code/policy/state and static release invariants. They do not prove OEM interception, biometric hardware behavior or universal app confidentiality.
