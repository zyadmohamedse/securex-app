# Phase 9 · Compact reports and Android grants

## How to follow a result

Home shows one scan status. Open **All results** for the dated report or
**Check again** for a new assessment. A failed save has a separate retry and
an explicitly labelled previous report. No report is presented as a live scan.
Device and Network keep their scan controls and show results inside the scan flow.

**Security** separates findings, unanswered questions, optional developer settings
and completed checks. **Details** groups phone settings, connection facts and
app access. **Technical record** holds policy versions, raw counts and retention
information. These totals include connection observations outside the five
security decisions. **Tools** opens the existing manual and app reviews.

**Settings → Scan history** opens the latest shared report, recorded device
changes and the optional link history. A change timeline does not contain
a full report for every scan. Unchanged scans can update the latest report
without creating a change. No new permission, app inventory or raw content
history was introduced. Network test sessions remain temporary.

## Why an app can appear in one view and not the other

Android supplies permission names and a parallel array of flags. A name alone
is a declaration. Both browsing paths now use the same observed grant set.
A missing flag stays unknown. The adapter keeps indices aligned even when
an obsolete storage permission is ignored. Selected photos may represent
partial access. A grant for a group never establishes every permission in it.
The transient report refreshes on return from a successful settings handoff.
It does not update the saved assessment.

On Android 13 and later **Notifications** refers to POST_NOTIFICATIONS.
A notification listener reads notifications through separate special access.
Posting permission cannot prove delivery or tell whether a channel is muted.
Android may also restrict access by foreground state or device policy.
The inspector covers visible launcher apps and a defined list of groups.

## What PSK means

PSK identifies authentication using a shared secret. It does not name the
negotiated data cipher. Android can report this method without exposing
the cipher on the default connection. A location prompt cannot establish
the negotiated cipher. Check router configuration for WPA2 with AES or WPA3.
A known authentication family stays visible even when strength is unanswered.

## Verification

The debug APK built successfully. The six targeted modules reported 124
passing tests with no skips. App debug lint reported zero errors and six
warnings. The 15 changed Arabic and English XML file pairs matched for
translatable resource names.

I reviewed native Compose renders with synthetic examples, including Home
in English and Arabic, the narrow large-text layout, Device scan entry,
the all-app list and detail, the Android 13 notification filter, Network
Overview and Activity, report tabs, expanded technical information and
Settings. The tests also select Notifications from the dropdown and verify
that an app with listener access and a requested posting permission stays
out of the granted list. Android 13 is the test target for notification
posting because it introduced the runtime permission.

The Galaxy was absent from ADB throughout this revision. The earlier build
was installed on the phone. These renders cannot establish what Samsung
Settings displays. Compare a real grant and a revoked permission after
returning from Settings, separately check posting and listener access,
and verify PSK reporting on the actual router. TalkBack, rotation, process
recreation and a full release validation remain open.
