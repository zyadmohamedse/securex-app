# Arabic-first review set

This is a proposal for **three connected main pages**, pending product-owner review. Images are at 1170 × 2532 (3× a 390 × 844 phone canvas).

Run `python design/review-v2-ar/render_ar.py` from the repository root to regenerate the three PNGs. The script draws the interface at 3× resolution, then `render_text.ps1` renders Arabic through Windows text shaping using the bundled IBM Plex Sans Arabic font. The font files and their OFL license are in `design/fonts/`. The production Android app should use native RTL shaping and scalable text sizes.
