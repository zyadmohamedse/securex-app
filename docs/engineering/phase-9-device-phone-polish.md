# Phase 9 Device phone polish

The owner’s Samsung screenshots exposed three differences from the approved
preview. The running assessment reused the full coverage presentation, a
second permissions card displaced App Lock, and a cached app report opened
with all permission groups closed. The fix stays in the existing Device and
permission routes.

- The Device card uses a compact, announced status while a read is running.
  After a saved warning, a recorded screen-lock or USB setting takes priority
  over the generic heading. The relevant guidance opens from the primary
  action, with rescan secondary. A saved result retains its recorded time.
- Permission review has one entry on Device. When a report is available, the
  permission workspace starts with Camera selected, a visible search field
  and the first four matching apps. App rows expand in place. A compact
  refresh control only reads the app list. The explicit whole-phone refresh
  remains available from Device. Cached grants and scope are still transient.
- Device uses tighter card spacing. The permissions header uses an unboxed
  Back control with its existing touch target. Both themes share the same
  structure and long labels can wrap.

The behavior stays scoped to existing Android observations and local health
storage. Permission classification and notifications remain a separate
proposal.

## Verification

Debug APK built. Ten focused health-screen tests and eleven permissions
interaction tests passed. Lint for Analyze, Security Score and Permission
Inspector reported zero errors. The Arabic permissions view was inspected
from Compose host renders at 390 × 844 in both themes.

On 10 November the repaired Debug APK was installed in place on the
Samsung SM-A155F. The connected phone reported 1080 × 2340 pixels, 450 dpi
and font scale 1.0. The Arabic Device and initial Permissions layouts were
inspected on the phone. An explicit local permissions inspection displayed
the Camera group and search, and the Device USB action opened its guidance.
The Additional Protection entry begins below the first viewport on this
device. Large text, TalkBack, landscape, the full locale/theme matrix and
release build verification remain open.
