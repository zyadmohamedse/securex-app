# Stage 4A.3 · Home alternatives and interactive review

15 December 2026 · [Work order](../../../docs/graduation/stage-4a.md) · [Navigation and task inventory](../tasks.md) · [Bilingual copy](../copy.md)

**Historical interactive prototype.** See the [subsequent image studies](../art-direction/README.md). The first two variants used similar sections. The owner preferred the darker B direction and Readex Pro over Alexandria, but did not approve either layout or typeface. The owner subsequently approved the revised B2 stills, including the Solar icons, artwork and typography, with the same standard required for nested screens. Use this page for journey coverage only.

## How to review

Open the standalone SecureX-4A3.html in output/graduation-stage-4a/preview. All images, font files and icons are embedded. Use Explore to isolate either phone. Scroll the phone body independently, use its Back arrow and select the same scenario on both phones. Reset returns to the saved lock sample. Changes last only in the preview. The selector below the phones pairs each of the 49 baseline groups with the related concept page. Navigation from a paired frame leaves comparison mode.

| Decision | B2 · Focus | C · Action list |
|---|---|---|
| Starting point | Full-width dark surface and custom phone illustration lead into one dated observation | Date and refresh control lead into a compact finding with an icon |
| Primary action | Gold review and adjacent All results | Full-width dark review, followed by a separate results row |
| Uncertainty | Named line immediately under the result | Listed with other result destinations above tools |
| Quick checks | Four equally prominent tools in a single strip | Link gets a large tile. QR, message and Android file have their own targets. |
| Trade-off | Stronger visual identity at the cost of vertical space | Earlier action. Larger link tile may imply priority over other checks. |

Cairo is the opening type candidate. Compare Tajawal, Noto Sans Arabic, Readex Pro and Alexandria with the same content, especially at 160% and 200%. Manrope supplies English. The proposed full-width treatment, tab and action details, alternate typefaces, additional quick shortcut and new tool hierarchy remain design proposals subject to review against the existing design rules and ADR-0011 before any Android port.

## Review paths and open evidence

- First use → Start → sample check → result → All results → screen lock → Android handoff → return. The saved state stays unchanged until Check again. Compare confirmed, unchanged and unavailable, then Device changes. Two findings exposes Next. Try save failure with and without a baseline.
- Device → permissions → visible apps → camera or microphone. Compare App Lock selection with the sample challenge. No secrets or OS controls are requested.
- Network → blocking → select Messages → save → simulate denial. Change selection and undo. Try approval and Stop. Activity includes rates, units, periods and a sample chart. No service is run.
- Content → Message → link → review → URL draft. Back out before Check link. QR → decoded result exposes the destination and sharing disclosure. Try the unreadable file branch.
- Settings → Data controls → enable history → clear phone data. The link choice stays. Reverse the deletion scope separately. No real settings or data are changed.
- Recheck the six comprehension prompts from the work order. Only a participant can demonstrate understanding. Verify actual Android navigation, automatic restoration, accessibility focus, glyph shaping, large text, insets and physical interaction later.

Some lowered-priority screens are grouped into one frame or shown as labeled examples. The 49 pairs are task references, not pixel-identical data, build or viewport comparisons. The reference screenshots retain original fixture data and themes. The preview simplifies file choice, editing, app search, detailed evidence, external sharing, service states and confirmation language. Existing full consent and scope requirements take precedence in implementation. No model, network request, camera use, permission request or storage operation takes place.

## Rebuild and evidence

Run `node "new designs/stage-4a/preview/build.cjs"` from the project root. The 49 frozen PNGs from [4A.1](../baseline.csv) are required. The generated inline variant omits those heavy images. The generated qa.html runs [review.js](review.js) against the same presentation functions and replaces its contents with a JSON report.

Local Edge headless checks on a 340px viewport returned 21 scripted journeys without errors. They verify action availability and state transitions. There were 780 screen renders across two layouts, two languages, three sizes and 65 page states plus 210 Home renders across both layouts, five Arabic typefaces, seven scenarios and three sizes. No measured phone body scrolled horizontally. All 49 reference selections rendered. These checks do not establish full interaction coverage, vertical reachability, color contrast across every state, screen reader performance or user preference. The short UI checks did not require running Android tests.

Assets are bundled in assets with their license files. Phosphor Icons core 2.1.1 supplies duotone vectors under MIT. The phone and shield illustrations are original SVG compositions. Fontsource delivers Cairo 5.3.1, Tajawal 5.3.1, Noto Sans Arabic 5.3.1, Readex Pro 5.3.1, Alexandria 5.3.1 and Manrope 5.3.2 packages under their included font licenses. No web runtime dependency is proposed for Android.
