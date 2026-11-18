# Phase 9 Network suite implementation

The Network hub opens a Tools page with visible Wi-Fi devices, DNS diagnostics, and
the Private DNS guide. The app shell has four primary destinations. Home opens
Settings and Data Controls, and Settings has a visible Back action.

The device finder uses Android's scoped service discovery API. It requires Android 14
or newer with T extension 22 and explicit permission from the user to search the
current Wi-Fi. It reports advertised, on-link addresses, with no port sweep or
complete-inventory claim. The search retains up to 128 results in memory and stops
when the user leaves. The authorization and on-link limits are in ADR-0014.

The Wi-Fi overview explains the encryption type Android reports. It guards the
platform getter on older Android versions. The DNS page reads Android connection
facts, and a consented lookup uses the normal resolver for the existing fixed
hostname. The lookup does not infer attacks or contribute to stored health results.
ADR-0017 records the separate request scope. Private DNS uses a copyable hostname
and Android's public Settings entry.

Speed and public IP have bounded parsing and rate calculations with regression
fixtures. Live requests require an approved deployed HTTPS service and transport
integration. The existing discard firewall remains the stable mode. Forwarded
traffic monitoring requires the dependency and device evidence in the implementation
specification.

Physical validation remains pending for Wi-Fi discovery, portal sign-in, Private DNS
on OEM settings, and Arabic and English layouts with TalkBack. Host checks cannot
prove on-device discovery or VPN behavior.

Host evidence: debug APK assembled. Network feature tests passed (55), as did
the focused DNS and diagnostics protocol tests (6) and navigation shell tests (10).
The broad data suite and the final lint invocation were stopped after they
stalled. Lint, release shrinking and physical device tests remain pending.

15 November phone follow-up. On an Android 14 phone with a VPN active, the network
scan completed with limited coverage and the optional HTTPS test verified its
endpoint. The original result incorrectly suggested connecting to Wi-Fi without
explaining the VPN limitation. The rebuilt APK now explains the VPN scope, verified
by repeating the scan on the phone. Router results that could not be assessed no
longer receive a test timestamp. The debug build and focused screen/session tests passed.
The Private DNS shortcut opened Android's Connections screen. The DNS page correctly
kept its active lookup unavailable on the VPN route. This phone reports T extension
14 and a 4 KiB page size. The current scoped discovery adapter requires extension 22.
The phone is suitable for 4 KiB forwarding tests once a prototype exists. It cannot
provide the separate 16 KiB compatibility result.

### Remaining-feature prototypes

`NetworkDiagnosticsClient` opens only the four fixed HTTPS paths on an injected
origin. It disables redirects, caps transfers, uses the platform trust configuration,
and disconnects the active request on cancellation. The public IP parser rejects
nonpublic response addresses. No live origin is configured, and the client is
not yet connected to a release screen or the selected-network adapter.

Run `node --test tools/network-diagnostics-fixture.test.mjs` for the local service
contract. The fixture binds to loopback and returns a reserved sample IP. This is
an HTTP protocol fixture. Android HTTPS trust, connection binding, per-stage
deadlines, and real provider behavior still need end-to-end tests.

`TrafficSessionTotals` is the first forwarding accounting component. A session
reset rejects old events. Rule drops, engine drops, and observed traffic get
separate counters. The component is not attached to the discard reader. The
forwarding-engine integration, per-app attribution, and device tests are pending.

Network scan results now show confirmed Wi-Fi and HTTPS findings before the
technical detail disclosure. SecureX blocking permits a basic scan while router
and HTTPS probes are skipped. The existing health classification is unchanged.
