# Phase 9 Network experience and app blocking

## Use it

1. Open Network and start the basic scan. A green check and **All good** describe the basic checks. A review result points to a network setting or router steps. A missing required reading keeps the basic result incomplete.
2. Open **Test results** for details. **Test options** lets you explicitly include router or HTTPS diagnostics in a scan. A router check requires authorization for that network. If the gateway is unavailable, its protocols share one explanation. A silent port remains inconclusive because timeout, filtering and an unrecognized service can look alike.
3. Open **Manage apps**, select **Block selected apps**, select the game and start blocking. The operating system may request VPN consent. Other apps keep their normal routes. Deselecting the last blocked app stops this mode. Use **Stop** before switching between blocking selected apps and allowing selected apps only.
4. Open **Activity** to see whether the firewall actually discarded packets. It is an aggregate for the session. A blocked packet may be an ordinary retry, so the UI describes it as blocked traffic. A confirmed absence of Private DNS in the recorded network facts offers an Android Settings action with setup instructions.

## Code structure

| Layer | Change |
|---|---|
| `core:ui` | `NetworkCheckupProjection.kt` derives a common basic status from the existing saved evidence. A green result requires readable encrypted Wi-Fi, a passing portal check, validated internet and no open Network review items. It does not change stored policy or add a score. |
| `feature:home` | `ConsumerDashboard.kt` displays the same basic status and check mark. Session-only router and HTTPS diagnostics remain in Network. |
| `feature:wifianalyzer` | `WifiAnalyzerScreen.kt`, `NetworkScanVisuals.kt`, `NetworkTestResults.kt` and `NetworkProtectionPanels.kt` separate the basic result, optional diagnostics and actionable steps. `InternetAccessViewModel.kt` and `InternetAccessScreen.kt` handle explicit draft selection and mode switching. `InternetActivityScreen.kt` displays observed discards. |
| `core:domain` | `InternetFirewall.kt` defines the two modes and the selected-package state. |
| `core:data` | `FirewallRuleStore.kt` reads v1 as allow-selected and writes an explicit mode in v2. `AndroidInternetFirewall.kt` rejects an empty block-selected start. `InternetFirewallService.kt` uses Android inclusion routing for a blocklist and exclusion routing for an allowlist. An empty blocklist is guarded again at the platform boundary. |
| `app` | `HealthSettingsNavigator.kt` opens public network settings for Private DNS setup, with a general Settings fallback. The user saves the choice in Android. |

## Suspicious activity research

Android's discard interface sees packets routed into it. Apps excluded from the interface continue on the ordinary system network. Counting discarded packets proves enforcement activity, with no evidence about a destination's intent or about allowed apps. See [Android per-app VPN routing](https://developer.android.com/develop/connectivity/vpn#per-app-vpn).

`TrafficStats` restricts UID counters to the caller on supported modern Android. `NetworkStatsManager` can provide historical app usage with appropriate access, with coarse time buckets and without per-connection evidence. A forwarding VPN would offer a different observation surface and would require a new privacy decision, accurate attribution, bounded processing, an evaluated detection rule and device-level performance checks. This change ships the observed blocking activity, with suspicious-activity alerts deferred. See [TrafficStats](https://developer.android.com/reference/android/net/TrafficStats) and [NetworkStatsManager](https://developer.android.com/reference/android/app/usage/NetworkStatsManager).

## Physical acceptance

On a phone, select an offline game while keeping a separate test app connected. Verify IPv4, IPv6 and DNS on Wi-Fi and mobile data, removal of the last rule, revocation and reboot after unlock. Check both modes, Arabic and English, light and dark, large text, landscape and TalkBack. Record device outcomes separately from build and host test results.

## Verification on 9 November 2026

The Debug APK built and passed archive validation. Network, Home and data lint passed. The Network suite passed 50 tests before the final certificate presentation change. The final Network screen suite, including explicit certificate rejection, passed after removing the two generated result binaries truncated by disk exhaustion. Eleven focused firewall tests passed, including inclusion routing, rejection of an empty blocklist, and the v1 to v2 storage check. The locked Bouncy Castle test BOM version stayed at 1.85. Its missing POM checksum was pinned after the cached file matched a direct Maven Central download.

The Arabic green result was inspected in a Compose host capture. No phone was connected for this revision. Physical enforcement, reboot, accessibility and release acceptance remain open. Logs, the checked APK and the host capture are under `output/network-simplified-2026-11-09/`.
