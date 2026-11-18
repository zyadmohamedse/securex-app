# Native app hierarchy refinement

## Latest scan/card/title polish

The owner requested a stronger scan focal point, closed-by-default Device categories, consistent App access card surfaces, and a larger locale-aligned page title. The scan action now uses a deep charcoal surface, an identity-gold phone emblem with a small scan mark, restrained contour lighting and an explicit Start checking cue. It remains one labeled touch target and does not depict a percentage or an actual scan in progress.

Device's primary categories start collapsed. App access now shares the same paper surface, border, corners and icon treatment as the other category entries. The explicit expanded-app reference state remains available to illustrate an opened panel; it does not change the default entry state. Titles are 18 logical type units at normal scale, aligned right for Arabic and left for English; Back/Skip and the physical-left wordmark retain their own space. These corrections apply through shared components in both themes. `src/native-polish.css` contains the styling refinement.

Latest browser verification: 200 locale/theme exports, 100 theme comparisons, 72 stress cases and 28 interaction checks, with no recorded layout/geometry/interaction failures or page errors. The added checks cover closed Device categories, the App access surface and title alignment/size in both languages. An additional six-case narrow/standard/landscape check confirms the scan decoration remains within the button's horizontal bounds. These are artifact checks, not Android-device results.

20 October 2026, following the owner's review. This changes the visual prototype only.

## What changed

Home no longer begins with a document-style H1/H2 stack. A compact app-bar label sits opposite the wordmark. The dashboard opens with a distinct gold scan hub, followed by three equally prominent Link/QR/Message launchers and a compact grid of visual security-area states. The tools are part of the main dashboard, not a footer utility. Each area has its own icon, status symbol, short value and scope line.

Amber identifies an observed setting to review. Dotted/clock treatment identifies unassessed checks. Blue identifies limited observations. A green sample is restricted to Device checks with no findings within assessed coverage. Content remains on demand; VPN presence does not turn Network green or establish trust. There is no overall health score, blanket SAFE verdict or implicit assessment. First-use, review-needed and scoped-positive examples are distinct states in the atlas.

Across the preview, normal task titles move into the app bar rather than repeating as oversized body headings. Onboarding retains its benefit headline. Skip and Back are now separate 48-unit controls at the physical right, away from the physical-left SecureX wordmark. Directional Back glyphs still adapt to locale. Long titles wrap; no font shrinking or clipping is used to force them into place.

Arabic glyphs now use the owner-requested **Almarai**, with Regular and Bold files bundled locally. Existing English/Latin Plex typography remains. Font files and the SIL Open Font License come from the official Google Fonts repository; see `assets/fonts/sources.json` and `assets/fonts/OFL.txt`. The CSS face is limited to Arabic Unicode ranges so Latin text continues to use Plex. No runtime network font request is made.

Language selection now uses a styled Arabic/English segmented choice directly in Settings, replacing the browser-style select popup. Theme remains a matching segmented control. Both preserve expanded sections and nonsensitive navigation context in the prototype. No preference is actually persisted. Fold spacing, task title sizes and touch controls share styles across both themes and all sections.

## Scope and source

`src/native-refinement.js`, `src/native.css` and `src/native-density.css` refine the earlier shared components. The owner explicitly requested a different Arabic typeface and more creative hierarchy; the v3 font/header baseline remains unchanged in Android until app integration is authorized and its design reference is amended. No native resources, accepted policy or architecture changes are implied.

The current `verification.json` reports actual browser geometry, stress and interaction checks. These are not device, OEM, TalkBack, APK performance, model or usability-study results. Scrolled bottoms remain available where larger content or text requires scrolling. The native-view export size is an illustrative 390 × 844 logical frame, not a guarantee of identical real-device insets.

Font source: [Google Fonts Almarai](https://github.com/google/fonts/tree/main/ofl/almarai), fetched 20 October 2026.
