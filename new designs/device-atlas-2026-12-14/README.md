# Device gallery · Phase 1 visual revision

Open [Device-atlas.html](Device-atlas.html) locally. It includes the fonts, SVG artwork and 56 sample screens. The existing approved references and production Android code remain unchanged.

Choose a journey, language, theme and zoom level. Select any screen to inspect paired themes, follow linked actions or switch to landscape or 150% text. Use the left and right arrow keys to browse and Escape to return to the overview. The gallery starts with Arabic. Chapter labels and review notes are in English.

## Changes for review

- One open composition replaces outlined stacks. A large illustration identifies the page. Dividers separate check rows. The gold action carries the primary task, and the secondary action has a quiet text treatment.
- Device presents the main concern, its urgency, observation date and missing coverage before the actions. Direct links lead to assessment details, recorded connection evidence, history, permissions and App Lock. App-related findings lead directly to the relevant observation.
- Results show the shared assessment time once. The prioritized review still dates each observation individually. System version and patch details expand on demand. Missing evidence, service limitations, failed saves and unverified changes remain explicit.
- The phone, shield, camera, padlock, connector, record, clock and radio illustrations are local SVG drawings. The new visual direction and simplified root rows are proposals for owner review. The approved December rules still govern Android implementation.

## Limits and checks

Each example is a separate fixture. The studio buttons change examples. The Android handoff, scan, search results, history and authentication screens do not use a real device or collect data. The lock disclosure is an abbreviated layout sample. Preserve the full consent flow in production. The app list remains a distinct transient example from saved assessment counts.

The headless reference checks compare layouts and local links across 56 states × 2 languages × 2 themes × 3 sizes and exercise five sample journeys. The gallery check also tests zoom, selection, navigation and standard-frame vertical fit. This evidence does not replace native Android accessibility, font, permission, interaction or user tests.

## Rebuild

Keep this folder alongside the existing app-journeys, redesign-v3 and consumer-journey-full references. With Node and playwright-core available, run these commands from this directory. Edge is the default browser.

```
node pack.cjs
node verify.cjs Device-atlas.html
node check-wall.cjs
node export.cjs
```

The generated boards folder includes eight-screen previews and full 56-screen sheets in Arabic and English, light and dark. The preview frames are CSS reference sizes, not Android measurements.