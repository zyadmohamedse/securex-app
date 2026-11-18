# SecureX

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users and purpose

The owner confirmed a practical security app for ordinary phone users: scan, understand a
compact visual result, and take an action. Reading and awareness are optional supporting
tasks, not the main experience. Privacy-first, with an explicit server-backed exception for URL phishing scans. No fabricated detection. See [ADR-0016](docs/adr/0016-server-backed-url-phishing-detection.md).

## Capabilities and constraints

Existing Compose app with passive health checks and explicitly consented gateway/HTTPS
tests. Owner authorized a local app internet firewall for both Wi-Fi and mobile data on
2 November 2026. App selector shows 20 initially, 10 more per tap. Monitoring malicious
behavior and destination blocking are not existing capabilities. ADRs govern exact scope.
No ML implementation. Phone acceptance is deferred by the owner, not silently passed.

## Brand commitments

SecureX identity and gold X, physical-left wordmark, Arabic default with English and RTL,
Latin digits, existing local fonts and semantic light/dark tokens. The owner pins the
four-image Network design direction; implement it with truthful capabilities.

## Product principles

3 November field feedback: prioritize working, immediately stoppable app blocking and
live edits; save only explicit operational rules for restart. Scan belongs at the top
with a compact protection row beneath (owner-selected option). No duplicate scan entry.
Definitive answers must name the narrow question actually tested, never force a timeout
or unavailable observation into an all-clear. See ADR-0015 and the Phase 9 repair guide.

- Show evidence and a direct action before technical explanation.
- Keep missing evidence separate from a pass.
- Do not imply that exposure, traffic volume or blocked packets prove compromise.
- Keep app selections and traffic data local and minimal.

## Accessibility

Meaningful labeled controls and states, large text reflow, 48dp touch targets, one geometry
across themes. Real TalkBack/device validation is separate from host rendering.
