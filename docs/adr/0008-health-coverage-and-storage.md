# ADR-0008: Health coverage, device observations and bounded storage

## Phase 9 field repair · 20 December 2026

Use health-coverage-6 for new explicit refreshes. Add STORAGE_ENCRYPTION at the end
of the stored ID list, in DEVICE_PROTECTION. Read DevicePolicyManager storage status
without requesting administrator access. ACTIVE and ACTIVE_PER_USER establish that
internal storage encryption is active. INACTIVE is a high-priority finding with a
Security settings handoff. Unsupported, activating, default-key, denied, missing and
unknown reports stay unanswered. An active reading says nothing about removable
media, backups, the strength of the unlock secret or access while unlocked.

The security summary covers screen lock, internal storage encryption, Wi-Fi security,
USB debugging and developer options. Keep connection sign-in and internet validation
as context and provide separate connection help when needed. Preserve the underlying
connection outcomes to reconfirm and clear existing help items and for historical
compatibility. Raw counts in technical details include these connection outcomes.
They are not the security summary. A first scan can have up to ten informational
readings, five security decisions, and any missing items in their own category.

Existing snapshots keep their policy and time. Missing encryption is unanswered
until an explicit refresh. No schema change or new permission. A prior build may
reject the new enum name, so do not downgrade a database written by this version.
Snapshot and event writes, retention, deletion and URL consent are unchanged.

## Graduation Stage 2 · 14 December 2026

New explicit refreshes record health-coverage-5. Keep the original policy and raw coverage of older assessments. The shared interpretation assigns each ID to assessed, informational or unanswered. Room stays at schema v2. See the [implementation guide](../engineering/phase-9-graduation-stage-2.md).

## Graduation Stage 1 · 14 December 2026

Adopt [health-coverage-5](../graduation/decision-rules.md) for the next implementation.
Stage 1 still runs health-coverage-4. Policy versions and Room schema versions are independent.
Keep schema 2, the tested 1→2 migration, stable IDs and four domains. Do not rewrite on read.

Six checks can produce assessed outcomes (lock, developer options, USB, Wi-Fi, portal,
validation). Eight supply context. Present each expected ID once as assessed, informational
or unanswered. Only readable context with a meaningful value, including a valid zero count,
is informational. Missing or inconsistent evidence is unanswered. Preserve the raw breakdown
and recorded policy/time, separately label the current interpretation and count missing IDs
as unanswered. A historical aggregate warning remains in its original breakdown only.
Neither a percentage of 14 nor a count of raw warnings measures security.

Keep one explicit, serialized full refresh with atomic snapshot and event writes. Separate
per-tab saves would mix assessment times. A read retry, permission reload or service state
change must never create a health event. Retain prior non-passing issues under the existing
rule, including legacy aggregates. A failed write or cancellation gives no credit.
Reverting readers can expose historical items as warnings again. A v4 refresh cannot
reconstruct earlier facts or distinguish past declarations from enabled access. Preserve
stored evidence on rollback and never replay or manufacture events.

Date: 2026-10-08. Implements the owner's Phase 5 request; Phase 6 follows only after Phase 5 checks.

## Decisions and assumptions

Coverage-first reporting was explicitly approved by the owner on 2026-10-08.

- Reuse existing model/domain/data/feature modules and the existing Room dependency. Platform readers
  implement domain ports; Hilt provides a set of uniquely owned check providers to a shared refresh
  orchestrator. Providers are main-safe, bounded and independently fail to NOT_ASSESSED; cancellation
  propagates and a failed storage write never reports successful completion.
- Versioned `health-coverage-1` reports observed pass/review/unassessed counts and four-domain coverage.
  No report exists before the first assessment. Missing domains/checks never count as passes.
  Overall numerical risk weights/grades remain deferred. The owner's later decision in ADR-0011
  removes scoring from Phase 8 and the remaining plan; user-tested presentation alone cannot validate risk weights.
  The original planning PDFs/approved thresholds were unavailable; no patch-age or OS-support threshold
  is invented. Exact Android API and valid nonfuture patch age are information with LIMITED coverage,
  not a security PASS. Secure lock absence is a finding; enabled development/USB debugging merits
  review, not a compromise claim. USB debugging does not establish wireless debugging state.
- Only an explicit user refresh reads settings and writes a latest snapshot. Explain local storage
  before that action. No model, device identifier, raw settings dump, inventory or network identifier.
- A separate `security_health.db` v1 stores typed check codes, minimal numbers, timestamp/version and
  SecurityIssue rows. Replace the snapshot atomically; retain prior open findings when a check becomes
  unknown; a fresh PASS removes its previous finding from the latest snapshot. No timeline is introduced.
  URL history's database/schema/consent are untouched. Future schema changes require a real migration,
  not destructive fallback. A confirmed health-only clear shares the refresh mutex to prevent an
  in-flight assessment from repopulating results after deletion.
- Dashboard, breakdown and issue detail use shared presentation and show timestamps/limitations.
  System-setting actions open platform controls; they never change settings or revoke privileges.

## Remaining validation

Unit/Room/UI tests establish specific behavior, not OEM support status, real-device accessibility,
API coverage, successful system-settings navigation, numeric-score validity or participant outcomes.

## Later planning update (2026-10-08)

[ADR-0011](0011-security-navigation-and-action-center.md) plans category presentation and a read-only
Action Center projection without changing this policy or storage. It also specifies gates for a future
bounded health timeline; the current latest-snapshot-only implementation remains unchanged until Phase 8.

## Phase 8 implementation update (2026-10-10)

The latest snapshot remains the health source of truth. Room schema v2 now adds the latest 100 coded
change events under [ADR-0011](0011-security-navigation-and-action-center.md). A tested v1-to-v2
migration preserves old facts; snapshot/events/retention are committed together. Health deletion
clears both under the existing refresh mutex and preserves URL history and consent. No health-policy
threshold or coverage version changed. See [ADR-0011](0011-security-navigation-and-action-center.md) for the field
allowlist, baseline/unknown rules, migration/rollback tests and pending physical-device evidence.

## Evidence consistency repair (2026-10-16, second audit cycle)

Refresh, coverage, Actions, timeline and snapshot reads now share `normalizedForAssessment()`.
Unreadable availability or UNKNOWN/READ_ERROR/NO_CONNECTION observations cannot carry an assessed
PASS/FAIL; INFORMATION remains informational. Recognized contradictory stored tuples are read
conservatively without rewriting rows, timestamps or policy versions. Unknown enum strings still
fail visibly without resetting the database. Valid policy outputs, thresholds, schema and coverage
version are unchanged. See the second-cycle guide.

## Engineering repair follow-up (2026-10-16)

New health construction requires an explicit observation. Domain policies use checked construction;
raw stored tuples remain tolerant and normalized on read. A fixed compatibility test freezes current
stored enum strings; no schema/code migration or policy change is introduced. Home/health/Network
share a feature-scoped presentation controller with independent read/write errors, supplied through
functions and model types, preserving allowed module edges and the repository as truth. See the
engineering repair guide for regression evidence and limits.
