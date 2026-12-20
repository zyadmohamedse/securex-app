# Phase 9 — An implementable Network presentation preview

1–2 November 2026. The owner requested a design that can actually be built inside SecureX,
not another generated image whose controls imply unavailable security capabilities.

## Scope decided before coding

Inspect the current feature, design-system components and ADR-0014. Build a Debug-only
Compose presentation proposal, render it with the existing host graphics workflow and test
its action callbacks. Do not replace production navigation, change security policy, add a
VPN/firewall, read inventories, make network requests or start another roadmap phase.
Phone testing remains deferred at the owner's request.

The generated concepts establish visual intent only. Their cards, circles, switches,
typography and navigation are technically achievable with Compose. Their enabled firewall
and monitoring states are not capabilities present in the current application.

## Concrete code

- `feature/wifianalyzer/src/debug/kotlin/com/securex/feature/wifianalyzer/NetworkCodePreview.kt`:
  root presentation, current evidence, real action callback contracts and existing navigation
  components. Ready, working, result and detail states accept the existing health/session types.
- `NetworkCodeAdditional.kt`: an optional manual section with clearly numbered steps,
  expandable topics and no automatic-pass/completion credit.
- Debug-only `values/` and `values-en/` resources: no hardcoded production UI strings.
- `NetworkCodePreviewTest.kt`: native Compose frames and interaction checks. Synthetic
  fixtures are supplied by the test and are not security detector implementations.

The preview is intentionally not registered in the live nav graph. Bottom destinations
illustrate the existing shared component geometry; they do not claim to be a replacement
navigation host. Scan/settings/cancel/detail callbacks are injectable. A consumer version
would wire the current ViewModel and app-owned Settings callback, preserving consent,
historical findings, errors, scope and timestamps; it is not already installed or integrated.

## What is implementable now vs a new capability

| Area | Presentation | Functional boundary |
|---|---|---|
| Scan/result layout | Implemented in this executable Debug preview | Existing passive/gateway/HTTPS adapters; their real-device acceptance remains pending |
| Connection action | Callback tested | App opens public Android connection controls; no silent network switch |
| Additional security | Working accordion presentation | Manual steps only, no router credentials or vendor setting changes |
| App allow/block editor | Compose layout is feasible | Needs a real VPN/firewall engine, explicit consent, enforced routing/drop policy and new ADR |
| Activity and destination blocking | Compose layout is feasible | Needs actual observation/attribution, bounded privacy design, threat evidence and validation |
| Upload-anomaly alert | Compose layout is feasible | A heuristic signal needs evaluation; upload volume alone is not proof of exfiltration |

This preview never shows a live protection toggle or claims apps are blocked. It is a
bounded proof that the interface can be built with the current project stack, not a
deployment candidate or evidence of malicious-network detection efficacy.

## Verification

The final gate passed: Debug compilation, the focused native Compose test (1 test,
0 failures), feature Android lint and repository `ktlintCheck`. Evidence is in
`output/network-code-preview/accepted/Focused.json` and `Focused.log`.
The test renders 8 Arabic frames (4 states in light/dark), checks the connection-action
callback and opens/closes the manual accordion. It does not launch Android Settings.
An initial assertion failed because Android collapses doubled resource whitespace;
the assertion was corrected to check the meaningful step text. Formatting findings
were corrected before the successful final gate.

Dependency-cache recovery exposed missing strict-verification checksums for 8 metadata
artifacts. Each was compared with its official HTTPS Maven origin before adding its
SHA256 to `gradle/verification-metadata.xml`; versions and verification enforcement
were unchanged. Per-artifact origin evidence is in the preview output directory.
The origin-verifier regression suite also passed (8 tests). This was not a new full
repository dependency-origin audit.

Frames and the review gallery live in `output/network-code-preview/`. English,
large-text, landscape, TalkBack and real-device acceptance remain pending.
No phone, VPN, network attack, runtime permission or production release acceptance is implied.
