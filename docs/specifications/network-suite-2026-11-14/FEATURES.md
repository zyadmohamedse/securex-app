# Six Network capabilities — functional contract

**Status: proposed engineering defaults, 2026-11-14.** No feature, performance number, endpoint or device result below is claimed implemented or validated. Read [SPEC.md](SPEC.md), [PERMISSIONS-SETTINGS.md](PERMISSIONS-SETTINGS.md) and [DEPENDENCY-READINESS.md](DEPENDENCY-READINESS.md) first. The numeric limits below are **PROPOSED** acceptance budgets. Changing them requires recording the reason and re-running affected tests; they are not threat thresholds.

## 1. Shared behavior

Every tool exposes `Idle`, readiness/loading, running stage, complete or explicitly partial result, cancelled, unavailable and recoverable failure. A missing adapter/provider is unavailable, never a successful empty result. Failed preparation performs zero network I/O. A granted Android permission is distinct from network-owner authorization and provider disclosure.

Start captures an operation ID and the current network epoch. The coordinator admits one active diagnostic group; rejected concurrent starts show the existing operation with a Cancel action. Progress comes from work events. A changing address, route or network invalidates in-flight results; an old result may remain labeled historical but cannot answer a new network's question. Cancelling closes I/O and releases ownership without inventing success. Coroutine cancellation propagates; UI cancellation is published by the owning reducer after invalidating late callbacks.

Completed results remain in their owning ViewModel's memory only. Process death returns tools to idle, not automatic retry. No result enters health storage or resolves an earlier health finding. All field failures have typed availability: unavailable, unsupported, redacted/permission, restricted, timed out or not requested. Fields that did succeed remain visible unless the entire network scope changed.

Adapters use monotonic timing, injected I/O dispatchers and fixed request destinations. Raw exceptions, identifiers and responses are never logged. No arbitrary URL input, server picker, subnet input, port input or automatic retries are included. Every parser is bounded before allocation, rejects malformed input without publishing fabricated data, and is independently tested.

## 2. F1 — visible local devices

### Product promise and gate

“Find devices that respond on this Wi-Fi.” This is a partial current-session observation, not a list of every connected device, ownership verification or intrusion detector. Client isolation, sleeping devices, firewalls, unsupported services, IPv6 and response timing limit visibility. No vendor identification from guessed MAC prefixes, ARP scraping, raw packet socket, root, credential attempt or router modification is included.

D2 must amend ADR-0009/0014 before production probing. Start requires user authorization for the current default Wi-Fi network and supported scoped adapter. A VPN default, cellular, ambiguous route, missing local address or unsupported network-scoped NSD implementation disables the affected discovery mode. Do not select an underlying Wi-Fi to circumvent a VPN. No permission is requested just for displaying an SSID.

### Two bounded sources, one honest inventory

1. Capture one default Wi-Fi Network and its on-link addresses/routes privately in the Android adapter. Confirm epoch, permission and authorization immediately before each stage.
2. Add “This device” only from that network's local interface addresses. Add a gateway row only from an unambiguous on-link route, labeled “Gateway address reported by Android”; it is not a confirmed responding host until observed.
3. For **8 seconds maximum**, use public NSD against `_http._tcp.`, `_https._tcp.`, `_ipp._tcp.` and `_googlecast._tcp.` only. These service types are a proposed allowlist, not exhaustive coverage. No TXT-body harvesting or follow-up HTTP request. Resolve at most **64 service instances**, at most **4 concurrently**, with **1.5 seconds UI wait per resolution** inside the overall window. Maintain callbacks until the platform confirms stop; late callbacks are ignored by generation. Baseline Network-scoped `discoverServices` requires API33 (or a separately verified documented extension branch); older APIs omit NSD instead of using unscoped global browsing. Resolution must retain the discovered network scope too; if that cannot be established, discard the observation. [Public NSD API](https://developer.android.com/reference/android/net/nsd/NsdManager)
4. An optional approved IPv4 reachability stage covers only a directly attached **RFC1918 /24 or narrower subnet**, never more than **254 host addresses**. For wider subnets, omit the sweep and show limited service-discovery coverage; do not silently truncate to a guessed /24. Exclude network/broadcast/local phone addresses; retain gateway as a candidate. No IPv6 address-space sweep. NSD may provide IPv6 observations when scoped and verified.
5. Connect once per candidate to fixed TCP port **443**, then **80** only if the first did not establish reachability; either success or precisely classified `ECONNREFUSED` skips port80. Order eligible gateway first, then ascending canonical IPv4 address. Each attempt has **300 ms connect timeout**, no write/read/banner, no TLS handshake, at most **8 candidate workers**, at most **508 attempts**, and an **18-second whole-stage deadline**. Close immediately on success. A successful connect or precisely classified kernel `ECONNREFUSED` establishes a responding address; timeout/unreachable/other errors do not establish a device or absence. Test exact platform exception classification; do not treat every `ConnectException` as refusal. A silent full /24 can exceed the18-second stage budget, so return an explicitly partial scan with attempted/eligible counts rather than claim every address was checked. The OS may send its normal TCP control packets; this is active discovery and must be disclosed.
6. Overall run deadline **30 seconds**, at most **128 responding-device rows**, **256 total retained addresses**, **64 service instances**, **2 MiB inventory budget**. Stop admitting work at a bound, close remaining sockets, mark `PARTIAL_LIMIT`, and show which bound limited coverage. Do not wait for arbitrary hosts after cancellation.
7. Deduplicate by canonical address bytes plus IPv6 scope for the current epoch. Group multiple services observed at the same address. Do not merge two different addresses into “one physical device” merely because names match. Keep a typed `identityUncertain` field when physical equivalence cannot be established. Deduplicate phone and gateway addresses against service results without double counting.
8. Sort positively identified phone/gateway first, then display name/address with stable per-run keys. Counts distinguish responding addresses from route-only gateway/local rows. UI wording uses “visible devices” with a coverage explanation; details clarify address-based grouping.

Store only address, optional sanitized advertised name, service type, evidence source, first/last observed monotonic time and role evidence. Service names are untrusted text: bound to **128 Unicode code points**, strip controls and bidi-format controls, preserve human-readable content, never interpret as a URL or markup. Names cannot imply brand trust. An IP-only row is a normal result. Do not retain MAC/BSSID, manufacturer guesses or a persistent device ID.

### Acceptance examples

- A `/24` network with a printer advertising two supported services at one address yields one row and two source facts. A silent phone is not labeled absent or safe.
- A `/16` network uses supported scoped NSD only and explicitly says the address sweep did not run. No truncated subnet sweep occurs.
- Changing Wi-Fi at second 5 closes work, discards mixed-network callbacks and asks for fresh authorization on another start.
- NSD unavailable on an older API does not make a successful bounded IPv4 stage appear complete coverage. Both unavailable means unavailable, not “0 devices found.”
- A hostile service name is rendered as inert bounded text. No tap opens its URL, launches a browser or sends a request.

Tests: address/prefix boundaries, non-RFC1918 rejection, `/31`/`/32` semantics (no sweep when no conventional eligible hosts), IPv6 scope/dedup, duplicate services, source evidence, refusal-vs-timeout, queue/socket limits, deadline, cancellation, permission loss, NSD stop races, network change, sanitization and partial counts. Physical tests include AP isolation and dual stack. The exact Android NSD overload/permission compatibility spike is a gate, not an assumed solved detail.

## 3. F2 — reported Wi-Fi encryption analyzer

Reuse `AndroidNetworkPostureProvider`, `mapWifiSecurity`, `NetworkPosturePolicy` and their tests. The new screen explains reported current-link facts without changing health policy. No Wi-Fi scan, handshake capture, password check or router firmware/version inference.

| Android-reported type | Display meaning | Limits |
|---|---|---|
| OPEN | No Wi-Fi link encryption reported | Does not inspect application TLS or prove an attacker. |
| WEP | Legacy WEP reported; existing policy review action | No cracking or password-strength claim. |
| PSK | Personal Wi-Fi encryption reported | Exact WPA generation/strength not established by this code. Never relabel automatically WPA2. |
| EAP | Enterprise Wi-Fi encryption reported | Authentication/server configuration and exact strength unknown. |
| SAE / documented WPA3 enterprise constants | WPA3 reported | No claim about credentials, router security or end-to-end security. |
| OWE | Enhanced Open encryption reported | Does not authenticate the access point's owner. |
| Unknown/new/vendor/WAPI/Passpoint values | Encryption detail unavailable | Do not guess an equivalent category or give passing credit. |

Default network behind VPN is a VPN observation, not permission to inspect an inferred underlying Wi-Fi. API31+ security reading is guarded; API26–30 remain useful with independent connectivity/portal facts and unsupported encryption detail. When moving `NetworkLinkDetails.kt` platform reads into `AndroidNetworkContextRepository`, guard `NetworkCapabilities.transportInfo` at its actual API availability (API29), and `WifiInfo.currentSecurityType` at API31. The current minSdk26 requires tests on those branches; compilation at37 does not protect runtime calls.

While SecureX's own VPN is active, the initial overview displays “Local VPN active” and unavailable Wi-Fi fields, with truthful scope; the board's sample SSID/band is not a promised value. A later optional D3-approved display adapter may project an explicitly tracked underlying Network that this exact SecureX engine positively selected and bound, labeled “Wi-Fi used by SecureX's local VPN.” It must have its own epoch/provenance, be invalidated on handover, honor redaction/API guards and remain transient. It never supplies durable default-network health facts, never infers another VPN's underlying Wi-Fi and is unavailable if multiple/ambiguous backing routes exist. Add this display capability only with implementation/device evidence; otherwise retain the neutral VPN row.

Optional SSID/band/frequency fields are independently unavailable/redacted and must not erase the encryption result. Do not request location purely to decorate the overview. Observe once for a display snapshot; an explicit scan remains the only health persistence trigger. OS callbacks can mark display freshness without writing assessment history.

Results contain reported type, field availability, observation time, network path, and existing policy projection. No numerical strength meter, arbitrary security grade, green whole-network badge or encrypted-traffic percentage. The existing scan summary criteria remain unchanged.

Tests extend `WifiSecurityMappingTest`, `NetworkPostureProviderTest`, `NetworkFactIsolationTest`, `NetworkPosturePolicyTest` and presentation tests: every known and unknown constant, pre29/pre31 guards, VPN default, denied optional getter, network change and no health-write on passive callback. Arabic/English explanations must match the exact fact.

## 4. F3 — real local traffic monitor plus existing firewall

### Engine and lifecycle gate

The current `InternetFirewallService` reads and discards traffic. It cannot produce genuine per-app transmitted bytes or destinations for bypassed apps. F3 requires the reviewed forwarding engine spike in DEPENDENCY-READINESS; **Firestack is the first candidate, not the selected production engine**. If source/license, packet accounting, pre-egress policy, UID, IPv6, DNS, protection/binding or failure tests do not pass, keep F3 unavailable and preserve discard mode.

Use the existing service as the sole TUN owner and the serialized `NetworkSessionController` contract in SPEC. Monitoring requires API29+, current explicit metadata consent and successful Android VPN preparation. It starts only on a foreground user action, may continue with the existing foreground-service notification, and never resumes monitoring on boot/sticky recreation/process death. Existing explicitly enabled discard firewall restoration remains supported. Preparing Android access alone never starts the service.

| Blocking intent | Observation intent | Effective target |
|---|---|---|
| Off | Off | Close TUN, stop foreground service, clear activity. |
| On | Off | Existing discard engine with saved actual mode/selection. |
| Off | On | Local forwarding, pass supported flows, collect bounded facts. |
| On | On | Local forwarding with accepted pre-egress rule policy and bounded facts. |

Every transition acknowledges actual effective mode. Starting/stopping observation must preserve existing blocking intent and rules. Starting blocking while observation runs requires successful tested policy installation; otherwise show failure without asserting active protection. No second VpnService or external proxy. Do not automatically stop another VPN, bypass it or claim compatibility with two VPNs.

### Forwarding contract

1. Validate saved rule/consent read state, API support, endpoint-independent engine readiness, VPN preparation and underlying network before establishment. Persist rule changes with existing atomic semantics; keep explicit pending and effective revisions.
2. Establish routing for observed app traffic, covering both IPv4 and IPv6. A partial-family implementation is a release blocker; never let IPv6 bypass while claiming blocking. Engine handles packet bounds/fragmentation/MTU or rejects unsupported traffic with visible dropped scope. It must not misparse arbitrary fragments as complete TCP/UDP headers.
3. Before any upstream connect/send, protect every socket from the TUN and bind it to the selected underlying Network as required. A failed protect/bind prevents that socket's egress. Void candidate callbacks need source/device proof of this guarantee or the candidate fails. Do not call process-wide network binding.
4. Obtain UID using original TCP/UDP tuple and public API29+ owner lookup while SecureX owns the VPN. Map packages transiently and represent shared/unknown mappings. Use SPEC's conservative accepted policy for restrictive modes. Do not rely on `/proc/net`, app usage permission, guessed package based on port or a package-visibility inventory as ownership.
5. Apply policy before upstream dial and to existing flows when a revision changes. Newly blocked open flows close at application acknowledgment. Never report the revision effective while old flows can still send. Opening/closing flow events identify engine session/generation and policy revision.
6. Forward locally via ordinary protected sockets; no packet is tunneled to a remote endpoint. No TLS decryption, certificate install, HTTP path/body inspection, SNI parsing, ads/threat verdict or payload persistence. Approved minimal DNS parsing is optional metadata support below.
7. Handover/loss invalidates underlying-network connections; close them and reconnect only through actual application retry/engine behavior validated by the spike. No cross-network replay of buffered application data by new application code. Show the monitor's interruption/reconnecting state honestly.
8. When failure follows successful Android `establish()`, the previous TUN may already be replaced. Do not infer continued protection from its old descriptor. Stop broken forwarding, clear observation, report failed/off, and attempt discard restoration only for previously enabled, still-authorized blocking. Report active only after restoration actually succeeds. If restoration fails, prominently say blocking inactive. No guaranteed fail-closed/lockdown claim is made for OS/service failure.

### Accounting, windows and resource bounds

Define bytes once at the TUN observation boundary: upload IP datagram bytes read from the TUN and accepted for forwarding; download IP datagram bytes written back to it. Count each datagram once at that boundary, including IP/transport headers. An accepted upload is not proof it reached the remote server. Retransmissions observed at that boundary count; engine-internal remote retransmissions do not count a second time. Blocked and engine-dropped packets remain separate; do not add their bytes to forwarded totals. Name the UI metric “Observed traffic,” not carrier billing, payload bytes or confirmed delivery. If the candidate only exposes late close totals, it does not meet the live-rate contract until a verified boundary hook exists.

Use session totals plus the bounds from SPEC: **2,048 flow summaries, 256 app groups, 360 ten-second buckets, 1,024 DNS associations, 16 MiB retained-metadata allocation budget**. Proposed engine limits: **1,024 concurrent forwarding flows**, **64 MiB total engine buffers**, half-open connection wait **10s**, DNS transaction tracking **5s**. Metadata eviction does not close established transport flows. Do not impose a universal short established-TCP idle timeout: push/idle connections must survive the candidate's explicitly recorded and tested policy. Record TCP/UDP/QUIC state expiry and admission behavior from the pinned engine in D3 after long-idle, push and mobile-battery tests; a convenient30s UDP timeout is not automatically valid for every protocol. At capacity reject new admission with `ENGINE_DROPPED`, rather than evicting arbitrary live streams to keep a clean chart. If hard limits cannot be enforced, do not ship unbounded native defaults. Resource rejection is not a rule block or threat. Limit UI publication to **once per second** and visible detail lists to paged **50-row increments**; do no package/icon lookup per packet. Metadata budget must include Kotlin/native copies, not just serialized record size.

Rates use byte deltas over real monotonic interval, multiplied by 8 for bits/s. Empty unobserved historical buckets are missing, never artificial zero samples. The chart displays at most the last hour and the actual start time; per-app sort is deterministic and unknown traffic is a real group. Eviction preserves bounded aggregate totals and announces truncated details. On `ClearActivity`, serialize ingestion, advance data generation, reset totals/time window and reject pre-clear callbacks. Stop/withdrawal/process death clears metadata; a result screen then says session ended, not stale live traffic.

### Optional observed DNS labels

The VPN must first preserve normal DNS behavior on the underlying network. Do not copy discard mode's dummy `10.203.0.1` into forwarding without a functioning reviewed design. No automatic public DNS server or DoH provider is introduced. Private DNS/DoT/DoH/QUIC tests are required; inability to preserve DNS rejects the engine candidate.

Name association is a secondary feature and may stay unavailable initially. Parse only directly observed, well-formed ordinary DNS messages in transient buffers: response matched to a bounded outstanding query by tuple/ID/question/session, maximum **4 KiB inspected message**, **16 compression-pointer hops**, **32 resource records**, and bounded CNAME traversal **8 links**. Truncated/TCP-fragmented/oversized/encrypted/ambiguous evidence is omitted unless a separately bounded validated reassembler exists; forwarding must continue independently. TTL is the minimum relevant answer-chain TTL capped at **10 minutes**; TTL0 is not cached. Associations are network/session scoped and expire on network change.

An IP may serve many domains. Show a candidate domain only with direct unexpired evidence and explicit provenance; conflicts show IP-only or an explicit multiple-candidates detail, never assert the URL visited. Never perform reverse DNS, external enrichment or domain lookup merely to decorate traffic. DoH/DoT remain IP-only. Parser failure cannot crash/drop an otherwise valid forwarded flow; telemetry fields remain absent.

### Acceptance and tests

Add controller transition/state tests, accumulator/parser tests and engine contract tests; extend existing `DiscardTunnelTest`, `FirewallRulesTest`, `FirewallServiceStopTest`, `InternetAccessViewModelTest` and `FakeInternetFirewall`. Preserve missing-file `BLOCK_SELECTED`, v1 `ALLOW_SELECTED`, v2 mode and corrupt-file behavior; the `FirewallState` constructor default is not the fresh-install store default.

Cover all four intent combinations, activation refusal, duplicate commands, consent read/write/withdrawal failure, rule conflicts, empty block-selected set, shared/unknown UID, revoked permission, queue saturation, stale generations, close during connect, post-establish engine failure, actual descriptor close, reboot/sticky behavior and no monitor auto-restart. Verify every protection/binding failure produces zero upstream traffic on controlled endpoints. A stopped emulator test double does not prove native socket closure.

Physical acceptance: dual-stack TCP/UDP, confirmed HTTP/3 without TCP fallback, Private DNS, DoH, IPv6-only/NAT64 where supported, long-lived connections, selected/unselected apps, shared/unknown ownership, user/profile scope, network handover, another VPN, 30 repeated transitions, notification denial, force stop, reboot and memory/FD stability. Compare observed counts with controlled TUN-boundary reference counts, recording the measurement boundary; compare throughput as diagnostic overhead, not accuracy of carrier usage.

## 5. F4 — factual DNS and captive-portal diagnostics

This tool reports resolver behavior, Android's portal/validated flags and the existing fixed HTTPS test outcome. It does not detect “DNS hijacking,” compare CDN IP sets, vote among public resolvers or infer attacker presence from NXDOMAIN/timeouts/TLS rejection. UI labels and guides must use that scope.

On entry, read passive facts only: default network path, reported Private DNS active/unknown, portal flag, validated flag and observation time. Reuse existing availability rules; false portal flag means Android did not report a portal, not proof there is none. Do not read/save resolver identifiers or provider hostname merely to populate the panel.

Explicit “Run diagnostics” requests D6 authorization for DNS and current existing HTTPS disclosure. Proposed fixed DNS name is `connectivitycheck.gstatic.com`, matching the already approved HTTPS destination; adding a distinct DNS operation still requires an ADR scope amendment. Do not introduce another host unless D5/D6 explicitly amend it. Query through the captured Network's normal resolver; respect Private DNS/VPN routing. No custom resolver, cache bypass or raw UDP fallback.

Algorithm:
1. Capture facts and epoch. If default local VPN has no tested compatible diagnostic scope, retain the existing Stop blocking and rerun route; never bypass it.
2. On API29+, use public `DnsResolver` Network-scoped query/cancellation with the documented normal resolver/cache behavior. Return at most **16 addresses**, **one A and one AAAA query**, **3s per query wait** and **5s DNS-stage foreground deadline**. API26–28 may use that Network's `getAllByName` on the single guarded worker with the same foreground wait; report a combined address observation rather than invented separate RCODEs. Unwinding worker guard remains held until actual platform completion. No accumulating replacement threads.
3. Record success/no-data/name-not-found/timeout/permission/unsupported/other error separately according to what the API actually exposes. Latency is resolver-call elapsed time and may include cache; never label it authoritative resolver RTT. Missing AAAA is normal and does not fail a usable IPv4 observation. IPs are transient details, not trusted expected answers.
4. Optionally run the existing fixed HTTPS probe once under its existing **4s connect/read and 10s foreground wait** limits, normal TLS, no redirects/cookies/cache/body. Reuse the adapter and its classifications. Total combined run foreground budget **16 seconds**, subject to actual worker-unwind limitation.
5. Re-read epoch before publication. Display independent observations and safe actions: Wi-Fi/sign-in route for a reported portal, retry/change-network guidance for DNS failure, Private DNS recovery guide, network/date review for certificate rejection. A valid HTTPS response confirms that endpoint transaction only. No automatic resolution of stored findings.

Portal handling uses public Settings actions from PERMISSIONS-SETTINGS. There is no public `ConnectivityManager.startCaptivePortalApp` contract in the inspected SDK. Do not follow portal-supplied URLs, probe an arbitrary cleartext login page or submit credentials. Private DNS guide uses the deepest verified public category with instructions; no invented `ACTION_PRIVATE_DNS_SETTINGS`.

Tests: DNS normal/cache results, zero answers, A-only/AAAA-only, NXDOMAIN only where observable, restricted/timeout, 17th-address truncation, late callback, epoch change between DNS/HTTPS, cancellation while uninterruptible resolver unwinds, portal and validated combinations, TLS mismatch/unexpected response and no attack verdict. Real controlled portal/captive networks are needed for acceptance; fabricated resolver outputs are unit inputs only.

## 6. F5 — explicit capped speed test

Requires D5 endpoint deployment/privacy and billing gates. Until then show a coded unavailable state; production does not use a public free service, mock timer or sample values. It is an HTTPS throughput test to one named operator endpoint, not a certification of ISP plan speed, a security scan or ICMP ping.

Before each run, disclose operator, source-IP visibility, network path, maximum application data, cap-limited behavior and that carrier totals may include overhead. On metered or unknown-metering networks require explicit confirmation. Confirm again if the captured path changes before start. No background scheduling or retries. Existing VPN remains in the data path only if that route is explicitly tested; do not bind around an external VPN or stop it. The discard firewall incompatibility remains an explicit stop-and-rerun choice.

**PROPOSED standard budget:** up to **24 MiB download + 8 MiB generated upload**, one transport stream per direction, **30 seconds total foreground time** including HTTP latency phase; per connection **4s connect/read** bounds within stage deadlines. UI says “Up to 32 MiB of test data, plus connection overhead.” This cap often prevents saturation on fast links; label the measured capped result accordingly. Do not silently increase usage for a prettier gauge.

Stages:
1. Acquire coordinator and capture epoch. Open fixed HTTPS origin only with normal TLS, redirect disabled, cache/cookies off and `Accept-Encoding: identity`.
2. Measure up to **5 sequential small GETs** to latency path, within **5 seconds total**. Measure request start through complete fixed response (including connection setup when incurred); label “HTTP response time.” Report median only with at least **3 successes**, show sample count; optional variability is max-minus-min of successful samples labeled response-time spread, not network jitter or packet loss. Failed samples remain counted in details.
3. Download fixed endpoint body, streaming into a reusable **64 KiB maximum buffer** and discard it; never write disk. Stop at **24 MiB or 10 seconds**, whichever comes first. Count only body bytes actually read and calculate `8 * bytes / transferSeconds / 1_000_000` Mbps. Timer spans first body byte to last read; keep request/first-byte delay separately in details. Require **1 second and 256 KiB** for a stable headline; otherwise show a short-transfer measurement with a limitation, not an extrapolated capacity claim.
4. Upload up to **8 MiB or 8 seconds**, whichever comes first, from generated bytes in a reusable **64 KiB buffer**, never a user file or observed traffic. After body send, require a valid server acknowledgment of received byte count. Upload headline is an end-to-end acknowledged application transfer rate over body send start to valid acknowledgment, including response delay. Never use bytes merely buffered locally as confirmed upload. If the deadline prevents acknowledgment, show upload incomplete and bytes attempted; no completed upload rate.
5. Stage/whole deadlines close the connection and stop workers. Preserve explicitly completed earlier stage values as partial; network change invalidates current-scope presentation. User cancellation is cancelled, optionally retaining already completed stage facts in that same transient view, never overall success. End with actual bytes, duration, provider, path, epoch/time, limits reached and measurement definitions.

HTTP/TLS/429/503/unexpected-length/encoding/schema errors are typed. No automatic retry, transparent transport replay or alternative origin; configure the chosen client accordingly and test connection-reset/body-replay behavior. Offer manual retry with a new usage disclosure. Cap every acknowledgment/error body at **4 KiB**. Normal server download is exactly24MiB; the client may intentionally stop at its earlier time cap and marks this limited. Unexpected early EOF is an incomplete stage, with observed bytes shown only as partial. If a server claims/sends more than the budget, reject/close without reading beyond the cap. Missing Content-Length may be supported by counted streaming, but contradictory/negative/overflowing lengths are invalid. A gzip response is invalid; do not measure compressed dummy content as line speed.

Tests use injected clock and bounded local/in-process transport fixtures: exact byte caps, timer math, zero duration, short transfer, chunked/early EOF, oversized body, disallowed redirect/compression, 429/Retry-After, upload acknowledgment mismatch, cancellation/closure, background/navigation loss, epoch change and coordinator exclusion. Controlled server plus real device proves pacing and actual byte use; fixture timings are not benchmarks.

## 7. F6 — public IP and approximate network location

Requires D5. User explicitly requests one lookup, after recipient/source-IP disclosure. Use the same approved origin and normal default-network path; respect VPN egress. One request, **4 KiB maximum decoded body**, **4s connect/read**, **8s foreground deadline**, no retry/fallback. Parsing waits for a complete bounded JSON document; epoch change invalidates publication.

Show the public source address observed by that one HTTPS request, IP family, timestamp, optional ISO country name and ASN/provider label. It is not the device's local address, GPS position, residence, ISP ownership proof or a leak test. A dual-stack device may receive one family according to the actual connection; do not imply both families were tested. Separate family-specific endpoints are out of scope until explicitly approved. Country/ASN unavailable leaves those fields absent with a neutral explanation; never fabricate city/coordinates/map pin.

Validate a numeric IPv4/IPv6 address without DNS lookup, zones or URL syntax; reject unspecified, loopback, multicast, link-local and private/non-global test output as invalid production response. Implement a reviewed address-range validator with tests, not `InetAddress.getByName` on arbitrary response text. Validate country against the documented ISO alpha-2 table (optional unknown stays absent), ASN as bounded positive integer, organization as plain **128-code-point maximum** sanitized text. Reject duplicate required JSON keys, wrong types, unsupported schema and oversized bodies; ignore only documented optional future fields. Do not log the response or validation exception.

Explicit Copy copies only the displayed address and shows feedback. No automatic clipboard access, external map, map SDK, device-location permission or browser lookup. Reopening after process death requires another explicit run. Changing DNS or the local firewall does not inherently conceal public IP; external VPN/proxy effects are described as the route of this request, not diagnosed beyond evidence.

Tests: IPv4/IPv6 canonical display, numeric parsing with no DNS, malformed/range-invalid fields, omitted geography, bad schema/body, duplicate fields, denied TLS, changed network, cancellation, off/metered/VPN state and LTR/copy semantics. Live acceptance must compare the controlled server's observed peer to the reported address without storing real user data in the repository.

## 8. Proposed owner-operated server API

This section is a **protocol proposal**, not an existing deployed service. Actual fixed origin, operator/privacy URL, deployment owner, hosting/log policy, database license and cost limits must fill the D5 record before the Android implementation is enabled. No example hostname is a production default. Servers are out of this Android repository's automatic deployment scope.

| Path / method | Request | Success response | Bound |
|---|---|---|---|
| `GET /v1/network/latency` | No query/body, no identity header | 204, empty body | Five requests/run; fixed no-cache response. |
| `GET /v1/network/download` | No user-selected size; client always applies local cap | 200 `application/octet-stream`, identity encoding, exactly24MiB incompressible test bytes unless client disconnects/time cap ends transfer | Never exceed server byte/time cap; compression and CDN caching disabled. |
| `POST /v1/network/upload` | `application/octet-stream`, at most 8 MiB synthetic bytes; bounded streaming/chunking supported by tested server/client | 200 JSON `{"schema":1,"receivedBytes":N}` after complete accepted body | Reject >8 MiB with 413; do not persist/request-log body. |
| `GET /v1/network/public-ip` | Empty, no query | 200 JSON `{"schema":1,"ip":"…","countryCode":null,"asn":null,"organization":null}` with optional fields populated when known | Entire UTF-8 response <=4 KiB; no city/coordinate/device fields. |

Common contract: HTTPS only, one fixed allowlisted origin, no redirects/cookies/client secret/account/device token, ordinary platform trust. `Cache-Control: no-store`, compression disabled for measurement bodies, and no persistent request correlation ID. Server identifies client IP from the actual peer, or only a verified trusted reverse proxy's configured field; never trust arbitrary client `X-Forwarded-For`. Edge/CDN logs must be reviewed separately from application logs. A promise of no application logging is insufficient if the platform retains source IP elsewhere.

For invalid requests return bounded JSON `{"schema":1,"error":"INVALID_REQUEST"}`; allowed errors are `INVALID_REQUEST`, `LIMIT_EXCEEDED`, `RATE_LIMITED`, `UNAVAILABLE`. Use 400/413/429/503 respectively; no stack trace, peer address or upstream payload. `Retry-After` for 429/503 is optional integer seconds, capped by the client at **3600 seconds** for display; it never schedules background retry.

Proposed abuse budget uses independent source-IP/path quotas, not a fictional correlated “run”: per10minutes allow **15 latency requests,3 download requests and3 upload requests**, with **72MiB total download and24MiB total upload body quota**; permit **30 public-IP requests per hour**. The client has the32MiB measurement-body cap per explicit run; small acknowledgment/error bodies and transport overhead are additional and bounded, not represented as zero. Shared NAT users may be rate-limited and receive honest guidance. No durable session token or device correlation identifier is added. Enforce concurrent request, duration, global egress/cost and connection limits at the operator. Exact operational caps must be finalized with hosting evidence. Per-source rate limiting uses transient memory with deletion by **60 minutes** and no durable IP history unless a separately disclosed and approved operator policy changes this. Infrastructure logs/retention and privacy obligations must be verified before claiming these limits operational.

Geo/ASN enrichment runs server-side from a licensed updated dataset, or an explicitly approved upstream contract; the app does not send a second lookup to a hidden vendor. Missing/failed enrichment still returns the observed IP with null optional fields. Dataset attribution, update cadence and accuracy limits appear in the provider/privacy record. No claim of precise location or provider trust is allowed.

Server acceptance: contract tests for methods/paths/caps/lengths/headers/encoding, IPv4/IPv6 ingress, trusted-proxy spoofing, unknown country/ASN, NAT rate limits, client disconnect, upload body disposal, slow-client deadline, deployment configuration and logging inspection. A local mock server validates the client contract only; it cannot clear the real deployment/privacy gate.
