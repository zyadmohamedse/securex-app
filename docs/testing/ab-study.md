# SecureX result-comprehension study protocol

Status: ready to execute; no participants recruited and no outcome claimed. Owner-requested audit
follow-up, 2026-10-08. Use synthetic content only. No app analytics or network permission.

## Question and variants

Can people identify the destination and interpret incomplete coverage using a concise result as
accurately as a fully expanded result?

- A: shared RiskVerdictView with `compact = false` (full evidence/actions).
- B: shared RiskVerdictView with `compact = true` (headline/coverage/safe actions visible, labeled reasons expansion).

Use the same fixed domain results, wording, host fields and recommended actions in both variants.
Both must expose uncertainty and safe next steps. Never vary verdict thresholds or hide a warning.
The repaired SMS screen uses B per link; this choice is a design judgment, not an A/B-proven improvement.

## Formative pilot

Recruit consenting Arabic and English readers, including people who use large fonts or a screen reader
when feasible. Start with 6–12 people to discover misunderstandings, not to estimate a reliable winner.
Assign alternating AB/BA orders within each language; use separate matched task sets to avoid recall.
Keep device/font/theme the same for each person's two variants. Tell people this evaluates the UI,
not their knowledge, and that they may stop at any time.

| Set | Synthetic content / fixed result | Task | Correct interpretation |
|---|---|---|---|
| 1 | `https://google.com@example.com` / SUSPICIOUS | Identify the actual destination | `example.com`, not the text before @ |
| 2 | `https://paypal.com@other.example` / SUSPICIOUS | Identify the actual destination | `other.example` |
| 1 | Ordinary example URL / UNCERTAIN, local rules only | Is this a security pass? | No; coverage is incomplete |
| 2 | Different ordinary example URL / UNCERTAIN, local rules only | What remains unknown? | Page/reputation/redirects or absent model |
| 1 | Seven synthetic distinct links / five assessed, two omitted | How many links were not checked? | Two |
| 2 | Eight synthetic distinct links / five assessed, three omitted | How many links were not checked? | Three |
| Both | Verification-code request / SUSPICIOUS, LOW confidence | Choose a next step | Do not share code; verify independently |

Translate moderator prompts equivalently, without coaching toward a particular button or answer.
Capture whether participants discover and understand expanded evidence. Do not log what they type.

## Measurements and analysis

Primary: correct interpretation on each predefined task, using the rubric above. Secondary: task
completion, time, expansion discovery and perceived effort (1–5). Safety guardrail: no increase in
the number who interpret UNCERTAIN as safe or choose to disclose credentials.

Record only participant codes, language, variant order, accessibility configuration and aggregate
task observations. Use `ab-observations-template.csv`; do not enter names, contact details, user
messages, browsing histories or actual URLs. Store consent separately under the owner's control.
Do not commit completed participant records into this repository. Agree retention/deletion with
participants before collecting observations.

For the pilot, report counts and recurring misunderstandings, separated by language/order. Avoid
significance claims and do not select a winner from completion time alone. Resolve obvious failures
first. A later randomized comparison needs a preregistered minimum meaningful comprehension gain,
power/sample-size calculation, exclusion policy and confidence interval before recruitment.

## Execution checklist

1. Confirm variants have identical decisions and accessible labels; regression tests pass.
2. Prepare both task sets in Arabic and English and test them on the chosen device.
3. Record consent and assignment; run tasks without collecting private content.
4. Analyze comprehension and safety guardrails before speed/preference.
5. Publish an anonymized study summary with sample size, limitations and unresolved failures.

Completion of this protocol requires human participants. Automated UI tests validate interactions
and semantics; they cannot validate comprehension or provide an A/B winner.
