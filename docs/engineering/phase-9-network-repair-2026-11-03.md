# Phase 9 — Network field-test repair, 3 November 2026

## Scope and assumptions

The owner tested the 2 November APK and reported a stop/edit spinner that did not end,
blocking until reboot, lost rules after reboot, immutable active rules, weak bilingual
search, unreadable disabled switches, unbounded packet numbers, and a scan/result/manual
presentation that did not sufficiently match the supplied references. The owner selected
the recommended layout: scan at the top, protection in a compact row underneath, with no
second scan card below. Scope remains Network and its platform adapters in Phase 9.

The stop path previously called stopService and waited for onDestroy to close the TUN.
An Android VPN can remain system-bound: destruction is not a reliable stop command.
The repair explicitly closes the descriptor on the stop command before reporting OFF.
The regression must check descriptor closure before onDestroy, not merely a mocked OFF
value. Retired packet readers cannot close or report failure against a newer session.

## Operational changes

Active per-app changes request a replacement interface. Android's Builder.establish
replaces an existing interface only on success; the old descriptor is retained until
then. Failure before replacement retains the previously applied rules and reports an
error. UI startup/update/stop states cannot be mistaken for applied new rules.

ADR-0015 is amended before implementation: user-selected package names and the enabled
flag are durable operational settings, not a persisted discovered inventory. A versioned,
bounded AtomicFile in noBackupFilesDir stores them; writes serialize, with atomic recovery
and explicit failures. App labels, bilingual aliases, inventories, destinations, packet
contents and counters are never stored. Corruption does not reset the file or enable VPN.
Normal BOOT_COMPLETED restores explicitly enabled rules after credential unlock; sticky
Android service recreation also reads them. prepare() remains mandatory. No lockdown,
force-stop restart, protection before unlock, OEM guarantee or takeover of another VPN
is claimed. Stop and revoke save disabled state.

The selector reads available Arabic/English application label resources and searches
them plus the displayed label and package name. It remains bounded and starts at 20,
adding 10 per tap. Active rows now apply a changed selection without a stop/edit gate.
An explicit blocked icon identifies an empty allowlist. The hub packet count uses Latin
K/M/B notation; exact counters remain transient. Disabled/off switches retain visible
tracks, borders and thumbs. The ring, progress and result use a shared scan mark; the
shield's detached dot/spinner is removed from the hub. Manual accordions have a subtle
amber tint and continuous numbered step connectors.

The owner's follow-up found another important distinction: selecting apps while blocking
is OFF prepares a draft, not an active permission. The editor now says SecureX is not
blocking any app, uses gold selected switches with In your list / Outside your list, and
labels activation Start blocking with this list. Only ACTIVE rows say Allowed / Blocked
with green/red status. This avoids automatically cutting other apps' connectivity merely
because the user edits a draft. Applied selections remain saved; an unactivated draft
is memory-only and is not described as saved or already enforced.

## What a scan can actually establish

The old presentation confused exact strength with presence of encryption, and included
disabled optional tests among performed results. The repair confirms the narrower,
supported question: Android reported encrypted Wi-Fi (including PSK/EAP), without claiming
its cipher strength. Absence of a recommended proxy confirms that specific setting,
not absence of interception. A verified fixed-endpoint HTTPS response confirms that
connection only. Optional tests are offered in the initial explicit scan flow and require
their existing per-session consent, rather than being discoverable only after results.

TCP ECONNREFUSED is now a distinct result: the tested port rejected this connection at
that time. A generic ConnectException, unreachable route, timeout or silent UDP response
cannot pass. Recognized Telnet/FTP/HTTP responses retain review findings; SSH/UPnP do not
prove compromise. Disabled tests are excluded from performed-test rows. Confirmed checks
have visible green checks in the primary result. Incomplete attempted checks remain
disclosed, with details and retry; zero completed checks never produces an all-clear.
No new remote endpoint, location permission, interception, exploit or health-policy change.

Sources: [Android VPN lifecycle](https://developer.android.com/develop/connectivity/vpn),
[Builder replacement semantics](https://developer.android.com/reference/android/net/VpnService.Builder#establish()),
[WifiInfo security types](https://developer.android.com/reference/android/net/wifi/WifiInfo#getCurrentSecurityType()).

## Verification

Receipts and updated renders belong in `output/network-repair-2026-11-03/`.
The initial run found a missing test-only core:testing dependency and four outdated UI
assertions. The dependency was added only to testImplementation; assertions now require
the narrower encryption-presence wording and explicit HTTPS choice, and exclude disabled
tests. A refusal regression initially ran against JVM Android stub constants; it moved
to Robolectric rather than treating the stub's zero constants as a real kernel result.
The corrected host-final gate passed 88 platform-data tests, 46 Network tests and 83
domain tests, debug build and global ktlint. Platform/Network/app debug lint passed in
lint-data/, lint-network/, lint-app/. The unsigned release/R8 gate passed in release/.
The later OFF/draft clarification adds another UI regression and has separate draft-ux
receipts, so those earlier passes are not presented as its final validation.

Final OFF/draft revision passed all 47 Network tests, debug APK and global formatting in
`draft-ux-host-fixed/`, Network/app debug lint in `draft-ux-lint-network/` and
`draft-ux-lint-app/`, and unsigned release/R8 in `draft-ux-release/`. Its initial regression
needed the LazyColumn's scroll-to-item action before selecting an uncomposed row; the
corrected test verifies that row's draft state description and no automatic activation.
The final static release privacy gate and its 10 negative/positive regression probes passed.
`verification.json` ties receipts, scope and the installed Debug APK checksum together.
Twenty-four synthetic Compose native frames cover six screens in Arabic/English and
light/dark, including English narrow large text; they do not replace device accessibility
testing. The review gallery also separates actual phone captures from those fixtures.

After the owner authorized USB debugging and opened SecureX, Samsung SM-A155F / API 34 checks
observed the English facebook search returning Arabic matches, ACTIVE app toggles changing
allowed → blocked → allowed while the master stayed checked, and explicit stop returning
OFF with the service absent. Empty-rule start/stop also completed; the empty-allowlist
icon was present. Only SecureX was used as a temporary selected test app; the test list
was restored to empty and blocking OFF. No third-party app inventory or traffic was saved.

The later installed OFF/draft update also passed a phone observation: master unchecked,
test app selected, explicit OFF notice and In your list label, with no firewall service
running. The draft was cleared, search reset, and Network hub left open with protection
OFF. This was an actual device check, not a rendered fixture. No device reboot was performed.

An explicit authorized gateway/HTTPS scan on that phone produced green confirmations for
reported link encryption, absence of a recommended proxy, fixed-endpoint authenticated
HTTPS, and explicit rejection of Telnet/FTP/SSH ports. HTTP responded and remained a review
observation, not a compromise assertion. UPnP did not complete and was not marked passed.
Actual scan/result screenshots contain no network identifier or raw banner; native fixtures
remain synthetic. These UI/lifecycle observations are not every-app IPv4/IPv6/DNS enforcement
or a malware-detection evaluation. No reboot, force stop or additional OEM was tested.

Remaining physical checks must distinguish stopping,
live replacement, failure retention, Wi-Fi/mobile, IPv4/IPv6/DNS, revoke, normal reboot
after unlock, force stop, shared UIDs and another active VPN. Never reboot the owner's
phone merely to satisfy a test without an explicit instruction.
