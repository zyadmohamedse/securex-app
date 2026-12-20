# Phase 9 · Graduation Stage 4A · Android implementation

15 December 2026 · [Checklist](../graduation/stage-4a.md#a4) · [Owner decision and reference](../../new%20designs/stage-4a/art-direction/README.md) · [Navigation contract](../adr/0011-security-navigation-and-action-center.md)

[Integrated review and verification](#final-review) · Open the offline gallery (`output/graduation-stage-4a/final/SecureX-4A.html`) · Seven earlier problems compared (`output/graduation-stage-4a/final/comparisons.html`)

## 4A.4 · Home and shared controls

The owner approved the revised B2 stills with equal care required across nested pages. This increment covers shared foundations, Home and its existing destinations. Inner-page layouts follow in 4A.5–9. A nested screen needs its own capture and behavior checks before acceptance. Stage 5 remains paused.

### How it works

- The state controller still owns loading, saving, retry and cancellation. Home projects the committed snapshot and the current attempt separately. Loading, real work and failure take precedence over a saved outcome. The first result heading is a polite live region. During work the old result is reduced to its timestamp. If saving fails the old result has a separate dated link. An unreadable first check offers reload.
- The lead uses the existing priority order. A reconfirmed missing screen lock shows the open shackle. Open or WEP Wi-Fi shows the router. Neutral, uncertain, failed and completed states have their own illustrations. An informational gap suppresses the check mark. An older issue keeps its own date without duplicating its gap. No new scoring or verification logic runs on Home.
- All results uses the same localized resource as the breakdown title. The four shortcuts and All tools use existing Content destinations. Changes uses the timeline. A category link opens its tab even with a finding present. A review button carries the existing issue ID. The guide and app access remain available before a check.
- The original wordmark stays on the physical left. The orbit is aligned to the 3D object independently of text height. Android scales the xxhdpi artwork at decode. All labels and actions are native Compose. The illustrated panel keeps light text on a dark surface in both themes. Standard buttons reflow into a stack at increased font size or below 360dp. Quick checks use two columns there. The existing navigation menu remains available for narrow windows and enlarged text.
- Static Cairo and Manrope font weights, Solar vectors and WebP art are packaged locally. See [sources, attribution and exports](../../new%20designs/stage-4a/art-direction/README.md#sources). No runtime web view, new dependency, network call, permission, model or storage change.

The reference has illustrative system bars and a relative date. Android owns the system bars and formats an actual saved date and time. On the reference-sized screen Home also keeps recheck with its scope and the manual tools below the first viewport. Scroll for those tasks.

### What was tested

Use the debug build and synthetic test snapshots. The examples exercise display and navigation callbacks only. They make no finding about a real device or a detector.

| Scenario | Expected and observed on the host | Evidence |
|---|---|---|
| 03 · Brand and navigation | Left wordmark, mirrored reading order, centered selected icon, adaptive menu, existing Back stack | HomeReferenceTest, NativeConsumerGalleryRenderTest, NavigationShellTest |
| 04 · Direct tools | Link, QR, Message, App file, All tools, Changes, Guide, App access, Device and Network dispatch their separate callbacks | HomeScreenTest |
| First visit and failed read | Start appears after loading. Read failure offers Retry without a first-use claim | HomeScreenTest, first and read captures |
| Running and saving | Current stage replaces earlier success. Save is a separate announced stage. Shared refresh commits once | AttemptPriorityTest, ScanAuditRenderTest, ScanDashboardIntegrationTest |
| Lock and Wi-Fi | Lock leads, second Wi-Fi finding has its own action. An unverified connection has a named gap | WorkspaceTest, HomeScreenTest, urgent and two captures |
| Incomplete and unassessed | Names decision gaps and separates other missing context. No positive result when no decision is supported | ConsumerDashboardRenderTest, partial and unassessed captures |
| No actions | Outcome is scoped to completed checks. A missing observation cannot imply safety | GraduationHomeTest, complete capture |
| Earlier finding | Its own timestamp and missing confirmation remain visible | ScanResultFeedbackTest, previous capture |
| Save failed | Retry and failure head the new attempt with or without a prior result | AttemptPriorityTest, failed capture |
| Updated result | A fresh observation changes the lead without replaying the detail screen comparison | HomeScreenTest, ScanDashboardIntegrationTest, verification tests in securityscore |
| Device button | Merged Arabic and English resources keep the short action and full guide instruction distinct | DeviceCopyTest |

Before the UI change, two attempt tests and both merged-resource tests failed. Android had resolved the short action to the guide sentence in both locales. The instruction now uses its own resource. Header alignment and spacing in Settings were rechecked after the shared type and margin change.

### Inspect the captures

Arabic Android Home at 3× (`output/graduation-stage-4a/native/SecureX-Home-dark.png`) · Light variant (`output/graduation-stage-4a/native/SecureX-Home-light.png`) · Offline gallery (`output/graduation-stage-4a/native/SecureX-Home.html`) · Capture archive (`output/graduation-stage-4a/native/SecureX-Home.zip`)

HomeReferenceTest uses the app navigation shell at 412 × 892dp in Arabic. ConsumerDashboardRenderTest uses a test scaffold with the shared navigation controls for the state matrix at 412 × 892dp and 360 × 800dp in Arabic and 390 × 844dp in English. Separate scrolling checks cover 320 × 640dp English at 1.6×, Arabic at 2× and 800 × 360dp Arabic landscape. The small-window stress captures show the Home body alone. The app suite exercises navigation separately.

At 360dp the lock action and Wi-Fi gap fit above the tools. The timeline may require scrolling. A screen with extensive missing coverage can push the tools down. At large text the dated issue, actions and tools reflow. Tests scroll to the final link. The host checks selected action bounds in both palettes and samples actual rendered colors for the gap, secondary action, guide and QR label.

### Verification record

The debug APK assembled offline. The final run passed 288 tests with zero failures, errors or skips across the design system, shared UI, all feature modules with tests and six app test classes. Awareness has no test sources. The app suite was filtered. No full-project test count is claimed. The app selectors covered DeviceCopyTest, HomeReferenceTest, NativeConsumerGalleryRenderTest, NavigationShellTest, ScanDashboardIntegrationTest and ScanAuditRenderTest. The ktlint 1.8.0 CLI passed against the repository baseline and 531 hash-matched inputs in an isolated folder to avoid a pre-existing inaccessible directory junction.

Verification used the repository Gradle wrapper with the low-memory test and temporary directory scripts, a project-local temporary folder and single-worker execution. The final low-memory run limited the JVM compiler to tier 1 and used a 512 MB Gradle heap. An initial rerun exhausted the Windows temporary volume. Another run exhausted bitmap memory. Exporting mdpi, hdpi, xhdpi and xxhdpi artwork, recycling test captures, keeping the same composition across themes and using one 240 MB app test worker per class allowed the suite to pass. System settings were unchanged.

For task details see the local test log (`output/graduation-stage-4a/native/validation.log`) and the [project test wrapper](../../tools/verify.ps1). The host environment emits Gradle deprecation and native-access warnings. Available space on the Windows system volume fell below 1 MB during the project. Check space before running new builds.

The project Android lint run (`output/graduation-stage-4a/native/lint.log`) and final design-system lint rerun (`output/graduation-stage-4a/native/ds-lint.log`) passed. After the artwork, vector and window-size fixes, the latest 16 debug XML reports contain zero errors, 23 warnings and three hints. The remaining design-system warning concerns per-app language delivery in app bundles.

### Handset and review gates

ADB showed no connected device. Verify status and gesture insets, TalkBack heading order and return focus, reduced motion, physical tap targets, interruption and rotation during save, process recreation and app locale switching on a phone. Confirm a real Home → Content → APK round trip and Back from All results. No participant, release or hardware acceptance is claimed.

<a id="results"></a>
## 4A.5 · Results, actions and verification

Four native screens (`output/graduation-stage-4a/results/SecureX-Results-ar-dark.png`) · Offline gallery (`output/graduation-stage-4a/results/SecureX-Results.html`) · Original captures (`output/graduation-stage-4a/results/SecureX-Results.zip`) · [Checklist](../graduation/stage-4a.md#a5)

### How to read a result

Start with the saved date. Each segment represents a decision check in the current scope. The text labels give equivalent counts. Stripes mark an unanswered decision. The six slots cover screen lock, Wi-Fi encryption, network sign-in, connectivity, USB debugging and developer options. The saved Device protection route has three decision slots. The full scan covers the device, visible apps and the default connection. Its scope stays beside refresh and verification.

In the reference example, the phone has no screen lock and Android reports PERSONAL Wi-Fi. One action, one unanswered check and four checks without findings fill the strip. The eight context readings stay separate. Expanding the evidence shows five assessed, eight informational and one unanswered. A further disclosure explains why the raw assessment records nine unassessed observations in this example. It includes the eight informational readings. There is no percentage or overall grade.

The existing ProjectHealthActions projection supplies the groups and IDs. Earlier observations retain their original times. The current gap for the same subject occupies just one slot. Settings navigation uses the existing fixed system actions. Returning never starts a scan. A fresh explicit check must match the baseline, commit and still match the displayed snapshot and check ID. The UI reuses HealthVerification.matches so a different database row order cannot discard a valid comparison. Next respects the opening scope. A new connection reading cannot establish that the same router changed.

### Review record

| Item | Fixture and expected outcome | Observed on the host | Follow-up on a phone |
|---|---|---|---|
| 05 · All results | Lock off and PERSONAL. Show the action before gaps, then completed checks and context | Native result (`output/graduation-stage-4a/results/ar-dark-results.png`) and rules (`output/graduation-stage-4a/results/en-light-results-rules.png`). ResultJourneyTest verifies 14 unique IDs, both count cases, separate optional/help groups and expanded evidence | Confirm first readable action, gesture insets and screen reader order |
| 06 · Device | Compare the full scan with the three setting decisions and two system facts | Scan (`output/graduation-stage-4a/results/ar-dark-scan.png`) and protection (`output/graduation-stage-4a/results/ar-dark-protection.png`). HealthScreenTest verifies the Wi-Fi exclusion. App observations remain informational | Compare actual observation times and expanded reasons |
| 07 · Findings | Filter one lock and one Wi-Fi concern. Review USB with zero priority actions | Device filter (`output/graduation-stage-4a/results/en-dark-filters.png`). GraduationFindingsTest and ResultJourneyTest verify scoped counts and selection. At large sizes tabs wrap as complete controls | Check scroll, selection and return focus after Back and recreation |
| 08 · Handoff | Open the correct setting or show manual steps on request or shortcut failure | Detail (`output/graduation-stage-4a/results/ar-dark-detail.png`) and manual fallback (`output/graduation-stage-4a/results/en-light-manual.png`). HealthSettingsNavigatorTest and ActionCenterScreenTest verify fixed destinations and recovery | Check OEM shortcuts and a real Settings return |
| 09 · Recheck | Lock off → unknown → enabled. Open Wi-Fi → PERSONAL → WPA3. Preserve limits and scope | Comparison (`output/graduation-stage-4a/results/ar-dark-proof.png`) and network limitation (`output/graduation-stage-4a/results/en-light-wifi-proof.png`). VerificationControllerTest, VerificationScreenTest, ResultJourneyTest, NavigationShellTest and domain tests cover unchanged results, another run, deletion, duplicate taps, failed saves, cancellation and restored state without proof | Rotate during a save, kill and reopen the process, try Next and Back from each opener |
| 10 · Changes | Group by date and assessment time. A legacy access observation stays neutral | Changes (`output/graduation-stage-4a/results/ar-dark-changes.png`) and empty (`output/graduation-stage-4a/results/en-light-empty.png`). ResultJourneyTest checks one older policy label per assessment and the network limitation | Verify the device clock, time zone and long-list scrolling |

### Verification and limits

The existing Compose Material 3 dependency and stable APIs are sufficient. There are no new permissions, services, storage migrations, detector changes or runtime web components. The display uses Cairo, Manrope and locally exported Solar assets. The reference is a still. The app retains the focused Android Back route and displays actual saved times. Narrow, landscape and enlarged text prioritize the localized heading and Back over an extra wordmark. The content scrolls with its actions.

ResultGalleryTest rendered Arabic at 412 × 892dp, English at 360 × 800dp, Arabic at 320 × 640dp with 2× text, English at that size with 1.6× text and Arabic landscape at 800 × 360dp. Both themes share geometry. The narrow and landscape cases cover the core paths and disclosures. Extra failures and network cases use the standard windows. The gallery packager verified and decoded all 142 PNGs. A Node test exercised 71 gallery pairs and the comparison control with a lightweight DOM substitute. These are host renders with synthetic policy inputs.

The initial Android resource link failed because a PowerShell pipe replaced Arabic characters. The UTF-8 rewrite and merged Arabic and English DeviceCopyTest checks passed. Visual inspection caught a split Network tab at enlarged type. The updated controls wrap independently. Raw counts now have a dedicated explanation. The final Gradle run logged a local connection handshake timeout, continued, exited successfully and produced the debug APK and XML results.

Final build and test log (`output/graduation-stage-4a/results/final.log`). The Gradle wrapper used offline mode, a single worker, tools/low-memory-tests.init.gradle.kts and the local temporary-directory script from 4A.4. Tasks included :app:assembleDebug, :feature:securityscore:testDebugUnitTest, :core:ui:testDebugUnitTest, :core:designsystem:testDebugUnitTest, :core:domain:test and six classes in :app:testDebugUnitTest. The app selection was DeviceCopyTest, HomeReferenceTest, HealthSettingsNavigatorTest, ScanAuditRenderTest, ScanDashboardIntegrationTest and NavigationShellTest. XML results total 195 passes with zero failures, errors or skips. The style check (`output/graduation-stage-4a/results/style.log`) ran ktlint 1.8.0 with the repository baseline on 536 hash-verified inputs in a separate working directory because of the existing junction issue.

Android lint (`output/graduation-stage-4a/results/lint.log`) completed successfully. The 16 debug XML reports contain zero errors, 23 warnings and three hints, the same totals as 4A.4. The feature still has the existing composable naming warning for DevicePermissionCaption.

ADB reported no connected handset. Physical acceptance, TalkBack, OEM navigation, motion preferences, participant comprehension and release validation remain open. Device and app protection follow below. Stage 5 remains paused.

<a id="device"></a>
## 4A.6 · Device and app protection

Compare the native screens (`output/graduation-stage-4a/device/SecureX-Device.html`) · Original PNGs (`output/graduation-stage-4a/device/SecureX-Device.zip`) · Approved Device still (`output/graduation-stage-4a/art-direction/device-review.png`)

### How the flow works

The Device tab reads the saved health summary. The same health projection that powers All results supplies the dated finding. Reviewing it opens the existing scoped detail. Check again starts a new full assessment. Its scope stays visible beside the action. First use keeps the manual tools available. Opening Device never requests an inventory refresh.

Android already supplies requested permission names and corresponding flags. The adapter maps names through the existing allowlist. An observed grant takes priority for the group. Without one, missing flags mean unavailable and a complete request without a grant means requested only. For example, coarse location access says nothing about precise access. The extra sets live on the session report. Storage, assessment codes, verdicts, package visibility and platform permissions stay unchanged.

Both browsing paths use the same permission detail. The ViewModel keeps the package and permission together in memory. Back from a group returns there directly. Returning from Android Settings leaves the previous observation in place until refresh. Installation source and special access have separate disclosures.

Selection, service connection and an actual challenge answer different questions. The service banner describes the connection and the badge counts selections. The challenge names the target. The existing authentication controller still handles PIN submission, pattern completion, retries and recovery. The pattern stays physically left-to-right in either language. Setup offers PIN as an alternative. Actions scroll after the information needed to decide, especially on short screens and at large text sizes.

### Review record

| ID | Synthetic task and expected behavior | Host evidence | Handset follow-up |
|---|---|---|---|
| 11 | Start without a scan, then review a dated screen-lock finding. Unreadable history needs a retry. | First visit (`output/graduation-stage-4a/device/ar-dark-device-root.png`), review (`output/graduation-stage-4a/device/ar-dark-device-root-finding.png`), failure (`output/graduation-stage-4a/device/en-light-device-root-error.png`). HealthScreenTest checks explicit dispatch. | Check real saved time, insets and Back from the scoped finding. |
| 12 | Choose inspection, browse a group or open Special access without a forced scan. | Entry (`output/graduation-stage-4a/device/en-dark-uninspected.png`). PermissionInspectorScreenTest checks busy state and fixed handoff. | Try the three paths without an existing report. |
| 13 | Filter visible apps and separate zero observations, no match, no reported access and failure. | Search (`output/graduation-stage-4a/device/ar-dark-access.png`), no reported access (`output/graduation-stage-4a/device/en-light-no-access.png`). Session and list tests exercise search, retry, timeout and cancellation. | Compare Android visibility and a real partial read. |
| 14 | Find a camera grant from either path, then compare a request with missing flags. | Groups (`output/graduation-stage-4a/device/en-light-groups.png`), app (`output/graduation-stage-4a/device/en-dark-app.png`). PermissionClassificationTest and ViewModel tests cover mixed group flags and refresh. | Verify system Back and focus after rotation. |
| 15 | Review camera impact before opening Settings. Recover if the shortcut fails. | Camera (`output/graduation-stage-4a/device/ar-dark-camera.png`), manual steps (`output/graduation-stage-4a/device/en-light-steps.png`). UI tests check the package and guidance. | Change a real grant and refresh manually. |
| 16 | Read a declaration without assuming enablement or installer trust. | Access (`output/graduation-stage-4a/device/ar-dark-declarations.png`), source (`output/graduation-stage-4a/device/en-light-source.png`). Unknown source and enabled service have distinct labels. | Verify Android category names and OEM destinations. |
| 17 | Identify the host in a sample link, then find manual developer instructions. | Safety guide (`output/graduation-stage-4a/device/ar-dark-device-safety-guide.png`), manual tasks (`output/graduation-stage-4a/device/en-light-device-steps.png`). Guidance stays separate from findings. | Read the example with TalkBack in both languages. |
| 18 | Accept or decline after reading visibility and bypass limits. Recognize a disconnected service. | Consent (`output/graduation-stage-4a/device/ar-dark-consent.png`), connection (`output/graduation-stage-4a/device/en-dark-disconnected.png`). AppLockScreenTest checks both decisions and the service guide. | Deny access, return, reconnect and try a blocked launch. |
| 19 | Choose a PIN or pattern, confirm and retry after an error. | PIN (`output/graduation-stage-4a/device/ar-dark-pin.png`), pattern (`output/graduation-stage-4a/device/en-dark-pattern.png`), cooldown (`output/graduation-stage-4a/device/en-dark-cooldown.png`). Gesture, cancellation, semantic completion and countdown tests remain in place. | Exercise physical tracing, accessible completion and rotation. |
| 20 | Separate biometric unlock from reset. Read replacement and loss consequences before creating a code. | Recovery options (`output/graduation-stage-4a/device/en-dark-options.png`), reset (`output/graduation-stage-4a/device/ar-light-reset.png`). Gallery code is a static test value. | Test biometric cancellation, code replacement, interruption and reset on disposable data. |
| 21 | Select an app, recognize a challenge and check removal scope before disabling. | Choices (`output/graduation-stage-4a/device/ar-dark-manage.png`), challenge (`output/graduation-stage-4a/device/en-dark-challenge.png`), removal (`output/graduation-stage-4a/device/ar-dark-disable.png`). Tests check dispatch and disabled controls. | Verify enforcement, app switching, background return, recent authentication and deletion. |

### Verification and limits

The test gallery uses Compose and Robolectric native graphics on API 28. Standard Arabic and English fixtures use 390 × 844dp. Selected paths also use Arabic at 320 × 640dp with 2× text, English at 320 × 640dp with 1.6× text and Arabic at 800 × 360dp landscape. Both themes use one layout. The B2 still includes simulated system bars. The Android view includes the actual date and separate refresh scope. At enlarged text, the panel makes room for labels by dropping decorative art. The camera, permissions and App Lock examples use synthetic data only.

The main verification run (`output/graduation-stage-4a/device/final.log`) used the offline Gradle wrapper, one worker, the low-memory test script and a disposable Gradle process with a 960 MB heap. A previous combined run slowed down in garbage collection during lint and was stopped. No system memory settings changed. The debug assembly and selected tests cover permission inspection, App Lock, security results, the Home and navigation regressions, merged Device copy, permission classification and design-system contrast. The seven XML result groups contain 141 passing tests with no errors, skips or failures. The style check (`output/graduation-stage-4a/device/ktlint.log`) used ktlint 1.8.0 and the project baseline on 540 hash-verified inputs in an isolated folder to avoid the existing junction problem.

Review caught a false first-use message on storage failure, two tests that tapped below the viewport, a shifting pattern grid and artwork crossing the longer disconnected-service label. The retry panel, scroll assertions, reserved status space and bounded illustration address these cases. A final narrow English check found a split filter label. The updated filters (`output/graduation-stage-4a/device/narrow-en-light-manage-filter.png`) wrap as whole controls. The added interaction check selects the unselected filter and verifies only the expected app remains. Filter verification (`output/graduation-stage-4a/device/filters.log`) passed the App Lock tests, debug APK assembly and affected lint tasks. The 16 Android debug lint reports contain zero errors, 23 warnings and two hints. The gallery packager verified 264 images. A Node check with a minimal DOM substitute exercised all 132 light/dark pairs, both arrows, size selection and B2 comparison.

ADB reported no attached handset. Device acceptance, OEM behavior, real service enforcement, screen-reader order, keyboard and motion behavior, interruption, rotation, process recreation, participant comprehension and release validation remain open. No models or detector evaluations are part of this increment. Stage 5 remains paused.


<a id="final-review"></a>
## 4A.7–10 · Integrated review · 16 December 2026

The offline gallery (`output/graduation-stage-4a/final/SecureX-4A.html`) contains the implemented Compose views. Use the journey tabs, search, language, theme and size controls. Open a screenshot to enlarge it. Capture index (`output/graduation-stage-4a/final/captures.json`) records the source PNG and SHA-256 for each example. The [concept](../../new%20designs/stage-4a/art-direction/README.md) remains a separate reference. Examples use synthetic data. An available diagnostics endpoint or a reputation response in a fixture says nothing about the installed configuration.

### How the pieces fit

- **Network** keeps the live connection, last saved check, current VPN and draft selections separate. Overview owns activation and Stop. Links from Activity and the editor return to Overview. Router settings and Private DNS have separate targets. Native Canvas draws speed lines and the orbiting globe without encoding a speed grade, user location or test progress. The trace and country silhouette use their own measured inputs.
- **Content** uses the approved asymmetrical tool layout. On larger text, full-width rows replace the paired tiles. The empty root postpones its inactive submission area until typing so the other checks stay discoverable. Entering text exposes the disclosure and explicit action together. QR permission uses the camera framing marks. Decoded links remain closed. A dedicated APK header groups the chosen file, fingerprint motif and finding. The file comparison scope remains in the summary, with technical references below it.
- **Navigation** stays in the app module. A message link moves through a transient, single-use input. The typed URL route carries only the QR flag. The [host journey test](../../app/src/test/kotlin/com/securex/FinalJourneyRenderTest.kt) uses the message detail fixture, a small navigation graph, production URL route and ViewModel, and test doubles. It checks the exact encoded query and fragment, consumption, host and zero detector or history calls before submission. This test uses the local configuration. Separate fixtures show the online disclosure. Android sender and task-stack behavior still need a phone.
- **First use and Settings** let a user finish without granting access. The camera card has a secondary action. Continue stays primary. The history preference and saved health data have different state, confirmation and deletion paths. The prompt, retained data, cancel and delete controls share one scroll area. A failed read never authorizes a write. A stale confirmation cannot survive a reload.

### Page evidence

Entries 03–04, 05–10 and 11–21 are recorded in the Home, [Results](#results) and [Device](#device) sections above. The remaining rows give the expected action and observed host behavior. Fixture names refer to the searchable gallery or the cited test. Every row still needs the indicated hardware or human check. All 49 items are covered at implementation level.

| ID | Host exercise and observed behavior | Evidence | Next device check |
|---|---|---|---|
| 01 | Welcome leads to optional setup with a single Next. | First use / Welcome, NativeConsumerGalleryRenderTest | Check first-launch insets. |
| 02 | Decline all access or encounter a Settings failure and still finish. Busy state blocks repeated saves. | Optional access, OnboardingAccessTest, OnboardingViewModelTest | Decline real dialogs, restart and run the first check. |
| 22 | Overview separates the current link and last check, with refresh scope before the tap. | Network / Connected now, WorkspaceTest | Switch transport without refreshing. |
| 23 | Basic and optional tests stay distinct. Saving options alone starts nothing. | Test options, NetworkScreenTest | Check cancellation of both prompts. |
| 24 | Refresh, router and HTTPS stages have distinct progress. Cancellation stops work. | Checking, Router test, HTTPS test, NetworkTestSessionTest | Interrupt during each stage. |
| 25 | Open Wi-Fi gets a connection action. Sign-in gets help. | Open Wi-Fi, NetworkToolsReviewTest | Test a captive portal. |
| 26 | Unknown strength, offline and save failure avoid positive conclusions. | Strength unknown, Offline, Save failed, Earlier concern | Check timestamps after reconnect. |
| 27 | A proxy and certificate failure have distinct advice. Facts expand. | Proxy detected, Certificate review, Connection facts | Check router advice and return. |
| 28 | Stopped and denied states do not claim protection. Consent explains replacement and Overview owns Stop. | VPN access declined, InternetAccessReviewTest | Deny, approve, stop and check actual connectivity. |
| 29 | Rule preview distinguishes saved and edited choices. Undo restores saved choices only. | Edit rules, Blocking stopped, InternetAccessViewModelTest | Switch modes and interrupt a save. |
| 30 | Device rate and permission-dependent totals are separate. Access failure keeps controls reachable. | Activity, InternetAccessReviewTest | Revoke usage access during Activity. |
| 31 | Selecting an interval exposes units. Blocked observations have a separate view. Drafts prevent conflicting changes. | Selected interval, App usage, Blocked attempts, NetworkProtectionRenderTest | Confirm text equivalents with TalkBack. |
| 32 | Tools opens device discovery. Partial results distinguish the phone and visible peers. | Tools, Visible devices, NetworkToolsReviewTest | Check authorized discovery and return context. |
| 33 | Unavailable services leave local rates and addresses labeled. Samples show a trace and egress country. | Speed test, Public IP, Local addresses | Check long IPv6 copy and system clipboard feedback. |
| 34 | Lookup consent, sign-in, waiting and results have different actions. Timing appears on expansion. | DNS lookup, Lookup consent, Answer details | Check real default-network change. |
| 35 | Provider choice changes the host copied. Router guidance is a separate route. | Private DNS, Router settings, NetworkToolsReviewTest | Verify OEM Settings labels. |
| 36 | Paste is explicit. Host, exact input and disclosure precede submission. | Review destination, UrlScannerScreenTest | Check IME and paste with mixed scripts. |
| 37 | Replacement input invalidates pending work and resets draft position. Routes avoid raw arguments. | Shared draft, UrlScannerViewModelTest, NavigationShellTest | Send twice from another app, Back and process death. |
| 38 | A match, no match and unavailable check have distinct guidance and visible limitations. | Phishing signal, No match, Online check unavailable | Verify configured service and offline transitions independently. |
| 39 | Denial and revocation retain manual recovery. | Camera access, Permission declined, QrScannerScreenTest | Real camera permission, focus and rotation. |
| 40 | Long destination stays closed. Full text, disclosure and button are scrollable. Unsupported codes offer retry. | Disclosure, Submit action, Unsupported code, FinalJourneyRenderTest | Test the real viewfinder and TalkBack order. |
| 41 | Message entry explains pasted text. Errors preserve a recovery route. | Message input, Invalid share, SmsScannerScreenTest | Check keyboard resizing and cancellation. |
| 42 | Sender remains unverified. Explicit review opens an exact draft without analysis. | Exact link, Separate draft, FinalJourneyRenderTest | Repeat with real share and Back. |
| 43 | Chosen publisher is scoped to the reference. Working state reports the stage. | Publisher selection, Reading, ApkInspectionViewModelTest | Interrupt file selection and retry. |
| 44 | Exact match warns. Miss retains limits. Unreadable files offer another choice. | Known match, No match, Unreadable file | Verify document provider loss. |
| 45 | Inline theme and language changes disable while saving and support retry. | Theme previews, Language, ConsumerSettingsTest | Change locale with nested navigation open. |
| 46 | Four access rows open their owning control. Opening grants nothing. | Access setup, ConsumerSettingsTest | Check OS destinations. |
| 47 | Off, paused, empty, error and expanded host history differ. | Saved links, Retained entries, Link details, HistoryScreenTest | Check dates across a day change. |
| 48 | The two confirmations name what survives. Cancellation and stale confirmations preserve data. | Phone check choices, History choices, DataControlsScreenTest, HealthDataViewModelTest | Cancel, delete each independently and reopen. |
| 49 | Help expands into privacy, About and replay. Full policy expands separately. | Help expanded, Full policy, About, ConsumerSettingsTest | Check reading order and replay return. |

### Integrated design assessment

Side-by-side examples (`output/graduation-stage-4a/final/comparisons.html`) cover seven problem areas from the earlier audit. The examples are task comparisons. Dates, findings and screen sizes vary. They support a design review only.

| Entry question | Observed path | Refinement risk |
|---|---|---|
| Home — what needs attention? | The attempt or lock finding leads. The other action, gaps and All results sit with the saved outcome. | Enlarged text still requires scrolling to later actions. |
| Device — where do I manage access? | Inspection, app grants and App Lock are separate from the check. | People may confuse a selected app with enforced locking. |
| Network — what is active now? | Overview owns live status and activation. Activity shows use. Tools owns optional diagnostics. | The name Scan network still needs its scope explanation. |
| Content — how do I check this item? | Link starts inline. QR, message and APK have independent touch targets. | The link form takes the most space, especially with a keyboard. |
| Settings — what can I change or remove? | Appearance, access, retained data and help have separate destinations. | Help requires an extra tap. Confirm people find the policy. |

The ten Home cases were revisited against the earlier captures and regression tests. First visit offers Start, read failure offers Retry, running shows the current attempt, one urgent finding leads to its own review, and two findings keep independent scopes. Limited evidence names the gaps, zero actions stays scoped, a previous issue retains its observation, and failed save separates the previous check. Verification belongs to the requested recheck. Its feedback does not replay as a new Home event.

**Eight craft checks.** Cairo and Manrope keep outcome and metadata weights separate. Spacing groups reasons with their actions. Solar icons and focused art identify tools. Light and dark use the same layout tree and status text roles. Gold marks primary actions while destructive controls retain explicit scope. Motion and return focus need handset review. Arabic hosts retain LTR treatment, large type reflows and the Network selector wraps whole options. Distinct theme miniatures, the camera brackets, chart, globe, fingerprint and state-specific empty/error treatments bring variety to inner screens. The independent controls still need tactile and screen-reader review.

**Usability review.** Status visibility improved when saving failed and during refresh. Everyday labels replace the erroneous Device instruction. Back, Undo and Cancel preserve user control. Consistent focused headers and All results improve recognition. Consent next to submission and separate deletion choices prevent unintended actions. Direct tool shortcuts reduce steps. Collapsed versions simplify the result. Retry, manual entry and settings fallbacks support recovery. Help concentrates deeper explanations. The ten heuristics expose remaining tradeoffs in the table above. This review assigns no score or participant outcome.

### Regression walkthrough and participant preparation

The [graduation cases](../graduation/README.md#regression-cases-to-make-executable) map to GraduationHealthTest, HealthEvidenceConsistencyTest, Phase8ProjectionTest, HealthTimelineChangesTest, HealthRefreshSharingTest, HealthRefreshIntegrityTest and GraduationStorageTest. These cover absent versus unreadable data, six decisions versus eight context observations, grants and declarations, historical evidence, action grouping, Wi-Fi and lock transitions, explicit recheck, cancellation, failed saves, overlapping requests and deletion. Network and Content use the host tests above. NavigationShellTest covers clean start, coded restoration, tab ownership and repeated-share routing in a test shell. The Android instrumentation sources compile. Actual cross-app process restoration remains open.

For the internal walkthrough, the expected responses are the lock finding with its open gap, the earlier dated result after a failed write, All results followed by Back to the filter, active rules distinguished from edits, a separate link submission after message review, and the same task under a changed configuration. The narrow Network label and the QR footer were concrete problems found during review. See the [study script](../testing/navigation-action-center-study.md#stage-4a-rehearsal) for neutral prompts and observation fields. No participant ran this study.

### Verification record

- The full Gradle run (`output/graduation-stage-4a/final/final-check.log`) passed `assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test lintDebug :app:compileDebugAndroidTestKotlin`. The 145 XML suites report **645 passed, zero failed, zero errors, zero skipped**. Tasks with no source contribute no tests. The existing detector boundary tests do not evaluate models.
- The last Network run (`output/graduation-stage-4a/final/network-final.log`) repeated its 80 tests, lint and debug assembly after reordering an optional Compose modifier. Those tests are included in the 645 total. The 16 debug lint reports have zero errors, 23 warnings and two hints. Outstanding categories include quantity wording, unused resources, locale packaging, API-level cautions, Compose conventions and Kotlin suggestions. ktlint 1.8.0 (`output/graduation-stage-4a/final/repo-style.log`) passed against the repository baseline over 552 hash-matched style inputs copied into a separate directory to avoid the existing inaccessible junction. Git whitespace checks passed for the touched tracked paths.
- Early runs hit native memory pressure, then exhausted temporary disk space. Two truncated Gradle test-result directories were isolated and regenerated. The successful run used offline mode, one worker, a 920 MiB Gradle heap, the repository low-memory test script, temporary storage on a drive with space and a 240 MiB app test worker restarted per class. System memory settings were unchanged. Host test repairs cover the current result wordmark, grouped timeline timestamps, optional USB event, pinned setup action and scrollable QR disclosure.
- Merged resources (`output/graduation-stage-4a/final/merged-resources.txt`) were checked with aapt2 on the debug APK. This includes Arabic and English VPN conflict, denied access, QR entry, APK warning, optional setup, retention and link submission text. The packaged debug APK (`app-debug.apk`, local build) has SHA-256 `F8ABC0A55CA3EFC3F90B43AC67B0F869393552EAE3AE133211DD24236BA42A01`.
- [Gallery packager](../../new%20designs/stage-4a/art-direction/final-gallery.py) collected **1,082 native captures across 177 states and 14 sections**. These include closely related scroll positions. It uses lossless WebP for offline viewing. The source hashes matched after the final rerun. A Node DOM substitute exercised all 1,082 entries, search, enlargement, previous, next and close. A compact selection was checked at 390 and 728 CSS pixels. Review sampled the native images visually. The count does not imply individual human review of every render or a complete cross-product of configurations.
- No handset was connected in ADB. Real camera, permissions, VPN enforcement and restoration, App Lock, cross-app repeated share, process death, rotation, insets, keyboard, TalkBack, reduced motion, OEM Settings, participant evidence and release checks remain open. No Stage 5 work was started.

## Refinement review · 16 December 2026

The [49-task audit](../audits/2026-12-16-stage-4a-refinement.md) explains the decisions and the remaining weaknesses. Open the before and after viewer (`output/graduation-stage-4a/polish/side-by-side.html`) or all native screens (`output/graduation-stage-4a/polish/SecureX-4A.html`) without installing the APK. This follow-up stays inside Stage 4A.

### Why the UI changed

- A verdict is the conclusion of a policy. A lookup returning no match is only one piece of evidence. ContentDecision chooses the shield and surface from the verdict. ContentDestination puts the parser's actual host in a separate LTR field for direct, shared, QR and embedded message links. An unavailable online check lets the person start over without sending anything.
- The Home progress bar counts processed observations, including unavailable readings. It becomes indeterminate during saving. The last stored result, its findings and older unresolved alerts have different meanings. A failed write keeps the old evidence dated and separately actionable. A regression test caught the loss of the explanation for retained alerts, which was restored.
- Network separates completion of basic checks from unanswered optional tests. A rejected certificate remains the lead, with any positive note scoped explicitly to the basic readings. The retained example now runs two fixture assessments instead of advancing the clock on an unchanged reading.
- SecureXObservation draws an axis at logical start using the measured row height. Its layout grows with the translation. Recheck comparisons, events and the site/path example share this component. SecureXStepPair is used only for two real stages. It never represents authentication success.
- PermissionRelationship distinguishes reported access, requests and missing observations. The internet editor compares the proposed effect with the saved effect independently of membership in a block or allow list. No new service, detection policy, stored field, permission, telemetry or network operation was added.

### Evidence from this pass

The build and tests ran in batches with one Gradle worker. Initial runs encountered Windows memory pressure. Separate app and Network test processes and smaller heaps resolved it without system changes. During iteration, assertions also caught stale result copy and a missing historical explanation. See the final focused build (`output/graduation-stage-4a/polish/confirmed.log`), app tests (`output/graduation-stage-4a/polish/app-tests.log`), lint (`output/graduation-stage-4a/polish/lint.log`), style (`output/graduation-stage-4a/polish/style.log`) and combined XML counts (`output/graduation-stage-4a/polish/results.txt`). These counts cover the most recent successful results per suite, including up-to-date tasks. No test was counted twice.

- Debug APK assembly and Android test source compilation succeeded. **650 host tests in 145 suites passed**, with zero skipped, failed or errored. The 16 lint reports contain 23 warnings and two hints, with zero errors. Categories include quantity wording, API usage, resources, locale delivery and Compose conventions. ktlint 1.8.0 passed against the existing baseline on 555 verified mirrored inputs.
- Capture matrix (`output/graduation-stage-4a/polish/matrix.txt`) covers 1,090 images, 178 states and 14 sections. All 545 theme pairs have matching viewport dimensions. Pixel changes can include fixture data, dates or scroll position. A scripted DOM substitute checked all gallery entries and navigation, including search and enlargement. Visual review sampled the regenerated images, including Arabic 360 dp and 2× text. Full on-device geometry and contrast are still open.
- The APK (`app-debug.apk`, local build) SHA-256 is `74c2fe6f7986025f00317cf4ac4f8390eed9e07e54417f2e6af7014c337b4b66`. Host captures and fake inputs do not evaluate ML performance.
- ADB returned no connected devices. Real camera, permission prompts, App Lock, biometric recovery, VPN enforcement, live network behavior, repeated cross-app shares, rotation, process death, TalkBack, reduced motion, keyboard, insets and participant comprehension remain unverified. Stage 5 and release validation were not started.

Rebuild the offline evidence after the native tests with `py "new designs/stage-4a/art-direction/final-gallery.py" --refined` followed by `py "new designs/stage-4a/art-direction/compare-refinements.py"`. Keep the previous self-contained gallery and index for comparison. The render suites refresh the shared PNG directories.

## Functional output and daylight · 16 December 2026

See the [functional review](../audits/2026-12-16-stage-4a-function-and-light.md), paired screens (`output/graduation-stage-4a/daylight/review.html`), full gallery (`output/graduation-stage-4a/daylight/SecureX-4A.html`) and test register (`output/graduation-stage-4a/daylight/tests.csv`). This work stays within Stage 4A.

- Internet access membership and effective permission differ in block-selected mode. The editor uses the same effective rule for counts, filters and row descriptions. A delayed activation also checks the current session state.
- APK callbacks can arrive in a new coroutine after cancellation. Checking the original request protects the file name and progress of a later selection.
- An unavailable reputation lookup can mean disabled configuration, withheld user information or an outage. The UI offers a retry only when it can run. An exhausted quota remains separate. No result becomes a pass because an external source was unavailable.
- The illustration palette now follows the app theme. Its accents are distinct from the gold action gradient. The artwork exporter derives the light orbit from the same source, with the same alpha mask and dimensions. The live camera preview retains a dark backing. The component tree, font scale, navigation indicator and gold X are shared.
- Run the native rendering suites before `py "new designs/stage-4a/art-direction/final-gallery.py" --daylight`. Preserve the earlier offline gallery and hash index. The PNG folders are shared between render runs. The exporter streams the encoded image map to limit peak memory.

### Resource recovery

The interrupted Gradle run did not produce a valid final app test report. I cleared disposable Android test runtimes and cached Gradle task outputs, retained offline dependencies and prior previews, then checked C, D and E before resuming. I disabled Gradle build and configuration caching for the resumed batches. The local verification guard requires 1 GiB free to start and checks a 768 MiB reserve during the run. Check the system drive as well as the workspace and temporary drive. Windows can grow its page file while Java is running. No Windows memory settings or T3 databases were changed.

The first guarded run encountered the system-drive reserve. The smaller app worker passed 17 suites, then two multi-SDK suites exceeded its heap. I reran those two in isolation with a 256 MiB worker and a 324 MiB Gradle heap. The combined app reports (`output/graduation-stage-4a/daylight/app-suites`) use one successful result per class. See feature and core checks (`output/graduation-stage-4a/daylight/build.log`), app batch (`output/graduation-stage-4a/daylight/app-lean.log`), isolated rerun (`output/graduation-stage-4a/daylight/multi-sdk.log`) and combined results (`output/graduation-stage-4a/daylight/results.txt`).

### Final evidence

- Debug assembly, Android test source compilation and APK archive integrity passed. The current debug APK SHA-256 is `6f3fe2839a99d01dec4a7d323c8071f33b3c3c2eb1da2cf07f9f662a34d315e2`. The latest successful results per suite total **659 host tests in 145 suites**, zero failures, errors or skips. Nine tests were added.
- Lint (`output/graduation-stage-4a/daylight/lint.log`) succeeded across 16 reports with zero errors, 23 warnings and two hints. The ktlint check (`output/graduation-stage-4a/daylight/style.log`) passed against the baseline on 555 verified inputs. Changed Kotlin files still matched the checked copies after the server restart.
- The capture register (`output/graduation-stage-4a/daylight/matrix.txt`) includes 1,090 native host renders, 178 states and 14 journeys. The 545 theme pairs share viewport dimensions. Compared with the previous pass, 424 light hashes changed and all 545 dark hashes stayed identical. A scripted check exercised all gallery entries, captions, search, enlargement and navigation.
- ADB listed no phone. Real permission, camera, service, VPN, authentication, repeated shares, rotation, process death, keyboard, motion, TalkBack and participant checks remain open. The generated diagnostics host is empty. Screens showing live speed or public IP are synthetic examples. The gallery and app tests make no prediction accuracy or release-readiness claim.

## Home artwork and interactions · 16 December 2026

Open the focused comparison (`output/graduation-stage-4a/finish/review.html`) to switch between examples, Arabic and English, and dark and light mode. The full gallery (`output/graduation-stage-4a/finish/SecureX-4A.html`) also includes the captured large-text and landscape layouts. A single image in the comparison means the earlier gallery did not include that state.

### How the screen reflects the result

- The Home illustration is a packaged image. Compose selects it from the same assessment that supplies the headline and action. Screen lock comes first when both a missing lock and a Wi-Fi concern exist. The Wi-Fi concern remains separately available. Open Wi-Fi and WEP share a router with different explanations. These are the two kinds of priority finding supported by the current policy. A future unmapped finding gets a generic review action instead of being labeled open Wi-Fi.
- The lock previously nearly touched the lower-left edge of the shield. The updated source drawing moves it inward and gives the rim more visible depth. The inspection, uncertainty, error and completion symbols use the same angle. The illustrations are rendered ahead of time at four Android densities. No scene runs on the phone.
- The APK package and lens identify a file comparison. The warning lens is reserved for a known fingerprint match. An unavailable comparison and a catalog miss remain separate. The publisher icon follows the publisher check independently. Only a matching package and signer get the checked shield. The three progress segments follow the inspector callbacks. Their positions give the current step, not an estimated percentage.
- The shared nested header keeps a 48 dp Back target. The QR access illustration shows the orbit's fade. The live preview still uses a dark surface. Link, message and APK details use the shared disclosure control. Technical detail stays optional while the warning remains visible.
- A Compose dialog opens its own Android window. The measurement capture exposed an Arabic title aligned to the left. Passing the caller's layout direction into the dialog fixed the icon and title alignment. The render test now checks which half of the dialog contains the heading, clicks Cancel and verifies zero starts. Separate interaction tests cover confirmation and enlarged Arabic text.

### Reproducing the review

Run the native render suites after exporting the artwork and before building the offline review. Use `py "new designs/stage-4a/art-direction/final-gallery.py" --finish` and then `py "new designs/stage-4a/art-direction/compare-finish.py"`. The second command reads the saved daylight and finish galleries. It can compare them even after another test run replaces the shared PNG folders.

### Verification and limits

- App and Network (`output/graduation-stage-4a/finish/flows.log`), feature and core tests (`output/graduation-stage-4a/finish/checks.log`) and final assembly, rendering and lint (`output/graduation-stage-4a/finish/packaged.log`) passed. The test register (`output/graduation-stage-4a/finish/tests.csv`) uses one result per suite across the batches. **664 host tests in 146 suites passed** with zero failures, errors or skips. Android test sources compiled. The 16 lint reports have zero errors, 23 warnings and two hints. Kotlin style (`output/graduation-stage-4a/finish/style.log`) passed against the existing baseline on 556 verified inputs.
- A disk guard interrupted a batch on the former temporary drive. Subsequent runs used C for scratch files and E for the workspace and Gradle home, with a 1 GiB start check and a 768 MiB runtime reserve on both. A package comparison caught five stale artwork files during export. After rebuilding, the archive passed integrity checks and all 60 packaged illustration files matched the source bytes. See the results and APK checksum (`output/graduation-stage-4a/finish/results.txt`).
- The capture register (`output/graduation-stage-4a/finish/matrix.txt`) covers 1,128 host renders across 184 states and 14 journeys. The 564 theme pairs match in viewport dimensions. Automated checks covered source hashes, image bounds, review controls and gallery navigation. Visual review sampled the states, including larger text. The focused review has 21 examples in both languages and themes. The full gallery retains four Arabic-only Network examples.
- No phone appeared in ADB. Real system dialogs, camera, file picker, permissions, TalkBack, authentication, VPN, live diagnostics, repeated shares, rotation, process death, keyboard and insets still require device testing. These examples use synthetic data and make no claims about detection accuracy or participant comprehension. No change to detection, consent or prioritization policy was made.

## Final functional review · 17 December 2026

See the [assessment and phone walkthrough](../audits/2026-12-17-stage-4a-acceptance.md) and fresh host results (`output/graduation-stage-4a/acceptance/results.txt`).

Calling Job.cancel() requests cancellation. A callback can still return a value. The shared diagnostic read checks whether its caller is active before returning control to the part of the view model that publishes the result. It propagates cancellation and maps a failed reading to the tool's existing unavailable state. A missing measurement never becomes zero. DNS also checks the request before starting the follow-up facts read. Refresh invalidates prior facts and disables lookup until the new facts arrive.

The default-link callback now invalidates public IP, speed and discovery state when the current network changes or disappears. Duplicate availability and delayed loss of an earlier link leave the current observation intact. The callback uses the existing in-memory Android Network handle. No identifier is written to storage. The saved health assessment remains separate.

Five failing regression cases were reproduced and repaired. All 672 host cases passed on a full rerun, with eight added tests. The debug APK assembled and its signature verified. All 1,128 regenerated screenshots matched the previous review. Physical checks and participant comprehension remain open. Stage 5 has not started.

The machine began below the working-space reserve. I removed expired Gradle temporary files and configuration caches, used lossless file compression on selected generated files, and kept earlier galleries with matching hashes. Temporary test files used C. Only one Gradle worker ran, with the existing reserve check on C and E. Check free space again before the next build. No operating-system memory setting was changed.
