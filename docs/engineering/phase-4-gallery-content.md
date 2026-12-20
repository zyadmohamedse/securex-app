# Gallery redesign phase 4 · Content

The November Content gallery provides the landing page, Link, QR, Message and APK states. The Content panel from board 01 and the Content panels from boards 10–13, 17, 20 and 21 are the comparison set. [Approved boards](../../new%20designs/app-journeys-2026-11-22/index.html)

## How the screens fit together

The Content tab opens the Link draft with a QR selector and two other tools below the draft. Home shortcuts and Android shares open focused tools under Content. The five-tab bar stays on the root. A result can return to the current draft, and an extracted link opens a focused detail that returns to the Message result. The navigation graph carries tool codes. The view models hold the draft, decoded code, selected APK label and reports for the active session. [Navigation decision](../adr/0011-security-navigation-and-action-center.md)

`ContentToolPage` gives the tools a common title, physical-left wordmark, scrolling body and footer. `ContentResultHero` pairs the outcome and its scope with a status icon. `ContentSubject` shows canonical destinations with LTR text. At wide widths the title shares a row with the wordmark and the result icon sits beside its text. Android provides the keyboard, system bars, file picker and live camera.

## Check progress and result limits

- **Link** reports destination parsing, local analysis and online reputation when the service is configured and the lookup runs. The result distinguishes a reputation match, a completed non-match, an unavailable lookup and the daily limit. Recheck stays explicit. This flow uses the existing URL sharing disclosure and history consent. [URL scope](../adr/0016-server-backed-url-phishing-detection.md)
- **QR** asks for the camera when selected. A decoded destination shows its hostname before the user chooses to check it. An unsupported code leads to rescan and manual entry. The live preview replaces the board’s camera photograph in production.
- **Message** reports text analysis and link extraction from the original message. The results show sender uncertainty, observed evidence and a separate row for each extracted link. The link detail identifies the canonical host when available and explains unavailable coverage. The raw message stays in memory and can be cleared from the result.
- **APK** reports reading the selected file, comparing its fingerprint and reading declarations. The display name is an optional bounded label from the picker provider. A known match shows the install warning before publisher and declaration details. A non-match is scoped to the available fingerprint list. [APK scope](../adr/0018-pre-install-apk-inspection.md)

The progress artwork follows reported work stages. The moving marker is decorative, and system animation settings control whether it moves. A quick check can finish before an intermediate stage is drawn. The scan, cancellation and result policy still belong to the existing use cases and adapters.

## Visual comparison

The first pass compared 19 Arabic screens in light and dark at 390 × 844 mdpi. The second adjusted the title origin, field and host panel heights, result spacing, scan-stage spacing, QR frame and APK selection control. The third brought the offline and APK results closer to the source and placed secondary evidence in the applicable disclosure. Back cancels Link and Message work. APK keeps the board’s explicit Cancel check button.

The final pass has 92 Compose host captures across Arabic and English, both themes, 320 dp at 160% text and English landscape at 160% text. All 38 Arabic source comparisons have the same measured title top edge. Twelve sampled foreground and background pairs in the rendered outcomes and actions met 4.5:1. The lowest sampled ratio was 5.66:1. Side-by-side comparison (`../../output/content-phase-4/index.html`) · Measurements (`../../output/content-phase-4/final.json`)

Native fonts, Android insets and live data can change the remaining pixels and wrapping. The current bottom bar has five destinations. The reference root has four and a separate Settings icon. The result and camera samples use reserved domains, synthetic results and the source photograph inside the test fixture.

## Build and tests

The debug APK built and the Android instrumentation tests compiled. The focused app, feature, domain and design-system suites passed 143 tests across the phase and its Link scope follow-up. These cover focused navigation and repeated shares, cancellation, QR confirmation, Message link detail, APK result disclosure and the expanded Link explanation after a completed online check. Android lint completed for the app and six affected Android modules with zero errors. The remaining warnings include resource and dependency notices, a Compose `Modifier` parameter order warning, and a KTX URI suggestion. The final unsigned release build passed R8 code shrinking, resource shrinking and vital lint. Phase verification (`../../output/content-phase-4/verify-final.log`) · Final build and Link scope follow-up (`../../output/content-phase-4/final-link.log`)

## Physical-device acceptance

ADB reported no connected phone. Validate the real camera, permission denial and Settings handoff, clipboard and repeated Android shares, file picker cancellation, APK checks, and configured and unavailable online Link checks. Confirm TalkBack, rotation, process recreation, Android insets and large-text behavior on a phone. The captures and host tests cover the Compose layout and control behavior with fixtures.
