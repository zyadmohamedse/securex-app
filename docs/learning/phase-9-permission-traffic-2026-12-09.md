# Phase 9 — Permission lists and small traffic readings

## Device permissions

The former **To review** list counted a visible app once if it had any tracked permission grant,
declared special capability or reported enabled special access. For example, Android's grant bit
for microphone access put a voice notes app in that list. The bit describes what Android has
granted. Deciding whether the grant is appropriate for the app requires context about its features.

**Enabled special access** counts visible apps for which Android reports active accessibility,
notification access or device administration. The list names the access reported for each app.
Camera, microphone, location, media and other tracked grants are available under **All** and
**Browse by permission**. A declaration alone stays in app details. The **Special access** Settings
shortcuts cover categories the inspector cannot reliably read, including overlays and installing
unknown apps. A filtered result of zero means Android supplied no positive observation for inspected
apps. See [ADR-0010](../adr/0010-scoped-application-inspection.md).

The saved Device assessment has its own aggregate grant and capability checks under ADR-0010.
The app-list repair uses the existing transient inspection results.

## Live traffic and recorded totals

The Overview used two decimal places in Mbps. A 400-byte receive delta over two seconds is
0.0016 Mbps, which rounded to `0.00 Mbps`. It now appears as `200 B/s`. Each direction scales
independently through decimal B/s, KB/s, MB/s and GB/s. Activity keeps the same sampler running
and shows the exact byte delta alongside each average rate. Zero is a measured zero-byte
delta. A missing sample, reset or change of counter source requires a new comparable pair.

The Activity period and app details use Android's Usage Access summaries. Their adaptive labels
keep every reported byte, so `1.001 KB` represents 1,001 bytes. Android can aggregate or delay
updates, especially in short windows. The live card works independently of that grant. The sampler
observes Android's byte counters while the relevant Network panels are visible. See
[ADR-0019](../adr/0019-local-network-traffic-totals.md) and the
[Android TrafficStats reference](https://developer.android.com/reference/android/net/TrafficStats).

## Verification

Host regressions cover microphone/media grants, declaration-only overlay access, reported enabled
notification access, search, small byte deltas, exact unit formatting, and the Overview-to-Activity
readouts with Usage Access unavailable. Existing sample checks cover resets and interface changes.

The debug APK built successfully. All 100 domain tests and 10 focused Permissions and Network
tests passed. Debug lint completed for both affected feature modules. Network lint needed an
isolated run with a smaller Gradle heap after the combined run exhausted native memory.
The new supporting text meets 4.5:1 against the Network tile background blend and the Device
canvas in light and dark. The repository-wide verification run stopped after the debug build
because the drive ran out of space.

Physical acceptance is pending. On a phone, compare the Permissions filter with Android Settings for
one ordinary grant and one reported enabled service, then refresh after changing the setting. Check
live upload/download while idle and during small transfers on Wi-Fi and mobile data, and switch
networks during sampling. Compare the live readings with periodic app totals once Android has
recorded them. Check Arabic and English, light and dark, large text, narrow and landscape layouts,
TalkBack, background/resume, rotation and process recreation.
