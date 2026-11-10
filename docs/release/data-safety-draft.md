# Play Data Safety — artifact-specific draft

**3 November superseding review required:** ADR-0015 adds an explicit local discard VPN, foreground service notification, locally saved user-selected firewall rules, transient session counters, and TCP22/unicast UDP1900 gateway checks. Normal boot may restore an explicitly enabled policy after unlock while VPN authorization remains available. The versioned operational rules file is private and excluded from backup; discovered inventories and labels are not saved. No packet contents or destinations are logged, persisted or forwarded. Play VpnService/foreground-service declarations and exact-artifact device enforcement are pending owner release gates.

**29 October superseding review required:** ADR-0014 adds optional session-consented HTTPS to Google (public IP/transport metadata), plus bounded local gateway protocol tests. The historical no-transmission/no-INTERNET answers below are invalid for this candidate and must not be submitted. Inputs/results are not included in those requests. Final Play classification, SDK review and the signed-artifact declaration remain owner release gates; this is not a submitted declaration.


Date reviewed: 2026-10-10. Not submitted. Recheck these answers against the exact signed release,
all dependencies and the current Console questionnaire before distribution.

| Question / area | Proposed answer and reason | Gate |
|---|---|---|
| Collect or share user data? | No app-owned off-device collection or sharing found in the reviewed implementation. Local URL/SMS/camera/settings processing is not off-device collection. | Verify delivered artifact, SDK behavior and external intents; owner declaration |
| Accounts / account deletion | No accounts or authentication service. Local records have independent deletion controls. | Do not describe local clear as account deletion |
| Encryption in transit | No app-owned transmitted user data; not applicable to current operation. | Do not claim encrypted local Room records or answer “yes” as a generic security claim |
| Ads / analytics | None in current production dependencies and source. | Re-review every added SDK |
| Optional local URL history | OFF by default; latest 100 canonical hosts plus verdict/confidence/time/engine/policy codes. No full URL or SMS text. | Consent/error/deletion tests and real storage inspection |
| Health | Latest coded snapshot and 100 coded changes after explicit refresh; counts/time/policy only, no inventory/identifiers. | Device/OEM deletion and backup validation |
| Camera | Optional QR decoding in memory; frames not intentionally stored. | Real camera/denial/background tests |
| Visible apps | Scoped launcher visibility and transient observations; aggregate health persistence only. | OEM/work-profile validation; not all installed apps |
| System Settings action | Fixed Android actions; application-details action passes a validated package name to Android, no content/result. | Review on-device transfer under Play definitions; do not omit from privacy disclosure |

Google's definition excludes data only processed on the device from collection disclosure. It also
includes some transfers to other apps in sharing, subject to its stated exceptions. Therefore local
processing and absence of INTERNET are evidence, not sufficient by themselves for every answer.
Review the system-settings transfer and SDKs explicitly. The draft's “no collection/sharing” answer
is conditional on that final artifact review; it is not a submitted or legally certified declaration.

The privacy policy must still disclose on-device processing and permissions even when the Data
Safety answer is no collection. Public developer/contact/URL are unresolved. Update the declaration
when real models, SDKs, exports, support uploads, telemetry or network access are added.

Sources: [Play Data Safety definitions](https://support.google.com/googleplay/android-developer/answer/10787469),
[Play user-data policy](https://support.google.com/googleplay/android-developer/answer/10144311).
