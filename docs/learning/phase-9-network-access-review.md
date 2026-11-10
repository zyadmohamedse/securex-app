# Phase 9 · Network access and quarantine review

## What changed

- `feature:onboarding/SetupScreen.kt` replaces the decorative microphone and location icons with the actual QR camera action and explanations for firewall and App Lock setup. The step is skippable. The rest of the app remains accessible after declining.
- `OnboardingNavigation.kt` asks Android for the camera grant only after the user taps the row. It reads the OS state again on resume and after the prompt. The QR screen still offers permission retry, app settings and manual link entry. SecureX stores no separate copy of the grant.
- The optional router test now says **Allow for this session** in Arabic and English. ADR-0014 binds authorization to the current network and session. Process recreation, reboot, or changing networks can require fresh authorization. The basic scan does not need this prompt. An APK update may recreate the process, but this behavior also occurs without an update. If the prompt appears in the basic scan, or repeats on the same network within a live scan session, record the exact prompt and reproduction steps.

## VPN and app blocking

The two firewall modes apply to eligible apps shown by SecureX across Wi-Fi and mobile data. They do not depend on app category. Android supports one active VPN per Android user/profile. Approving SecureX as the VPN revokes the previous app's VPN authorization. Once SecureX is running, apps outside the blocking rules use their normal route. If another VPN takes over, SecureX's rules cease to be enforced. Android's always-on and lockdown configuration can restrict switching. SecureX checks its VPN authorization when restoring after boot and does not ask for consent or displace another VPN during boot. Keep the VPN consent in the firewall activation flow so onboarding cannot take over an existing VPN. [Android VPN service reference](https://developer.android.com/reference/android/net/VpnService)

## Quarantine design proposal

The current firewall drops packets from selected routes. Its counter measures those drops. A future monitor needs a forwarding-capable VPN so it can pass ordinary traffic and enforce a decision on individual flows. It sees only traffic Android routes through it. On supported Android versions the active VPN can attempt TCP/UDP flow-to-UID attribution. Attribution may be unavailable or ambiguous, and encrypted payloads remain encrypted. A monitor cannot promise to detect all malicious activity, read every upload, or infer compromise from a port or byte count. [Android connection owner API](https://developer.android.com/reference/android/net/ConnectivityManager#getConnectionOwnerUid(int,%20java.net.InetSocketAddress,%20java.net.InetSocketAddress))

Proposed first version after a reviewed ADR:

1. Ship a bounded, local **Quarantine** queue. Show which app or destination was blocked, the verified rule that fired, and the time. Only auto-block on an explicit user rule or a validated high-confidence indicator. Lower-confidence anomalies can prompt review without blocking.
2. Give each entry **Keep blocked** and **Allow once**. Scope an allow to that rule and app/destination for a short period. Treat it as permission for a new connection and never replay discarded packets. A permanent exception needs a separate explicit action. Releasing quarantine must preserve independent firewall blocks.
3. Notify only after the VPN confirms enforcement. Rate-limit and group repeated events. Put private details inside the app. A notification opens the corresponding review item. The queue also works when Android notification permission is denied.
4. Before shipping, define expiration, restart and VPN-revocation semantics, local retention, deletion, redaction, and conflict handling. Test IPv4/IPv6, TCP/UDP, DNS, failed attribution, repeated alerts, rule conflicts, reconnects, and false positives on a device. Review Google Play's VPN declaration and disclosure with the actual data flow. [Google Play VpnService policy](https://support.google.com/googleplay/android-developer/answer/12564964)

## Private DNS

Android's public API for setting the global Private DNS provider hostname is restricted to device owners. A consumer SecureX install can prepare a hostname and guide the user to Android Settings, where the user applies it. An in-app encrypted DNS resolver would be a different feature, scoped to traffic handled by a forwarding SecureX VPN and sharing its VPN slot. It would require a decision about resolver trust, DNS fallback and failure behavior, and scoped verification. A DNS field on the current discard tunnel would not deliver that feature. [Android DevicePolicyManager](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setGlobalPrivateDnsModeSpecifiedHost(android.content.ComponentName,%20java.lang.String))

## Validation scope

Debug APK assembly and app debug lint completed. All 10 onboarding tests passed, including the new optional camera action and granted-state test. The first combined run exhausted native JVM memory in the test worker. An isolated retry with reduced JIT overhead passed. Physical Android verification remains necessary for grant, deny, app restart, reboot, VPN takeover and lockdown, optional router reauthorization, and first-run appearance in Arabic and English, light and dark, narrow and landscape, large text and TalkBack.
