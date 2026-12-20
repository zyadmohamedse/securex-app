# Gallery redesign phase 2 · Home

## Reference alignment · 3 December

The owner’s 863 × 1822 portrait reference was resized to 390 pixels for comparison with the 390 dp mdpi Compose capture. Home now uses the narrower page gutter, the supplied three-column alignment, a compact visible action inside a 48 dp touch target, and the source spacing between the summary, quick checks and utility panels. Titles use the bundled Almarai weights in Arabic. The shield, wordmark, outline icons and gold accents use separate color roles. The wordmark stays on the physical left in both reading directions.

Saved results keep real observation text and localized time. A row with a finding offers its review action and area details. A saved row without a finding links its details to the existing assessment coverage. Opening Network takes the user to the Network screen, where a check can be started explicitly. First use, progress, earlier findings, errors and large-text layouts derive from the real UI state.

The measured edges of eight text regions were within 5 pixels of the supplied reference at the 390-pixel comparison width. Compose renders its own fonts and shadows. Forward chevrons follow the reading direction, and the network row describes whether a reading was assessed. The review action follows the saved finding, with USB debugging supplied only as a fixture. Arabic light (`../../output/home-gallery/reference-match/ar-light-usb.png`) · Arabic dark (`../../output/home-gallery/reference-match/ar-dark-usb.png`) · Root navigation (`../../output/home-gallery/reference-match/ar-light-home-app-shell.png`)

The debug APK built and 25 focused tests passed, including 22 Home tests and three app integration and navigation tests. Home and app Android lint both completed with zero errors. The Home report has two warnings on existing plural candidates. The app report has 23 warnings on dependency versions and resources outside this change. Host renders cover Arabic and English, light and dark, narrow 160% text and Arabic landscape. The tests verify reading columns, the 48 dp action target and navigation to saved coverage. No handset was connected for TalkBack, rotation or live-check validation.

## Earlier security summary implementation

Home groups Device and Network in one Security summary. At standard phone widths, each row has a labeled icon, a separate reading and details area, and a trailing action. The order mirrors in Arabic. The summary stacks on narrow screens, at large text sizes, and for earlier findings whose observation and confirmation limits need extra space. The header keeps the existing SecureX wordmark at the physical left.

The two rows project the same saved assessment and show the highest-priority finding in each area. The existing severity and observation-time order determines which review action gets the gold fill. A review opens that finding. The details link opens its Device or Network area, where other findings remain available. Open Network goes to the existing Network screen for user-initiated checks. Missing data remains unassessed. In-progress and failed checks keep the previous saved readings visible and use the existing progress and retry states.

The footer groups the last saved time and Check again. Quick checks stay in one group with separators between the shortcuts. The guide, App access and Assessment details have individual panels with short descriptions. Colors and type come from the shared SecureX theme. Settings remains in the root navigation. [ADR-0011](../adr/0011-security-navigation-and-action-center.md)

The debug APK built, 21 Home tests and three selected app tests passed, and scoped Kotlin style checks passed. Home and app Android lint reported zero errors and two warnings each. Compose host captures verify Arabic and English, light and dark, 320 dp at 160% text, and Arabic landscape. They use fixture data. A handset was unavailable for TalkBack, rotation and live-check validation. Arabic light (`../../output/home-gallery/security-summary/ar-light-usb.png`) · Arabic dark (`../../output/home-gallery/security-summary/ar-dark-usb.png`)

## Earlier gallery implementation

The 29 November request authorizes Home from Boards 01 and 02. The boards show USB debugging as an example. Home now pairs the screen illustration with the assessment actually saved on the phone. Phase 1 handset acceptance remains open. The security roadmap remains in Phase 9. [Gallery plan](gallery-redesign-plan.md)

## How Home chooses the lead card

| Saved state | Lead card and action |
| --- | --- |
| First use | A phone with a scan symbol and an explicit phone-check button. |
| Open findings | The count and first actionable finding in the existing severity and recency order. The illustration can show USB, lock, network, app or settings artwork. Review opens the specific finding. Check again starts the same explicit phone check. |
| Earlier finding | The earlier observation time and a message that the last check did not confirm it. An unknown read preserves the observation. A confirming pass removes it from the next saved result. |
| No findings in completed checks | The card describes the assessed scope. Partial coverage uses a shield and flags that some checks remain unassessed. Complete coverage uses a check mark. Assessment details shows the underlying readings. |
| Attempted without coverage | Home says the earlier check returned insufficient information. Check again remains available. |
| Loading, checking or failure | Loading and checking disable the main action. Checking uses the existing progress and saving indicators. A read or write failure includes a retry and any previously saved finding remains available. |

`HomeAssessment.kt` projects the saved snapshot using `ProjectHealthActions`. `HomeLead.kt` keeps the card text, illustration choice and actions together so they describe the same state. `HomeArtwork.kt` draws the phone with shared color tokens and attaches the USB cable only for a featured USB finding. `HomeDashboard.kt` combines Device, Privacy and App Trust for the Device row and uses the shared basic Network checkup for Network.

`HomeScreen.kt` keeps the physical-left wordmark and follows the locale for reading order. Link, QR, Message, the offline guide and App access use the existing callbacks. Assessment details opens the existing check coverage page. In `SecureXNavHost.kt`, the issue identifier opens the existing detail route so system Back can return Home. The assessment trigger, evidence policy, storage and permissions continue through their existing entry points.

The 30 November layout follow-up adds 10 dp between the Home title and assessment card and 7 dp between the Quick checks heading and its tools. Settings uses the existing root navigation destination. The Home header carries the wordmark and title. [ADR-0011](../adr/0011-security-navigation-and-action-center.md)

Home uses a 30 sp bold assessment headline, a 24 sp bold page title, 14 sp regular lead descriptions and 12 sp regular timestamps. Quick-check labels are 13 sp. Quick checks uses a shared rounded group with softly tinted icon backgrounds and separate tap areas for Link, QR code and Message. The actions stack at narrow widths and large text sizes. The bottom links each have a neutral panel with 8 dp of space between them. The panels use warm gray in light mode and charcoal in dark mode. Assessment details appears when a saved assessment is available.

## Verification

The 30 November debug APK and 130 tests passed. This includes 20 Home tests, the shared design-system contrast test, 97 domain tests and 12 app navigation and scan integration tests. Android lint reported zero errors with two existing warnings in Home, one in the design system and two in the app. The unsigned release APK also passed R8, resource shrinking and vital lint. Scoped Kotlin style checks passed for Home and the shared quick-actions component. The navigation host has older style findings outside the Home callback.

The tests cover USB followed by a different finding, then a saved result with no finding. They also cover retained findings, unavailable reads, retry, busy actions and the shortcut callbacks. The 18 Compose host captures use synthetic state across Arabic and English, light and dark, 320 dp at 160% text and Arabic landscape. The portrait checks compare action geometry across themes and confirm contrast using the rendered text and surfaces. Home review sheet (`../../output/home-gallery/home-review.png`)

The spacing follow-up rebuilt the debug APK, passed 31 targeted tests and Android lint, and compiled the handset navigation tests. Its first-use capture uses the production Home composable and navigation shell with fixture data. The render test checks the Quick checks gap and verifies a single visible Settings destination. Android system bars and live assessment data depend on the handset. Arabic Home with navigation (`../../output/home-gallery/ar-light-home-app-shell.png`)

The typography and panel follow-up rebuilt the debug APK and passed 31 targeted tests and Android lint. The Home render test checks visible foreground and panel contrast in both themes and verifies that all three links remain reachable at 320 dp and 160% text. The interaction test exercises each link. Updated Home review sheet (`../../output/home-gallery/home-review.png`)

The Quick checks polish rebuilt the debug APK and passed 31 targeted tests and Home and design-system lint. The portrait render test checks the QR label against the group’s rendered surface. The Arabic light and dark captures show three separate supporting panels with uninterrupted 8 dp gaps. Light capture (`../../output/home-gallery/ar-light-usb.png`) · Dark capture (`../../output/home-gallery/ar-dark-usb.png`)

ADB listed zero connected devices. Physical-handset acceptance includes Arabic and English, both themes, narrow and landscape, large text, TalkBack, rotation, process recreation and Back from the finding, Settings and quick checks. Verify the developer settings handoff and a real rescan after turning off USB debugging.

The host used a temporary directory on `D:` and archived regenerable app dex, mapping and bundle intermediates there when the project drive ran low on space. Hilt requires the generated paths and app project to share a drive letter on Windows. The release retry used an ignored directory junction on `E:` to store the generated files on `D:`.

## First-run and quick-check follow-up

The Home Link, QR, and Message marks port the vector shapes from Board 02. Compose
draws the same paths in either direction and changes pigments through the active theme.
The clickable tiles keep their labels, touch targets and existing navigation.

First run uses the board's phone illustration and a short introduction. Camera, Usage
Access, App blocking and App Lock are grouped on the access setup page. Each is optional.
Camera launches
Android permission consent. Usage Access opens Android settings and checks the grant
on return. App blocking opens Network inside the introduction so the user can select
rules, see the existing disclosure and enable the VPN. App Lock opens its existing
setup, including its Accessibility disclosure and optional biometric authentication.
The introduction saves completion when the user chooses to finish or skips from Welcome.

Network Activity draws measured interval totals on an explicit time axis. Missing data
interrupts the line and fill. The speed test uses elapsed sample times and begins its
trace at the first measured value. Both charts share a drawing routine for their
measured traces. The other operating states and data sources are documented in
[ADR-0019](../adr/0019-local-network-traffic-totals.md).

First-run and Home captures (`../../output/final-polish/first-run.html`) ·
Network chart comparisons (`../../output/final-polish/network-charts.html`)

The rebuilt debug APK passed signature verification. Three app capture tests,
eleven onboarding tests, seven Home interaction tests and two Network render tests
passed. The Network tests covered portrait Arabic and narrow large-text English.
Full-app and focused Network lint both reported zero errors. The first-run gallery
shows Arabic and English in both themes. No handset was connected to verify the
Android permission dialogs or service handoffs.
Verification log (`../../output/first-run-polish/status.txt`)

## Earlier Home concept review

The interactive comparison (`../../output/home-gallery/home-useful-directions.html`) uses five sample states. Coverage lets the user inspect Device, Connection and Apps before and after a check. The check session shows provider reads and saving, then opens the saved result. Recent changes compares saved observations, gives an earlier finding its own timestamp, and keeps outstanding findings visible. The first saved check is the baseline for later comparisons.

Recorded device and connection facts can be informational. The coverage view counts only outcomes that the existing policy assesses. The session calls a provider read complete independently of its findings, and the history shows when a change was observed. This browser comparison uses simulated checks and predates the reference-based Android summary.

Browser verification checked layout, foreground contrast and matching light/dark geometry across Arabic and English, default and 160% text, and 320–1200 px widths. Interaction checks covered all four progress stages, the saved result, retained findings, and keyboard focus when closing details.
