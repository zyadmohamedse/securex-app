# SecureX v3 — measured UI references

12 October 2026. These references replace v1/v2 generated images for geometry and localization.
Final refinement: 14 October 2026. The app's shared masthead now uses the approved gold-X wordmark;
Native Phase 9 redesign is now implemented from the shared reference direction; see
[the implementation guide](../../docs/learning/phase-9-ui-redesign.md) for code and validation limits.
These reference observations, names and counts remain synthetic, not Android test evidence.

Open [reference.html](reference.html) to inspect all 50 screen/state definitions, scroll, expand details,
follow reference navigation, switch Arabic/English and compare light/dark side by side. Choose a
narrow, large-text or landscape frame. It is an offline reference preview, not a live security app:
scans, clipboard, OS Settings and external URLs are inert. State examples are selected explicitly.

Read [DESIGN-RULES.md](../DESIGN-RULES.md) for sizes, radii, fixed-left logo placement, navigation pills,
RTL/LTR behavior and app implementation requirements. The rules are linked from project AGENTS.md.

| Paired boards | Arabic | English |
|---|---|---|
| Home light/dark parity | [AR](boards/01-home-parity-ar.png) | [EN](boards/01-home-parity-en.png) |
| All five primary destinations | [AR](boards/02-primary-navigation-ar.png) | [EN](boards/02-primary-navigation-en.png) |
| Permission list / microphone / camera / declaration | [AR](boards/03-permissions-ar.png) | [EN](boards/03-permissions-en.png) |
| QR permission / camera / destination | [AR](boards/04-qr-ar.png) | [EN](boards/04-qr-en.png) |
| URL input / busy / result | [AR](boards/05-links-ar.png) | [EN](boards/05-links-en.png) |
| Message input / coverage / link detail | [AR](boards/06-messages-ar.png) | [EN](boards/06-messages-en.png) |
| Device tools / checking / coverage / developer detail | [AR](boards/07-device-ar.png) | [EN](boards/07-device-en.png) |
| Network / details / recoverable failure | [AR](boards/08-network-ar.png) | [EN](boards/08-network-en.png) |
| Settings / language / data controls | [AR](boards/09-settings-ar.png) | [EN](boards/09-settings-en.png) |
| Camera denial / unsupported QR / invalid URL | [AR](boards/10-recovery-ar.png) | [EN](boards/10-recovery-en.png) |
| Actions / issue / timeline | [AR](boards/11-actions-ar.png) | [EN](boards/11-actions-en.png) |
| Data controls / deletion / link history | [AR](boards/12-storage-ar.png) | [EN](boards/12-storage-en.png) |
| Welcome / setup / save failure | [AR](boards/13-onboarding-ar.png) | [EN](boards/13-onboarding-en.png) |
| About / guidance / capabilities | [AR](boards/14-guidance-ar.png) | [EN](boards/14-guidance-en.png) |
| Startup failure / before assessment | [AR](boards/15-startup-ar.png) | [EN](boards/15-startup-en.png) |

Each board uses light screens above and the exact same screens in dark mode below. No theme-dependent
box sizing, radius, icon size or selected navigation indicator. Home is rightmost in Arabic, leftmost
in English. The wordmark stays physically left in both.

For an immediate side-by-side comparison, open [Arabic Home](overview-ar.png) or [English Home](overview-en.png).

Individual 780 × 1688 PNGs are under `screens/ar-light/`, `ar-dark/`, `en-light/`, `en-dark/`.
Lower scroll viewports have the suffix `-bottom`. Stress examples are under `stress/<language>/`.
The rendered content can exceed the first viewport; the preview provides the complete content.

## Reproducibility and evidence

- Source: `src/tokens.json`, `src/styles.css`, `src/consent.css`, `src/reference.js`, `src/build.mjs`, `src/render.mjs`.
- Font: bundled IBM Plex Sans Arabic Regular/SemiBold, OFL license in `assets/OFL.txt`.
- Logo: supplied vector masters cropped for padding only; icon glyphs reuse the brand kit with
  matching chevron/back/microphone geometry.
- Build with the bundled Node runtime: run `src/build.mjs`, then `src/render.mjs` from this directory.
  Renderer uses headless Edge and a separate workspace profile; no personal browser profile.
  Dependency/browser paths in the script are this machine's paths and can be adapted on another host.
- [verification.json](verification.json) contains actual measured rectangle/overflow records.
- [review notes](review-notes.md) describe findings, scope and pending app/device evidence.
- [Final UI/UX review](../../docs/audits/2026-10-14-final-ui-reference-review.md) records the per-family
  rubric, final improvements and evidence required for the owner's 8.5+ target.

This package is built from shared HTML/vector components to ensure exact consistency. No new raster
ImageGen call was used. The approved v2 information/action direction is preserved, while its independent
image sizing, invented text and inconsistent indicator shapes are replaced by deterministic sources.
