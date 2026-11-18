# SecureX — full consumer journey

**Current icon/App Lock revision:** 61 visual states, 244 locale/theme images and 92 boards. Shared SVG baseline/centering fixes cover navigation, scan marks, QR and Back; full-screen lock views and confirmation/reset/disable flows complete the browser interaction design. Android App Lock source is now implemented separately, following explicit owner authorization; device enforcement/biometric acceptance remains pending. See [the current extension notes](2026-10-21-icon-and-native-lock.md), [readiness report](readiness.html) and the native learning guide. All earlier counts and proposed-only statements below are historical.

**Current final-polish revision (21 October):** shared shaped scan controls and nine App Lock concept states. **53 states, 212 locale/theme images, 80 boards.** Browser checks: 106 theme pairs, 108 stress cases and 35 interactions, all passing. Android audit: 181 existing tests explicitly rerun and passed; debug build/lint passed. App Lock is a labeled proposal, not implemented enforcement. Start with [readiness.html](readiness.html) and [revision notes](2026-10-21-final-polish-and-app-lock.md). Older counts and iteration notes below are historical.

**21 October revision:** the scan action is freestanding without its enclosing card. English now places the logo right and the title left, per the owner's explicit direction; Arabic keeps logo left/title right. Link/QR/Message share one Content workspace with in-place inputs, progress, results and evidence. Current scope is 44 visual states, 176 locale/theme exports and 68 boards; 32 preview interactions passed. See `2026-10-21-flow-refinement.md`. Earlier 50/49/86 counts and the earlier all-locales-left-logo rule below are historical.

Latest polish: a charcoal/gold scan focal control, collapsed-by-default Device categories, a matching App access card, and larger locale-aligned app-bar titles. See `native-ui-refinement.md` and current verification files. The Android application remains unchanged.

## Latest: native app hierarchy and Almarai

The current prototype supersedes the earlier screenshots below. Home has an integrated scan hub and three prominent content tools, compact visual area states, and its label in the app bar. Arabic uses bundled Almarai; English keeps Plex. Skip/Back sit at the opposite end from the logo, and language uses a styled segmented control. The atlas now includes 50 visual states, including a scoped-positive Device example. See `native-ui-refinement.md` for details and the current verification files for executed results. Previous 49/86 counts are historical.

## Current revision: fewer destinations

The owner's later 20 October feedback supersedes the original 86-state design below. The current batch has **49 visual states**, including expanded/loading/error states, rather than 49 distinct destinations. Home now gives a four-area overview. The fifth tab is Settings, combining review actions, direct light/dark/system and language controls, data/history and help. Permission groups, Device facts, Network explanations and result evidence expand in place. See `navigation-simplification.md` and the current `screen-manifest.json`/`verification.json` for authoritative scope and results.

The new refinement is in `src/flat-journey.js` and `src/flat.css`. Old routes resolve to their retained owning surface. APK sources and accepted ADRs are unchanged; native navigation integration still requires an explicit ADR-0011/design-reference amendment. The owner approved the new concept direction. Browser verification is not device/OEM/TalkBack or measured-usability evidence.

Current verification: 196 locale/theme exports, 76 compact boards, 98 theme comparisons, 72 stress cases and 23 interaction checks; zero recorded layout/geometry/interaction failures, page errors, HTTP requests, missing local links or wrong PNG dimensions. Both 40-frame motion samples were refreshed. These results supersede the historical run below.

## Original batch notes (historical; counts and page structure superseded)

20 October 2026. Owner-authorized expansion of the six-screen concept, with shorter permission management, more consistent network iconography and reviewable motion. The earlier six-screen folder is preserved.

Open `index.html` for the interactive motion walkthrough. Use `gallery-ar-light.html` for the numbered image atlas; the other three galleries cover Arabic/dark and English/light/dark. Each thumbnail opens its corresponding walkthrough page. Numbered boards contain at most three screens for readable comparison. Scrolled-bottom images are linked where a page needs scrolling. The ZIP contains the complete review package.

This package covers first launch/Home, device observations and coverage, Actions/timeline, permission categories and app management, application metadata/session comparison, special access, passive Network facts and recovery, links and evidence, QR permissions/camera/recovery, selected-message analysis, learning scenarios, Settings, language, appearance, data controls, history and storage recovery. Alternate states are review examples; they are not a recommendation to make users traverse every exported image.

App controls and OS windows are illustrative. No scan, detector, Camera request, clipboard read, Settings launch, grant change, persistence or deletion happens. All memberships, observations, counters, timestamps and inputs are synthetic. Package IDs and the personal email visible in the source screenshots are not reproduced on consumer screens.

## Reviewing motion

Choose Preview animations or Reduced / paused. Try the Onboarding motion and Network-check motion shortcuts beside the phone. Play journey moves through the numbered batch. Actual permission management is represented by a direct app-row handoff, with optional help; it does not force the user through the explanation image. See `motion-spec.md` for feasibility and timing requirements. Optional GIF samples are in `motion/`.

## Sources and reproduction

- Consumer findings: `docs/research/2026-10-19-consumer-security/` and the existing self-contained consumer reset report.
- Owner screenshots: illustrated benefits, contextual permissions, category-first access review and recognizable app identities. References are evidence of patterns, not authority for Android capability claims.
- Existing brand assets, IBM Plex Sans Arabic, v3 reference components, design rules and ADRs 0008–0011.
- Original art generated in built-in tool mode, reused from the concept preview; prompt set in `art-prompts.json`.
- [Simple Icons](https://github.com/simple-icons/simple-icons) CC0 glyphs for synthetic brand examples.

From the repository root:

1. `tools/build_consumer_full.py` embeds assets with the existing research-report helper.
2. `tools/render_consumer_full.mjs` renders PNGs/boards and records layout, routing and motion checks.
3. `tools/render_consumer_motion.mjs` captures native UI frames for the optional GIF examples.
4. `tools/package_consumer_full.py` encodes those GIFs and creates/integrity-checks the ZIP.

`src/journey.js` supplies the earlier shared components and initial flow; `src/full-journey.js` applies this review's refinements, extra states and per-category fixtures; `src/viewer.js` controls the review tool. `src/motion.css` owns motion and layout refinements. These are proposal sources, not Android production components.

## Evidence limits

Final browser run: **86 numbered designs, 344 standard locale/theme PNGs, 128 compact boards, 172 light/dark geometry comparisons, 72 stress cases and 17 interaction checks**. The recorded run found zero base/stress layout failures, theme geometry mismatches, failed interaction checks, page errors or HTTP requests. The ZIP is integrity-checked; onboarding and Network GIFs each contain 40 frames. The normal exports include separate bottom images when needed.

`screen-manifest.json` lists every delivered design and its purpose. `verification.json` records the actual browser checks; the learning note records remaining gaps. Static font/layout checks are not novice usability results, measured smoothness, Android/OEM permission tests, TalkBack validation, Compose semantics tests or contrast certification. No justified winner over competitors is claimed. No Android source, manifest, Gradle dependency or accepted ADR is changed. The Phase 0/0.5 PDFs remain unavailable.
