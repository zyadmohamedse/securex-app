# SecureX design reviews

## Current proposal: hybrid Arabic design

The latest three-page proposal is in [`review-v4-hybrid-ar/`](review-v4-hybrid-ar/): [الرئيسية](review-v4-hybrid-ar/01-home-hybrid.png), [الفحص](review-v4-hybrid-ar/02-analyze-hybrid.png), and [الإعدادات](review-v4-hybrid-ar/03-settings-hybrid.png). It combines the dark Arabic header, signal motif, and stronger color of `review-v2-ar/` with the clearer structure in the original `ui-concepts/` boards:

- Home has a priority finding, all four health domains, and quick routes to link and QR checks.
- Analyze has one emphasized link action, then a simple list for QR, messages, and Wi-Fi.
- Settings groups language and appearance, privacy and data, and information about detection.

The same RTL bottom navigation connects all three pages. The home link-check action leads to Analyze. IBM Plex Sans Arabic is bundled in `design/fonts/` with its OFL license; final Android text should use native RTL shaping and scalable sizes.

Health findings and status text in these boards are illustrative. The app must use actual assessment state and show no score before assessment.

## Earlier directions

- [`review-v2-ar/`](review-v2-ar/) — the dark/lime version used as the hybrid's visual base.
- [`review-v3-ar/`](review-v3-ar/) — a lighter indigo/coral alternative.
- [`review-v1/`](review-v1/) and [`ui-concepts/`](ui-concepts/) — earlier exploration and the original concepts.

No direction is approved for the remaining app pages yet.
