# Device supplemental references

The light and dark frames extend the original Device boards to the first check,
the first and last scan stages, permissions before a check, the App Lock access
handoff, and four unlock states. Colors, type, icons, and controls come from the
same board components used for Boards 01 and 03–09. The reference values are sample
data. These frames use the current five-tab order where the tab bar is visible,
with the wordmark on the Device landing only.

From the repository root, run
`node "new designs/app-journeys-2026-11-22/render-device-addendum.cjs"` to rebuild
all 18 PNGs. The renderer uses installed Edge by default. Set `CHROMIUM_PATH` to use
another local Chromium executable.
