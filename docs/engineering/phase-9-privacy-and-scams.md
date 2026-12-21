# Phase 9 · Network privacy and scam warnings

## How to demonstrate the checks

Run a basic Network scan. Read the Wi-Fi observation and the separate DNS guidance.
Android can identify the authentication family PSK without exposing the exact cipher.
On open or WEP Wi-Fi with inactive Private DNS, change networks first. Encrypted
system DNS can help prevent exposure of names looked up by the phone. It cannot
secure the Wi-Fi link. A VPN may handle lookups separately. A configured proxy is
a reason to check with the network owner if unexpected.

The optional HTTPS test keeps its existing disclosure. Only an authenticated 204
from the fixed test endpoint confirms that one request. A redirect is never followed.
An unexpected reply cannot prove an attack. Do not enable an optional check just
to demonstrate an outcome.

Open the message checker and try these fictional examples one at a time.

| Message | Expected observation |
| --- | --- |
| Urgent. Install AnyDesk | Remote access request comes before urgency |
| حول فلوسك لحساب آمن | Request to move money |
| ابعتلي الكود اللي وصلك | Verification-code request |
| Never share your verification code. | No request detected, result remains uncertain |

The local rules match bounded phrases, including some direct warnings and Egyptian
expressions. An attacker can use other wording, and legitimate support can match.
No success rate is implied. Use an independent official channel to verify. Only
the rule-search copy ignores selected invisible separators. Original text and
links are preserved. The changes add no inbox access, upload or message history.

## Validation · 21 December 2026

The initial Galaxy A16 walkthrough exposed a saved offline reading alongside a new
live Wi-Fi signal, and a second warning hidden in Details. A scan now retries a
missing default once before reading the link, suppresses live signal on an offline
report, and the message view shows up to two specific reasons before generic advice.

The updated debug APK was installed on the authorized Galaxy A15 and verified by
checksum. In Arabic dark mode the basic Network scan showed the authentication
family and separate DNS guidance. The guide opened without applying changes.
A fictional remote support and code request showed both reasons on the first page.
The Arabic transfer example showed the bank verification advice. The direct English
warning stayed uncertain. The test input was cleared and the app returned to Home.

The build and 236 targeted tests passed. App lint reported zero errors and six
existing warnings. Redirect handling was tested with response codes. Online and
gateway checks stayed off during the walkthrough. No live interception, VPN,
managed proxy, TalkBack or detection accuracy evaluation was performed. Final
A16 retest, rotation and process death remain open.
