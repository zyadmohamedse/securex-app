# Report validation — 19 October 2026

Scope: the new research documents and standalone HTML artifact only. No Android application code was edited. Android build, unit-test, lint, release shrinking, emulator, physical-device, TalkBack and participant checks were **not rerun** for this research-only change. Existing release/device evidence retains its original scope and date.

## Final result

- Bundled Python compiled the report generator and produced the offline HTML successfully.
- The isolated headless Edge report checker passed **91 checks**, including **64 normal-layout cases**: four proposed flows × Arabic/English × light/dark × 1440×1000, 390×844, 320×844 and 844×390 browser viewports.
- Verified all 32 dossiers, 72 source entries, eight embedded reference images, unique IDs and valid in-document anchors.
- Verified competitor search, historical filtering, empty-state recovery, expand/collapse, Camera grouping, Manage/return/recheck demonstration, onboarding, five network scenarios, image enlargement and Escape dismissal.
- Checked physical-left wordmark in Arabic and identical light/dark rectangles for the selected permission-handoff example. This is not an exhaustive geometry comparison of every possible preview state.
- Verified expanded dossiers at 390px and a doubled-text reflow stress at 390px. That stress is a browser exercise, not Android font-scale or TalkBack evidence.
- No browser JavaScript errors and **zero HTTP/HTTPS resource requests** during the checker. External citation links deliberately require normal browser connectivity when opened.
- Desktop, mobile and Arabic/dark permission screenshots were rendered; desktop and mobile/permission images were visually inspected. The report uses its own bundled font and data-embedded attributed images.

Evidence: [`verification.json`](../../../output/research/verification.json), [desktop preview](../../../output/research/report-desktop.png), [mobile preview](../../../output/research/report-mobile.png), [permission concept](../../../output/research/proposed-permissions-ar-dark.png), [image provenance](../../../output/research/reference-image-provenance.json).

The checker identified enlarged-text overflow in long dossier words and repair-sequence content during iteration. Wrapping and minimum-width handling were corrected; the final stress check passed. Early harness checks were also corrected to account for lazy image loading, substring search and non-compounding text enlargement. Final results above are from the corrected checker, not those earlier attempts.

## Reproduce

From the repository root, with the bundled runtimes:

```powershell
& "$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\python\python.exe" tools/build_consumer_security_report.py
& "$env:USERPROFILE\.cache\codex-runtimes\codex-primary-runtime\dependencies\node\bin\node.exe" tools/verify_consumer_security_report.mjs
```

First-time generation on a checkout without `output/research/reference-images/` needs `--fetch-images`; it downloads only the eight listed public reference images. The final HTML is a single portable file and does not require those neighboring image files to display.

The renderer uses an isolated headless browser, not the user's browser profile. This machine required execution outside the restricted sandbox for public image downloads and headless Edge launch. No automatic-approval rejection remained and no account, subscription, permission or Android setting was changed. The in-app research browser could not reach the local preview server, so report verification used the isolated local artifact checker instead.

## Evidence that remains open

No new live competitor walkthroughs, detection metrics, market-share coverage, novice outcomes or current Android-device performance claims. Original planning PDFs were unavailable. Proposed app changes still need the existing phase/ADR process, device/accessibility matrix and an updated learning guide after implementation. This document does not close any Android release gate.
