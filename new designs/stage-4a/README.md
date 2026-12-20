# SecureX · 4A.1 and 4A.2 design review

15 December 2026 · [Work order](../../docs/graduation/stage-4a.md) · [Assessment](../../docs/audits/2026-12-15-stage-4-design-assessment.md)

**Recommendation.** Give the user one dated observation, its consequence and one useful action. Put remaining actions, named decision gaps and All results together before shortcuts. When saving fails, the failure owns the first line. The earlier result gets its own date and no green success treatment. See the [approved B2 artwork and nested-screen criteria](art-direction/README.md) and the [first native increment](../../docs/engineering/phase-9-graduation-stage-4a.md).

## Start here

| Question | Artifact |
|---|---|
| How do the five tabs, shortcuts and return paths fit together? | [Journey diagram and 49-row task map](tasks.md) |
| Which screens exist today? | [Baseline index](baseline.csv) and the local reference gallery |
| How should results look and behave? | [Component and typography specifications](system.md) and the local component sheet |
| How should we say it? | [49 bilingual task entries](copy.md) and [state, accessibility and disclosure register](states.md) |
| What did we check? | [Contrast results](contrast.csv), [layout measurements](measurements.json) and review below |

### 4A.1 · Baseline and review

The working tree at 72ba007ff440ffe5cc2cebc8eba1d2450b2d19ff contained uncommitted Stage 1–4 changes. The base commit alone will not reproduce the app. Use the per-image SHA-256, source and fixture identifiers in the index. 01–49 map to the plan and primary task labels. B1–B12 are additional comparison references. Repeated references are deliberate. The images are generated host evidence, not live device observations.

| Regression | Baseline IDs | Repeat with the same data |
|---|---|---|
| Report-like Home | B1, B11 | Lock off, 13 unanswered, both languages. Compare first legible condition and action. |
| Old success and failed save | B2, B3 | Refresh over an earlier result, then fail the write. No green treatment around failure. |
| Long labels | 11, B5, B4 | English and Arabic Device button, then narrow Home. Keep manual guidance apart from the action. |
| Footer and text scale | 40, 48 | QR disclosure at 1.6× and Arabic deletion at 2×. Inspect final line and consent before acting. |
| Verification | B9, B10, 09 | Lock finding, running, saved change with Wi-Fi unknown. Do not replay success. |
| Access and history | 46, B6, B7, 47 | Same empty state with saving on and off currently produces byte-identical PNGs. Distinguish both and retained entries. |
| Message and share | 42, B8, 37 | Explicit message link handoff and two draft values. No URL submission. These are separate fixtures. |

Three temporary Compose host tests ran successfully against the existing modules, yielding seven additional synthetic captures. The SMS test asserts no handoff before a tap and exact input afterward. The URL test changes the existing form’s input from one synthetic value to another. The existing app navigation test uses a stub body. An actual sender, full message-to-URL integration, Android Back and restoration remain unverified. Other routes inferred from source require matching device or native review, especially permission dialogs, challenge recovery and external settings.

**Owner notes covered.** The primary result outranks supporting text. Technical explanations move to relevant details. The five tabs stay predictable. Visual spacing and bilingual hierarchy are specified. Cold-start and saved-state entry are distinct. A one-tap All results route is proposed, not claimed as current behavior. The decision contract still requires unknown decision checks to stay named.

### 4A.2 · Design evidence

The component sheet compares Arabic and English for outcome, failed save, verified change, progress and disclosure, mode controls, long consent, type hierarchy, data use and deletion. Use the palette and scale controls to inspect the same content. The specimens are independent static controls. No app flow, live measurement or interactive phone prototype is implied.

- Compared 22/15, 23/15 and 24/16 heading/body pairs with spacing trials of 4/10/20, 4/12/20 and 6/12/24 respectively. At 360px the Arabic action bottom was 200, 204 and 213 CSS pixels from the specimen top. At 320px the 23px Arabic title wrapped to two lines. Start at 23/15 with 4/12/20 for the next review. Let it wrap rather than reduce accessibility scaling.
- At 320, 360, 390, 570 and 728 CSS pixels, both themes and 100%, 160% and 200% type, the measured specimens had no horizontal spill and the same heights between themes. At 320px and 200% the Arabic result alone used 812px with final spacing. A full screen must scroll. Do not fix the card height. This example has one gap. Test all missing decision labels in the next preview.
- Nine foreground/background pairs in two palettes passed 4.5:1 using project token values. The lowest was light coral text on coralSoft at 4.88:1. This does not certify all Android component states, touch targets or actual theme wiring.
- Remaining review includes Android text baselines and real font scaling, localized digits and host isolation, keyboard and system insets, TalkBack, long disclosures, motion and user comprehension. Owner review of candidate copy and visual direction remains open. No claim of a usability winner.

## Reproduction

From the repository root run `node "new designs/stage-4a/build.cjs"`. It reads the native fonts, colors and project icons, checks the task ledger and creates standalone components.html and reference.html under output/graduation-stage-4a. The gallery requires all indexed PNGs or the matching frozen copies in the before folder. If absent or changed, rebuild the affected fixtures and compare evidence before replacing the baseline. Do not silently accept different images. The PNGs and generated pages are local outputs.

The three [fixture sources](fixtures/) are archival text files outside the app source sets. To reproduce their captures in a scratch copy, place each as Stage4aCaptureTest.kt in its corresponding module test package, adjust the output directory for the checkout and create the native output folder. Run each feature module’s testDebugUnitTest task filtered to *Stage4aCaptureTest using the existing low-memory setup. Remove only these temporary tests after capturing. The remaining fixtures come from the original Stage 4 render suites. Source labels and screen sizes are in the index. The Network fidelity English frames use 320×640 at 1.6×.

The generated review.html and trial.html log measurements after the fonts load. In [measurements.json](measurements.json), review rows record scale, theme, count of horizontal spills, matched height against light, English height and Arabic height. Trial rows record locale, heading size, heading height, reason height, bottom of primary action and total height in CSS pixels. The samples use host rendering only.

[4A.3 design review](preview/README.md) compares revised alternatives and tests the primary journeys. Stage 5 stays paused.
