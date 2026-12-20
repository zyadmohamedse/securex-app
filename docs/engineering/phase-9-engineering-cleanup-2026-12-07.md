# Phase 9 engineering cleanup and handset testing

7 December 2026. This maintenance pass covers the current Android app and its test tooling.
The Android modules and risk policy follow the existing roadmap and ADRs.

## Findings and repairs

| Finding | Impact and repair |
| --- | --- |
| A reputation adapter exception escaped `AnalyzeUrlUseCase` | A completed local check could be lost, leaving the URL screen without its result. The use case translates lookup failure to unavailable reputation and quota-read failure to unknown quota. It rethrows cancellation from both operations. The existing policy still determines the verdict. |
| Pilot diagnostics lived in a shared Android source set | The existing privacy repair supplies the logging implementation from `core:data` debug and an empty implementation from release. The static gate now checks shared and release Kotlin sources and tests that debug diagnostics are excluded. See the [pilot implementation note](phase-url-combined-scan.md#pilot-diagnostic-logging). |
| Real-app tests depended on a previously set-up installation and historical URL controls | The navigation and link tests can complete the welcome screen through its normal localized action. The E8 test presses the fixed scan control and waits for the result title shared by all verdicts and reputation states. Optional access and consent remain under their own controls. |
| External tests used historical navigation labels | The primary journey follows Home, Device, Network, Content and Settings. The camera test uses the current Arabic label for the QR tab. |
| Hosted Android builds inherited the local 512 MiB Gradle heap | The GitHub API 30 smoke job exhausted its heap while preparing the test APK. Android build, lint and test steps on GitHub now use the release verification script's 1.5 GiB budget. |
| The README mixed historical and current feature scope | Its introduction describes the current navigation and the user-initiated debug reputation pilot. Dated entries retain historical context. |

## Remaining engineering work

- `DeviceAssessmentGallery` and `NetworkRoute` each carry several presentation responsibilities. Keep the galleries, route state and settings handoffs independently testable when changing their existing behavior. Prioritize boundaries where two user flows actually share logic.
- Debug fixture rendering, real handset behavior, Android startup/frame measurements and detection evaluation provide different evidence. Keep each test attached to the flow and build variant it exercises. Compare performance only after declaring a repeatable handset and compilation-state baseline.

## Code organization follow-up

The Gradle module guard gives features a shared presentation boundary, reserves Android adapters
for their core modules, and lets `app` compose the full graph. App Lock now uses the same feature
rule directly. The Gradle TestKit cases cover permission to use the design system and rejection
of a release dependency on `core:data`.

`AppLockActivity.onCreate` starts theme observation and renders the screen through named methods.
`AppLockBiometrics.kt` checks Android capability, builds the prompt and delivers its callbacks.
The activity owns the authorization challenge and evaluates prompt generation, lifecycle and
target before passing a success to the ViewModel. Review the prompt on supported physical devices
for actual biometric, cancellation, and rotation behavior.

The nine architecture contracts, Kotlin style check, 19 Python regressions and four network
fixtures passed locally. The biometric adapter compiled against the project Kotlin version and
Android SDK. The source logging check passed for shared and release Kotlin.
Kotlin also identified redundant null checks in the Network country outline and result title.
Those branches now use the compiler's nullability guarantees. The final `:app:compileDebugKotlin`
and `ktlintCheck` Gradle tasks passed after these edits.

## Verification and handoff

The standard debug build (`0.2.0`) installed on a Samsung Galaxy A16 (SM-A165F, Android 14/API 34).
The installed base APK matched the host SHA-256
`0247f6a0297ccbf94f0c4a03a9094930feecd45a8dfacd8950d043df2bbea02f`.
The in-app flow completed first-run setup. The tests used synthetic content and restored Camera
permission to its initial state after QR re-entry. The regular APK and the instrumentation APK
were built and installed separately.

The real-device startup, installed permission allowlist, five tabs, Settings recreation, APK entry,
QR re-entry, repeat share, isolated migration/deletion and App Lock tests passed. A separate OS
process-death check confirmed the old process exited and the synthetic URL and SMS did not reappear
after app relaunch. The external camera test denied Android's actual permission prompt, opened
Android Settings, granted Camera with ADB and verified the in-app recovery after resuming. Camera
permission and its request flags returned to their initial values after the test. The E8 integration
test passed after updating the scan and result selectors. The live quota-limit test still needs a
dedicated enrolled pilot account and its isolated backend fixture.

The Android file picker opened a temporary copy of the signed debug APK for inspection. SecureX
showed no known match and a catalog count of 124,770 fingerprints. The fixture was removed from
Downloads after the check. Ten on-device fixture runs rendered eight representative screens per
configuration across Arabic and English, light and dark, 200% text, narrow and landscape layouts.
Those captures exercise the configured layouts. Owner review of TalkBack announcements and
physical QR decoding under different camera conditions is still pending.

The domain reputation suite passed all six tests, including adapter failure and cancellation.
The 19 Python regressions and four local network fixture tests passed. The initial host run ran out
of disk space, so the verification was split after clearing regenerable Gradle output caches.

The [first hosted run with the heap repair](https://github.com/zyadmohamedse/securex-app/actions/runs/47802137582)
passed API 30 emulator smoke, debug and unsigned release assembly, unit tests and Android lint. It
stopped at the Kotlin style gate, which reported 6,919 findings across 149 files. The follow-up
used the pinned ktlint formatter in a separate Git worktree, then wrapped remaining long lines
and made the existing precedence explicit where boolean operators were mixed. The local check
passed with the same repository patterns, style rules and empty baseline used by CI.

The [release ledger](../release/phase-9-gates.md) tracks signing, Play delivery, other Android versions and OEMs, and the participant study.
