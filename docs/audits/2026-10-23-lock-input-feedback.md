# Phase 9 — Lock input feedback

The owner confirmed fast real unlock and accepted app selection. Remaining changes:

1. Replace touch-slop-delayed pattern dragging with immediate pointer tracking, rounded live trails,
   and ordered segment hit testing so quick strokes do not skip crossed targets. Keep accessible
   node actions and cancellation without submission.
2. Map empty, short, incorrect and mismatched input to the current PIN/pattern only. Show rejection
   in the existing review/error palette with accessible live-region announcements.
3. Emit a transient rejection event for each failed attempt, including native biometric rejection.
   Use a short shake when system animations are enabled and platform rejection haptics respecting
   system preferences. Cancellation is not an incorrect fingerprint; Android owns its prompt UI.

No credential algorithm, stored schema, permissions or verdict policy changes. Add geometry,
input-message, repeated-feedback and gesture regression tests; build/test/lint and install preserving
the owner's configuration. Update the Phase 9 learning guide with actual results and acceptance gaps.
