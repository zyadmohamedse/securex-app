# SecureX · Stage 4A acceptance review

17 December 2026 · Android debug build 0.2.0 · Review screens (`output/graduation-stage-4a/finish/SecureX-4A.html`) · Test cases (`output/graduation-stage-4a/acceptance/tests.csv`)

**My assessment is 8.7/10 for the graduation project as it stands.** I would put this build on the discussion phone for a supervised rehearsal. I would keep the final recording open until the primary journey works twice on that phone. The biggest remaining uncertainty is what happens when Android takes over and hands control back to SecureX.

## How I judged it

The numbers are an engineering and design judgment for the graduation scope. Each of the five areas below has equal weight. The average is rounded to one decimal. I used 8 for a strong working path with material gaps and 9 for a convincing path through both normal use and recovery. These are subjective ratings. A test pass rate, detection accuracy and measured user comprehension are separate questions. URL and SMS model quality and integration are excluded.

| Area | Rating | What supports the rating | What limits it |
|---|---:|---|---|
| Visual design and navigation | 8.8 | Home leads with the finding and the action. The two themes share layouts. The primary action, scoped results, and recheck are easy to distinguish in the sampled screens. | Network rule editing and traffic combine several concepts. Long hosts can wrap across parts of a domain at large text sizes. TalkBack, focus and keyboard behavior need hands-on review. |
| Functional reliability | 8.5 | Verified refresh ownership, save failure, explicit recheck, repeat taps, cancellation and late diagnostic responses. | Android controls the camera, file providers, background services, permission returns and process recreation. The host cannot confirm the complete chain. |
| Feature completeness | 8.4 | The five tabs support a full check, corrective action, recheck, file and content decisions, and independent data controls. | Two live measurement tools have no configured host. Online link reputation requires a separately enrolled debug device. APK publisher comparison has one supported reference. |
| Output quality | 9.0 | Priority, uncertainty, historical evidence and next actions are distinct. A catalog miss, unavailable comparison, and publisher verification are independent. | The user must still interpret separate saved and live Network information and the difference between draft, saved and active internet rules. |
| Privacy and control | 8.8 | Scoped history, opt-in writes, deletion boundaries, request cancellation, manifest permissions and system-only service bindings have direct evidence. | Service enforcement, actual task previews, backup behavior on the target device and live endpoint operation have no fresh handset evidence. |

## Functional walkthrough

Each row gives the output a person should get. The linked register identifies the tests behind these statements. The last column contains the smallest useful real-device check. Use disposable data and an authorized test device.

| Journey | Host evidence and expected behavior | On the discussion phone |
|---|---|---|
| First run and navigation | Optional access can be skipped. A failed save keeps setup open. Back unwinds nested pages. Tab changes do not start a health scan. | Complete setup, switch languages and return to the same section. Check the keyboard and system insets. |
| Home and results | A lock concern takes priority over open or WEP Wi-Fi. Both remain reachable. Missing evidence stays unanswered. A failed save leaves the previous check dated separately. | Compare the time, scope and action on Home, Device and All results. |
| Recheck and history | Settings return alone gives no credit. The next committed observation of the requested item determines the outcome. Unavailable readings preserve older unresolved evidence. | Return once unchanged. Recheck, then repeat after an authorized correction. Never weaken a phone solely to create a finding. |
| Visible apps and permissions | A request, an actual grant and a declared service carry different meanings. A camera grant alone generates no priority warning. | Compare a known app with Android settings and reload after a change. Check that hidden apps are never called removed. |
| App Lock | Recovery, failed attempts, cooldown and state transitions have host coverage. A connected service still needs a real challenge to prove enforcement. | Use a disposable target app. Try cancellation, a wrong PIN, the correct PIN and a second launch after locking. Test biometric cancellation. |
| Network overview and tests | Saved evidence and live facts remain distinct. Missing optional results and failed certificate checks cannot become successful checks. | Change connections during and after a test. Confirm the old dated check stays dated and live information updates. |
| App internet and usage | Draft membership, saved effects and tunnel status are separate. Empty readings remain unavailable. Late usage replies are discarded after leaving. | Test VPN denial, start, update and stop from Overview. Confirm actual connectivity in a permitted test app under both modes. |
| Diagnostics | DNS consent, no answers, unavailable service, cancellation and a replaced connection have distinct outcomes. An incomplete device list stays partial. Wi-Fi link rate is separate from internet speed. | Check permission refusal and connection loss. Do not present synthetic speed or public-IP results as live. |
| Link and QR | Shared and decoded addresses stay drafts pending explicit submission. Results show the canonical host. Withheld lookups, quota exhaustion and unavailable reputation have separate recovery. | Try a printed benign QR, camera denial and revocation, and two consecutive shares. Verify that no stale draft is submitted. |
| Message | Distinct query variants remain separate. Reviewing an extracted link opens an independent draft. Message text stays out of history. | Use a synthetic bilingual message with two similar links. Check which address reaches the draft and what Back restores. |
| App file | The exact file comparison precedes declaration review. Only a matching publisher uses the checked shield. A positive catalog match remains a warning even without readable metadata. | Pick a benign APK, cancel another selection, and try a non-APK. Check the displayed name and the absence of an install action. |
| Settings and deletion | Failed choices remain recoverable. Unreadable consent blocks writes. Clearing phone evidence and clearing link summaries have different scopes. | Test cancel first. With disposable records, clear each category separately and reopen the app to verify retention and opt-in. |

## What changed during acceptance

Five new tests failed before repair (`output/graduation-stage-4a/acceptance/red.log`). They used delayed synthetic providers to finish work even after cancellation. This deliberately tests a stronger condition than a cooperative Android provider. It does not establish how often these races occurred on a phone.

| Failure reproduced | Correction |
|---|---|
| An old speed reply replaced a newer public IP result. | Check the originating coroutine before publishing a reading. |
| A permission exception failed to produce a recoverable measurement state. | Return unavailable, allow a fresh explicit attempt, and keep missing numbers absent. |
| A cancelled DNS lookup still read connection facts and published an answer. | Check cancellation before the second read and again before publishing. |
| An older facts request could restore lookup eligibility after connection loss. | A new refresh invalidates the previous work and clears stale eligibility while loading. |
| A delayed discovery result could reappear after leaving. | Drop late device lists and clear the selection when the observed connection changes. |

Three additional tests cover preserving cancellation, discarding late usage totals, and invalidating measurements on a network switch or loss. Duplicate availability and loss of an older connection leave the active result alone. These checks use [controlled view-model tests](../../feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/DiagnosticLifecycleTest.kt). The actual Android callback order still needs a phone.

## What to demonstrate

1. On the discussion phone, run a check and explain one observation and one limit. Open the action, return unchanged, then recheck. Show what changed only if Android actually reports a change.
2. Use a benign synthetic message to open a separate link draft. Point out the exact host, then back out before submission. This demonstrates control over what leaves the phone.
3. Inspect a benign APK and explain the difference between a catalog miss, a publisher match and a permission declaration. The packaged catalog contains 124,770 exact fingerprints. Its size says nothing about detection accuracy.

**Keep the following out of the live script until verified.** Speed Test and Public IP require the approved service. Online link reputation needs enrollment. VPN blocking, App Lock enforcement, real camera decoding and process-death recovery need a handset run. A participant should be able to name the finding, uncertainty and next action without coaching. Failure on any of those three questions is a reason to revise that screen.

## Evidence for this build

- Debug assembly, test compilation and lint (`output/graduation-stage-4a/acceptance/full.log`) succeeded. Fresh results (`output/graduation-stage-4a/acceptance/results.txt`) cover **672 host tests in 147 suites**, including all 664 prior cases and eight new ones. No skipped cases, errors or failures. All 1,128 regenerated Compose PNGs matched the preceding gallery by SHA-256. The design review sampled the images. Identical captures do not measure accessibility, smoothness or comprehension.
- Android lint reported 23 warnings and two hints across 16 reports, with no errors. They include plural handling, unused resources, Compose conventions and API usage. Kotlin style (`output/graduation-stage-4a/acceptance/style.log`) passed against the existing baseline. The added test class received an explicit coroutine test API opt-in and was recompiled and rerun separately (`output/graduation-stage-4a/acceptance/focused.log`). Its eight cases count once.
- Static checks (`output/graduation-stage-4a/acceptance/privacy.txt`) covered the debug merged manifest, schema columns, backup exclusions, accessibility capabilities and production logging. The debug flag is the expected difference from the release manifest rules. 15 synthetic negative probes (`output/graduation-stage-4a/acceptance/privacy-probes.log`) passed. This is a debug review. Release shrinking and release manifest certification remain outside this pass.
- Signature (`output/graduation-stage-4a/acceptance/signature.txt`) and archive checks (`output/graduation-stage-4a/acceptance/package.txt`) passed for app-debug.apk (`app-debug.apk`, local build). The 60 illustrations match the source assets. The packaged measurement origin is empty. No handset or configured emulator appeared during verification.
