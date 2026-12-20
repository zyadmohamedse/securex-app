# ADR-0016 — Server-backed URL phishing detection

7 November 2026. Accepted product direction. The [optional debug pilot](../engineering/phase-url-combined-scan.md) supplements the [bundled local detector](../engineering/phase-url-e8-integration.md). Production rollout remains pending.

## Message links · 15 December 2026

Selecting an extracted link fills the URL input locally. The message body stays outside this handoff. The URL screen retains its disclosure, explicit submission and history preference. Opening it does not submit the link. A configured quota check carries no link. This adds no new network operation.

## Scope

User-initiated URL phishing scans may require connectivity and use a dedicated
SecureX backend. This is a narrow exception to the local-analysis scope in
ADR-0014 and the earlier offline-first assumption. Android may submit a URL
only through an explicit scan action with disclosure. The app reports
unavailable or inconclusive scans separately from completed checks.

The backend may host larger models. Any optional on-device model requires
optimization and target-phone measurements of model size, latency, memory and
battery impact before selection. The detector interface remains the Android
integration boundary.

## Data and isolation

Submit the URL to an authenticated HTTPS endpoint. Authorize access to each
scan result. Avoid routine logging or default retention of full URLs, page
content and screenshots. The isolated browser worker uses fresh state, no
app credentials, bounded execution and an outbound policy that blocks private
destinations and cloud metadata across redirects and subrequests. Return a
structured finding and coverage status to the app.

## Validation

The December debug pilot rejects contradictory no-match responses that include
threats or malformed threat lists. A quota request requires HTTP 200. An explicit
rate-limit response may carry remaining quota information during lookup. Tests
against a local fixture do not establish a deployed provider's behavior.

Prototype the worker on controlled fixtures before live scans. Use frozen E8
as the offline comparison, and Web Risk only as a separate baseline or
optional add-on experiment. Compare HTML and brand evidence with visual
credential-intent detection on the same captures. Validate on fresh campaigns
and realistic benign login pages using locked thresholds. Report recall,
false-positive rate, inconclusive rate and latency before integration.
