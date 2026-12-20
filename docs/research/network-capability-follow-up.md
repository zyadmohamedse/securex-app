# Network capability follow-up from owner review

## 29 October superseding implementation

The owner rejected the manual reading guide and confirmed ownership/permission for the
connected test network. [ADR-0014](../adr/0014-explicit-network-security-test.md) now implements
optional, explicit, session-only gateway protocol tests (Telnet, FTP and HTTP response) and
one fixed-endpoint HTTPS test. INTERNET is added for these bounded operations. No router
firmware/CVE identification, subnet discovery, password test, traffic monitoring, ad blocker
or whole-network safety score is implemented. The old guide is removed from Network.

Positive service evidence prompts review and a direct Wi-Fi-controls action. Closed ports,
VPN/DNS flags and connectivity never inflate confirmed security results. HTTPS validation
failure is not labelled malicious; ordinary timeouts cannot distinguish filtering, endpoint
outage, device clock/trust issues and a network attack. Tests and remaining device gaps are
recorded in [the current learning guide](../engineering/phase-9-network-actions.md).

Sources additionally reviewed: [Android local-network protection](https://developer.android.com/privacy-and-security/local-network-permission),
[Android HTTPS verification](https://developer.android.com/reference/javax/net/ssl/HttpsURLConnection),
and [Chromium fixed endpoint](https://chromium.googlesource.com/chromium/src/+/refs/heads/main/components/safety_check/url_constants.cc).
The historical capability proposal below is retained as context, not the current permission scope.


28 October 2026. Investigation accompanying the Phase 9 Network presentation repair. These are
capability boundaries and proposals, not implemented tests or approval to expand permissions.

The owner wants useful security insights, more meaningful checks and eventually a result out of
100. The current implementation cannot deliver a router/vulnerability assessment by changing
labels, adding progress steps or counting VPN/DNS as security passes. ADR-0009 permits only passive
default-network observations; ADRs 0008/0011 defer numerical risk scoring.

Owner subsequently delegated the security-capability choice. Implemented now: presence-only default
link proxy information (no host/PAC values, traffic or new permissions) and an explicitly manual
six-topic router-hardening guide. This increases practical security guidance without inventing
successful vulnerability tests. The alternatives below remain investigation proposals.

Original planning evidence is now available in `Documentation/`: Phase 0 pp.16/23 describes
actionable Wi-Fi presentation and leaves exact score calibration open. Phase 0.5 pp.11–12,
N-03/N-04/N-18/N-19/N-20 requires sufficient Android evidence, useful advice, offline posture and
post-V1 research for advanced rogue-AP/DNS/MITM techniques unless a reliable method is proven.

| Candidate | Useful answer | Evidence or decision needed |
|---|---|---|
| Open/WEP Wi-Fi | Warn and recommend an encrypted trusted connection | Implemented when Android exposes the type; retain current policy |
| WPA3/Enhanced Open | Identify reported modern link encryption | Implemented; cannot prove router identity, password quality or whole-network safety |
| PSK/EAP | Report observed protection family | API code does not establish exact cipher/version/configuration; no invented strength grade |
| Sign-in / internet validation | Explain blocked connection use | Existing Android status; diagnostic information, not attack detection |
| VPN / private DNS | Report current OS flags on demand | Existing information; cannot establish provider trust or every-app protection |
| Recommended web proxy | Help a user review an unexpected configured intermediary | Added as information only; cannot prove interception or account for all app routing |
| Signal quality / link speed | Performance advice | Potential diagnostics, not security checks; API/device review needed before adding fields |
| Nearby APs / duplicate names | Potential investigation hints | Permission/location tradeoffs; duplicate names alone cannot prove an evil twin; new scope/ADR needed |
| Router firmware/CVEs, exposed services, WPS configuration | Independently verified weaknesses | Router management data or active operations; define test, consent, permissions, bounds and false-positive evidence first |
| DNS manipulation / interception | Verified behavior against a defined expectation | Active endpoints/trust model/network access; explicit ADR/privacy review; flags alone cannot detect this |
| Security score /100 | Calibrated interpretation of supported checks | Define meaning, weights, missing-evidence behavior and validation; coverage is not a safety score |

Official Android documentation inspected on 28 October 2026:

- [Read network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state):
  capability flags and validation/captive-portal observations; capabilities can change.
- [WifiInfo.getCurrentSecurityType](https://developer.android.com/reference/android/net/wifi/WifiInfo#getCurrentSecurityType()):
  API 31 security-type codes; unknown is possible. PSK does not identify precise encryption strength.
- [Wi-Fi scanning overview](https://developer.android.com/develop/connectivity/wifi/wifi-scan):
  scan permission/location conditions and throttling. Nearby scanning is not vulnerability testing.
- [LinkProperties.getHttpProxy](https://developer.android.com/reference/android/net/LinkProperties#getHttpProxy()):
  recommended proxy for the link, not a guarantee about traffic behavior.
- [FTC home Wi-Fi guidance](https://consumer.ftc.gov/articles/how-secure-your-home-wi-fi-network) and
  [NSA home-network practices](https://media.defense.gov/2023/Feb/22/2003165170/-1/-1/0/CSI_BEST_PRACTICES_FOR_SECURING_YOUR_HOME_NETWORK.PDF):
  support the manual hardening topics, not automated evaluation claims.

Next decision after reviewing the page: choose the concrete threat to detect and the evidence that
could establish it, then amend ADR-0009 if active capabilities are wanted. Do not request sensitive
permissions solely to increase the number of displayed parameters.
