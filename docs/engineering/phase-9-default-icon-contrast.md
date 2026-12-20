# Phase 9 — default icon contrast repair

24 October 2026. Owner postponed physical App Lock rotation verification and authorized continuing
other existing app repairs. This small batch audits shared UI foreground inheritance across pages.
[Plan](../audits/2026-10-24-default-icon-contrast.md).

## Finding

SecureXTheme maps Material ColorScheme but did not provide LocalContentColor. A Box/Column with a
background is not a Material Surface and does not install an on-surface content color. Untinted
icons and default icon controls could therefore inherit Compose's black default in dark mode.
The prior native dark lock PIN fixture visibly exposed this in the erase arrow. The same root
inheritance is shared by Home/Device/Network/Content/Settings hosts, so a single-screen tint patch
would leave the underlying inconsistency.

## Bounded repair and validation

Provide LocalContentColor=SecureXColors.ink at the theme boundary. Explicit Surface/button content
colors still override this fallback; preserve onGold/onBrand and status accents. No token values,
geometry, icon assets, language behavior, health/verdict decisions, storage, permission or module
edges change. Use composition and actual rendered icon pixels to verify the inherited foreground
in both themes, and verify nested gold surface retains onGold. Test the actual foreground/background
pairs for 4.5:1, rather than only asserting palette constants.

Validation results and representative before/after host images will be recorded after execution.
This batch includes the completed rotation source repair; physical deployment/rotation/biometric
acceptance remain postponed because the phone is unavailable. Prior phone screenshots are baseline
only; new host renders are not device acceptance or all-state pixel-fidelity certification.


## Regression sequence

The first regression attempt failed because the app test package did not register the generic
ComponentActivity host. Reused the existing test-only package-manager registration pattern; no
production/debug manifest was expanded. The corrected pre-fix run then failed on the real condition:
expected SecureX ink but actual inherited content was Color.Black. Evidence:
`output/shared-theme-polish/regression-before-2/Focused.json`. The first harness failure remains
historical, not a passing check or evidence of the theme bug.

The production change is only the shared LocalContentColor provider in Theme.kt. The regression
reads actual nested composition colors and rendered IconButton pixels, checks foreground contrast
against both canvas/paper, and checks a nested gold Surface still supplies onGold. Broad existing
render tests are rerun for representative application states; before/after comparisons use the
same dimensions and components.


## Expanded-state evidence correction

Visual inspection caught a pre-existing host capture problem: the gallery key depended only on
screen name, so expanded disclosure state survived the light-to-dark toggle. The second capture
clicked the same header and closed it. The dark files named expanded were therefore collapsed.
This is a test fixture/evidence bug, not a change in production disclosure behavior.

Reset fixture composition by both screen and theme, and assert the localized expanded semantic
state after clicking before capture. Keep old baseline images as historical; do not label old
collapsed vs new expanded frames as a pure color/geometry comparison. The review uses 12 paired
Home/Settings/PIN-error comparisons plus 8 separately labeled current expanded-state images. Host
capture semantics are not real-phone expanded-flow acceptance.


## Recorded gates

- Combined debug build + AndroidTest build, complete host/unit/architecture tests, Android lint
  and ktlint **PASS** (`output/shared-theme-polish/host/Focused.json`). Current full aggregate:
  **317 tests, 86 suites, zero failures/errors/skips**.
- Release/R8 **PASS** (`output/shared-theme-polish/release/Release.json`). Static privacy invariants
  **PASS** (`output/shared-theme-polish/release-privacy.txt`); not a security certification.
- Default-icon regression passed in light/dark, including actual rendered pixels and nested Surface
  override. Visually reviewed the dark erase arrow before/after, AR dark Settings/access and EN light
  Home; no palette or layout changes were needed beyond the theme foreground fallback.
- Supplemental complete app tests + corrected expanded-state semantics and ktlint **PASS**
  (`output/shared-theme-polish/render-verification/Focused.json`). Aggregate remains 317 tests / 86
  suites, no failures/errors/skips. Earlier harness/pre-fix failures remain historical failures.
- The combined APK contains rotation and shared-theme fixes. **Not installed**; phone unavailable,
  owner explicitly postponed physical testing. No new phone captures or actual rotation acceptance
  are claimed. The previously installed service-entry repair remains the owner-accepted baseline.

Pending device workflow: [next acceptance checkpoint](../audits/2026-10-24-next-device-check.md).


Review: before/after and verified expanded states (`../../output/shared-theme-polish/index.html`).
Candidate: combined debug APK (`../../output/shared-theme-polish/SecureX-rotation-theme-2026-10-24-debug.apk`).
The gallery has 12 same-state before/after pairs and 8 current expanded-state images; the baseline
expanded-state mismatch is disclosed rather than presented as a new production layout change.
`summary.json` records APK/image hashes and postponed-device scope. No later phase started.
