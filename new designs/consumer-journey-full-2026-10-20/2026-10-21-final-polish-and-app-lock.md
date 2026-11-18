# Scan controls, App Lock proposal and functionality audit

This revision supersedes earlier screen counts. **53 states / 212 AR–EN light–dark images / 80 boards**. Nine new images illustrate App Lock states in a single workspace; they do not add nine navigation levels.

## Applied

- Shared shaped scan actions across Device, Network and Content. The dashboard control remains freestanding. One silhouette, scan mark and readable action label replace plain rectangular refresh buttons.
- Device → App Lock: PIN/pattern choice, optional biometric preview, synthetic app choices, explicit inactive capability status, PIN/pattern lock views, biometric system-dialog explanation, attempt lockout and recovery.
- Restrained lock-halo and pattern motion; paused and system reduced-motion modes disable it. PIN dots/keypad/pattern are illustration, not credential inputs.
- Reviewed sources for real Device, Network, app access, URL/message and QR behavior. See [readiness report](readiness.html) and the [full audit](../../docs/audits/2026-10-21-scan-functionality-and-ui-readiness.md).

## Verification

- Browser: 106 geometry comparisons between themes, 108 layout stress cases, 35 interaction checks; no recorded failures, page errors or HTTP requests. PNGs checked separately for dimensions/local links.
- Android: nine selected existing test tasks explicitly rerun; 181 tests passed, zero failures/errors/skips. `assembleDebug` and `lintDebug` passed in the same invocation; compilation/build/lint include up-to-date/cache work.
- No production Kotlin/XML changed. No native App Lock enforcement, stored credentials, added privileges, models or active network scans.
- No new physical-phone latency, battery, camera, TalkBack, biometric, app interception or bypass test. Browser geometry is not Compose/device acceptance.

## Capability decision

App Lock is not silently treated as an ordinary UI addition. Own-app authentication can use Android's foreground biometric/device-credential APIs. Locking selected other apps requires a distinct tested interception capability, privacy/visibility/storage decisions and release review. [Proposed ADR-0013](../../docs/adr/0013-app-lock-capability-proposal.md) records the decision for review; its status remains proposed.

The prototype retains the earlier owner's English logo-right/title-left experiment. Native physical-left logo and navigation contracts are not changed by it; reconcile those explicitly before porting the consumer proposal.
