# ADR-0006: SMS analysis before model integration

Date: 2026-10-05
Status: Accepted for the owner-requested Phase 4 implementation.

## Context

Phase 4 requires paste/share analysis without inbox access, bilingual reasons, reuse of URL analysis,
and abstention. The trained SMS model is not available. The owner requested this phase using the Phase 3 workflow.

## Decision

- Bind SmsThreatDetector to UnavailableSmsThreatDetector. No inference is simulated.
- Use limited, versioned local phrase rules in core:domain. They observe phrases, not sender identity or intent.
- NFC-normalize a detector copy. Rule matching uses a separate lowercase, whitespace-folded copy with Arabic
  vowel marks and tatweel removed. Original text is retained for display and URL extraction.
- Bound messages to 6000 UTF-16 code units and assess at most five distinct extracted web-link candidates.
  Show invalid, failed and omitted checks explicitly. Extraction cannot cover every obfuscated URL format.
- Route a shared standalone valid web URL to the URL scanner; other bounded plain text to SMS analysis.
  Reject streams and unsupported MIME types. Prefill only; analysis requires confirmation.
- No SMS or extracted-link history, database schema, new permission, network request, or sensitive saved state.
- Policy 1.1 adds SMS decisions; URL decision semantics remain unchanged. Strong review indicators yield
  SUSPICIOUS with LOW confidence when no model exists. Other messages remain UNCERTAIN, never cleared.

## Consequences

Negated instructions, quoted warnings and legitimate requests may match. Dialects and obfuscation may be missed.
The UI discloses these limitations. Rules cannot produce PHISHING or NO_SIGNIFICANT_RISK on their own.
Real model integration, calibration and device validation remain separate work. No Phase 5 implementation starts here.
