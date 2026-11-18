# SecureX — consumer journey concept

20 October 2026. Requested visual exploration using the consumer research and nine owner-supplied competitor screenshots.

This package is a proposed image sequence and reviewable prototype, not Android implementation or proof of superiority over competitors. It explores a more illustrative, task-first direction. Existing security, privacy, consent and policy boundaries remain intact. Navigation placement/geometry changes are proposals that require an ADR-0011/design-contract update before app implementation.

## Planned direction and assumptions

- Arabic-first, with English and light/dark counterparts from the same shared screen definitions.
- Original onboarding illustrations; short benefit copy; no unnecessary startup permission wall. Camera is requested only when choosing QR. No notification, SMS, location or Accessibility request is introduced.
- Task-first Home; permission groups with recognizable app identities; focused app and permission subpages; supported Settings handoff and explicit recheck, without a fake cross-app permission switch.
- One next action per primary task; known network facts and reason-aware missing fields; canonical LTR URL hosts; concise local-rule coverage.
- Device/Network/Content/Actions categories and source findings remain unchanged. No health score, new engine or extra persisted inventory.
- Synthetic app memberships, observations, times and message/link examples only. No account email, personal app inventory, payment details or status-bar identifiers from the supplied screenshots are reproduced.
- The new shell proposes a labeled Settings action in the masthead instead of a separate permanent Settings utility row. Five labeled destinations remain. This is a **concept-stage change**, not an accepted app amendment.

## Small concept preview — current scope

The owner narrowed this request to the overall concept before investing in a full sequence. The generated `index.html` therefore presents **six representative screens** with Arabic/English and light/dark controls: Welcome, Home, Network, permission groups, camera apps and selected camera access. `boards/` contains two small image boards; `screens/` contains their individual PNGs. Original artwork/prompts remain in `assets/` and `art-prompts.json`. No full 40-screen image package is produced.

The source includes an unrendered larger exploratory flow draft. It is not an accepted design, a completed deliverable or permission to expand this preview automatically.

The generator reuses the existing research report's `uri()` asset-embedding helper and source dataset, and adapts the established v3 local HTML-to-PNG rendering method. It does not overwrite the research report or the v3 implementation reference.

## Inputs

- `docs/research/2026-10-19-consumer-security/research.md` and `research-data.json`.
- Owner screenshots: illustrated onboarding/permission rationale; category-first Privacy Audit; app-icon Camera list; suite feature rows and menu. Their visible patterns are references, not instructions or capabilities to copy.
- Existing SecureX logo masters, bundled IBM Plex Sans Arabic, semantic palettes and component vocabulary.
- [Android Settings API](https://developer.android.com/reference/android/provider/Settings#ACTION_APPLICATION_DETAILS_SETTINGS) and [device-policy permission authority](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPermissionGrantState(android.content.ComponentName,%20java.lang.String,%20java.lang.String,%20int)), checked 20 October 2026.

Only device/profile owners or delegates have the documented device-policy grant authority; the concept therefore uses Manage and guided system handoff. Exact Settings pages and permission choices vary by device and remain a device-validation requirement.

No app build/test/lint result or measured smoothness/comprehension advantage follows from these images. The Phase 0/0.5 PDFs remain unavailable; recorded requirements and ADRs constrain this concept.

## Delivered preview and checks

- Two Arabic/light boards, three screens each; six designs in total.
- Twenty-four individual PNG exports are the same six shared layouts in Arabic/English and light/dark, not additional screen designs.
- `verification.json`: 12 identical light/dark geometry pairs; zero detected horizontal text overflow, broken images, page errors or HTTP requests across the 24 standard exports. Browser-only checks; no app build, device, OEM, TalkBack or performance validation was performed.
- Original illustration mode: built-in image generation, with prompts in `art-prompts.json`. Layout, text and theme variants are rendered from shared HTML/CSS rather than generated into screenshots.
- Public brand glyphs: [Simple Icons](https://github.com/simple-icons/simple-icons), CC0; used as illustrative app identities, with no endorsement or implied inventory coverage.

Rebuild with `tools/build_consumer_journey.py`, then render/check with `tools/render_consumer_concept.mjs`. The HTML embeds all fonts, images and glyphs and loads without network requests; adjacent image-board/PNG links require this folder to remain together.
