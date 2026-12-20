# Stage 4B scan output review · 19 December 2026

[Two-phone verification](2026-12-19-stage-4b-phones.md) · [How a reading becomes an action](../engineering/phase-9-graduation-stage-4b.md)

## Installed build · 19 December

The Samsung SM-A155F received an in-place update. The expected signing certificate and installed APK digest matched the local build. The [Cycle 19 package](../engineering/phase-url-e8-integration.md) matched all five asset digests.

A fresh Home scan advanced the saved timestamp. All 14 checks returned observations. Five supported decisions and eight were informational. Android identified personal Wi-Fi (PSK) without confirming its strength. All results showed the Partial category and PSK before expansion. Tapping the row revealed the guidance. Back returned to Home. No additional external measurements ran.

| Verification | Result |
| --- | --- |
| APK SHA-256 | `35d3aa97afbc215139e835d95f2b10badb3255afff178409b21d394d0f6b042c` |
| Host tests focused on scans and result handling | 291 passed across 56 suites, zero skips |
| Debug lint for data, security results and app | 0 errors and 9 warnings |

## Scan reliability

The Samsung’s saved scan on the previous build had 14 distinct readings. Five supported decisions, eight were informational and Wi-Fi returned personal authentication (PSK). The check for the precise protection level stayed open. None of the 14 observations was missing, a read error or a disconnected result. The Android version, patch age and three aggregate app counts had values. Verification used the committed snapshot in memory and retained no device database.

The new build shows the known Wi-Fi type before expansion and separates a partial reading from a missing one. Android’s PSK and EAP categories alone cannot establish the negotiated version or cipher. Treating either one as a strength verdict would give false reassurance. Scan coverage and risk thresholds are unchanged.

The focused test reports cover 212 tests in 38 suites across nine modules, including up-to-date tasks. All passed with zero skips. Coverage includes late network data, route changes, independent link facts, device read failures, unreadable app records, cancellation, result categories and presentation of the separate content checks. The debug build, targeted Kotlin style, Git whitespace and 67 paired result strings passed verification. Tests of the content screens do not measure detector accuracy.

An additional 79 tests in 18 distinct suites covered cancellation, stale results, limited reads, APK fingerprints, publisher checks, network sessions, permission to run external checks and scanner state. The combined report records 291 passing host tests in 56 suites and no skips. Debug lint completed with zero errors and nine warnings across data, security results and the app. The warnings concern locale delivery, a Kotlin extension, Compose naming and unused resources or attributes.

Earlier APK, QR, discovery and measurement observations below belong to the recorded builds. No external measurement was repeated.

## Network and result follow-up

The category and discovery build supersedes the Wi-Fi headline described in the first pass. The Samsung displayed personal Wi-Fi (PSK) with the separate version limitation, three categories on one row, and instructions for checking the router. The row and expanded report were checked in Arabic and English, light and dark. At large text the legend can use additional lines. The six decisions and eight informational readings are unchanged. Every missing reading has a suggested manual check or recovery path.

With the owner’s permission, Android's eight-second discovery session found no other advertised devices. It showed the phone separately and pointed to the router’s Connected devices list. This does not establish that the network has only one device. The search covers advertised web, printing and Cast services. A physical device may advertise multiple addresses. A positive discovery on a second known advertising device is still unverified.

The measurement build used the [approved debug exception](../adr/0020-requested-network-measurements.md) over Wi-Fi. One confirmed public lookup returned a globally routable literal and an approximate country. The local address list contained one IPv4 and two separately numbered IPv6 entries. The report omits the values and location. No MAC addresses were requested.

One consented speed run completed with 25.01 Mbps download, 3.60 Mbps upload and 350 ms median HTTPS response time. The recorded value includes connection overhead and is specific to this endpoint and time. Only 5 MiB of generated payload was used. The measured screen had an unavailable network name. The follow-up replaces that field with the test host, covered by a Compose test without a second live transfer.

The earlier network test run covered Home, results and Network. A new test in the first measurement build failed on the host numeric IPv4 parser. A strict four-octet parser now rejects ambiguous, out-of-range and non-public inputs. The corrected run passed. The measurement lint run includes data and Settings. The earlier 69 tests below are a separate run with overlapping coverage.

The final signed debug build matched the installed bytes. The last run assembled the APK and passed all 45 selected Network tests. The C drive fell below the configured reserve during the subsequent lint tasks. The final lint rerun is incomplete. The preceding reports for the six affected modules together contained 15 warnings and zero errors. The targeted Kotlin style check and nine Arabic/English resource comparisons passed. On the final build the Samsung opened the one-row summary and both measurement tools were listed. Opening and cancelling the speed confirmation returned to the start state. The phone was left on Arabic light Home. The two live measurements were not repeated after the host label change.

## V1 decision

Keep the current scope for a phone security check. Six checks can drive decisions. Eight more provide context. Expanding Home to run every tool would require separate inputs, choices and consent. The report cannot certify a device, an app or a network as safe.

| Area | What the user learns | Next action |
| --- | --- | --- |
| Screen lock | Whether Android reported a secure lock | Set a lock when absent, then recheck |
| USB debugging and developer options | Two independent, optional reviews | Keep them when needed or turn them off and recheck |
| Wi-Fi security | Open or WEP can require action. Personal or enterprise alone leaves strength unanswered | Check the security mode with the owner or router settings. Use another trusted connection when appropriate |
| Network sign-in and validated connectivity | Separate indications of a sign-in requirement and Android connectivity validation | Follow the connection help. Neither reading establishes trust |
| Eight informational readings | Android version, patch age, VPN, Private DNS, proxy, permission grants, special capabilities and installer source | Review settings or inspect visible apps. A declaration cannot establish an actual grant |
| Separate tools | Link, SMS, QR and APK need user-provided content. Active network tools require deliberate selection | Choose the relevant tool. Content verdicts do not change device health |

## What the handset showed

Samsung SM-A155F, Android 14, portrait, default text size. Signatures and installed bytes matched the workspace at both verification points. The installed packages had changed since the earlier report. Earlier instrumentation results belong to their recorded builds.

- Before the presentation update, a generic incomplete message and retry appeared above an unexplained Wi-Fi result. USB and developer options displaced the relevant row. Device detail and the USB recheck correctly showed an unchanged observation. Basic Network identified the same limit but used inconsistent wording.
- The live rear camera decoded the supplied test QR. The displayed destination and exact decoded string matched the independently decoded sample including its encoded slash, query and fragment. The result remained closed and unchecked. No preview image was captured and no link was submitted.
- Android’s picker returned a temporary copy of the signed SecureX instrumentation APK. The analyzer reported no known match, warned about catalog limits, kept the publisher unverified without a reference and explained the absence of the specific declarations checked. The copy was verified and removed. No sample was installed by the analyzer. This exercises a negative match only.
- After the first update, a fresh phone check returned three decisions without findings, two optional reviews and one unanswered Wi-Fi check. No priority finding. Both All results and the Wi-Fi row opened the report. Expanding the row revealed the recorded type and what to look for. A fresh basic Network scan agreed. No active probes were enabled.
- Home and expanded Wi-Fi were checked on the updated handset in Arabic and English, light and dark. Text wrapped and the two actions stayed distinct at the tested size. Restored Arabic light on Home. No phone protection setting changed.

## Evidence boundaries

The gallery identifies native examples separately from Samsung captures. Examples include urgent findings, permission details with fictional apps, unsupported QR, link and message verdicts. The phone was not weakened to create a warning. The trigger for the new Home treatment is specific to a single unanswered decision with a personal or enterprise reading. Missing evidence, previous priority findings and connection help keep their separate handling.

The build and health tests and content and permission tests passed, covering 69 host tests in 12 suites with zero skips. Targeted ktlint and paired resource checks passed. Android lint completed for Home, security results, Network and the app with zero errors and 12 warnings covering plurals, naming, a superclass call, API constants and unused resources or attributes.

Remaining evidence includes TalkBack, large text and landscape on the handset, live camera denial and non-link recovery, a connection change during a scan and measured user comprehension. APK malware matches and high-risk link examples are presentation checks. No live malicious input, model accuracy evaluation, full regression suite or release build was part of this review.
