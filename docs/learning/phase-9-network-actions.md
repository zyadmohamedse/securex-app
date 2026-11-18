# Phase 9 — Network tests and direct actions

29 October 2026. Network only; the next page and Phase 10 are not started.

## Why the previous version failed

The owner tested the installed version and rejected the reading-oriented router guide.
It offered manual advice while the automated action still read a few fast Android flags.
Making that work look slower would not add detection. The owner wants a visual scan,
real evidence and a direct corrective action. The previous guide is removed from the page.

## Decision and assumptions shown before implementation

Flagged the conflict with the existing no-INTERNET/passive-only contract before coding.
[ADR-0014](../adr/0014-explicit-network-security-test.md) records the explicit, bounded extension.
The owner confirmed ownership/authorization for the connected test network. Product use
still asks for session authorization before probing a gateway. HTTPS requires a separate
short disclosure/opt-in because Google receives IP/transport metadata. Both default off
after process death; neither changes URL consent or stored health policy.
Gateway authorization binds to the transient default Network. Changing networks requires
renewed confirmation. Leaving the page or backgrounding it cancels active tests.

Reuse the current Android modules, palettes, fonts, circular action, local health repository
and five destinations. No dependency/runtime/library is added. Domain ports and coded
evidence live in core:domain, Android sockets/TLS in core:data, session state in the Network
ViewModel, and stateless rendering in feature:wifianalyzer. Enum evidence is not an ML model.

## What the app actually does

The existing serialized health refresh still reads device/network/app facts and atomically
saves coded health data. `HealthStateController.refreshAndAwait()` reuses that same operation
so optional tests start after it; it preserves observer-before-writer ordering and cancellation
cleanup. Other pages retain their existing refresh entry point. This is not a second health store.

Optional gateway tests then run sequentially on exactly one private IPv4 default Wi-Fi gateway:

| Test | Required evidence | Meaning and direct action |
|---|---|---|
| Telnet / 23 | Telnet option negotiation, not just a successful TCP connect | Review the unencrypted login service; disable it through router controls or change networks |
| FTP / 21 | 220 greeting explicitly identifying FTP | Review unused legacy file transfer; disable it through router controls or change networks |
| HTTP / 80 | A recognizable HTTP response to fixed HEAD bytes | HTTP responds; this does not establish a login page or credential exposure. Prefer HTTPS for administration if available |
| Optional HTTPS | Normal Android certificate/hostname acceptance plus expected 204 from one fixed Google endpoint | Confirms only this authenticated connection at this time; certificate rejection offers switching networks, never an attack assertion |

Raw gateway responses are limited to 512 transient bytes; no identifier/banner/credential is
logged or stored. No public IP/subnet/device sweep, authentication, commands or exploit is sent.
Router testing is unavailable for cellular, VPN-default, ambiguous/public/IPv6-only gateways.
Restricted APIs/permissions, timeouts and unrecognized replies remain unconfirmed. A closed
port is informational, never a successful vulnerability test. HTTPS has no redirects, body
download, custom trust root, relaxed hostname verifier, cache, retry or fallback destination.
Cancellation closes the active socket/connection; worker guards prevent queued retries.
Platform DNS can outlive cancellation; the foreground wait is bounded, its internals are not.

Results are session-only with separate observation times. Network changes invalidate active
test results. They do not update Room, the timeline, coverage policy 4 or earlier durable findings.
Current and historical health warnings remain visible. Opening/returning from Settings is not
proof of resolution. The direct action opens Wi-Fi controls with a safe fallback/error state.
Vendor router settings cannot be silently toggled by a normal Android app.

## What changed visually

The circle is the scan action and displays evidence-colored result segments after work finishes.
Counts show confirmed, review and unconfirmed results. They are not a safety percentage. Proxy,
VPN, DNS, network availability and closed ports do not inflate green security passes.
Real gateway stages show indeterminate work and completion, then collapse. Cheap Android reads
may finish together. No artificial delays or fake step completion are added. Corrective actions
remain outside the fold; technical facts and individual results stay optional. AR/EN share one
tree and theme geometry, including large text; numbers continue to use Latin digits.

## Verification and remaining evidence

Initial focused runs exposed an observer-order regression and synthetic route-fixture problems;
they are retained in `output/network-action/tests-first/` and `tests-second/`. They are not passing
evidence. The controller ordering/cancellation and route fixture were corrected before final gates.

Final host gate passed: `output/network-action/verified-host/Host.json`, exit 0.
Debug build, all JVM/host tests, domain/model/testing/security/build-logic checks, domain
coverage-report generation, Android lint and Kotlin style checks succeeded. Reports contain
**381 tests in 98 suites, 0 failures/errors/skips**. The separate Python privacy-gate negative
suite passed all 8 cases. Lint reports contain **0 errors, 12 warnings and 2 hints**. Existing
plural candidates, unused resources/API attribute and locale-split warnings remain; Network
adds a harmless EmptySuperCall warning in the cleanup hook. This is not a warning-free build.

The last pass adds regression checks for delayed cancellation cleanup overwriting a newer
session and shared health refresh incorrectly showing queued optional probes. A generation
counter rejects stale cleanup; progress reads the active test session, not idle option state.
The page assembly remains a cohesive larger composable; protocol operations, orchestration,
result projection, progress and consent-dialog rendering are separate files.

112 final host Compose frames cover four language/size configurations, both themes, regular
and optional-test states. They are synthetic coded fixtures, not physical acceptance or a
network-attack detector evaluation. Release/R8 passed: `output/network-action/release/Release.json`, exit 0 (5m 15s).
The static release manifest/schema/backup/logging/R8 gate passed; its bounded scope is
recorded in `output/network-action/release-privacy.txt`. No signed distribution or live
network evaluation is claimed.

Review APK: `output/network-action/SecureX-network-actions-2026-10-29-debug.apk`.
SHA-256: `3839c8da52248684f57d7fe1295b1d2be973e69642d287d7f9ff9a1e531f3b4b`.
The reproducible summary is `output/network-action/summary.json`; the current gallery is
`output/network-action/index.html`. The owner explicitly deferred phone testing on 29 October because the phone is unavailable. This candidate is not installed or physically validated in this repair.
Unit adapter doubles and host renders are not malicious-network evaluation. Real certificate
rejection, captive portals, VPN/metered/restricted/OEM/API variants, TalkBack, process death,
rotation and participant comprehension remain separately assessed; no usability score is invented.

No background monitoring, traffic interception, ad blocking, firmware/CVE evaluation, WPS audit,
password-strength measurement or evil-twin/DNS-hijack detector is claimed. Those need their own
tested methods and scope. Android target 37 adoption needs the local-network permission flow;
the current target stays 36. The privacy policy and Data Safety draft now disclose the extension.
