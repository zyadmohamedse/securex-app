# Phase 9 MASVS-oriented source and artifact review

Date: 2026-10-10. Scope: current SecureX source, Gradle configuration, persisted schemas and generated
rebuilt unsigned release artifacts. The selected static gate and six negative/default probes passed;
unit/style/lint and build evidence is recorded in the phase guide. This is a scoped engineering review, not MASVS
certification, a penetration test, runtime SDK audit or a numeric security rating.

| MASVS area | Source evidence / finding | Remaining evidence |
|---|---|---|
| STORAGE-1 | Private Room/DataStore; host-only optional URL records; aggregate coded health/events; raw SMS/URL/inventory not intentionally persisted. No additional DB encryption. | Inspect actual databases, memory, keyboards/clipboard interactions and OEM data handling on test devices; host-only records can still be sensitive |
| STORAGE-2 | All five backup domains excluded for legacy/cloud/device transfer; allowBackup=false; no production logging found by selected-pattern gate. Corrected absolute comments about backup/log guarantees. | OEM restore/transfer and runtime logging test; a lexical scan is incomplete |
| CRYPTO | No app cryptographic protocol or stored credential secret. Uses Android sandbox rather than claiming encrypted Room. | Signing identity/key lifecycle; device compromise is outside sandbox assurance |
| AUTH | No user account, backend or authentication feature. Settings actions are not privileged operations. | No claim that local app access is authenticated; assess if later secret/account features are added |
| NETWORK | No INTERNET permission or app-owned network I/O. ACCESS_NETWORK_STATE supports passive facts only. usesCleartextTraffic=false added as defense in depth. | Runtime/dependency review of exact delivered artifact; this flag is not a substitute for no network APIs |
| PLATFORM-1 | Only launcher exported; bounded text/plain SEND boundary; streams/unsupported input rejected. MainActivity removes raw intent extras. Fixed Settings actions, validated package names. | Device repeated-share/rotation/process-death; OEM action success/failure and permission-denial paths |
| PLATFORM-2/3 | No WebView. Clipboard read only on explicit Paste; never coerces URI/Intent. External settings receive no raw content/result. | OS/keyboard/clipboard and task-preview exposure are not hidden by the sandbox; no FLAG_SECURE policy introduced silently |
| CODE | Pinned dependencies/catalog, bounded entry points, pure domain policies, cancellation/error handling, Gradle architecture guard, regression tests, lint, R8 and new style gate. | Dependency advisories/exact release SDK behavior; no full vulnerability or coverage claim |
| RESILIENCE | Shrinking/resource shrinking, no app secrets in source, signing workflow fails closed on missing credentials. | No root detection, anti-tamper/anti-debug claims; release signing and Play delivery unverified |
| PRIVACY-1/2 | No ads/analytics/background inventory; consent OFF by default, limited permissions, transients and bounded explicit refresh storage. | OEM/work-profile/package filtering; participant data never becomes app telemetry |
| PRIVACY-3/4 | In-app AR/EN disclosure, host-only history consent, separate confirmed deletion, public-policy draft and conditional Data Safety worksheet. | Public identity/contact/HTTPS policy, owner declaration and actual deletion/backup verification |

## Findings and disposition

1. Absolute backup/log comments overstated assurance. Corrected to precise declared controls and
   device limits; release gate now rejects selected production logging and privacy-boundary changes.
2. In-app privacy policy was absent. Added shared-component AR/EN disclosure and unpublished HTML
   generated from the same resources. Public identity/contact/URL are explicit release blockers.
3. Signing was unspecified. Added explicit environment-only opt-in with no unsigned fallback for a
   requested signed build. No release key generated or enrolled; no secrets committed.
4. Real instrumentation/performance harness was absent. Added a real-app Android test APK and an
   external benchmark harness behind explicit allowed-edge rules. Compiling is not execution evidence.
5. Detekt compiler compatibility does not match the pinned Kotlin. Deferred type-resolution analyzer
   with evidence; isolated ktlint and Android lint remain separate gates. Recorded style baseline is
   historical debt, not a statement that historical source meets all style rules.
6. The first built-release gate found a transitive AndroidX ProfileInstaller tool receiver exported
   with DUMP protection. Removed it in the main manifest and restored its fixed tool actions only
   in the benchmark manifest. Also corrected the gate to accept Android's omitted debuggable=false
   default; explicit true still fails. Added a sixth negative/default regression probe.

No health/verdict policy, ML implementation, Internet/SMS/location permission, inventory persistence,
background worker or numerical score was added. Existing audit closures remain regression context.
The original Phase 0/0.5 PDFs and independent external assessment remain unavailable.

Reference: [OWASP MASVS control groups](https://mas.owasp.org/MASVS/) and its linked MASTG/MASWE,
reviewed 2026-10-10. Results/remaining release gates live in
[the Phase 9 guide](../engineering/phase-9.md) and [gate ledger](../release/phase-9-gates.md).
