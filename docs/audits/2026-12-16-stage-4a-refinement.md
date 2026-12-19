# Stage 4A refinement review · 16 December 2026

## What changed

Start with the paired screens (`output/graduation-stage-4a/polish/side-by-side.html`) or the full offline gallery (`output/graduation-stage-4a/polish/SecureX-4A.html`). The first compares the last 4A work with this pass. The second includes Arabic, English, both themes and the recorded stress layouts. All examples use synthetic data.

I reviewed the 177 existing states as a set, traced the outputs and actions in the affected Compose flows, and reviewed a selection of fresh renders at phone and stress sizes. The 49 tasks below follow the [December 15 assessment](2026-12-15-stage-4-design-assessment.md). Several tasks share a page. A single capture may show only the top or the scrolled position. No handset or participant was available. The review covers visible behavior and host test evidence, excluding URL and SMS model quality.

The biggest changes concern the decisions a person has to make. A failed save now separates earlier warnings from the unsuccessful attempt. The destination name stays together with the verdict in all three link paths. A network test can explain missing optional evidence even after the basic check finishes. The permission detail connects the selected app to a specific capability and its last observed grant state.

## Page and feature review

### Getting started and reading results

| Task | Design decision and output check |
|---|---|
| 1 · Welcome | Kept the orbit and single Next action. The two-step marker shows how far setup goes. |
| 2 · Optional access | Second step ends at Home. Denial or skipped permissions must leave Continue usable. Saving and retry stay separate from permission requests. |
| 3 · Main navigation | Retained the five labeled destinations, left wordmark and focused Back paths. Check nested traffic and shared input ownership in NavigationShellTest. |
| 4 · Quick checks and Home | Kept direct links to all four tools. Progress uses processed observations, including unavailable readings. With no total or while saving the bar is indeterminate. Failed attempts retain the dated previous result and explicitly earlier alerts. |
| 5 · All results | Larger labeled symbols explain the segmented strip. Multiple missing checks get individually named rows on Home. Only the six decision checks occupy segments. No percentage or overall security score. |
| 6 · Device and protection detail | Kept the device-specific scan and scoped findings. Optional checks and current findings occupy separate groups. |
| 7 · Finding filters | Preserved category-specific empty states and Next navigation. A zero count cannot close a historical issue or convert missing evidence into a pass. |
| 8 · Finding and handoff | Connected numbered Android steps replace loose, separated lines. System Settings remains a handoff. Opening it cannot resolve an issue. |
| 9 · Recheck | A connected before/latest pair emphasizes the new reading with larger type. Dates, unchanged, missing and network-only readings stay explicit. |
| 10 · Changes | Events now share a visual axis within each dated scan. Old assessment rules stay labeled. Event times are observation times. |

Evidence includes AttemptPriorityTest, ConsumerDashboardRenderTest, HomeScreenTest, ResultJourneyTest, VerificationScreenTest, OnboardingAccessTest and NavigationShellTest. Actual cross-app return, focus and restoration need handset review.

### Device and App Lock

| Task | Design decision and output check |
|---|---|
| 11 · Device landing | Preserved the illustrated first check and saved finding entry. A read failure exposes retry. |
| 12 · App access entry | Kept explicit inspection and the distinction between the current list and the saved health overview. |
| 13 · App search | No-match states offer Clear search. Clearing edits the query only. A filtered list is never evidence that other apps are absent. |
| 14 · Groups and app detail | Group lists use reported grants. Unknown grant state gets its own visual cue and text, separate from requested access. |
| 15 · Permission detail | A dedicated diagram pairs app icon, grant marker and permission. The purpose sentence describes a possible use. No claim that the app used a permission. |
| 16 · Special access and source | Kept reported enabled states separate from declarations. Installer attribution remains informational. |
| 17 · Protection guide | The example now separates the site name from the page path and highlights the same site inside an LTR link. Connected steps also apply to system guidance. |
| 18 · Lock consent | Preserved the access disclosure, optional activation and denial path. No automatic settings launch. |
| 19 · Create and confirm | Two actual credential stages have a visual step marker. The pattern surface has distinct touch positions. Unlock challenges exclude setup progress. Cooldown and error messages remain visible. |
| 20 · Recovery | Preserved one-time recovery display and separate reset confirmation. Neither a failed read nor cancellation may reset protection. |
| 21 · Manage and disable | Connected, disconnected and blocked service states have distinct imagery or color plus explicit text. App selection and access status stay separate. Disabling still requires confirmation. |

Evidence includes PermissionInspectorScreenTest, PermissionInspectorViewModelTest, AccessGalleryTest, AppLockViewModelTest, ProtectionGalleryTest, PatternGeometryTest and LockInputFeedbackTest. Real accessibility service binding, biometrics, cooldown after interruption and OEM settings remain device checks.

### Network

| Task | Design decision and output check |
|---|---|
| 22 · Overview | Preserved the live connection, saved assessment and access controls as separate sections. Overview owns activation and Stop. |
| 23 · Options | Kept separate consent paths for HTTPS and local router tests. No new permission or endpoint. |
| 24 · Scan progress | Retained the actual work stage and Cancel. No simulated countdown. |
| 25 · Network result | The lead now distinguishes review, incomplete and completed states with illustrations. An inconclusive requested test cannot get an unqualified completion headline. |
| 26 · Limited, offline, failure and previous | Replaced a misleading timestamp-only preview with two consecutive fixture scans. Open Wi-Fi followed by unknown strength preserves the older alert without claiming the second reading is open. |
| 27 · Router, certificate and proxy | Review takes priority over an unanswered test. Connection advice and router advice retain different destinations. A configured proxy remains an observation. |
| 28 · VPN | Kept the scoped consent page and denial recovery. The editor's return action goes to Overview. |
| 29 · App rules | Counts and a proportional bar describe visible apps across the full rule preview. Active rows compare current and pending effects only where they differ. Selection still means membership in the selected mode. Undo does not start a VPN. |
| 30 · Activity | Preserved live speed and Android interval totals separately. Missing usage access leaves the active controls reachable. |
| 31 · App traffic | Kept time selection and blocked attempts separate from transferred bytes. The shortcut cannot overwrite an existing draft. |
| 32 · Tools and visible devices | Retained the dedicated shortcuts, explicit search confirmation and partial discovery language. |
| 33 · Speed and public address | Kept the measurement instrument and region illustration. No service means no measured speed. A region is an estimate of the public address. |
| 34 · DNS and sign-in | The waiting state connects a device to a resolver with a single indeterminate bar. Answer and inconclusive states differ. The hostname and scope stay visible. |
| 35 · Private DNS and router help | Kept the selected provider's complete hostname, manual path and copy action. Android settings changes still need verification. |

Evidence includes NetworkScreenTest, NetworkRepairTest, NetworkToolsReviewTest, InternetAccessReviewTest, InternetAccessViewModelTest and NetworkTrafficPresentationTest. No claims about live resolver behavior, actual traffic interception, VPN enforcement or router behavior.

### Content and shared input

| Task | Design decision and output check |
|---|---|
| 36 · Link input | A dedicated destination inset shows the canonical host in LTR. Pasting and editing remain separate from submitting. |
| 37 · Shared content | Kept the shared draft and replacement behavior. The navigation tests cover repeat routing. Real sending apps and process recreation need a phone. |
| 38 · Link outcomes | Policy verdict selects the art. A match and an inconclusive result no longer look alike. Advice precedes secondary evidence. An unavailable lookup offers both explicit retry and a fresh draft. A no-match result still explains its limits. |
| 39 · QR permission | Preserved manual entry, camera recovery and explicit retry. Real focus, permission dialogs and decoding remain unverified. |
| 40 · QR destination | Host and original link are separate. Unsupported codes get an unresolved illustration. A decoded link stays closed and waits for the user's choice. |
| 41 · Message input | Kept explicit review and clear controls. Editing or clearing must prevent stale results resurfacing. |
| 42 · Message and embedded link | Inconclusive now has its own heading in both languages. Sender identity remains unverified. The embedded link shares the destination inset and preserves the exact link text. Opening the standalone draft sends nothing. |
| 43 · App file selection | Retained explicit picker, reference choice and real work stages. Cancellation and provider errors do not produce a report. |
| 44 · File outcomes | Unreadable and oversized files use different imagery. A known match retains the installation warning. A non-match preserves the reference count and limits. |

Evidence includes UrlScannerScreenTest, UrlScannerViewModelTest, QrScannerScreenTest, SmsScannerScreenTest, SmsScannerViewModelTest, FinalJourneyRenderTest, SharedAnalysisIntakeTest, ApkInspectionViewModelTest and ApkMalwarePresentationTest. Tests exercise interfaces and presentation. Detector accuracy and deployment readiness are outside this pass.

### Settings and privacy

| Task | Design decision and output check |
|---|---|
| 45 · Language and appearance | The type specimen follows the current language. Theme previews now have a compact mode explanation, replacing the unrelated lock illustration. Read failures leave preferences unavailable. |
| 46 · Access shortcuts | Kept explicit handoffs to camera, usage access, Network controls and App Lock. Opening the destination implies no grant. |
| 47 · History | Saving off and empty history use separate illustrations. Each row pairs a verdict icon with time and text. Entries lead, followed by retention information and the clear action. Technical versions expand on demand. |
| 48 · Data controls | Preserved separate health and link confirmations, cancellation, retry and consent failure behavior. Clearing history cannot change the saved preference. |
| 49 · Help, privacy, About and replay | Used distinct protection and inspection illustrations. Preserved the full policy, disclosures, limits and repeatable introduction. |

Evidence includes ConsumerSettingsTest, DataControlsScreenTest, HealthDataControlsTest, HistoryScreenTest, HistoryViewModelTest, PrivacyScreenTest and SettingsViewModelTest. Check system language changes, font scale and TalkBack order on the handset.

## Expert design rating

I used the same ten areas as the December 15 review. Four means the reviewed flows consistently meet the criterion. Three means they are generally sound with a specific recurring weakness. These are ordinal judgments from screens, code and scripted interactions. Participant comprehension, on-device reliability and protection accuracy require separate evidence.

| Criterion | Dec 15 | Refined | Reason |
|---|---:|---:|---|
| Visible status | 2 | 4 | Processed, saving, failed, earlier, inconclusive and complete have distinct visible states. |
| Everyday language | 2 | 3 | Short leads work well. DNS terminology and Android permission names still need explanation. |
| User control | 3 | 4 | Manual alternatives, separate submission, cancel, undo and clear are available in their relevant flows. |
| Consistency | 2 | 3 | Shared outcomes, host fields and step patterns are coherent. Some inner screens still mix footer actions and in-page actions. |
| Error prevention | 3 | 4 | Disclosure before submission, saved versus draft effects and separate deletion scopes remain visible. |
| Recognition | 2 | 4 | A user can see the destination, the affected app, the earlier observation and the next action without recalling a prior page. |
| Efficiency | 3 | 3 | Clear search and fresh drafts reduce recovery steps. Long app lists and reaching history deletion can still require scrolling. |
| Visual simplicity | 1 | 3 | Verdict, consequence and action lead. Large text and multi-gap results can push tools below the fold. |
| Error recovery | 2 | 4 | Retry, earlier evidence, settings fallback and manual QR entry preserve the meaning of a failed attempt. |
| Help | 3 | 4 | Connected steps, a concrete host/path example and contextual explanations support the task at hand. |
| **Total** | **23/40** | **36/40** | **9.0/10 as an expert design review.** |

The intermediate 8.25/10 was an informal estimate. This review does not establish a measured improvement in task completion. A few flows still depend heavily on scrolling at 2× type. The most valuable next check is a short phone walkthrough in both languages. Ask someone to identify the last successful scan after a failed save, locate the actual destination of a shared link, explain which app rule is active, and distinguish deleting link history from deleting phone checks. Record task outcomes only, following the [study guide](../testing/navigation-action-center-study.md).
