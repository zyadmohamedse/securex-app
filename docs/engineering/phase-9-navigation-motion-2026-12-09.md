# Phase 9 — Navigation motion

## What changed

The existing root fade did not cover pages that switch inside a route. Network had its own
crossfade, while Permissions and content checks swapped pages immediately. The bottom navigation
bar and disclosure sections also changed height in one frame.

`PageMotion` in the design system now supplies the motion for the app shell and screens that
change page locally. Workspace switches use a short fade-through. In a detail flow, an opening
page starts 24 dp from the reading end and settles within 240 ms. The outgoing page fades faster
and moves a shorter distance. Back reverses the direction. In Arabic, the incoming detail starts
on the left. The bottom bar and disclosures expand and collapse over 150 ms.

The pager uses page keys to distinguish navigation from an update to a displayed page. For
example, each new Network traffic sample updates the readout on the current page. The exiting
page is removed from accessibility focus and blocks new touches during its exit. Compose uses
Android's configured animation duration scale. Existing route ownership, Back callbacks, scan
cancellation and Android permission prompts continue to drive the flows.

## Verification

The Compose motion tests check the incoming edge in both reading directions, open a detail,
and return to the overview. They check that each transition settles with the active page
available to the user. The screen tests cover ordinary interactions and navigation.

The debug APK built successfully. Ktlint passed for project source with ignored output folders
excluded, and the design-system module completed Android lint with zero errors. The targeted
domain, Permissions, Network traffic, Link, and Message suites passed 127 tests. All 13 app
navigation tests passed, including the tests for the two reading directions.

Phone acceptance covers tapping between the five workspaces, opening and backing out of a
permission detail, opening Network Activity and a tool, and moving from a content input to its
result. Also check Android Back, repeated taps, Arabic and English, light and dark, large text,
landscape, TalkBack and the system Remove animations setting. An install or launch check alone
does not measure the quality or timing of an animation.
