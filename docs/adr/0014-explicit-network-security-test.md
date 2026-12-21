# ADR-0014 — Explicit, session-only gateway and HTTPS security tests

## HTTPS response detail · 20 December 2026

The existing opt-in test distinguishes redirect status codes 301, 302, 303,
307 and 308 from other unexpected HTTP responses. No Location value or
response body is read. Never follow a redirect or infer a captive portal
or interception from a response code. Only the expected authenticated 204
can verify the fixed endpoint. Retain certificate rejection as a distinct
review, invalidate on a changed network and keep results in memory. No new
destination, request, permission or consent change.

## Scoped advertised-device discovery — 14 November 2026

The Phase 9 Network workspace may offer a separate user-initiated discovery session, subject
to real-device validation. The user confirms authorization for the current default Wi-Fi
network before each run. Android NSD discovery and resolution use a request explicitly scoped
to that Network. The initial implementation required Android 14+ with T extension 22.
The November 28 implementation uses Android 14's network-scoped DNS-SD browse and
per-service callbacks on that same network. It tracks up to 16 advertised services per
search and reports partial coverage when the limit is reached.
Cellular, VPN, unsupported and changed default networks do not qualify.

Observe advertised HTTP, HTTPS, IPP and Google Cast services for up to eight seconds.
Observe at most 128 addresses and ignore results from other network scopes. Display only
bounded sanitized service names and address literals; retain them only in screen memory.
No port sweep, raw socket probing, ARP inspection, credential use or packet capture.
This is a partial view of advertised services, with no network health or intrusion verdict.
Keep the app target unchanged and verify device behavior before production release.

9 November presentation update: the main scan starts with local checks without a consent
prompt. Router and HTTPS diagnostics remain opt-in under test options. Unavailable
gateway diagnostics are grouped in details. The scan and Dashboard show a concise basic
result only with reported Wi-Fi encryption, a completed portal check, validated internet
and no open Network findings. Optional probe results remain session-only.

29 October 2026. Phase 9 Network repair, following the owner's instruction to replace
reading-oriented guidance with real tests, visual results and direct actions.

## Decision and conflict with the previous scope

This deliberately amends ADR-0009's prohibition on app-owned network requests and the
no-INTERNET assumption. The change was flagged to the owner before implementation.
Add the normal INTERNET permission for explicitly consented gateway and HTTPS tests.
All other analysis continues to work locally. There is no automatic, scheduled or
background network test, analytics, telemetry, content upload, VPN service or ad blocker.

The Network page offers a per-session choice. Before enabling the test, disclose that
Google receives the connection's public IP and ordinary transport metadata. Consent is
memory-only and defaults off after process death. No links, messages, inventories,
Wi-Fi identifiers, credentials, saved results or device identifier enter the request.

The sole fixed destination is
`https://connectivitycheck.gstatic.com/generate_204`, used by Chromium's connectivity
check. No user-supplied address is accepted. Use Android's normal TLS chain and hostname
verification, no relaxed verifier, custom trust root, cookies, cache, redirects or body
download. A GET expecting 204 is a narrowly scoped authenticated connection test, not a
malware, DNS-hijacking, router-vulnerability or whole-network safety detector.

Test the default Network explicitly; compare its transient identity before and after.
A changed/missing network invalidates the result. Bound connect/read timeouts and the
foreground wait; cancellation disconnects the connection. An in-flight worker guard
prevents queued retries while the underlying platform DNS/connection call unwinds.
Platform DNS may outlive cancellation; do not claim a hard bound on its internals.

Verified TLS plus the expected response is a success for this test only. Certificate
rejection prompts a network/date review, never an attack assertion. Other TLS errors,
timeouts, blocked endpoints and unexpected responses stay unconfirmed, never pass.
Google being inaccessible is not evidence of malware. No retries/fallback destinations.

## Bounded gateway service tests

The owner confirmed ownership/permission for the connected test network on 29 October.
Product use separately requires session-only ownership/authorization confirmation before
testing. Use only one unambiguous RFC1918 IPv4 default gateway of the default Wi-Fi
network. Do not probe through a default VPN, cellular, IPv6-only or ambiguous gateway.
The gateway is not assumed to be a particular router identity.
Authorization is bound to the transient default Network at confirmation. A different
network between scans requires renewed authorization; consent never transfers to a new
public Wi-Fi. Leaving Network or stopping its foreground lifecycle cancels active work.

Sequentially connect once to ports 23, 21 and 80 through that Network's socket factory.
Telnet requires an IAC option-negotiation signature; FTP requires a 220 greeting identifying
FTP. Merely opening a port does not identify the service. The HTTP test sends only fixed
`HEAD / HTTP/1.0` bytes, without headers identifying the device, credentials or cookies.
This deliberate, narrowly scoped raw-socket cleartext test does not enable general app
cleartext HTTP. Read at most 512 transient response bytes, without logging/storing banners.
Detect a reported HTTPS redirect without following it. No authentication, credential
guessing, commands, device discovery, subnet/port sweep or exploitation is attempted.

Each connect/read timeout is 1200ms; foreground wait per service is 3500ms. Cancellation
closes the active socket; worker guards prevent queued retries. Gateway/network changes
invalidate the entire gateway batch. No response/refusal/timeout proves absence of a
service, exploit, WAN exposure or malicious activity. No positive safety credit is given
for a closed port. A confirmed legacy service or HTTP response is a review item, not a
compromise verdict. The HTTP response does not prove a login page serves credentials.
The direct action opens Wi-Fi controls to change/disconnect the connection; the app
does not claim it can switch off arbitrary vendor router settings.

Target SDK remains 36. Android 16 local-network restrictions are opt-in; denied/restricted
access stays unavailable. Do not add nearby/location permissions. Android 17/target 37
adoption requires the documented ACCESS_LOCAL_NETWORK flow and separate device validation,
not a silent target bump or a claim that timeout means a closed port.

## Presentation and storage

Remove the router reading guide from Network. Show actual Wi-Fi assessment, proxy
observation, three gateway protocol tests and the optional HTTPS test; connection/VPN/DNS remain optional facts.
Proxy presence remains information requiring optional review, never an attack verdict.
Do not inflate the test count with connectivity, VPN or DNS flags. Animate real work;
instantaneous Android reads may complete together, without synthetic delays.
Show counts of confirmed results, review items and unconfirmed items, never a safety %.
Actions open Wi-Fi/network settings directly, with failure/retry handling. Returning
from Settings never resolves findings; another explicit scan is required.

The gateway/HTTPS results are transient and timestamped. They do not enter Room, the health
timeline, coverage policy, the shared risk engine or clear earlier stored findings.
Existing health refresh serialization, deletion and consent boundaries remain intact.
Local historical findings retain their original timestamp and details route.

## Sources and validation limits

- [Chromium endpoint](https://chromium.googlesource.com/chromium/src/+/refs/heads/main/components/safety_check/url_constants.cc)
- [Android TLS defaults](https://developer.android.com/privacy-and-security/security-config)
- [HttpsURLConnection](https://developer.android.com/reference/javax/net/ssl/HttpsURLConnection)
- [Settings intents](https://developer.android.com/reference/android/provider/Settings)
- [Local network permissions](https://developer.android.com/privacy-and-security/local-network-permission)

Test consent denial, certificate/response/error classifications, network changes,
cancellation, duplicate taps and disclosure/action semantics. Unit doubles are not
attack-detection evaluation. Real phone TLS, metered/VPN/portal/restricted networks,
AR/EN/theme/font and TalkBack checks remain separately recorded evidence.
