# Stage 4B phone checks · 19 December 2026

SecureX 0.2.0 debug, version code 1, Android 14 / API 34 on both handsets. Installed files matched the verified application and test APK hashes. The two Samsungs have the same physical pixel dimensions (1080 × 2340), 450 dpi and default font scale. These runs do not cover different Android versions or manufacturers.

## Second phone · Samsung SM-A155F

Replaced the existing debug packages in place. No uninstall, data clear, grant changes or system settings edits. The previous saved assessment was visible after updating. Android reported 2,959 ms for the first cold launch. The app had left the foreground by the next observation. The cause was not established. Subsequent cold launches at 2,348 and 2,091 ms reached Home. These samples are not a benchmark. Phone storage was about 99% used with roughly 1.7 GiB available.

**Nine instrumented tests passed with no skips.** Eight standard checks exercise startup, manifest permissions, isolated storage, migration, synthetic pattern rejection, repeated synthetic shares, APK reference selection, tab navigation and Settings recreation. The additional camera test entered QR twice with the existing grant. The request UI remained absent and manual input was available. This test does not prove live decoding or camera image quality.

| Walkthrough | Observed on SM-A155F |
| --- | --- |
| Home and recheck | Explicit refresh, separate USB and developer reviews, unchanged USB before and after. Recheck from Home opened All results. Repeating from All results reused the report. One Back reached Home. |
| Network evidence | Wi-Fi strength remained unanswered. Expanding the row explained the personal network type. Validated internet and no sign-in remained separate. |
| Review app access | Expanded groups. A sampled count matched the selected permission group. An app detail offered guidance and refresh. Manual steps expanded. Back restored the group and expanded report. The special access shortcut selected the enabled filter. |
| Manual review | Software updates, display and date/time all launched Android Settings. Back returned directly to the expanded report each time. On API 34, updates intentionally opens general Settings with search instructions. No system option was changed. |
| Process loss | Backgrounded SecureX from Home and stopped only its inactive process. Confirmed a new process on launch. The saved report survived, session-specific access rows were absent, and Review by app required an explicit inspection. After inspecting, the session section returned. |
| Language and theme | Checked Home, All results and Back with Arabic light, Arabic dark, English dark and English light. Verified the controls selected each combination. Restored Arabic light and left the app on Home. This was a functional navigation check, not pixel or TalkBack validation. |

## First phone · Samsung SM-A165F

Separate run notes and eight passing methods. Arabic welcome and onboarding, a check with no reported default connection, unchanged USB recheck, permission details and return paths were observed before switching phones. The three Android handoffs and camera test above apply only to the second phone.

## Subsequent scan review

The [follow-up on the second Samsung](2026-12-19-scan-output-review.md) verified live QR link decoding, APK analysis and revised Wi-Fi guidance on separately identified builds. The gaps below describe the original two runs.

## Outstanding evidence at the end of the original runs

Live QR decoding and denial recovery, TalkBack, rotated and large-text handset layouts, failed OEM settings handoffs, a live network transition during a scan, real VPN and App Lock enforcement, actual APK analysis and participant comprehension remain unverified in these runs. No model quality or release readiness conclusions. No phone serials, app lists, private screenshots or raw input were retained in these notes.
