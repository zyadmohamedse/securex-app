# ADR-0009 — Passive default-network posture and least-permission capability matrix

## Privacy guidance from one assessment · 20 December 2026

Derive optional guidance from the normalized readings for a single default
network assessment. Where Android explicitly reports no VPN, distinguish
active and inactive system Private DNS. On open or WEP Wi-Fi with inactive
Private DNS, prefer switching networks before configuring DNS. Other apps
can use separate resolvers. If a VPN is reported, refer to the VPN settings
without assigning the tunnel a DNS status. Missing or conflicting facts
cannot establish exposure or protection. A configured proxy offers a direct
settings review. A proxy can be legitimate.

When Android initially returns no default network, wait 250 ms and request the
default once more before collecting any link facts. Keep the final route identity
check. Suppress live RSSI alongside an offline snapshot to avoid mixing timeframes.

These are explanations of existing observations. The five saved security
decisions, timestamps, identifiers excluded from collection, coverage
version and timeline stay unchanged. No additional read or request.

## Wi-Fi evidence and signal · 20 December 2026

Home and Network share the same explicit assessment. On Android 12+ a direct Wi-Fi
default can expose capabilities before the security type arrives. Retry incomplete
capabilities once after 120 ms on the same default, replacing the entire object when
available. Discard a changed route. A missing or unsupported type stays unassessed.
PSK and EAP identify authentication families only. Show each family by name and
explain the remaining cipher uncertainty even when connectivity is validated.

The Network hub and results show current radio signal separately from saved security
evidence. On API 29+ prefer WifiInfo RSSI, then the same direct Wi-Fi default's
[signal strength](https://developer.android.com/reference/android/net/NetworkCapabilities#getSignalStrength()).
Accept only -126 through -1 dBm, excluding invalid and unspecified values. Do not
read through a VPN or substitute link speed. Signal is transient, can change after
the check, and contributes nothing to health, history or issue resolution.

The existing normal ACCESS_NETWORK_STATE permission covers these reads. The platform
WifiInfo copy retains RSSI and security type when location fields are redacted.
Location or nearby-device access would not establish the negotiated cipher. No new
permission, identifier, probe, or onboarding step is justified for these observations.
See the [repair guide](../engineering/phase-9-wifi-readings.md).

## Graduation Stage 2 · 14 December 2026

The saved assessment separates connection help from priority actions. Personal and enterprise identify the observed Wi-Fi type only. Strength remains unanswered. Changes describe the connection observed at each check without assuming a common router. See the [implementation guide](../engineering/phase-9-graduation-stage-2.md).

## Graduation Stage 1 · 14 December 2026

For the next presentation update, show the saved default connection with its assessment
time separately from live transport and opt-in diagnostics. Personal and enterprise labels
leave Wi-Fi strength unanswered even if Android validated internet access. Never substitute
a transport label for a policy PASS. Open and WEP observations merit a dated action.
Portal and validation warnings form one connection-help group with both readings.

Open → personal retains the earlier concern with original time. A subsequent supported
WPA3 observation may close the coded issue. Describe what Android observed at the next
check, including for an existing clearance event. Never claim the same router changed.
No identity tracking or active check is needed. Reverting the presentation loses this
distinction and must not be used as evidence of improvement. Stage 1 changes no reader,
threshold, consent or network behavior.

29 October: [ADR-0014](0014-explicit-network-security-test.md) explicitly extends Network with optional, session-only gateway/HTTPS tests and INTERNET permission. The passive health provider, policy and storage below are unchanged. The 28 October reading guide is removed from the Network page.

## Network presentation follow-up — 28 October 2026

Owner steering during implementation explicitly delegated the choice of additional security
capabilities. Add `NETWORK_PROXY`, an informational presence-only read of the default link's
recommended HTTP proxy using `LinkProperties.getHttpProxy()`. Never inspect host/port/PAC/exclusion
values. A configured proxy prompts an optional review action, not an attack finding; absent, denied
or unknown data cannot prove interception is absent. Both configured and absent outcomes remain
NOT_ASSESSED. There is no new permission, traffic request or network identifier collection.

Coverage changes from `health-coverage-3` to `health-coverage-4`: the new stable code is appended,
existing codes/outcomes/thresholds remain unchanged, old snapshots lack the new unassessed check,
and recorded policy/time remain distinct. No schema or destructive migration is needed. Existing
atomic snapshot/timeline storage and serialized deletion are reused; URL consent is untouched.

Add an offline router-hardening guide, explicitly manual: encryption, admin credentials, firmware,
WPS, remote administration and connected-device review. It reads no router settings, records no
check completion and contributes nothing to automated health coverage. Automatic vulnerability
tests and calibrated /100 scoring remain unimplemented; no simulation fills that gap.

Owner-requested Network usability repair uses a circular Scan action, concise Wi-Fi conclusions,
visible warning/action routes and optional technical details. “Scan” still means the existing
passive Android reads and shared health refresh/save. It introduces no active network operation,
new permission, active probe, threshold or score. The additional proxy observation above is the
only new automatic check. Expanded vulnerability tests and /100 scoring remain an
open capability/evaluation request, documented in [the follow-up](../research/network-capability-follow-up.md).

Date: 2026-10-08. Scope: requested Phase 6, after Phase 5 build/test/lint gate passed.

## Decision and roadmap clarification

Use `ConnectivityManager` snapshot APIs with normal `ACCESS_NETWORK_STATE` permission only.
Read no network names, BSSIDs, MAC/IP addresses, DNS server names, routes, saved networks or scans.
No probes, sockets, portal opening, traffic inspection, background monitoring or INTERNET permission.
The roadmap anticipated a location/NEARBY_WIFI_DEVICES runtime flow. Inspection of the actual chosen
APIs found no need for location-sensitive WifiInfo fields or nearby-device operations. This adjustment
was flagged to the owner before Phase 6 coding, with an optional clarification; absent contrary
steering, use least privilege. Do not request a permission just to complete a roadmap checkbox.
Any future API requiring sensitive fields needs a separate justified permission flow and ADR update.

## API matrix

| API | Available observations | Honest limits |
|---|---|---|
| 26–27 | Default-network portal, validated-connectivity and VPN transport flags | Wi-Fi security type and system private DNS unsupported |
| 28–30 | Above plus LinkProperties private-DNS active flag | Wi-Fi security type unsupported |
| 31+ | Above plus WifiInfo.currentSecurityType when the default network exposes Wi-Fi transport info | Missing/redacted/unknown/vendor types unassessed; VPN defaults do not expose trusted underlying Wi-Fi facts |

No default network means unassessed, not a passing network. Missing capabilities or a default-network
change during the read makes the provider unavailable; a denied read records PERMISSION_REQUIRED
without inventing a runtime prompt for a normal permission. A private-DNS read failure affects that
fact alone. OEM restrictions and actual permission behavior still require physical-device validation.

## Policy health-coverage-2

- Open or WEP: review finding about link protection, not proof of interception or malware.
- PSK or EAP: information only; those codes do not establish exact protocol/cipher strength or identity.
- WPA3 / Enhanced Open: no finding about the reported link-encryption type only. No router identity,
  provider trust or whole-network safety claim. Other/new security types stay unknown.
- Captive-portal indication and absent OS validation: review connectivity. These are OS observations;
  SecureX sends no request. Validation is not a trust verdict.
- VPN and private-DNS booleans: information only, whether enabled or disabled. App/VPN DNS, provider
  trust, every-app routing and actual traffic encryption are not verified.

Network results join the existing bounded Room snapshot and findings. Enum strings extend the existing
v1 schema without changing tables. Old Phase 5 snapshots are readable; missing new checks count as
unassessed. Refresh intentionally updates device and network together; screen copy says so. Previously
observed findings can stay open when a network disappears; timestamps and this limitation stay visible.
No identifier is retained to claim that an earlier finding belongs to the current network.

12 November 2026 overview amendment. The owner approved displaying the current default Wi-Fi name,
band and Android-reported security type. This presentation reads only public, already available
transport information without requesting location or nearby-device access. Android can redact the
name or omit transport details. Missing fields are unavailable and do not affect assessment.
The overview keeps these values in memory and never writes them to a health snapshot or log.
Current coverage policy and recorded assessment policy are displayed separately when they differ.

## Primary references inspected

- [WifiManager migration to transportInfo](https://developer.android.com/reference/android/net/wifi/WifiManager#getConnectionInfo())
- [WifiInfo and location-sensitive redactions](https://developer.android.com/reference/android/net/wifi/WifiInfo)
- [Current security type, API 31](https://developer.android.com/reference/android/net/wifi/WifiInfo#getCurrentSecurityType())
- [Reading network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state)
- [Wi-Fi permissions by operation](https://developer.android.com/develop/connectivity/wifi/wifi-permissions)

The capability matrix and deterministic unit doubles are not network-attack detection evaluation.

## Optional-read isolation follow-up (2026-10-16)

An unsupported private-DNS getter now leaves that fact unknown while preserving independently
readable default-network flags. No extra permission, active probe or broader DNS claim is added.
The second-cycle guide records the injected failure
and remaining device evidence; the test does not establish the frequency of OEM failures.
