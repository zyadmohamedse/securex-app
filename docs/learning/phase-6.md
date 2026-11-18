# Phase 6 — Passive network posture

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](platform-scan-audit-cycle-2.md).

Repair follow-up, 16 October 2026: see the [scan audit guide](platform-scan-audit-and-repairs.md)
for isolated optional Wi-Fi read failures, network Settings routing and finding-time presentation.
Host fault tests and pending real-device acceptance are recorded separately.

Validation follow-up (2026-10-08): ADB found no connected device and no installed AVD.
The owner chose to continue with device checks pending. See
[the validation record](../testing/device-validation-2026-10-08.md) and the Phase 7 guide for the
subsequent combined automated gate. Real-network and TalkBack results remain unmeasured.
Phase 7 extends the shared health refresh with scoped app observations and renames its action
to "Refresh health assessment". The passive network checks and permission limits stay as described here.

## What you built

The network feature now shows Android-reported Wi-Fi security, captive portal, validated connectivity,
VPN transport and system private-DNS state for the default network. Explicit refresh updates device
and network health together, saves the same bounded Room snapshot, and links findings to safe system
settings actions. Refresh does not connect to, scan, probe or monitor a network.

## Why no location/nearby-Wi-Fi prompt?

The roadmap anticipated a runtime permission flow. The selected passive APIs expose the needed
non-identifying observations with normal `ACCESS_NETWORK_STATE`; SecureX does not read sensitive
WifiInfo fields or perform nearby-device operations. This adjustment was flagged before coding and
recorded in ADR-0009. Do not request sensitive permissions just because the roadmap mentioned them.
If a future capability needs one, justify the API and implement an explicit rationale/denial/retry
flow then. CAMERA remains the separate, existing QR permission.

## Read the files in this order

1. `core:model/.../health/HealthAssessment.kt`: stable check, observation and action codes. No Android
   objects or network identifiers cross the platform boundary.
2. `core:data/.../health/AndroidNetworkPostureProvider.kt`: IO-dispatched snapshot of ConnectivityManager
   capabilities and LinkProperties. The default network is compared before/after the read to reject a
   mixed snapshot. A VPN default does not establish underlying Wi-Fi security.
3. `core:domain/.../health/NetworkPosturePolicy.kt`: pure mapping of facts to bounded results. Android
   code does not choose a user-facing verdict. Unknown/vendor types remain unknown.
4. `DataModule`: one additional provider in Hilt’s set; the existing orchestrator handles timeout,
   partial failure, cancellation, serialization and persistence. No feature-to-feature dependency.
5. `feature:wifianalyzer`: ViewModel recovery and stateless screen. Shared health UI shows network-only
   coverage. At Phase 6 the refresh action said device and network; Phase 7 uses the shared health
   assessment label because visible-app observations also join the refresh. App wiring owns cross-feature
   navigation and fixed system-settings intents.

## API and policy matrix

| Platform | Available facts | Missing facts |
|---|---|---|
| Android 8 / API 26–27 | Portal/validated/VPN flags | Wi-Fi security and system private DNS unsupported |
| Android 9–11 / API 28–30 | Above plus system private-DNS active flag | Wi-Fi security unsupported |
| Android 12+ / API 31+ | Above plus current security type when WifiInfo is exposed | VPN/missing/redacted/unknown types remain unassessed |

Open and WEP deserve review. PSK/EAP alone do not establish exact protocol strength, cipher settings or
identity, so their observations are informational. WPA3/Enhanced Open yield no finding about the
reported link-encryption type only. This does not verify router identity or whole-network trust.
Android validation is a connectivity observation, not a verdict about websites. Portal indication
does not establish an attack. VPN/private-DNS presence or absence remains informational; provider
trust, routing for every app, app/VPN DNS and traffic encryption are not evaluated.

No Evil-Twin/MITM detection is claimed. No default network, missing capabilities, denied reads and
unsupported APIs never become passes. The feature records no SSID/BSSID, address, DNS server name,
traffic, credentials or raw exception. Earlier findings may remain when a network becomes unavailable;
their observed timestamps matter, and no stored identifier proves they refer to the current network.

## Versioning and storage

`health-coverage-2` adds network checks. The existing v1 Room tables store stable enum strings, so no
schema migration or destructive reset is needed. A Phase 5 snapshot still loads, and newly absent
checks are unassessed. The UI distinguishes current coverage policy from the recorded assessment
policy and keeps the original timestamp. Data Controls clears the entire shared health snapshot after
confirmation, preserving URL history and its consent. Future structural changes need tested migrations.

The two feature ViewModels deliberately keep small lifecycle wrappers; domain policy, persistence,
orchestration and visual components are shared. Sharing a feature ViewModel through another feature
or placing domain dependencies in core:ui would violate the module boundary.

## Practice and defense questions

- Why does no network differ from an observed portal?
- Why is “validated by Android” not “trusted network”?
- Why can a VPN hide Wi-Fi details rather than increase coverage?
- Why does private-DNS presence not describe DNS inside a VPN or every application?
- Why is PSK information insufficient to assert WPA2/WPA3 strength?
- Why must newly added checks lower coverage for an older snapshot rather than silently pass?

Exercise: add a domain scenario with a VPN, unavailable Wi-Fi type, validation true and private DNS
unknown. Predict assessed/unassessed counts. Then add an unknown security-type mapping test. Never
invent a network-attack detector or add INTERNET to make the feature look more capable.

## Verification and remaining evidence

Debug build, the complete unit-test command and lint passed on 2026-10-08; final run completed in
1m 47s (`output/phase-6-checks.log`). JUnit reports contain **119 tests across 36 suites, zero failures,
errors or skips**. Unchanged tasks could use Gradle cache. Lint has **zero errors and four dependency
freshness warnings** (three CameraX, one Gradle patch). The normal permission is declared in the data
module manifest and merged into the app; no lint suppression hides a missing permission.
Release verification also passed: app APK/R8 completed in the initial 7m 7s run, which later failed
on a library resource task because the disk filled. After deleting only this task’s temporary files
and regenerable project debug/lint intermediates, the **full `assembleRelease` command passed in
1m 6s** (`output/phases-5-6-release-recheck.log`). Source, APKs and test reports were preserved.
The unsigned release APK is 3,034,096 bytes; this is local verification, not a signed/published release.
The merged release manifest contains CAMERA, normal ACCESS_NETWORK_STATE and AndroidX’s app-specific
receiver permission; no INTERNET, READ_SMS, location or nearby-Wi-Fi permission. MainActivity is the
sole exported activity and backups are disabled. The existing AndroidX profile-install receiver is
DUMP-permission protected; no new exported component was introduced.
ADB reported no attached device. Local disks remain very low on space; future rebuilds may need
additional free space beyond this project’s regenerable outputs.

Tests exercise
policy mappings, missing/denied/changed reads, API-28 platform behavior, integer mappings for newer
Wi-Fi constants, partial provider failure, ViewModel retry/repeated taps, visible network counts,
finding callbacks, disabled controls and Arabic/dark/large-text semantics. Integer mapping tests do
not execute Android 12+ Wi-Fi APIs. No physical device results are claimed.

Pending: real devices across API 26–27, 28–30 and 31+, OEM redactions, actual Open/WEP/PSK/WPA3/OWE
connections, captive portal, airplane mode, network switches during refresh, VPN with hidden Wi-Fi,
private-DNS changes, system-settings return/failure, rotation/process death, narrow/landscape,
Arabic/English, both themes and TalkBack. The original planning PDFs remain unavailable.

The local [comprehension pilot protocol](../testing/health-usability-study.md) defines matched synthetic
tasks and AB/BA assignment. Participants, measurements and A/B conclusions are still pending.

### Device checklist — not yet executed

Use controlled test devices/networks. Record device/API, language, theme, text scale, actual outcome
and any discrepancy; do not record network identifiers or private content.

| Scenario | Expected behavior |
|---|---|
| API 26–27 / 28–30 | Unsupported checks are labeled and never counted as passing |
| Open/WEP / PSK/EAP / WPA3/OWE | Review / informational / reported-encryption-only result respectively |
| Portal / no validation | OS-reported connectivity review, no automatic portal opening |
| Airplane mode or network disappears | No default network/unassessed; earlier finding is not silently resolved |
| VPN enabled | Informational transport state; underlying Wi-Fi stays unknown when hidden |
| Private DNS enabled/disabled | Information only; no whole-network protection claim |
| Network changes during refresh | Discard changed-network snapshot; another refresh is available |
| Health clear during refresh | Confirmation, busy state, then no saved health snapshot; URL consent unchanged |
| Rotate/restart/settings return | Saved timestamp remains honest; returning does not silently launch a scan |
| Arabic/English, both themes, large text, narrow/landscape, TalkBack | Coverage, warnings and safe actions remain readable and reachable |

## Primary references

- [Wi-Fi APIs and permission requirements](https://developer.android.com/develop/connectivity/wifi/wifi-permissions)
- [WifiInfo redaction and current security type](https://developer.android.com/reference/android/net/wifi/WifiInfo)
- [Reading network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state)
- [LinkProperties private DNS](https://developer.android.com/reference/android/net/LinkProperties#isPrivateDnsActive())

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.
