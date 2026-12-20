# Gallery phase 5 · Settings

This phase ports the Settings workspace from [Boards 14–16 and 18](../../new%20designs/app-journeys-2026-11-22/index.html) to the shipping Android routes. The [gallery plan](gallery-redesign-plan.md) defines the workspace order. [ADR-0011](../adr/0011-security-navigation-and-action-center.md) governs headers and navigation.

## How the screens fit together

The Settings tab shows the language and appearance choices first. History, Data controls and device state changes open their existing destinations. The help group expands to permissions, result explanations, privacy and the introduction. Language and appearance also have focused pages. The heading uses the board’s 29 sp type, and the detail pages have localized Back controls. The current app shell provides the Settings tab and the system insets. The reference boards depict an earlier branded header and illustrative system bars.

The choice controls submit to `SettingsViewModel`, which reads the saved preferences and disables edits during an active save. The appearance failure screen keeps the last saved selection visible and lets the user choose again. Arabic and English share the layout and reflow with the font scale. Light and dark use the same dimensions. The appearance illustration shows the two reference palettes in both modes.

Data controls owns the opt-in switch and the two deletion entry points. The confirmation page names the data that will be deleted. Cancel and Back return to the current Settings page. Link-history and phone-check confirmation dispatch to their respective view models. The health store serializes deletion with refresh as specified in [ADR-0008](../adr/0008-health-coverage-and-storage.md). History shows the observations on the phone, with hosts in an isolated left-to-right run and details available on expansion.

The privacy overview links to the full bundled policy. Both descriptions account for the pilot online reputation check and explicit network tests. [ADR-0016](../adr/0016-server-backed-url-phishing-detection.md) · [Combined link scan](phase-url-combined-scan.md)

App Lock management can open the accessibility guide. The guide calls the existing Android settings handoff and distinguishes a permission grant, a connected service, and a launch failure. Android still owns the permission decision.

## Header and navigation refinement

The Settings tab uses the title-only header from ADR-0011. The title shares the 18 dp content gutter and has space above and below it. Detail pages keep their visible Back action. Android Back from the tab still follows the existing Home back stack.

The shared gold indicator measures 64 × 32 dp with a 16 dp radius. A 24 dp icon sits at its center, with a 4 dp gap to the bottom bar label. The Settings gear path was centered in its own vector viewport so the same artwork aligns in the bar and the adaptive destination menu.

The debug APK, 28 Settings tests, six app navigation and render tests, and Settings and design-system lint passed. The 390 dp render test checks the positions of all five selected glyphs to within one pixel of the indicator center in both themes and reading directions. The Settings host review also covered English, landscape, and 320 dp Arabic at 200% text. Handset validation remains pending.

Settings in the Android navigation shell, light (`../../output/settings-gallery/native/ar-light-settings-app-shell.png`) · Dark (`../../output/settings-gallery/native/ar-dark-settings-app-shell.png`)

## Initial reference review

Arabic Compose host captures at 390 dp were compared with all four boards in both themes. The first pass showed undersized headings and cooler preview swatches. The second pass applied the reference typography through the shared masthead and used the board’s swatch colors. The app includes its labeled navigation, complete privacy disclosure, real loading and error copy, and touch targets that can grow. These affect positions and wrapping compared with the boards.

Settings and preferences (`../../output/settings-gallery/14-settings-light-compare.png`) · Local data (`../../output/settings-gallery/15-local-data-light-compare.png`) · Transparency (`../../output/settings-gallery/16-transparency-dark-compare.png`) · Recovery and access (`../../output/settings-gallery/18-controls-dark-compare.png`)

Host captures also cover English, 320 dp Arabic at 200% text and English landscape. Pixel samples in both themes verified the applied selected label, privacy secondary text, destructive action and information note. The measured ratios ranged from 5.69:1 to 10.07:1.

## Verification

Settings and App Lock passed 62 focused tests, including selection during saves and failure, destination callbacks, history consent, deletion confirmation and cancellation, privacy disclosure and App Lock settings dispatch.

The debug app and device-test APKs built and `lintDebug` passed. Eight app navigation checks passed, including the Settings shell capture, Back from the Settings tab and the Arabic large-text navigation. Three Content share checks failed because they expect the Content tab to be displayed while a focused share tool is open.

ADB reported zero connected devices and the emulator listed no configured devices. Handset acceptance remains pending for TalkBack, font scaling and insets, actual permission handoffs, rotation and process recreation, and the deletion flows with real saved data. The Compose captures use debug fixtures, including sample history entries.
