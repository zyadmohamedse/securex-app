# V3 measured-reference review

Started 12 October; completed 13 October 2026 (Africa/Cairo). Directory date identifies the initial
request. The sample screenshot assessment time is synthetic, not an observation of the owner's phone.

## Executed evidence

- Final 14 October pass: 50 screen/state fixtures, each in Arabic/English and light/dark: **200 normal renders**.
- **100 light/dark component-rectangle comparisons, 0 differences**.
- All normal logo boxes at physical left x=20, width=112, height=32 logical units in both languages.
- All navigation-pill boxes 64 × 32 with radius 16, across all five destinations and both themes.
- **80 stress renders**: 10 critical fixtures × 2 languages × 4 conditions (320-width, 200% font,
  combined narrow/large, 844 × 390 landscape). No detected horizontal content/text overflow.
- **30 paired boards** (15 screen families × 2 languages). Individual lower-scroll captures exist
  when full content exceeds the normal viewport. This is intentional vertical scrolling, not a
  claim that all secondary details fit above the fold.
- Interaction checks verify locale/theme route and disclosure continuity, selected locale focus,
  paired expansion, physical logo anchor, Settings handoff return, separate deletion confirmations,
  adaptive selected-root/Back, RTL/LTR tab order, root 48-unit targets and the single labeled consent
  row with an adequate touch target, About/guidance discovery, camera/developer-specific routes,
  paired input IDs/labels and all-state named targets/routes/selected states: **27 checks,
  0 failures**, recorded in `interaction-verification.json`.

`verification.json` records per-render bounds, text overflow, content/viewport height and whether the
first primary button is in the initial viewport. It does not treat every screenshot as a separate
independent usability test. Geometry is compared within a language/frame/state; translations and
font scales are expected to wrap differently while light/dark geometry remains identical.

## Visual and interaction review

Directly inspected normal Arabic light/dark Home, English permission detail, Arabic QR camera,
English dark URL result and Arabic combined narrow/large Home. Review was representative; not every
pixel of every exported image was manually inspected. Shared source/automated measurements establish
consistency beyond the inspected samples, but do not establish comprehension or actual-device behavior.

An initial reference-interaction probe failed selected-root restoration after the preview screen
selector changed to Network before opening the adaptive menu. Paint now sets selectedRoot from the
current root before rendering. The corrected probe passes. An implementation review also caught
shared deletion routing; URL-summary and health-data confirmations are now distinct and tested.
These are reference-preview repairs, not claimed production bug fixes.
The consent control is one full labeled toggle row rather than a 32-unit interactive switch glyph;
its 52 × 32 switch illustration is noninteractive inside the larger row. The row uses the same
geometry in both themes and reflows under large text.

Paired theme panels share disclosure state, synchronized scroll and the same source geometry. The
language choice retains nonsensitive route, expanded reasoning and focused selected control. No raw
input is stored in navigation or local storage to demonstrate continuity. Camera rendering is schematic;
it reuses the brand QR glyph rather than a validated decodable/live camera frame. Do not implement
its illustration labels as production camera chrome.

## Limits and implementation handoff

Reference preview actions navigate fixtures; they do not run a scanner, access real clipboard, mutate
consent/storage, open Android Settings or launch websites. Filters illustrate selection; fixture counts
remain synthetic, not a generated 155-app inventory. Busy fixture state is selected deliberately;
it never claims a timed scan or threat-model output.

The exact sources contain short declarative bilingual fixture definitions, rather than production
resources or domain logic. Do not paste the reference HTML into Compose or hard-code its text/colors
in screens. Map its components to core:designsystem/core:ui and use existing Arabic/English resources
and actual domain codes. The source image exports are CSS/vector renders, not AI raster edits.

Browser reference measurements do not replace Compose semantics/contrast/interaction tests, AppCompat
locale recreation, real font/display scale, system insets, TalkBack, camera/permissions, repeated shares,
rotation/process death, OEM/work-profile routing or a novice comprehension study. The original v3
pass did not change Android code. The 14 October wordmark repair does; its separate build/test/lint
evidence is recorded in the final audit and phase-9 guide.
ADR-0011 navigation/Settings update and the original planning-PDF evidence gap remain visible.
