# SecureX Network suite — implementation specification

**Date:** 14 November 2026. **Status:** proposed implementation contract; documentation only. **Scope:** the owner-requested Network extension within Phase 9. Phase 10 remains unstarted.

This package specifies six connected capabilities: bounded local device discovery, Wi-Fi encryption explanation, local traffic monitoring integrated with the existing firewall, DNS/captive-portal diagnostics, an explicit speed test, and public IP with approximate country/provider information. It also specifies first-start explanations, just-in-time permission handling, practical Settings handoffs, and the corrected visual-reference contract.

The existing app was inspected before this specification was written. Its firewall blocks traffic by discarding packets; it does **not** currently forward allowed traffic or record destinations. Its approved active checks target the default gateway and one fixed HTTPS endpoint. The new forwarding, discovery and external-service capabilities require the decisions below before production activation. Attractive reference data is not implementation evidence.

## Reading order and ownership

1. [SPEC.md](SPEC.md): authority, decision register, existing-code reuse, architecture, typed contracts, concurrency, data lifecycle and integration.
2. [FEATURES.md](FEATURES.md): executable behavior and acceptance examples for all six features.
3. [PERMISSIONS-SETTINGS.md](PERMISSIONS-SETTINGS.md): first-start and feature permission flows, OS/API matrix, exact supported Settings destinations and honest fallbacks.
4. [UI-REFERENCE-CONTRACT.md](UI-REFERENCE-CONTRACT.md): the four accepted boards, corrected headers, root navigation and screen/state requirements.
5. [DEPENDENCY-READINESS.md](DEPENDENCY-READINESS.md): forwarding-engine and endpoint due diligence; candidate does not mean selected or approved.
6. [DELIVERY-ACCEPTANCE.md](DELIVERY-ACCEPTANCE.md): sequential implementation slices, regression checks, device/performance gates and release evidence.
7. [IMPLEMENTATION-HANDOFF.md](IMPLEMENTATION-HANDOFF.md) contains the prompts for the Sol Medium code pass and the Astra High visual pass.
8. [IMPLEMENTER-REVIEW.md](IMPLEMENTER-REVIEW.md) records implementation dependencies and verification findings.
9. [EVIDENCE.md](EVIDENCE.md) records SDK checks, model participation and the four reference image hashes.

The contract files complement each other. If a conflict is found, stop the affected change and record it; do not choose the more convenient interpretation. Platform truth and approved security/privacy behavior outrank illustrative image text. The owner's newest header correction outranks the gear and duplicated-title rows in the images.

## Concrete decisions to review before the affected implementation

| ID | Recommended proposal | Consequence / gate |
|---|---|---|
| D1 | Owner-requested four roots: Home / Device / Network / Content; labeled Settings entry on Home; corrected single-row header | Record an explicit ADR-0011 amendment before code. Preserve the existing Settings/Data Controls route, Back/share ownership and discoverability. Remove the standalone Network gear and duplicate title. |
| D2 | Add explicit, owner-authorized local discovery with fixed bounds and transient results | Requires ADR-0009/0014 scope amendment; no arbitrary host, port or subnet input. |
| D3 | Extend the existing VPN service with a reviewed local forwarding engine; keep discard-only mode working | Requires ADR-0015 amendment and a successful dependency/device spike. Never run a second VPN. |
| D4 | Use memory-only traffic summaries and destination metadata; no traffic history or automatic monitoring restart | Versioned app consent distinct from VPN consent. Existing firewall boot restoration stays supported. |
| D5 | Use owner-controlled HTTPS endpoints for speed and public-IP/country/ASN responses | Requires actual deployment, retention/cost limits and ADR-0014 endpoint amendment. No invented production hostname. |
| D6 | DNS diagnostics use the selected network's normal resolver and the approved fixed test hostname; no resolver voting or hijack verdict | New active DNS step requires scope amendment. Passive diagnostics and the existing HTTPS test remain usable independently. |
| D7 | Store only versioned app choices; request Android access only when the chosen capability needs it | See permission contract. Do not raise targetSdk merely to request a new permission. |

The owner has selected D1's visual/navigation direction; its ADR amendment remains to be written before code. The remaining entries are reviewable engineering proposals, **not accepted ADR changes**. This package changes no existing ADR status. The implementer records the accepted exact decision before the dependent code. Unrelated, already-approved repairs can proceed independently. Missing endpoint or forwarding evidence blocks those capabilities, not the existing firewall and scans.

[EVIDENCE.md](EVIDENCE.md) records model handoff provenance, reference hashes, platform research and the limits of this documentation review.

## What completion means

Functional implementation precedes visual fidelity work, but each functional slice includes usable localized states, errors and accessibility. Sol implements one authorized slice at a time against explicit contracts and records evidence. Astra later ports the accepted composition to the real state model and verifies AR/EN, light/dark and adaptive states. Neither pass may fabricate traffic, hostnames, devices, detection metrics, completion percentages or device-test results.

Documentation review is complete when links, file targets and internal contracts agree. Product completion additionally requires the actual endpoint and forwarding gates, Android build/unit/lint/release shrinking, and the applicable physical-device acceptance matrix. No build or device result is claimed by this documentation-only work.
