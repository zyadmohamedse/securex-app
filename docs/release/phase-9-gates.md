# Phase 9 release gate ledger

7 December engineering and handset checks. The standard debug build ran on a Galaxy A16.
The current source, test coverage and remaining checks are in the
[engineering and handset test record](../engineering/phase-9-engineering-cleanup-2026-12-07.md).

7 December URL pilot privacy repair. Diagnostic logging lives in the debug source set and the
release variant supplies an empty implementation. The static privacy check and its 10 regression
tests passed. [Implementation note](../engineering/phase-url-combined-scan.md#pilot-diagnostic-logging)

4 December cross-tab visual polish. The current debug APK signature, 176 focused
Android host tests, full-app debug lint and the unsigned R8 APK build verified.
The privacy check had flagged the URL pilot's debug logging in the main source set.
Current-build handset acceptance and Play signing and declarations
remain open. [Visual review and verification](../engineering/phase-3-gallery-device.md)

3 November Network field repair: [field observations and current receipts](../engineering/phase-9-network-repair-2026-11-03.md).
The Samsung API 34 stop/live-edit/search observations supersede the earlier no-device
evidence statement for those narrow cases only. Normal reboot restoration, complete
IPv4/IPv6/DNS/app enforcement, OEM/TalkBack and store review remain open.

2 November Network/VPN extension: [current implementation and remaining acceptance](../engineering/phase-9-network-firewall.md). Earlier device passes do not validate this service. Real IPv4/IPv6/app enforcement, lifecycle, permissions, TalkBack/OEM behavior and Play declarations remain release gates; the owner deferred phone tests.

The extension's scoped host tests, debug build, formatting, debug lint, unsigned release
build/R8 and static privacy gate passed. Final release receipt:
`output/network-firewall/release-standard/Release.json`. These checks do not close the
device or store-policy gates above.

Updated: 2026-10-18. Phase 9 is authorized. Phase 10 has not started. This ledger distinguishes prepared
workflows, observed evidence and blockers; a checked build is not a release approval.

Latest host repair evidence is in the [coordinated validation record](../testing/2026-10-17-engineering-repairs-validation.json)
and [repair review](../audits/2026-10-17-engineering-repair-review.md). The owner deferred
current-build device checks. Historical phone evidence below does not validate the repaired build.

Phone checks resumed on 11–12 October. Seven final real-app regressions, separate camera denial/recovery,
real process death and twenty synthetic UI-capture runs passed. Actual ART profiles were collected
and packaged. The [device record](../testing/phase-9-device-record.md) retains attempts, failures,
measured evidence and remaining gaps. Packaging does not establish a delivered performance gain.

| Gate | State / evidence | Remaining action |
|---|---|---|
| Debug / unit / lint / release R8 | Latest debug/shrunk unsigned release APK passed; 238 tests / 66 suites, no failures/errors/skips; 15 lint reports, zero errors and nine version advisories | Current-build device/signed evidence; older unsigned AAB and phone results remain historical |
| Kotlin style | Latest root style check passed with an empty baseline; historical 6,134-entry debt was reduced through the repair cycles | Keep exemptions empty and review readability during changes |
| Instrumented real-app tests | Public v2 factory rerun; seven final tests passed including isolated phone storage/migration | Broader OEM/delivered matrix; original harness failures retained |
| Baseline Profile | Actual startup/navigation ART rules collected; provenance recorded; R8 passed; compiled profile assets verified in unsigned release | Delivered installation / API 26–27 and matched profile gain comparison remain |
| Performance | Five cold starts: median 1,071 ms; five tab-frame journeys measured; upper-percentile frame overruns remain | Diagnose trace evidence before optimization; matched profile gain and large-list metrics remain |
| Privacy/export/storage boundary | Static gate and six probes passed; isolated actual-phone storage checks passed; sole launcher exported | Delivered backup/transfer/runtime SDK review remains |
| AR/EN light/dark/font/window | Ten base plus ten supplemental capture runs passed; 760 local synthetic pairs, explicit normal/stress scope | Arabic large-text navigation collision and broad usability findings remain; global display scale/other devices and real focus order |
| TalkBack | Owner completed manual spoken-feedback test on 12 October and reports it works in SecureX | Overall owner-observed pass; no itemized announcement transcript or full language/theme/state matrix recorded. Recheck after redesign |
| Camera / permission denial / lifecycle | Granted reentry and external OS-deny/settings/grant/resume passed; owner reports QR/rotation/background good | Earlier repeated in-app permission page unreproduced; OEM toggle and language/theme/lighting matrix |
| Repeated share / activity recreation / process death | Actual tests plus real OS process death for synthetic URL/SMS passed | Additional OEM/delivered-build lifecycle matrix |
| OEM API scopes / work profile | Only one connected API 34 Samsung available | API 26/28, 30 and another OEM/work profile; positive-only special access limits |
| Migration/deletion/consent | JVM regressions plus real-phone isolated original-v1 migration and storage/deletion/consent tests passed | Delivered-build update, interruption and OEM deletion/backup behavior |
| Navigation/action study | Protocol available; no participants recruited | Consenting matched synthetic tasks; counterbalanced assignment; no winner invented |
| Signing | Environment-only opt-in implemented; missing-credentials rejection verified | Owner key/identity/application-ID decision; successful signed artifact and Play delivery validation |
| Public policy/contact | AR/EN in-app policy and static HTML draft prepared | Owner identity, monitored support contact and stable public HTTPS page |
| Play Data Safety | Conditional current-artifact worksheet prepared | Owner review of SDKs and system-settings transfer; Console submission |
| Internal/closed tracks | Runbook prepared; no upload | Owner Console access and release details, after blocking gates |
| Original planning PDFs | Unavailable | Independent traceability if supplied |
| Real detectors | Intentionally unavailable | Separate authorized model handoff, evaluation and disclosure; do not market trained detection |

Do not publish with unresolved safety, privacy, accessibility or store-policy blockers. Missing device
and participant evidence is recorded as missing; no rating or fabricated metric closes it.

Runbooks: [implementation record](../engineering/phase-9.md), [signing/tracks](signing-and-tracks.md),
[Data Safety draft](data-safety-draft.md), [MASVS review](../audits/2026-10-10-phase-9-masvs-review.md),
[study protocol](../testing/navigation-action-center-study.md).

Historical 12 October [artifact verification](../testing/phase-9-final-verification.json) records hashes, packaged
profile sizes, lint and fixture scope. Both in-app languages are bundled for offline switching;
successful unsigned AAB generation is not signed Play-delivery acceptance.
