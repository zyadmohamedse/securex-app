# Phase 9 · Reviewing app security

## Demonstrate the change

1. Run the Home scan and open **All results → Security → App security review**.
2. Compare the number of apps Android let SecureX inspect with the number shown for review.
   One app may have multiple reasons. Show a label and package identity together when available.
3. Tap a reason to open Android Settings. For device administrators, look under Security.
   A debugging flag opens the app information page. An official release must come from
   the publisher, since the user cannot turn off an app’s build flag there.
4. Return to SecureX. It refreshes the in-memory inspection. The saved scan time, previous
   issues and timeline remain unchanged. After process death, inspect again to recover names.
5. If no matching apps are visible, explain the scope. Do not grant access just for a demonstration.

## How to explain it in the discussion

“SecureX separates phone settings from app privileges. For example, permission to send
a notification tells us nothing about whether an app can read notifications from other
apps. We look for Android’s report that a listener is enabled, show the user which app
has that access, and let them check it in Settings. We never count a hidden app as safe.”

## What the evidence means

A developer can ship a package with FLAG_DEBUGGABLE enabled. An authorized debugger may
inspect its process. This differs from USB debugging, which is a phone setting. SecureX skips
its own package and system builds for this observation. Development builds can be intentional.

Android also reports some enabled Accessibility services, notification listeners and active
administrators. Posting a notification differs from reading notifications from other apps.
A declared service alone never qualifies. Review whether the user recognizes the app and
needs each capability. Assistive tools and managed devices can require these privileges.

AndroidAppInspector reads up to 200 visible launcher packages. AppInspection.securityReviews
groups positive evidence and puts apps with several observations first. The full report
gets a composable through SecureXNavHost. It can show a newer session review without
saving or reconstructing app identities. The review grants no access, sends no data and
makes no claim of full-device or malware coverage.

## Validation

On 20 December the debug APK built and its signature verified. The domain suite
(121 tests), selected package and permission reader tests (10), permission review
tests and samples (27) and health report interaction tests (24) all passed.
App lint reported zero errors and six existing warnings. This is targeted verification. Native Robolectric renders with fictional apps
covered English light, Arabic dark and narrow Arabic dark at 1.6× font scale.
The review timestamp moved below the app count after the first visual pass.
These are host renders. They cannot establish detection accuracy or OEM behavior.

Pending physical checks include Galaxy Settings destinations, return and refresh, TalkBack,
rotation, process death and the behavior of a managed phone. Android can hide apps and
enabled service information. Missing evidence cannot establish that access is disabled.
