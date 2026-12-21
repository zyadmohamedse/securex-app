# Phase 9 · Field repair · 20 December 2026

## Follow a scan

Home, Device and Network share a single explicitly requested assessment. The moving
scan line means work is in progress. Measured progress counts returned readings,
including unavailable ones. No artificial delays or simulated results are used.
When Android animations are disabled the viewfinder remains static.

All results opens **Security**. The five possible decisions concern screen lock,
internal storage encryption, Wi-Fi security, USB debugging and developer options.
The last two can prompt optional review. A missing reading cannot earn a pass.
A connection that needs sign-in can still offer help without counting as a security
failure. **Details** keeps connection facts, software versions and aggregate app
observations separate. Technical raw outcome totals preserve the connection checks
used by earlier builds. **Tools** opens app reviews and manual settings.

The platform adapter reads Android storage encryption status. The pure Kotlin
policy produces a coded outcome. Only an explicit inactive status creates a
finding. Recheck after visiting Security settings. An unavailable result leaves a
previous concern open. Old snapshots have no storage reading and retain their
original assessment date and policy. See [ADR-0008](../adr/0008-health-coverage-and-storage.md)
and [Wi-Fi evidence](phase-9-wifi-readings.md).

## Access and controls

Use the first-use list to choose camera, app usage, blocking or App Lock setup.
Home and passive Network scans need no runtime permission. Android controls
camera access, usage settings, Accessibility and the VPN slot. Each stays optional.
The permission browser opens one category at a time, with a count, search and
matching apps. App Lock reports the service connection separately from selections.

The internet editor distinguishes a draft from saved rules. Saving while off
keeps blocking off. Use Overview to activate after consent. When active, edits
apply on save. Stop before changing mode or removing the last blocked app.
The local VPN can replace another VPN. No real user rules are needed to test
the search, filters or selection review.

## Read the numbers

Overview, Activity and the app list share the same decimal byte formatter.
181.409 KB/s displays as 181 KB/s. A download of 1,527,000,000 bytes displays
as 1.5 GB. Speed tests use megabits per second, so an 8 Mbps transfer corresponds
to 1 MB/s. Values under 0.01 stay visibly positive. The sampler, time window
and underlying measurements are unchanged.

## Verification

On a 720 × 1560 Android 13 emulator, I opened setup, changed an unsaved
internet rule, returned to setup and continued without granting additional access.
I ran Home and Network, watched the stages change and opened the saved report.
Both scans identified open Wi-Fi. The report showed the missing screen lock,
confirmed storage encryption and left the unavailable developer setting unanswered.
I opened Security, Details and Tools, changed the permission category from camera
to microphone, visited Device protection, switched language and theme, and opened
Network Activity. No speed transfer, App Lock activation or VPN change was needed.

That walkthrough exposed a split signal value, repeated Wi-Fi warning, nested
connection facts, uneven result tiles and a moving list on first selection.
The revised report puts findings above the count grid at large font scales.
Network groups the signal on a separate line and opens connection facts directly
inside Scan details. Host-rendered Compose screens also cover App Lock, where
the installed app prevents screen capture, and nonzero traffic samples.

I verified the final APK against the installed emulator package by SHA-256.
I repeated the two scans, opened the one-step connection details, checked the
two-by-two summary in both languages and confirmed that selecting, filtering and
undoing two draft blocks kept the first selected row in place and blocking off.

The integrated debug build succeeded. The focused test reports contain 169
passing cases, including interaction, network unit formatting and health coverage
checks. App debug lint reported zero errors and six warnings covering an API-gated
accessibility attribute and five unused resources. Full release validation remains open.

The Galaxy was disconnected during these repairs. Samsung Wi-Fi, TalkBack,
real permission grants, App Lock enforcement, VPN traffic and stop behavior,
rotation and process recovery still need device checks. No detector evaluation,
security grade or usability study is claimed.
