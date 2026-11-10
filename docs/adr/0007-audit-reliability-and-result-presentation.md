# ADR-0007: Audit repairs and shared result presentation

Date: 2026-10-08. Status: Accepted within the owner's authorized audit repair request.

## Decisions

- Keep DataStore read/corruption failures visible with retry. Do not replace the shared preferences
  file with defaults: it also holds history consent. No migration, deletion or new persistence is added.
- Startup exits the splash into a recoverable error screen; settings/onboarding expose failed writes.
  Onboarding navigates once, only after a successful save.
- URL extraction preserves URL bytes and removes only explicit, balanced surrounding prose wrappers.
  Bare domains may include a query or fragment without a slash. Extraction remains a limited candidate
  heuristic, not a complete grammar or security classifier.
- URL and SMS link results share destination-host presentation. SMS per-link evidence can
  expand to reduce repetition. Verdict, limitations and recommended actions remain visible; technical
  engine/policy versions move behind a labeled details action. No policy/threshold changes.
- The existing shared renderer continues to present UNCERTAIN inline, distinctly labeled with
  coverage and recommended actions. This replaces the earlier design requirement for a separate
  uncertain route, avoiding duplicate result state or sensitive navigation arguments. Masthead
  illustration/wordmark fidelity remains a separate visual review item, not a prerequisite for these repairs.
- Convention plugins reject forbidden production project dependencies at configuration time.
  Tests may depend on shared fixtures; production may not.

## Consequences

Transient settings failures can be retried without destructive reset. Persistent corruption remains
visible and requires separately authorized recovery; the app does not silently lose consent/data.
The changes repair Phases 1–4. They do not start Phase 5 or imply validated models, real-device
accessibility, measured performance or completed participant A/B testing.
