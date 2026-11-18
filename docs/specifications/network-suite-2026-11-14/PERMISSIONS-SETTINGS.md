# Permission and Settings journey — implementation contract

Status: specification, not an implementation claim. Verified 2026-11-14.
Part of the Network suite plan; read SPEC.md and the decision register before changing capabilities.
Owner amendments in this document override the old mockups where those show an unrelated settings gear or imply automatic DNS configuration.

## 1. Existing code to extend

| Responsibility | Current entry point | Reuse instruction |
|---|---|---|
| First-run navigation and camera grant | `feature/onboarding/.../navigation/OnboardingNavigation.kt` | Preserve Activity Result launchers and ON_RESUME recheck; generalize the access step without coupling features. |
| First-run access explanation | `feature/onboarding/.../SetupScreen.kt` | Already shows camera plus firewall/App Lock explanations. Add Network capability rows with real states, not a second onboarding graph. |
| Onboarding completion | `OnboardingViewModel.completeOnboarding` | Preserve successful-save-before-navigation and failure/retry. |
| VPN authorization | `feature/wifianalyzer/.../NetworkRoute.kt` | Keep `VpnService.prepare` and Activity Result in an Android boundary; refresh readiness before each activation. |
| Network consent UI | `NetworkConsentDialog.kt` and `NetworkPostureViewModel.kt` | Separate Android grant, external endpoint disclosure and owned-network authorization. Do not overload one Boolean. |
| Settings dispatch | `app/.../navigation/HealthSettingsNavigator.kt` | Replace Boolean-only success where needed with a typed route outcome; retain callbacks wired by the app host. |
| App-specific settings | `app/.../navigation/InspectorSettingsNavigator.kt` | Reuse validated package URI construction. No app-list permissions landing page for one app. |
| Passive Wi-Fi and DNS facts | `core/data/.../health/AndroidNetworkPostureProvider.kt` | Preserve independent facts and denied/unavailable distinction. A denied Wi-Fi field must not erase unrelated results. |

Paths with ellipses refer to the package directories enumerated in SPEC.md.
Existing baseline is minSdk 26, compileSdk 37, targetSdk 36, from `SecureXBuildConfig.kt`.
Compilation against API37 does NOT mean API37 target permission rules already apply.

## 2. Four different kinds of permission/state

1. **OS capability grant:** Android owns the truth. Query current grants, enabled services and VPN preparation. Never persist a `granted=true` replacement.
2. **User's selected capability:** an explicit preference to use blocking/monitoring. Storage has loading/error/retry and versioning. A preference cannot grant OS access.
3. **Privacy disclosure consent:** versioned acceptance of a stated external destination/data scope. Changes of provider or data require renewed disclosure. Follow the accepted consent ADR; do not silently make session-only consent durable.
4. **Owned-network authorization:** permission to probe the current local network. Bound to the current transient network session; invalid after a network change or process loss under current ADR. A checkbox during onboarding does not authorize scanning every later public Wi-Fi.

A repeat OS prompt despite a current grant is a defect. A repeat router authorization after process death is currently intentional ADR-0014 behavior. Do not “fix” it by silently persisting SSID/BSSID or authorizing unrelated networks. Explain this distinction in developer documentation; present the user only the relevant short request.

## 3. First-run experience

The access step becomes a short optional checklist, with each row naming a benefit:

- **Camera for QR scanning** — existing optional grant.
- **App internet control** — explain local VPN and one-active-VPN effect. User may prepare access deliberately; preparation alone MUST NOT start blocking or replace an existing VPN during a generic Continue action.
- **Network activity** — explain observable connection metadata and notification. The monitoring choice remains off until the user activates it; no connection history is silently collected during setup.
- **Wi-Fi details / local devices** — show only permissions actually necessary on this device, SDK target and selected implementation. Avoid requesting location solely to make a decorative SSID visible.
- **Service notifications** — if implemented and API33+, explain access to status/Stop. This is not permission for promotional notifications.

Rows show semantic status: ready, optional/not enabled, permission needed, unavailable, restricted. Each requested access is individually initiated by the user. Include Skip/Continue; denying one capability must not disable the rest of SecureX or cause a repeated onboarding loop.

Do not queue every Android dialog after one Continue tap. Preserve context across a system dialog and orientation. Opening the access step must not activate a VPN, send test traffic, upload data, discover devices, or request an unrelated permission.

On upgrade, do not reset `UserPreferences.onboardingCompleted` or its existing DataStore key `onboarding_completed`. Expose the same access summary in the Network activation flow or a deliberate app Settings “Feature access” destination. A new capability starts unconfigured; it does not inherit consent from an old camera or firewall grant.

## 4. Just-in-time activation state machine

Use a presentation coordinator fed by a platform capability adapter, not business logic in composables:

`Idle -> ReadinessLoading -> Ready | RationaleRequired | SystemPromptRequired | SettingsRequired | Unavailable | ReadFailed`

After the user accepts a rationale:
`SystemPromptInFlight -> Recheck -> Ready | Declined | SettingsRequired | ReadFailed`

The original requested operation resumes at most once and only if its token, screen ownership, selected network and inputs are still valid. Back/dismiss/rotation cannot accidentally start it twice. A returned Activity Result is not proof of permission; reread the OS.

- Ask on a user action, never on recomposition or passive ON_RESUME.
- Use request launchers once per in-flight attempt; ignore rapid duplicate taps.
- `shouldShowRequestPermissionRationale=false` alone does not mean permanent denial: it also occurs before the first request. Track the nonsensitive “asked before” state, then offer Settings when Android cannot show the dialog.
- Capability reads need loading/error states. Do not convert SecurityException to “user declined”; report restricted/unavailable separately.
- Recheck on foreground return and before every security operation; account for auto-revocation, one-time grants, reinstall, another VPN, profile restriction and system upgrade.
- Cancelled coroutine work propagates CancellationException. Closing the screen cancels foreground-only tasks and listeners, not an intentionally active foreground firewall service.
- Only nonsensitive request/action codes may survive process restoration. Do not restore a stale network handle or launch a pending network probe automatically after process death.

## 5. Permission matrix

| Feature | Normal permission / prerequisite | Runtime or special access | Request moment / limitations |
|---|---|---|---|
| Passive connection/portal facts | Existing ACCESS_NETWORK_STATE | None for those facts | No permission popup just to start basic scan. |
| Reported Wi-Fi encryption | NetworkCapabilities/WifiInfo when exposed | API/field-specific; do not blanket-request location | API31+ currentSecurityType is limited to what is reported. Unsupported/redacted states stay distinct. |
| Wi-Fi name/frequency | Optional current-network information | Location-sensitive fields may require fine location and system location enabled; Nearby Wi-Fi is not a universal substitute | Capability spike must prove exact API needed before manifest change. Provide useful interface without name. No background location. |
| Local device discovery | Existing INTERNET; explicit local-network authorization | Target<=36: do not add ACCESS_LOCAL_NETWORK. Target>=37: adopt documented ACCESS_LOCAL_NETWORK workflow in a separately reviewed target migration | At Discover/Enable, scoped to selected network. If restricted, no probe attempts. Never request Bluetooth permission just to pre-grant its permission group. |
| Local firewall / monitoring | Existing service and foreground service declarations | VpnService.prepare consent, checked every time | User activation only. Another VPN can revoke preparation. No second VPN service. |
| Visible service notification | Existing notification channel; declare POST_NOTIFICATIONS if introducing runtime request | API33+ POST_NOTIFICATIONS | Explain and ask on explicit opt-in. Denial does not itself prevent an FGS; still meet FGS notification requirements and show actual status. |
| DNS / HTTPS diagnostics | INTERNET, applicable network scope | No invented “DNS permission”; separate destination disclosure | Before external tests, according to accepted consent lifetime. |
| Speed test / IP lookup | INTERNET, selected provider and privacy disclosure | No location grant for approximate IP geolocation | Explicit Start; data budget for speed. No request merely by visiting Tools. |
| Private DNS guide | Clipboard on explicit Copy; supported Settings intent | No WRITE_SECURE_SETTINGS, root, device owner or Accessibility automation | Do not write Android DNS configuration. User selects hostname mode and saves in Settings. |
| Per-app identity | Existing bounded launcher visibility and fixed helper queries | Do not add QUERY_ALL_PACKAGES or Usage Access as an expedient | Missing UID/package mapping is “unattributed,” not an arbitrary app. |

Current notification declaration must be checked in the merged manifest, not assumed present. Preserve the foreground-service type and Android VPN eligibility checks from existing ADR-0015. Do not request exact alarms or battery exemption as a workaround for service implementation defects.

On Android 13+, denied notification permission can keep the foreground-service notice out of the notification drawer while Android still exposes it through Task Manager. Do not promise a drawer Stop action is always visible; provide an accessible in-app Stop control and show actual active service state even when notification access is denied.

## 6. Exact Settings targets and honest fallback

Implement a central `SettingsAction` / `SettingsLaunchResult` contract so screens do not construct arbitrary intents. Proposed results:
`OpenedExact`, `OpenedCategory(remainingStepsCode)`, `NotAvailable`, `Restricted`.
“Opened” means navigation succeeded, never that a setting was changed.

| User task | First supported target | Fallback / remaining action |
|---|---|---|
| SecureX runtime permissions | ACTION_APPLICATION_DETAILS_SETTINGS with `package:<context.packageName>` | User taps Permissions. Ordinary apps do not have a portable documented direct intent to one app's full runtime permission editor. Never open the all-app list as the first route. |
| Selected app settings | Same action with validated selected package URI | Error if no handler; keep selected app and clear instructions. |
| SecureX notifications | ACTION_APP_NOTIFICATION_SETTINGS + EXTRA_APP_PACKAGE | App details -> Notifications. |
| A specific service channel | ACTION_CHANNEL_NOTIFICATION_SETTINGS + EXTRA_APP_PACKAGE + EXTRA_CHANNEL_ID | App notification page. |
| Change/disconnect Wi-Fi | ACTION_WIFI_SETTINGS | ACTION_WIRELESS_SETTINGS; show precise remaining step. Internet panel only when a quick transport toggle is the actual task. |
| Network sign-in | Wi-Fi settings; Android's own sign-in notification is another user path | Do not fabricate captive portal binder extras or browser-hop to arbitrary HTTP pages. |
| Manage another VPN | ACTION_VPN_SETTINGS | ACTION_WIRELESS_SETTINGS with clear remaining path. Never turn off another VPN programmatically. |
| Private DNS | No portable public Settings action directly targets its hostname field in the installed API37 SDK | ACTION_WIRELESS_SETTINGS -> user opens Private DNS. Last fallback ACTION_SETTINGS plus explicit route text. An OEM-specific direct route is permitted only after separate documented compatibility validation, never as the universal path. |
| System date for a certificate-time issue | ACTION_DATE_SETTINGS when appropriate | ACTION_SETTINGS + date instructions, not a claim that time was the cause. |
| Optional Wi-Fi field needs system location enabled | ACTION_LOCATION_SOURCE_SETTINGS only if this prerequisite is proved | Explain why, allow skip; this is separate from app permission. |

Important verification: `Settings.ACTION_PRIVATE_DNS_SETTINGS` is not in the public API reference or the locally inspected API37 `android.jar`. Do not invent a string constant, use hidden fragments or rely on undocumented Settings activities. Similarly, `ConnectivityManager.startCaptivePortalApp` is not in the public SDK and the AOSP implementation is privilege-protected. `ACTION_CAPTIVE_PORTAL_SIGN_IN` describes a system-delivered portal flow; its existence is not authorization for a third-party app to fabricate it.

Intent handling:
- Construct fixed documented actions; validate any package/URI inputs.
- Catch ActivityNotFoundException and SecurityException with typed outcome. Do not catch all failures as success.
- If using resolveActivity preflight, consider Android package visibility; attempting a documented implicit activity with exception handling can avoid false negatives caused by queries.
- Use Activity context for route launches; add FLAG_ACTIVITY_NEW_TASK only when an application context actually needs it.
- OEM fallbacks have dedicated analytics-free test fixtures; never log package inventories, network identifiers or exception payloads.
- Do not silently land on a broad page while still labeling the button “Open the exact DNS field.” Adapt button copy to actual available route.

## 7. Private DNS journey

1. User picks a vetted provider preset. Google example hostname: `dns.google`; provider list and claims must have primary-source verification.
2. Show a selectable, isolated-LTR hostname and an explicit Copy button. Copy feedback is transient. Never read the clipboard automatically.
3. Before leaving, show at most one short remaining instruction appropriate to the route: “Open Private DNS, choose provider hostname, paste, then Save.”
4. Open the deepest verified route, retaining the guide scroll/step when returning.
5. On return, re-read only observable current-network DNS facts. Do not mark “configured correctly” because Settings opened or because the user tapped Done.
6. If Android reports Private DNS active, label that exact scope. Do not infer every app uses it, claim provider trust from a name, or report the user's public IP hidden.
7. If saving the provider breaks name resolution, show a simple recovery guide to Automatic with the same Settings route. Never silently reset the user's configuration.

No cloud server, local DNS proxy, DNS interception or certificate installation is required by this guide. Those are separate architectures, not implementation shortcuts.

## 8. Required regression tests

Unit/state-machine:
- Granted access: activation proceeds without a new prompt.
- First denial, repeat denial, policy restriction, auto-revocation and one-time grant expiry.
- Rationale false before first request is not permanent denial.
- Concurrent taps: exactly one launcher and one operation.
- ON_RESUME refresh never launches a prompt.
- Existing onboarding completion is retained on upgrade.
- External provider consent cannot authorize router discovery; router consent cannot transfer to new network.
- New process discards session-only network authorization without corrupting persistent firewall rules.
- Permission rejection preserves other features and default off state.
- Failed readiness read never starts an operation.
- Cancellation closes workers and cannot be reported as a successful scan.

Intent tests:
- Assert package URI on app-details launch, extras on notification/channel routes.
- First choice/fallback order, missing handler, SecurityException, no hidden intents.
- DNS route returns category result and correct remaining steps.
- No automatic setting-success result on activity return.
- No browser launch to a router-supplied or captive-portal-supplied URL.
- Clipboard contains only explicit selected hostname on Copy.

Compose/device:
- Labeled checkbox/switch with role/state, 48dp targets, disabled and loading semantics.
- Arabic/English, RTL back icons, Latin digits, TalkBack focus retained after dialogs.
- API26/28, API31, API33 and target36 on API37; target37 permission behavior only after deliberate target migration.
- Physical Pixel and Samsung/OEM sample for Settings routes. Record actual destination and remaining steps; do not claim OEM coverage from JVM intent assertions.
- VPN grant revoked by a different VPN, force stop/reboot, notification denial and resume.
- Android grant survival across an ordinary same-signature update vs clear-data/uninstall.

## 9. Sources and verification

Checked 2026-11-14:
- [Android runtime permission workflow](https://developer.android.com/training/permissions/requesting)
- [Local network permission and target-specific enforcement](https://developer.android.com/privacy-and-security/local-network-permission)
- [Wi-Fi permission distinctions](https://developer.android.com/develop/connectivity/wifi/wifi-permissions)
- [WifiInfo location-sensitive fields](https://developer.android.com/reference/android/net/wifi/WifiInfo)
- [Settings public intent reference](https://developer.android.com/reference/android/provider/Settings)
- [Notification permission and foreground services](https://developer.android.com/develop/ui/compose/notifications/notification-permission)
- [Android VPN lifecycle](https://developer.android.com/develop/connectivity/vpn)
- [AOSP privileged captive-portal launch](https://android.googlesource.com/platform/frameworks/base/+/3ee9b7f2515daa6ad234dc8303b89808c0d5aed6/packages/Connectivity/framework/src/android/net/ConnectivityManager.java)

Local verification: JDK javap against `E:/Android/Sdk/platforms/android-37.0/android.jar` confirmed supported Settings constants, absence of PRIVATE_DNS_SETTINGS and public startCaptivePortalApp, and the public prepare/protect/getConnectionOwnerUid APIs. No permission request, Settings launch or device operation was performed during specification research.

