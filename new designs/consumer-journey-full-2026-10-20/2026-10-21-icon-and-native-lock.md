# Icon alignment and native App Lock

This supersedes the prior 53-state revision. **61 states / 244 AR–EN light–dark images / 92 boards.** Confirmation, reset, disable and success views are alternate states of one App Lock workspace, not eight new navigation levels.

## Design

Shared SVG wrappers no longer contribute inline text-baseline space. Navigation indicators, scan symbols, QR controls and Back buttons are centered by the same rule. The Wi-Fi artwork's internal vertical space is corrected in both source SVG and Android vector. Pattern connectors use a readable accent; geometry is unchanged between themes.

PIN/pattern/biometric lock views take over the phone display, with brand identity, selected-app identity and a clear Close action. Setup has confirmation and mismatch states; reset explicitly passes through Android device authentication before clearing data. Management, inactive service, disable and successful authentication have complete review states. The browser never accepts a real credential or invokes an OS prompt.

## Native implementation

The owner explicitly authorized Android implementation too. `feature:applock`, the domain repository port, encrypted data adapter, private AppLockActivity and user-enabled Accessibility service now exist in Android source. PIN/pattern, optional supported system biometrics, accessible nodes, search/bounded app choices, persistent throttle, failed-write recovery, disable and device-credential reset are implemented. No model, risk-policy or network-scanning capability is added.

See the [native guide](../../docs/engineering/phase-9-app-lock-extension.md) and [ADR-0013](../../docs/adr/0013-app-lock-capability-proposal.md) for exact boundaries and current gate evidence. The guide includes the manual setup flow and device acceptance checklist. Release approval is not implied by source implementation.

## Browser evidence

`verification.json`: 122 light/dark geometry comparisons, 108 narrow/large-text/landscape stress cases and 35 interaction checks. `final-polish-verification.json` adds icon-center measurements across both languages/themes, reduced-motion/pause checks, full-screen takeover and explicit recovery-chain checks. PNG dimensions and local links are checked separately. No recorded browser HTTP requests or page errors.

## Remaining limits

No connected test device or AVD was available. Actual interception, hardware biometrics, lifecycle/bypass behavior, TalkBack and performance remain device acceptance work. App Lock is bypassable through Android controls and is not OS encryption, notification protection or protection of recents previews. Native and browser evidence remain separate.
