# Audit repairs — Phases 1–4

Date: 2026-10-08. These repairs stay within completed phases; Phase 5 has not started.

## What changed and why

1. Preferences now have explicit loading, ready and failed states. A failed startup read exits the
   splash into a retry screen, and never pretends onboarding or history consent was successfully read.
   Settings expose failed reads/writes and language changes. Onboarding disables repeated submissions
   and navigates once after a successful save. Cancellation still propagates normally.
2. SMS URL extraction preserves queries, fragments and URL punctuation. It removes only explicit
   balanced surrounding prose brackets, then passes candidates through the existing URL parser.
   Extraction is still a heuristic; it cannot decide which punctuation an author intended as prose.
3. `Tone.BRAND` uses the accessible text token. Contrast tests inspect the actual semantic foreground
   and background pairs in both palettes, rather than a duplicate table disconnected from the renderer.
4. URL and SMS results use the same canonical destination-host component. Compact SMS link results
   retain verdicts, coverage and safe next steps, with expandable evidence and technical details.
5. History consent is one labeled switch in the accessibility tree. Its label is clickable, and a
   read failure disables the action. Clearing history still requires a separate confirmation.

## Additional quality improvements

- Camera luminance copying is a small pure helper with stride, offset and bounds tests. The
  contiguous-pixel path copies rows in bulk; the camera frame is still closed in `finally`.
- SMS phrase expressions are cached per rules instance without changing the phrases or verdict policy.
- Convention plugins reject forbidden production module dependencies, including shared test fixtures.
- Historical simulated detectors moved to test sources. Production remains explicitly unavailable
  until real detectors are integrated in their later authorized phase.
- Setup copy describes an introduction rather than nonexistent device/network choices. Planned
  checks use neutral presentation. Long button labels can wrap while preserving the trailing icon.
- CI covers every push and pull request, with debug/release builds, unit tests and lint.
- `AGENTS.md` is the canonical prevention checklist; `CLAUDE.md` points to it. The local, synthetic
  A/B protocol and observation template are in `docs/testing/`.

## How to understand the error handling

The repository should report a storage error, rather than quietly return defaults. The ViewModel
owns the recoverable presentation state. The screen renders that state and invokes a retry callback.
This separation keeps storage/platform details out of presentation and avoids resetting consent.
An `IOException` or corruption exception is different from a canceled coroutine: cancellation is
re-thrown, because navigating away is not a user-facing storage failure.

Do not repair corrupt preferences by deleting them automatically. Recovery would affect stored
consent and needs a separately explained, authorized decision.

## Verification

Use the normal build/test/lint commands in [the README](../../README.md#verify-changes). On this machine, Windows virtual-memory
exhaustion required one worker, an in-process Kotlin compiler and reduced JVM heaps; this is a
verification environment constraint, not a change to production behavior.

The final results and remaining device/study gates are recorded in
`docs/audits/2026-10-08-repair-review.md`. A Robolectric semantics test is useful regression coverage,
but it cannot establish TalkBack behavior or visual quality on a physical device.

Completed checks: debug build; 78 passing tests with no skips; lint with zero errors and three
dependency freshness notices; release R8 shrinking; Compose v2 recheck; configuration-cache storage;
and deliberate rejection of a forbidden module dependency. ADB reports no connected test device.

Before continuing to Phase 5, complete the Arabic/English, light/dark, large-font and TalkBack matrix,
camera/permission/lifecycle/share checks and formative comprehension study already required by the
roadmap. Do not equate a passing build or a numerical review rating with release readiness.
