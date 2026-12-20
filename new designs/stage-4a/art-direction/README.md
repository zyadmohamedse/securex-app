# Stage 4A.3 · Approved B2 art direction

The owner approved the six revised B2 stills on 15 December 2026, conditional on equal visual quality throughout the nested screens and sections. This decision supersedes the earlier pale mockups and similar layouts. The approved reference is Arabic dark mode with synthetic data. The earlier interactive preview is a task map. Approval covers the visual approach. Device usability and security outcomes require independent evidence.

## Review the stills

- Home uses an illustrated, open padlock, a dated finding and two actions. The unresolved Wi-Fi question stays visible above shortcuts. The gold lock identifies the topic. It does not mean protected.
- All results shows one action, one unanswered item and four completed decision checks. The six segments count decision checks only. The eight context observations belong under additional information. This is not an overall score.
- Device uses a separate permissions summary, App Lock feature panel and task list. Network keeps the live connection distinct from the saved reading and the stopped rule. Traffic is sample volume, not a threat indicator.
- Content uses an asymmetric QR, message and APK layout, link disclosure and a host-reading example. Its QR illustration is decorative. Settings uses miniature theme previews and flat preferences.

## Sources

[UIPin](https://uipin.dev/) supplied icon references. The UI vectors use [Solar by 480 Design](https://www.figma.com/community/file/1166831539721848736) via @iconify-json/solar 1.2.18, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/). Colors, sizes and orientations adapted. Original three-dimensional geometry created for this study. [Watermelon Astrix](https://ui.watermelon.sh/dashboard/astrix-dashboard) and [Tallie](https://ui.watermelon.sh/dashboard/tallie-dashboard) were reviewed for their separate activity and exception views. No dashboard code or assets copied. Cairo and Manrope are from the previous preview's OFL font assets.

## Production notes

The source files render the stills at 412 × 892 logical pixels and 3× density. The standalone PNGs and review sheet live under output/graduation-stage-4a/art-direction. Run the artwork script in a local WebGL environment using Three.js 0.160.1 and call render(). Decode its named base64 PNG map into that output folder. Run node build.cjs in this folder to compose the six static layouts, then rasterize batch.html at 2472 × 892 with a 3× scale and split into six equal vertical panels. No model, remote lookup, service or app state was used.

## Native implementation contract

Run [native-art.cjs](native-art.cjs) after the original export. Set THREE_PATH to the local three.min.js and EDGE_PATH to the Edge executable if needed. This adds a background without UI and four shield variations. Run [android-assets.py](android-assets.py) with Pillow, fontTools and Brotli to export offline WebP artwork in four Android density buckets, static font weights and Solar XML vectors. No browser library or font download is needed at runtime. Android continues to use the original SecureX logo.

A finished screen needs the same clarity when opened from a shortcut, a nested task or an error. Check the actual outcome, appropriate illustration or symbol, text weight, spacing, accessible target and return path. Retain intentional variety across the journeys.

| Journey | Required inner-screen treatment |
|---|---|
| Results and verification | Segments represent real decision counts. Use a single highlighted finding, distinct gap and previous-observation rows, a comparison for rechecks and a dated change list. |
| Device | Use permission-specific icons, neutral status rows, consent beside the choice and separate selection, authentication, service and recovery states. |
| Network | Distinguish current activity, stored observations and protection controls. Charts require real units and a text equivalent. Use steps for manual changes. |
| Content | Keep the tool subject recognizable from entry through progress, disclosure, handoff, result and retry. Preserve host isolation and intentional submission. |
| Settings and first use | Keep actual theme previews, flat preferences, distinct access choices and scoped destructive confirmations. |

Compare Arabic and English captures in both themes at normal and enlarged sizes. Keep sample numbers, example alerts and status-bar graphics out of production. Each journey retains its own review gate in the [work order](../../../docs/graduation/stage-4a.md).

## Native results review

Run the feature’s ResultGalleryTest with Android resources enabled, then run [results-gallery.py](results-gallery.py) with Python and Pillow. It verifies the dimensions of 142 images, packages the originals and builds an offline viewer. The reference button compares the approved Arabic still with the 412 × 892dp Compose capture. The normal result screen uses the existing focused route, system insets and the saved timestamp. The illustration on a finding or recheck must match its subject and outcome. See [4A.5 verification](../../../docs/engineering/phase-9-graduation-stage-4a.md#results).

## 4A.6 · Device review

Run the DeviceTabReviewRenders methods in NativeConsumerGalleryRenderTest and both AccessGalleryTest and ProtectionGalleryTest. Then run [device-gallery.py](device-gallery.py) with Pillow. It checks the expected files and window dimensions before packaging the native images and standalone comparison viewer. The [review record](../../../docs/engineering/phase-9-graduation-stage-4a.md#device) maps each screen to its checks. The exported phone uses the same original 3D artwork as the approved still. Additional Solar paths use the same license and attribution as the first set.
