# Phase 9 — Network protection implementation

2 November 2026. Scope: implement the owner's four-screen direction in the live Network
destination, not just Debug. Preserve SecureX's identity and five root destinations.

Before coding: inspected the existing Network feature, platform probes, shared components,
ADRs 0008–0011/0014, design rules and installed Impeccable/Material 3 skills. Main task is
Operate: scan, act, select allowed apps, inspect session counts. No invented safety score.
The user specifically pins the earlier four-image flow, so no alternative visual-world
tournament is appropriate. Existing tokens/fonts/logo and theme geometry stay authoritative.

Assumptions: 20 is the initial visible page size, not an enforced maximum selection count;
each Show more adds 10. Block-all-except-selected is explicit and OFF by default. A local
discard VPN can enforce this without implementing a full forwarding proxy. This is a
major capability change, recorded before implementation in ADR-0015. No raw inventory,
payload, destination history or health policy change. Phone tests remain owner-deferred.

Planned live flow: Network hub with compact scan result and protection entry; full app
allowlist editor; actual aggregate discard-session activity; scan detail and one optional
manual-security section. Reuse stable installed Material 3; no dependency upgrades.

## Reference correction and implemented journey

The first live draft reused too much of the incumbent layout. The owner rejected that
and supplied three explicit reference PNGs. They are preserved in
`new designs/network-protection-2026-11-02/reference/`; its README is the visual contract.
The final presentation follows their white shield hero, local-VPN rule row, app collage,
compact activity card, circular scan entry, app filters/individual rows/sticky Apply,
amber result/action, scoped HTTPS confirmation, and numbered manual accordions.
Illustrative phone chrome and invented destination alerts are not product capabilities.

The Network hub keeps the five root destinations. Its editor, scan, activity and manual
children receive focused layout through an app-owned callback. Back from manual steps
returns to the scan or hub that opened them; app management opened from Activity returns
there. Only coded panels/parents are saveable. Draft rules stay in the ViewModel memory.
Start scan starts the explicit flow; Last result does not start a scan. After a successful
setup in this process, the hub switch can reuse the last applied rules only if no draft
changes exist. First setup or changed drafts enter the editor and explicit Apply disclosure.

Twenty apps are available first, then ten more per tap. Search and All/Allowed/Blocked
filters reset paging, not selection. Keyed lazy rows avoid composing every expanded app.
Apply remains reachable outside the scroll area. While the VPN runs, rules are read-only;
Stop and edit closes it before edits, and Apply starts the new selection. No gap is called
continuous protection. Denial, failed loading, failed activation, starting and stopping
have explicit states. No UI switch alone proves an Android service is active.

The local VPN is the default network while active. Direct gateway/HTTPS tests therefore
ask the user to stop blocking before scanning, with an in-app Stop action. Blocking stays
off until explicitly restarted. This avoids pretending to inspect underlying Wi-Fi through
a VPN or silently exempting SecureX from the user's rule. Optional network consent and
actual per-service progress remain intact; there are no timed fake scan stages.

## Code and functional boundary

- `core:domain/network/InternetFirewall.kt`: pure Kotlin operational port and state.
- `core:data/network/AndroidInternetFirewall.kt`: bounded launcher visibility plus three explicitly queried network helpers, transient
  applied selection and session state. No inventory database, background app enumeration,
  broad package permission or boot auto-start.
- `InternetFirewallService.kt`: permission-protected Android VPN. IPv4 and IPv6 defaults
  enter a local TUN and are read/discarded, not forwarded. Selected packages use
  `addDisallowedApplication` to bypass the discard interface. `addAllowedApplication`
  would invert this policy, so the host Builder test explicitly rejects that inversion.
- `InternetAccessViewModel.kt`: draft selection, filters, paging, recoverable load failure
  and cancellation. `NetworkRoute.kt` wires Android VPN consent and navigation.
- `NetworkHubScreen`, `InternetAccessScreen`, `NetworkScanVisuals` and manual components:
  existing fonts, tokens, shapes and one theme-independent geometry. Service state is
  independent of scan evidence. Packet counts are not attacks or distinct connections.

Only establish success publishes ACTIVE. A generation token rejects stale service updates;
startup/revoke/destroy serialize access to the TUN. Stop closes it before OFF. Packet
contents/destinations never leave the reader, get logged or get stored. Aggregate counters
are published at a bounded rate and remain in memory. Allowed apps bypass the interface
and are not measured. System exemptions, other profiles and tethered devices are not
covered claims; shared Android UIDs can share exclusions. Always-on/lockdown is unsupported.

The scans comprise existing encryption/proxy observations, Telnet/FTP/HTTP responses,
new SSH banner recognition and one unicast SSDP request to UDP1900 on the explicitly
owned default private IPv4 gateway, plus optional fixed-endpoint HTTPS. No multicast,
subnet enumeration, authentication, device configuration or redirected-location fetching.
Responding SSH means encrypted administration is present, not a vulnerability. UPnP
presence merits configuration review, not a compromise verdict. Refusal/unavailable/error
never passes a check. A failed adapter is now incomplete rather than mislabeled unrequested;
completed positive observations in that session are retained. Health policy/storage are unchanged.

## Platform and release review

The configured VPN's Android 14 foreground-service exemption is supported by the official
[AOSP policy](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/core/java/android/app/ForegroundServiceTypePolicy.java),
which includes the ACTIVATE_VPN app-op. Lint incorrectly requires an exact-alarm permission
for this manifest case. The suppression is limited to that service's
ForegroundServicePermission finding, with the documented runtime VPN prerequisite; no
alarm permission, global baseline or disabled lint gate was added. Runtime preparation
and failure handling remain required. See [Android foreground types](https://developer.android.com/develop/background-work/services/fgs/service-types).

The release manifest allowlist now requires the protected VPN service, its two normal
foreground permissions and always-on opt-out, with negative regression probes. Privacy
copy and the Data Safety draft describe the local service and expanded gateway tests.
[Play's VPN declaration](https://support.google.com/googleplay/android-developer/answer/12564964?hl=en)
and foreground-service/account eligibility still require exact-artifact owner review.
No declaration was submitted and no Play approval is implied.

## Verification and remaining acceptance

Passing receipts are collected under `output/network-firewall/verified-build/`,
`service-final-build/`, `service-final-lint/`, `app-final-lint/` and `release-standard/`
inside `output/network-firewall/`. The earlier `accepted/` attempt is not an overall pass.
Native frames and the review gallery are under `output/network-firewall/`. Host frames use synthetic fixtures,
not detected phone data. English narrow large text and Arabic normal light/dark renders
are distinct from actual device screenshots. Earlier attempts include a Gradle native-memory
failure, followed by successful compilation/tests at 512 MB. Whole-app lint then exhausted
that heap in prolonged garbage collection; only that task's own Gradle daemon was stopped.
Debug gates run separately with the existing low-memory workflow at 768 MB. The 768 MB
release attempt (`release-final/`) filled its heap during R8 and its verified task daemon
was stopped. Release verification uses the script's standard 1536 MB release heap in
`release-standard/`, without system memory changes. Render tests also needed to open the
newly nested details parent. No dependency version
or verification policy was relaxed.

Pending physical acceptance (owner deferred phone tests): real selected/unselected apps,
IPv4/IPv6/DNS and existing connections; Wi-Fi/mobile handover; VPN replacement, revoke,
stop/restart and process death; notification visibility/action; OEM/system/shared-UID/work
profile limits; battery/throughput; Android permission/settings panels; Arabic/English
large-text/landscape/insets/IME; and real TalkBack. Host tests do not establish enforcement,
malware detection, usability-study success or deployment readiness. Phase 10 is unstarted.

Host regression evidence: 41 Network tests, 82 platform-data tests, 83 pure-domain tests,
and the focused 10-test app navigation suite passed. These are scoped test groups, not
a claim that every repository test was rerun. The final debug build and global ktlint
check passed in `service-final-build/`; platform and app debug lint passed in
`service-final-lint/` and `app-final-lint/`. The Network-specific lint receipt is
`lint-network-final/`. Twenty-four synthetic native frames cover the six Network states
in Arabic/English and light/dark, with the English frames using narrow, large text.
The gallery includes the supplied references for review; it does not claim a usability
study winner or exact equivalence with an exported image at every Android font scale.

Final release verification passed with the standard 1536 MB heap:
`output/network-firewall/release-standard/Release.json` records `assembleRelease`, exit 0,
including R8 shrinking. The static release privacy gate passed against the generated
release manifest and mapping; all nine privacy-gate regression tests passed. This is an
unsigned release build check, not a signed distribution or Play acceptance. The review
Debug APK and its SHA-256 are recorded in `output/network-firewall/apk.json`.


App-level lint also caught the ordinary NotificationManager.notify update path. The service
now updates its required foreground notification through startForeground, including its
active-state update. No POST_NOTIFICATIONS permission was added. Android permits starting
a foreground service without that runtime grant, but notification-drawer visibility may
be restricted; the app Stop action and Android VPN/task-manager controls remain available.
See [Android notification permission](https://developer.android.com/develop/ui/compose/notifications/notification-permission).
The targeted helper-selector regression verifies that a known non-launcher service is
selectable while an unrelated non-launcher package is not enumerated or automatically allowed.
