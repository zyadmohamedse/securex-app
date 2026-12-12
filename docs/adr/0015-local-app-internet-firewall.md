# ADR-0015 — Explicit local app internet firewall

## 12 December 2026 — Restart ordering

Restore an enabled selection only from the off state, with no pending rule edit.
Check the operation generation again after reading storage. A newer start or stop
owns the state even if boot restoration finishes later. A restored selection
does not count as an active tunnel until establishment succeeds.

## Overview switch and saved rule edits — 12 November 2026

The overview switch is the in-app firewall activation control. Manage Apps edits a draft
and saves explicit rules. Saving while off persists a disabled configuration. Saving while
active applies the selected packages through the existing tunnel update path. A change of
mode, or removing the final entry in selected-app blocking mode, requires turning blocking
off first. Android consent follows the overview switch. Activity and scan pages route users
back to the overview for activation changes.

## Selected-app blocking and activity presentation — 9 November 2026

Add an explicit mode that routes only selected apps into the discard interface. Other
apps keep their system routes. An empty selected-app blocklist never establishes a
tunnel, since Android treats an empty inclusion list as all apps. Existing v1 rules
retain their allowlist semantics; v2 persists the mode with the same bounded package set.
Mode changes are made while stopped. The default for a fresh installation is selected-app
blocking. Unreadable files still fail closed with a visible error.

Show observed discarded packets as firewall activity while the user runs the firewall.
This is operational feedback. No packet parsing, destination collection, extra usage
permission, background anomaly detection, or malware verdict is introduced. The current
discard interface cannot observe traffic routed outside it. Research for suspicious
activity requires a separately validated observation and alert policy before shipping it.

## Owner-requested correction — 3 November 2026

The owner's physical test exposed a stop lifecycle defect and requests live rule edits,
plus restoration after reboot. This amendment supersedes the transient-selection,
immutable-active-selection and no-boot-restart decisions below. Persist only the explicit
enabled flag and bounded user-selected package names as operational configuration in an
atomic, app-private no-backup file. Never persist discovered inventories, labels, counters,
packet contents or destinations. Unreadable configuration is an explicit recoverable error,
not permission to enable blocking or overwrite the file. Stop must close the TUN explicitly,
before reporting OFF; stopSelf/onDestroy alone cannot establish that it closed.

Apply active edits by establishing a replacement Android VPN interface before closing
the previous descriptor. Failed replacement retains the old rules and reports failure.
Commands and configuration writes serialize; stale packet readers cannot change a newer
session. Add normal RECEIVE_BOOT_COMPLETED and a non-exported, protected-broadcast-only
receiver to restore an explicitly enabled configuration after normal boot/unlock. Use
START_STICKY for Android-managed service recreation. Recheck prepare() every time; never
replace a newly chosen VPN, silently reacquire permission, or claim lockdown, protection
before credential unlock, guaranteed OEM restart or protection after force stop.

Scanning still uses the default network. Disabled tests are excluded from performed-test
results. Positive PSK/EAP observations can confirm only that link encryption is reported,
not exact strength. A kernel-confirmed ECONNREFUSED can confirm rejection of that tested
port; timeout, unreachable and silence cannot. Existing durable health policy is unchanged.
No new target, exploit, location access or traffic inspection is authorized by this repair.

Sources: https://developer.android.com/reference/android/net/VpnService.Builder#establish()
and https://developer.android.com/develop/connectivity/vpn

2 November 2026. Owner-requested Phase 9 extension; supersedes the no-background-network
capability boundary in ADRs 0009/0010 only for the explicit service below.

## Decision disclosed before implementation

Use Android VpnService as a local discard interface, not a remote VPN. Route IPv4 and
IPv6 default traffic into a TUN; read and discard its packets without inspecting,
forwarding, logging or storing contents or destinations. Selected packages are excluded
from this VPN and use their ordinary connection. An empty selection blocks all covered
apps. Never use addAllowedApplication as an internet allowlist: it would invert routing.
No allowBypass, no ML, no TLS interception, no threat verdict from traffic volume.

Scope is the current Android user/profile, Wi-Fi and mobile data while the service runs.
Not a promise about system exemptions, other profiles, tethered devices or protection
after service death, revocation or stopping. No always-on/lockdown claim: bypassed apps
are incompatible with lockdown. Android's VPN consent replaces any other active VPN.
The UI must disclose these limits before activation and only report active after establish.

The owner requested 20 app rows initially, then 10 more per tap. Query launcher-visible
apps plus the three explicitly queried helpers below, bound processing, show partial scope
and a search field. Selection is a transient
operational allowlist, not a persisted inventory. No QUERY_ALL_PACKAGES. No process-death
auto restart, boot receiver or silent activation. Discard all selection and session counts
on process death. The explicit service may continue while the screen is closed, with a
foreground notification and a Stop action; it stops on revoke/destroy. Stop reopens access.

Use FOREGROUND_SERVICE and FOREGROUND_SERVICE_SYSTEM_EXEMPTED after VPN preparation
(Android 14 VPN eligibility). A system-bound exported VpnService is protected by
BIND_VPN_SERVICE; this is an explicit exception to the launcher-only export rule.
No new dangerous runtime permissions. Notification denial does not certify inactive VPN.

Packet counts are aggregate, transient and labeled discarded packets, never attacks.
Allowed apps bypass the interface and are not measured. App selections are immutable
while active: stop, edit, restart. Failure is visible; never silently fall back to success.

## Bounded scan extension

Extend ADR-0014's explicit owned-default-gateway tests with SSH banner recognition (TCP22)
and one unicast SSDP discovery request (UDP1900) to that same private IPv4 gateway.
No subnet/multicast scan, authentication, exploitation, redirects or UPnP configuration.
Positive responses establish exposed service presence only, not compromise. Consent copy
lists all ports. Unavailable or unrequested checks are never passes. Results stay transient.

## Acceptance

Host tests must check routing configuration, lifecycle/error states, list expansion,
consent cancellation and protocol parsers. Real-device IPv4/IPv6/DNS, selected/unselected
apps, stop/revoke/process death, OEM/profile/another VPN and Play/privacy review remain
release gates. Owner deferred phone tests; no deployment-ready claim until those pass.

Sources: https://developer.android.com/develop/connectivity/vpn
and https://developer.android.com/develop/background-work/services/fgs/service-types

## UI and lint clarification after implementation review

The owner supplied explicit visual references, now recorded under new designs/network-protection-2026-11-02. The implementation follows their composition rather than the rejected incumbent-based draft. Direct gateway/HTTPS tests require stopping the local discard VPN; the UI offers that action and does not restart it silently. Previously applied, unchanged rules may be explicitly restarted from the hub in the same in-memory session. No boot/process-death restart or draft auto-apply is added.

A service-local ForegroundServicePermission lint suppression addresses the static exact-alarm-only check. Android's configured-VPN eligibility is an alternative in AOSP ForegroundServiceTypePolicy (ACTIVATE_VPN app-op). The normal foreground permissions remain declared, prepare() is checked, and failures remain visible. No alarm permission or broad lint suppression is justified.

## Selectable network dependencies — journey review

Before extending the selector, the owner-facing implementation review flagged that a
strict whitelist can block an allowed app's separate sign-in, push or download component.
Make Google Play services (`com.google.android.gms`), Google Services Framework
(`com.google.android.gsf`) and Android Download Manager (`com.android.providers.downloads`)
selectable when actually installed and visible, through three fixed manifest queries.
They are not automatically allowed or classified as trusted. Other non-launcher apps
remain outside this bounded selector. No installed-package enumeration, QUERY_ALL_PACKAGES,
durable inventory or new runtime permission is introduced. The whole list remains capped
at 500; the UI still begins at 20 and adds 10 per tap. The Phase 7 inspector is unchanged.
This is a targeted firewall-configuration scope exception, not comprehensive app visibility
or a guarantee about every OEM dependency.
