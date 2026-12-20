# Phase 9 · Graduation Stage 3

15 December 2026 · [Work order](../graduation/README.md) · [Decision rules](../graduation/decision-rules.md) · [Stage 2](phase-9-graduation-stage-2.md)

## What to demonstrate

1. Start with a saved finding. Home opens the selected check directly. The Findings screen also offers All, Device and Network filters.
2. Open the Android setting from the detail screen. A failed shortcut leaves a manual path and a recheck. Simply returning to SecureX does not trigger a scan or close anything.
3. Tap **Check again to confirm**. This checks device settings, access counts for visible apps and the default connection. Optional network diagnostics are separate. Phone content and phishing detectors do not participate.
4. Compare the earlier observation with the newly saved one. A confirmed lock can coexist with unknown Wi-Fi strength. The same lock still off stays open. A failed reading leaves the earlier concern unresolved. A change in the default connection makes no claim about a particular router.
5. Follow **Next** within the opening filter, or return to the results. **View all findings** opens the combined list. Back from Next returns to the original opener. Review the recorded change in the existing timeline.

## Why the confirmation is trustworthy

The [refresh use case](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) already shares ordinary scan requests. Verification must own a fresh run. It declines to join another scan and compares the expected snapshot with the repository under the existing refresh and deletion lock. If the baseline changed or disappeared it performs no write. The check time alone never establishes ownership.

The [controller](../../core/ui/src/main/kotlin/com/securex/core/ui/health/HealthStateController.kt) holds the target check, its prior observation and the returned save in the detail ViewModel. It ignores repeated taps, propagates cancellation and keeps a failed save separate from a confirmed observation. The observer accepts Room rows in a different order. Deletion or a different assessment invalidates the comparison. A read retry only reloads stored evidence. A verification retry explicitly requests a new scan.

The [detail route](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/IssueDetailScreen.kt) carries a stable ID and optional category. It stores no result, URL, message or inventory. Rotation can retain the ViewModel. After process recreation the saved reading or unresolved finding can be displayed without replaying a confirmation. [Navigation](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt) replaces only the detail for Next so the opener keeps its own saved filter and scroll.

The [result](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/VerificationResult.kt) uses the Stage 2 projection. Next excludes the check just reviewed and respects the opening scope. Unanswered checks from the full scan remain visible. The combined phone scan has all-category scope even when started from Device. The Device protection page and Network workspace retain their narrower scopes.

## Host evidence

The debug build, Kotlin style check, Android and JVM unit tests, Gradle convention tests, domain JaCoCo report task and debug lint passed in separate runs. The combined XML reports contain 567 tests with no failures, errors or skips. Android lint recorded 23 warnings, three hints and no errors. Release shrinking was not run in this stage.

The [controller tests](../../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/VerificationControllerTest.kt) exercise same-target outcomes and lifecycle boundaries. [Scan ownership tests](../../core/domain/src/test/kotlin/com/securex/core/domain/health/HealthRefreshSharingTest.kt) cover competing requests and same-time snapshots. [Compose tests](../../feature/securityscore/src/test/kotlin/com/securex/feature/securityscore/VerificationScreenTest.kt) use synthetic observations and production components. Their Settings callback never changes the host or a phone. The three PNG captures are written to the local output/graduation-stage-3 directory.

The local host walkthrough in output/graduation-stage-3/host-walkthrough.gif combines three captured states with illustrative timing. It shows a synthetic lock finding, the active recheck and the saved result with unanswered Wi-Fi strength. It does not show the Android Settings app or a real device. The timestamps are fixture inputs. Running the screen test regenerates the PNG frames.

The navigation test verifies the scoped route, replacement of the current detail, and identity of the restored opening entry. The opener uses Compose saved state for the filter and scroll position. Exact scroll offsets after content changes still need a handset check.

### Local tooling

A combined Gradle run exhausted native memory during Android rendering. Verification was split across processes with the existing low-memory test configuration. The app run used a temporary init script to give each test class a fresh worker with a 240 MB heap. The remaining checks ran separately. No OS memory settings or permanent build options were changed. The unavailable directory junction described in Stage 2 still required an isolated working directory for ktlint. SHA-256 comparison matched all 527 selected inputs to the working tree.

## Physical walkthrough still required

No handset appeared in ADB and the local SDK had no configured virtual device or system image. A host test cannot establish OEM Settings behavior, real observation changes, TalkBack, rotation or process recreation on a phone.

- Use an authorized, dedicated test phone. If it already has a lock, do not weaken it. Use an existing optional development-setting review when a lock demonstration is unsuitable.
- Record the initial finding and time, open Settings, and return unchanged. Confirm there is no automatic scan. Keep all credential entry and identifying details out of the recording.
- Make the intended protective change privately. Run the explicit recheck. Compare the saved observation, outstanding limits, Home, Device, Network, Findings and history. Verify Back and Next with the originating filter and scroll.
- Check Arabic and English, both themes, large text, narrow and landscape layouts, and TalkBack. Rotate during the run, recreate the process after a save, then verify no stale success is replayed.
- Record device, Android version, actual observations and gaps. Keep Stage 4 separate until the owner proceeds.
