# ADR-0002: Android version support (minSdk / targetSdk / compileSdk)

- **Status:** Accepted, **provisional** for minSdk, 2026-10-02
- **Decides:** ROADMAP decision D5; Phase 0 D-18 (deferred minSdk).

## Decision
| Setting | Value | Why |
|---|---|---|
| `minSdk` | **26** (Android 8.0) | Covers nearly all active devices; native `java.time`; vector-only adaptive launcher icon; the security APIs SecureX needs (`KeyguardManager.isDeviceSecure`, security patch level) exist since API 23. |
| `targetSdk` | **36** (Android 16) | Google Play requires API 36 for new apps and updates from 31 Aug 2026 (Phase 0.5 release gates). |
| `compileSdk` | **37** | The newest SDK installed. Compiling against a newer SDK is safe and does not change runtime behavior. |

All three values live in `build-logic/.../SecureXBuildConfig.kt`, one line each.

## Revisit when
- **Phase 6 (Wi-Fi) and Phase 7 (app trust):** if the API matrix shows a check needs a newer API, the check degrades by Android version (`CapabilityAvailability.UNSUPPORTED`). The minimum is not raised.
- **Before Play release:** check that target SDK requirements have not moved.

## Consequences
Devices running Android 7.1 or older cannot install SecureX.
