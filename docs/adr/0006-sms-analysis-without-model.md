# ADR-0006 · SMS analysis by build variant

## Graduation debug exception · 21 December 2026

The [debug manifest](../../app/src/debug/AndroidManifest.xml) extends the previous manual-only design for a controlled demonstration. It declares RECEIVE_SMS and POST_NOTIFICATIONS. The exported [SmsWatch](../../app/src/debug/kotlin/com/securex/SmsWatch.kt) receiver requires the system BROADCAST_SMS permission. This is a debug exception to the launcher-only rule. It checks opt-in and permission state, bounds incoming messages, performs local inference and limits generic notifications to high-risk decisions. It does not read the inbox, send text to the reputation service or block messages.

Stage 127 separates the manual text decision from automatic alert eligibility. The receiver uses [SmsAlertPolicy](../../core/domain/src/main/kotlin/com/securex/core/domain/detector/SmsAlertPolicy.kt). Manual review also considers local evidence and extracted links. See [evaluation scope](../benchmarks/sms.md). Release keeps the manual fallback and omits the receiver. Distribution requires separate permissions, privacy and release review. Earlier records follow.

## Message review rules, version 2 · 20 December 2026

Use local engine sms-rules-2 and SMS policy sms-2. Leave URL policy and
history unchanged. A request to install a named remote support tool or
enable remote control, or to move funds to a purported safe or temporary
account, is a review indicator. Mere tool names, ordinary code delivery
and urgency alone do not qualify. Give specific protective advice before
generic urgency. Rules alone can produce SUSPICIOUS at LOW confidence or
UNCERTAIN. There is no sender authentication or new model.

Rule matching includes common Egyptian phrasing, English login-code and
card verification requests. Remove three invisible separators (U+200B,
U+2060 and U+FEFF) only from the rule-search copy. Match a request verb
and target within 40 characters without crossing common sentence boundaries.
Suppress some direct negations and keep looking for subsequent requests.
Quoted text, legitimate support, unusual punctuation, other languages and
indirect negation can still be misread. Never transform the original or
link extraction input, read the inbox, store messages or transmit them.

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
