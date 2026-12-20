# Phase 8 acceptance record

Date: 2026-10-10. Engineering implementation is in [ADR-0011](../adr/0011-security-navigation-and-action-center.md).
This record does not claim physical-device or participant validation. Phase 9 has not started.

| Gate | Evidence / remaining work |
|---|---|
| Debug, unit tests, lint, release shrinking | Passed: 172 tests / 50 suites, zero failures/errors/skips; lint zero errors and four dependency-update warnings; unsigned release and R8 passed. Final logs/commands in phase guide |
| All checks mapped once; old snapshot coverage unchanged | Automated domain projection tests; exact results in phase guide |
| Stable/deduplicated findings; severity/time/ID order | Automated projection tests |
| Previously observed/unknown/network limits visible | Automated projection and Compose field tests |
| Settings launch does not mutate findings; recoverable failure | Automated detail interaction test; actual OEM launch pending |
| Snapshot/events atomic; v1 preserved; bounded retention | Actual-v1-schema migration and forced-rollback Room tests |
| Refresh/deletion serialization | Domain refresh/delete test; physical interruption pending |
| No new permission/raw persisted input | Source/merged-manifest review; device logs/storage inspection pending |
| Five labels, reselection, share ownership, Settings | Real shell with synthetic graph in Robolectric; full feature/device routes pending |
| English/Arabic large-text labels | Limited Robolectric semantics checks; visual fit and real focus order pending |
| Light/dark foreground/surface contrast | Actual navigation color mapping tests; device appearance pending |
| Narrow/landscape/wide bar and rail | Engineering component wiring; device layout/focus/touch checks pending |
| Rotation/process death without sensitive restoration | Compose coded-route restoration test; real-device lifecycle and tool re-entry checks pending |
| Real camera/permissions/QR back/repeated shares | Existing automated intake/buffer tests; device checks pending |
| Settings/history/deletion/URL consent discoverability | Existing Settings routes retained; full device task checks pending |
| Low-end startup/tab/list performance | Pending measured device baseline; no gain claimed |
| Participant navigation/action comprehension | Pending consenting synthetic-task study; no winner claimed |

For each actual device check, record API/OEM, language, theme, font scale, window size, task, observed
result and limitation. Record synthetic identifiers only. Do not commit user messages, URLs, inventories,
network names or completed participant identities. Follow
[the study protocol](navigation-action-center-study.md) for assignment and comprehension measures.

Repeat these high-value tasks after any navigation repair: Home quick QR → Back; incoming URL while
on Device; repeated URL then SMS shares; Back after consumed share; Settings → Data Controls → cancel
clear; confirming clear while refresh is active; Actions retained network finding → system Settings
→ return without refresh; process death in URL/SMS/inspector then reopen and check no raw input restores.
