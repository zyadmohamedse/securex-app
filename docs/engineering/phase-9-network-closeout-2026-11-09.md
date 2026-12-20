# Phase 9 Network closeout, 9 November 2026

| Scope | Implemented |
|---|---|
| Local checkup | Default-network Wi-Fi security type where exposed, captive portal, validated internet, VPN and Private DNS status, and recommended proxy presence. VPN, Private DNS and connectivity are diagnostic observations. |
| Optional gateway checks | Telnet TCP 23, FTP TCP 21, HTTP TCP 80, SSH TCP 22 and UPnP/SSDP UDP 1900. Consent applies to the current Wi-Fi network, and probes target its single private IPv4 default gateway. |
| Optional HTTPS | One authenticated request to the fixed Google connectivity-check endpoint, expecting HTTP 204. Results apply to that connection. |
| Network tools | Scan progress and results, Wi-Fi settings actions, manual encryption/update/admin guidance, and a separate local app firewall with live edits, explicit start/stop and saved applied rules. |

Phase 6 delivered the passive plan in ADR-0009. ADRs 0014 and 0015 added the bounded optional probes and the firewall. Router firmware/CVE identification, WPS verification, subnet discovery, rogue AP detection, DNS manipulation detection, MITM detection and numerical safety scoring remain outside the approved implementation. The original and superseding decisions are collected in [the capability review](../research/network-capability-follow-up.md).

This repair stays in Phase 9. Back from the scan panel now cancels the active session and clears a queued scan request. The ViewModel ignores callbacks from cancelled generations and checks coroutine cancellation before publishing active probe results or starting the next probe. An explicit local health assessment already saved before cancellation remains in the shared snapshot. The regression sends late router callbacks after cancellation and checks that the session stays clear and HTTPS is skipped.

The 3 November Samsung API 34 evidence covers the observed scan, firewall live edits, explicit stop and inactive draft behavior. Remaining physical checks include reboot restoration after unlock, IPv4/IPv6/DNS and Wi-Fi/mobile enforcement for allowed and blocked apps, VPN revocation and replacement, process death, other OEMs and TalkBack. See the [field-test record](phase-9-network-repair-2026-11-03.md).

9 November verification: `:app:assembleDebug` completed before the combined run hit host memory exhaustion. A separate low-memory run passed all eight `NetworkTestSessionTest` tests and `:feature:wifianalyzer:lintDebug`. The APK and logs are in `output/network-closeout-2026-11-09/`. ADB reported no connected device, so the updated APK and reboot behavior remain pending physical validation.
