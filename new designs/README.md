# SecureX · Arabic first app design

> **Current redesign reference:** [v3 measured screens and preview](redesign-v3-2026-10-12/README.md)
> and [persistent design rules](DESIGN-RULES.md). V3 replaces the older generated references for
> geometry, fixed-left logo, navigation indicators and bilingual layout. The approved brand assets
> below remain in use. Proposed navigation/Settings behavior still requires the ADR-0011 update.

> Remaining-phase navigation plan: ADR-0011 and the updated [navigation notes](NAVIGATION.md)
> supersede this proposal's three-tab shell. Screens/prototype remain illustrative legacy assets;
> Phase 8 navigation and Actions are implemented in Android. See the
> [ADR-0011](../docs/adr/0011-security-navigation-and-action-center.md); device/participant acceptance is pending.

This is the complete design proposal based on the accepted Arabic home composition in `../old designs/review-v2-ar/01-home-ar.png`. The approved **Black Gold + Garnet** palette now runs through **36 connected screens**, the logo, and the brand assets.

## Start here

- [Clickable prototype](prototype/index.html) — open `index.html` in a browser. Tap the phone image, bottom navigation or screen index. The prototype uses local files and works offline.
- [Brand board](assets/brand/brand-board.png) — quick visual summary.
- [Screen exports](screens/) — 1170 × 2532 PNG files, drawn on a 390 × 844 dp frame at 3× scale.
- [Four preview sheets](previews/) — all screens at a glance.
- [دليل الهوية بالعربية](دليل-الهوية.md) — Arabic brand overview.
- [Brand kit](BRAND-KIT.md) — logo, color, typography, component, RTL and accessibility rules.
- [Navigation and screen inventory](NAVIGATION.md) — all 36 screens and their routes.
- [Content and state rules](CONTENT-AND-STATES.md) — what the example screens mean in an implemented app.

`screens.json` is the machine-readable screen and interaction manifest. `prototype/screens.js` is generated from the same manifest. All prior work has been retained in `../old designs/`.

## Rebuild

From the repository root on Windows, with Python, Pillow and PowerShell 7 available:

```powershell
python 'new designs/src/render_screens.py'
python 'new designs/src/render_brand.py'
python 'new designs/src/make_previews.py'
python 'new designs/src/validate.py'
```

Arabic text is drawn using the bundled IBM Plex Sans Arabic font through Windows GDI+ to ensure correct joining and RTL shaping in the PNG exports. The SVG logo and icons, JSON and CSS tokens, font files, renderers and PNG screens are source and handoff assets. The prototype is a navigation model; scans, permissions and settings shown there are illustrative screen states, not operating features.

## Review order

1. Home → all domains → full scan, permissions, behavior indicators, network and awareness feed.
2. Bottom `الفحص` tab → URL, QR and SMS analysis; review both decisive and uncertain results.
3. Bottom `الإعدادات` tab → language, appearance, privacy controls, history, capabilities and about.
4. Check onboarding, blocked permissions, empty or unassessed states in [Content and state rules](CONTENT-AND-STATES.md).

The three bottom tabs form the stable app shell. Subpages use RTL back arrows pointing right; forward actions point left. The visible Arabic wording avoids promising absolute protection or device behavior that Android cannot observe.
