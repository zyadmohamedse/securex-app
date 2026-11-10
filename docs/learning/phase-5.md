# Phase 5 — Device protection and coverage-first health

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](platform-scan-audit-cycle-2.md).

Repair follow-up, 16 October 2026: the [scan audit guide](platform-scan-audit-and-repairs.md)
explains shared refresh integrity, Home error visibility and health deletion confirmation repairs.
It records the new verification separately from the historical results below.

Validation follow-up (2026-10-08): ADB found no connected device and no installed AVD.
The owner chose to continue with device checks pending. The scenarios and evidence gaps are recorded
in [the validation record](../testing/device-validation-2026-10-08.md); Phase 7 adds the subsequent
combined automated gate without claiming these manual checks passed.

## What changed

Home reads the latest local assessment. Coverage breakdown offers an explicit refresh, check rows,
open findings and issue details with a safe link to Android settings. No overall numeric security
grade is invented: the owner approved coverage-first reporting because the original planning PDFs
and approved patch-age thresholds/weights are unavailable. ADR-0008 records that choice.

## Follow the data

1. `AndroidDeviceProtectionProvider` reads secure lock, API level, patch date, developer options and
   USB debugging on an IO dispatcher. Missing/denied settings become unknown, never disabled.
2. `DeviceProtectionPolicy` maps facts to typed observations and outcomes. Secure lock absent is a
   finding; debugging enabled is a review prompt, not evidence of compromise. Patch age and API level
   remain information only. Patch dates are parsed strictly; malformed/future dates stay unknown.
3. `RunSecurityHealthRefresh` serializes refresh and clear with a mutex. Each provider has a timeout.
   A failing provider becomes unassessed while other providers can finish. External cancellation is
   propagated. A failed read cannot resolve an old issue; a new PASS can.
4. `RoomHealthRepository` atomically replaces the latest snapshot/checks/issues. Read transactions
   keep the timestamp and children consistent. A save failure is an error, not a successful refresh.
5. Feature ViewModels expose loading, busy, failure and retry states. Stateless composables map enum
   codes to Arabic/English resources and use design-system components. Home never starts a scan.

## Why three Room tables?

The single snapshot row holds timestamp and policy version. Check rows carry bounded enum codes and
optional numeric facts. Issue rows carry stable codes and observed time. There are no URLs, SMS,
hardware identifiers or network names. This is latest-state storage, not an unlimited timeline.
`security_health.db` is separate from existing URL history: version 1 does not migrate or reset that
database. Later schema changes need explicit migration tests; destructive fallback is forbidden.
Data Controls has a separate confirmation to clear health results. Clear waits for an in-flight
refresh, preventing that refresh from immediately repopulating deleted results.

## Coverage is not a score

Availability answers “can Android expose this?” Outcome answers “what did this particular check
establish?” PASS/WARNING/FAIL are assessed; unsupported, skipped and informational checks are not
passing. Counts include each known check once. Privacy and application trust remain unassessed.
Severity and confidence are separate concepts. This feature does not claim to detect malware.

## Explain it in your defense

- Why is a failed settings read different from a disabled setting?
- Why does a missing patch date not count as a pass?
- Why must storage succeed before the UI reports a new assessment?
- Why do refresh and deletion share a mutex?
- Why can debugging be useful while still deserving review?

Exercise: add a policy scenario with secure lock enabled, developer options enabled, USB debugging
unknown and a valid patch age. Predict counts before running the test. Do not add arbitrary weights.
Predict device-domain counts first: the current checkout also includes Phase 6 network check codes,
so absent network facts remain unassessed in the global denominator.

## Verification record

Phase 5 gate passed on 2026-10-08: debug build, complete unit-test command and lint succeeded
in 4m 47s (`output/phase-5-checks.log`). Reports contain 98 tests across 29 suites, zero failures/errors.
Unchanged tasks could use Gradle cache; this was not a forced fresh execution of historical tests.
Lint: zero errors, four dependency-freshness warnings (three CameraX and one Gradle patch release).
No dependency upgrade was mixed into this phase without compatibility validation. Initial verification
attempts encountered full disks; only regenerable project build outputs were removed before retrying.
Focused scenarios cover no snapshot, missing checks, unknown retained findings, passing resolution,
provider timeout, cancellation, storage failure, serialized deletion, ownership validation, Room
round-trip/replacement/deletion, date bounds, ViewModel recovery and repeated taps. Compose checks
exercise the refresh control and missing-issue action behavior; they do not replace device checks.

Pending physical-device checks: Arabic/English, light/dark, TalkBack, large text, narrow/landscape,
rotation/process death, OEM settings availability, actual secure-lock changes, USB debugging changes,
clear during refresh and settings return. No device results or A/B winner are claimed.
After Phase 6 integration, the combined app also passed all 119 tests, lint and the full release build
including R8. See the Phase 6 verification record for disk-space recovery and final artifact details.

## Sources

- [KeyguardManager.isDeviceSecure](https://developer.android.com/reference/android/app/KeyguardManager#isDeviceSecure())
- [Android security patch date](https://developer.android.com/reference/android/os/Build.VERSION#SECURITY_PATCH)
- [Room transactions](https://developer.android.com/reference/androidx/room/Transaction)

The original Phase 0/0.5 PDFs are absent from this checkout. Existing roadmap, ADRs and owner-approved
coverage policy govern this implementation; missing original requirements remain an evidence gap.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
