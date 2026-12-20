# Gallery redesign phase 3 · Device

The approved Device reference is boards 03–09 and the Device scan motion preview. The Android port is part of the gallery redesign within the existing security roadmap. Pre-implementation review (`../../output/device-phase-3-review/index.html`) · [Approved boards](../../new%20designs/app-journeys-2026-11-22/index.html)

## Assessment and device protection

The Device tab opens a focused assessment destination when the user starts a scan. Its view model belongs to the Device tab's back-stack entry. The dial selects a segment using the check IDs reported by the existing refresh operation. The sweep animates within that segment. Android's animation setting controls whether the sweep moves. Completion of the provider reads leads to a separate saving state. The result reads the saved snapshot and makes the highest-priority open finding easy to reach. Failed reads and unavailable coverage remain visible.

The protection page groups observed device settings and system details. Findings, individual evidence and the timeline still read the existing health data. The timeline groups events by assessment date. The USB finding shows its observation time and the steps for turning off USB debugging. Its Developer options shortcut reports failure if Android cannot open that specific page. The second action opens general phone settings for a manual lookup. A later assessment verifies any change.

## Permissions and guidance

The permissions overview counts the apps visible in the current Android report, offers search and a review filter, and opens details for the selected app. Browse by permission remains available. A focused permission detail uses the observed grant and opens that app's Android settings. Special access has its own page with an explanation of what Android's Accessibility feature does. Device guidance uses short numbered steps and the safety guide uses an offline, reserved-domain example.

## App Lock

Setup, confirmation, authentication, app management, recovery and removal use focused headings and compact controls. The status dot has a visible label for the service state. The unlock method expands inline and the app list keeps individually labeled switches. The footer keeps consent, confirmation and removal actions reachable. PIN and pattern validation, authentication, recovery authorization, storage and service behavior use the existing App Lock flows.

## Verification

The debug APK built successfully and its signature verified. The focused test runs passed 22 security assessment tests, 19 permission tests and 34 App Lock tests. The follow-up run on the current checkout also passed all four Settings handoff tests and the Arabic app shell capture. The assessment tests cover provider progress, saving, recorded results and recovery from a failed save with an older snapshot. Android lint completed for the app and the five affected feature modules with zero errors. Existing warnings and suggestions remain. Build and test record (`../../output/device-phase-3/verification-status.txt`) · Current app checks (`../../output/device-phase-3/hand-off-check.log`)

The updated comparison uses Android Compose fixtures with sample findings, permissions and credentials. It includes the scan and saved result, Device protection, the app-first permission overview, findings, safety guide and App Lock states. The scan images show the individual stages. The focused header follows the title-only decision. Before, after and approved boards (`../../output/device-phase-3/index.html`)

Physical-device acceptance remains open. Verify Arabic and English in both themes, narrow and large text, landscape, TalkBack, system Back, reduced motion, real permission and App Lock handoffs, Developer options on the reported phone, and a real assessment through completion, failure and retry. Verify rotation and process recreation during the scan and authentication. Record the results here before closing gallery phase 3.

## Reference alignment follow-up

Compare the board and the Android capture at the same 390-pixel width. Exclude the board's 31-pixel top system area when measuring content positions against the Compose test host. The first recapture moved the scan dial's leading edge from 90 to 130 pixels, against 132 on the board. Its trailing edge moved from 272 to 320 pixels, against 325 on the board. The checklist started at 432 pixels after the first recapture, against 440 on the board. These are geometry measurements of the Arabic connection stage. Scan comparison (`../../output/device-phase-3/iteration/connection-triptych.png`)

The artwork follows the approved vector coordinates and separates visual motion from real progress. The second pass adjusts the stage label spacing, uses the board's result row order, adds the USB icon and protection illustration, and applies the gallery header to the related Device pages. The comparison retains the approved title-only header and recorded health values.

The next pass refined the scan typography, grouped and compacted the protection results, and added separate App Lock setup, recovery, and credential layouts. App Lock keeps its credential prompt in place during validation and verification. The permissions and locked-app lists share the gallery filter treatment. Findings keep incomplete coverage available through a disclosure. The Safety Guide separates the host illustration from the sample URL.

For the 390-pixel Arabic light captures, a two-pixel tolerance matched 98.2% of the scan screen's ink and saturated pixels, 92.0% of the result screen, and 94.5% of the protection screen. This measure excludes the mock system bars and wordmark area and gives blank space no credit. The dial alone matched 100.0% at the same tolerance with its sweep and needle paused for the comparison. These figures apply to the three captured Board 03 screens. Measurements (`../../output/device-phase-3/iteration/measurements.txt`) · Boards 03–09 comparison (`../../output/device-phase-3/iteration/index.html`)

The permissions overview now keeps Refresh at the bottom and uses the reference's split counters and full-width filters. Special access presents the Android settings shortcuts in one ordered list. Tests check the footer at 200% Arabic font size and during a busy refresh.

The updated debug APK built and its APK signature verified. All 75 focused tests passed, and the Android app screenshot test refreshed the Arabic light and dark comparisons for all 21 board states. The gallery uses fixture data for app identities, lock credentials and assessment results. Visible differences remain in the findings and permission detail layouts, and the physical-device checks remain open.

Lint for the permissions feature completed with zero errors, zero warnings, and two Compose performance hints. The separate full-app lint run completed with zero errors and 27 warnings. Focused verification log (`../../output/device-phase-3/iteration/verify-finish.log`) · Full-app lint log (`../../output/device-phase-3/iteration/lint-app-isolated.log`)

## Browser review pass

The nine annotated screens use the approved boards' groupings and the app's title-only feature headers. Permission details show the icon Android supplies for the selected app, and the camera page uses one short panel for the observed grant. Package and installer evidence remains available in the app's details disclosure. Limited app visibility remains explicit.

Findings keep historical network caveats and show shorter timestamps on Device rows. The USB correction keeps both Android Settings routes and a rescan step. The timeline still groups observations by the scan date and distinguishes new findings, verified changes, and other recorded changes. App Lock summarizes the service limits before consent and presents the two consequences of disabling the lock before its confirmation buttons.

The final visual pass uses plain dividers where the board drops card frames, adds space around the camera panel, and names the selected app in the Settings action. The Android test gallery registers distinct sample icons through the package manager to exercise the same presentation path used for installed apps. The app retains its existing Device navigation. Updated comparison (`../../output/device-phase-3/iteration/index.html`)

The debug build and its signature verified. All 75 focused tests and the Arabic light and dark screenshot test passed. Physical-device validation remains open. Build and test log (`../../output/device-phase-3/iteration/notes-final-build.log`)

Full-app lint completed with zero errors and 27 warnings. The permissions module reported zero errors and warnings, with two Compose performance hints. Lint log (`../../output/device-phase-3/iteration/notes-final-lint.log`)

## Final cross-tab polish

The six annotations exposed a spacing problem in shared two-line rows. Navigation and
disclosure rows now leave 4dp between the title and its supporting text. That spacing
also applies to the incomplete-checks disclosure and App Lock setup.

Device changes give each entry an assessment time and a short description of the recorded
change. An open USB debugging finding can name the observed setting. A generic check change
keeps its neutral label because the stored event does not record the direction of change.
Special access gives the introduction and list more space and still opens Android's
individual settings pages.

App Lock management uses the shared search field with its search icon. The recovery field's
Arabic label follows the screen direction. The masked ASCII input keeps left-to-right
character order. The five tab roots carry the physical-left wordmark laid out according to
ADR-0011. The introduction keeps the app name in the welcome heading.

Six side-by-side comparisons (`../../output/final-polish/annotations.html`) ·
First run in Arabic and English (`../../output/final-polish/first-run.html`) ·
Cross-tab review (`../../output/final-polish/index.html`)

The visual pass covers Home before and after assessment, Device boards 03–09,
permissions and App Lock, Network overview/activity/tools and their diagnostic states,
Content input/progress/result states for Link, QR, Message and APK, and the Settings
language, appearance, history, data deletion, privacy and help pages. The boards
include sample values and system chrome. The app binds its own data and Android insets.

The signed debug APK verified. The focused Android host checks passed across the app,
design system, assessment, permissions, App Lock, Network and Settings. The runs
covered 176 tests, including the first-run sequence, the five branded roots, focused
headers, time and event captions, and Arabic recovery-field alignment. The available
Network, Content and Settings stress cases covered narrow, large-text and landscape
layouts. Full-app debug lint reported zero errors and 15 warnings.
Debug and capture log (`../../output/final-polish/app.log`) ·
Lint log (`../../output/final-polish/lint.log`)

The unsigned release APK also packaged successfully with R8.
Release build log (`../../output/final-polish/release.log`)
The release manifest check now accounts for the opt-in Android Usage Access permission
approved by ADR-0019. The privacy check still flags the existing debug-pilot transport's
logging in the main source set. The reviewed build has no HTTPS diagnostics origin, so
the Network speed/public-IP tests show their local-data fallback. Release acceptance
still requires current-build handset checks for TalkBack, camera and permission handoffs,
repeated shares, process recreation and the VPN/App Lock services, plus the owner’s
signing and Play declarations. Static privacy receipt (`../../output/final-polish/release-privacy.log`) ·
[Release gate ledger](../release/phase-9-gates.md)

## Device-only comparison

The comparison starts with a USB debugging example on the Device tab and shows the
tools after scrolling. The first-check state follows. The debug fixtures render
the same assessment and App Lock cards as the app with sample state. The rest of
the gallery pairs all 21 panels from boards 03–09 and includes captured variations
such as permission review before a check and App Lock input errors.
Device comparison (`../../output/device-phase-3/iteration/index.html`)

Two focused Android rendering tests passed and produced twelve Device tab
captures across Arabic, English, light, and dark appearance. App Lock debug lint
passed.

### Device landing and switch fidelity

The landing keeps the illustrated assessment card available after a saved check.
The recorded outcome and time sit in a separate row that opens Device protection.
The assessment still runs only on request. Unknown checks still contribute no
passing results. The three main tool rows use the Board 01 arrangement, with the
Findings and Safety guide shortcuts retained below them. The masthead and bottom
bar use the approved current five-tab navigation.

The App Lock app list and biometric settings share the Board 08 switch artwork.
The gold checked track and outlined neutral unchecked track use the same geometry
in both themes. The whole labeled row is the accessibility control, with separate
checked and unavailable states.

The original boards lacked nine of the states shown in the Android gallery. The
[supplemental references](../../new%20designs/app-journeys-2026-11-22/device-addendum/README.md)
render those states from the board's shared components in light and dark. The
gallery labels these references and keeps the original boards intact. Exact pixel
parity remains unverified. Sample values, navigation, and system bars account for
some visible differences. Real-device TalkBack and App Lock service checks remain
pending for this pass.

The debug build and signature verification passed. All 27 focused Android host
tests passed, covering the Device landing, assessment and App Lock. The current
captures show the checked and unchecked switch in both themes. The switch track
and thumb colors match the Board 08 reference values.
Switch comparison (`../../output/device-phase-3/iteration/app-lock-switch-comparison.png`)

Debug lint for the design system, Device landing, assessment and App Lock passed
with zero errors, three warnings and one hint.
