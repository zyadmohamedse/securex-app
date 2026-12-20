# Stage 4A · Functional assessment and light mode

16 December 2026 · Host test register (`output/graduation-stage-4a/daylight/tests.csv`) · Full screen gallery (`output/graduation-stage-4a/daylight/SecureX-4A.html`)

## What is ready to demonstrate

The best-supported path is a phone check, a finding, the suggested Android action, a recheck and the evidence of what changed. Include an unanswered check. For a shared link, show the actual destination, the explicit submit step, the verdict and its limits. Test these paths once on the discussion phone before relying on them.

The earlier 9/10 estimate concerned design. This assessment covers observable behavior and output. It includes Compose interactions, view models, policy, parsers, adapters and storage. A screen capture alone establishes no functional pass. Detector training, model integration and prediction accuracy are excluded.

### Gaps that affect the demo

| Priority | What I verified | Remaining work |
|---|---|---|
| High for live measurements | The generated debug resource `network_diagnostics_origin` is blank. The Network route checks that host. **Speed Test and Public IP cannot return live measurements in this build.** Local interface addresses can still appear. | Treat populated measurements in the gallery as examples. Live use requires the approved HTTPS service in [ADR-0020](../adr/0020-requested-network-measurements.md) and a phone test. |
| High for online link reputation | The adapter requires enrollment on a debug device. The host can test disabled, withheld, exhausted, unavailable and completed paths. | Verify an enrolled device and real quota reset. This is a separate service from the phishing model. |
| High for enforcement | No handset was connected. Tests exercise VPN state, policy and consent callbacks, lock state and credential storage. | Confirm VPN conflict, denial, start, update, stop and actual traffic. Check App Lock relock, biometrics, accessibility service lifecycle and recovery on the target phone. |
| High for input and recovery | Test frames, synthetic shares and controlled providers exercise app behavior. | Try a physical QR code, camera revocation, a real file picker, repeated external shares, Settings return, rotation and process death. Check that no old content reappears. |
| Medium for usability | The gallery covers both languages and themes, with selected stress layouts. | Test TalkBack, keyboard and insets, reduced motion and focus order. Ask a reader to identify the result, remaining uncertainty and next action. |

## Repairs from the functional review

Six targeted regressions failed in the initial run (`output/graduation-stage-4a/daylight/red.log`). Three additional tests cover missing counters, withheld links and cancellation. Severity describes impact on app output or interaction. No change was made to detection policy, consent, permissions, storage or the network endpoints.

| Situation | Earlier behavior | Expected and verified behavior after repair |
|---|---|---|
| Block-selected filter · medium | The state filtered by list membership. The screen reversed the filters to compensate. Other callers could disagree. | Both modes use effective access for filtering, preview totals and row descriptions. Editing membership remains separate from activation. |
| Duplicate activation · high | A repeated callback could request another start during an existing session. | Only an eligible, restored rule while off or failed can start. The test records one adapter start across repeated calls. |
| Cancelling an APK read · high | Late progress from the previous read could rename the next file. | The callback checks its original request before publishing a stage or name. The second selection retains its own identity. |
| Unconfigured reputation service · medium | An unavailable response offered a retry that could never go online. | The result explains the local configuration and offers another link. A configured service with a temporary outage still permits explicit retry. |
| Sign-in text in a link · high | The lookup was withheld, but generic outage copy obscured the reason. | The result explains why the address stayed on the phone. An integrated parser and view-model test checks the true host, zero lookup calls and unchanged quota. |
| Daily limit · medium | The result did not distinguish an exhausted allowance from a renewed one. | Retry disappears at the limit. A new allowance enables explicit retry and the prior result remains labeled as local. |
| Stale counters · medium | A limit reply without counters could retain a positive count. An older quota read could overwrite a newer result. | A missing counter after a lookup invalidates the previous allowance. A cancelled quota read cannot overwrite a fresh limit. No automatic URL resubmission. |

## Feature-by-feature output checks

The named suites map to individual tests in the register. Device limitations above apply to all rows.

| Journey | Expected output | Observed host evidence |
|---|---|---|
| First use | Optional access may be skipped. Finish only after a successful save. | ConsumerOnboardingTest and OnboardingViewModelTest exercised Continue, large text, repeated taps, cancellation and retry. Failed writes stayed in setup. |
| Navigation and sharing | Keep five destinations, the correct Back route and explicit submit. | NavigationShellTest and SharedAnalysisIntakeTest exercised repeat shares, pending setup, invalid streams and route restoration without raw content in arguments. |
| Home | Progress counts processed readings. Missing evidence limits coverage. Save failure keeps dated prior evidence. | AttemptPriorityTest, OverviewProjectionTest and ScanDashboardIntegrationTest separated saving from success. Unknown readings retained a finding. A fresh pass cleared it. |
| Results | Count only decision checks. Separate unanswered items, optional evidence and earlier concerns. | ResultJourneyTest and HealthEvidenceConsistencyTest kept missing evidence outside the pass count. Scope filters stayed within their category. No overall score. |
| Recheck and changes | Only a fresh matching save can resolve a finding. | VerificationControllerTest and VerificationScreenTest rejected Settings return alone, unrelated changes and cancelled proof. HealthTimelineStorageTest covered migration, rollback, 100-event retention and deletion. |
| Device | Distinguish visible apps, grants, requests and special capabilities. | PermissionInspectorViewModelTest and AppInspectionPolicyTest exercised search, refresh, timeout, failed reads and partial visibility. A declaration alone never established enabled access. |
| App Lock | Wrong or cancelled challenges must not unlock. Changes keep selected apps. | AppLockViewModelTest, AppLockRepositoryTest and LockServiceLifecycleTest covered mismatch, cooldown after reload, leaving during authentication, recovery failures and relock. |
| Network | Separate saved and live facts. Require opt-in before optional tests. | NetworkScreenTest and NetworkTestSessionTest covered sign-in, open Wi-Fi, proxy, VPN restrictions, certificate rejection, consent, failed saves and cancellation. Missing optional results stayed unverified. |
| App internet | Separate draft rules, saved effects and active blocking. Distinguish unknown activity from zero. | InternetAccessViewModelTest, InternetAccessReviewTest, FirewallRulesTest and TrafficSampleTest covered both modes, search, paging, undo, denial, updates and counter resets. Stop remains on Overview. |
| Diagnostics | Report partial discovery, absent measurements and DNS failures accurately. | NetworkToolsReviewTest, NetworkDevicesViewModelTest, DnsDiagnosticsTest and NetworkDiagnosticsProtocolTest exercised refusal, cancellation, empty answers, missing configuration and invalid replies. |
| Links | Show the real host, explain risk and distinguish missing evidence. | UrlScannerScreenTest, UrlScannerViewModelTest and StrictUrlReputationTest covered lookup availability, warnings, exact submission and history-write failure. An online miss cannot erase a local warning. |
| QR | Decode without opening, preserve the exact address and permit manual recovery. | QrFrameDecoderTest decoded URL and non-URL fixtures. QrScannerScreenTest covered revocation and denial. URL tests required explicit submit and kept the destination on return. |
| Messages | Preserve distinct links and report incomplete analysis. | SmsAnalysisTest, SmsUrlExtractorTest and SmsScannerViewModelTest checked bilingual rules, punctuation, query variants, bounds, late cancellation and partial evidence. SmsScannerScreenTest separated link review from submission. |
| App files | Check the whole file. Keep publisher, fingerprint and declared access distinct. | ApkFingerprintTest checked the bundled 124,770-reference catalog, byte limits and read errors. ApkPublisherCheckTest required package and signer agreement. ApkInspectionViewModelTest exercised cancellation and replacement. A miss gives no general safety guarantee. |
| Settings | Save one choice at a time and preserve the previous choice on failure. | ConsumerSettingsTest and SettingsViewModelTest exercised language, theme, access shortcuts, help, replay, failed writes and locale refresh. |
| Data | Default history off. Block mutations on consent failure. Scope deletion. | HistoryViewModelTest, DataControlsScreenTest, RoomUrlHistoryRepositoryTest and HealthDataViewModelTest covered stale confirmations, retry, redaction, preserved consent, serialized deletion and reachable Arabic actions. |

## Light mode

The large navy panels gave forms and supporting information more visual weight than the result. Light mode now uses blue for the orbit, lavender for entry forms, cyan for QR, warm gold for app files, rose for concerns, mint for confirmation and grey-blue for uncertainty. White insets distinguish the destination or input. Labels and symbols still carry the meaning independently of color.

The original objects, gold X, dark palette, component tree, font metrics and geometry remain. The live viewfinder keeps a dark backing. Settings still needs to illustrate the dark appearance option. ToneContrastTest checks foregrounds against gradient endpoints, badges, insets and controls in both themes. ConsumerDashboardRenderTest also samples rendered pixels. Viewport pairing by itself cannot prove the position of every control.

### What the stress layouts still show

At 2× Arabic text size, long destination labels can break within a domain component on the QR and SMS screens. All characters remain visible in left-to-right order. Reading across that break is harder. Include an exact-host reading task with TalkBack on a narrow phone. Do not shorten the address, hide characters or shrink the user’s chosen text size to force it onto one line.

The debug Home, results, network and file examples use synthetic evidence. A strong illustration or green state cannot establish that a service ran. Verify the saved time, scope and coverage rows alongside the headline.

## Evidence

The combined register (`output/graduation-stage-4a/daylight/results.txt`) counts **659 passing host tests in 145 suites**, including the isolated reruns. No cases were skipped. The [implementation record](../engineering/phase-9-graduation-stage-4a.md#resource-recovery) records the resource interruption and verification batches. Debug assembly, Android test compilation, lint and baseline ktlint passed. Lint still reports 23 warnings and two hints.

Compare the light screens (`output/graduation-stage-4a/daylight/review.html`) or inspect the capture counts (`output/graduation-stage-4a/daylight/matrix.txt`). All 545 dark files match their previous hashes. Of the 545 light files, 424 changed. The gallery contains 178 screen states and 14 journeys. Review sampled both languages, including large text. No participant comparison was run.
