# Phase 9 Device tab

Network leads with a scan card and a scoped result. Device previously started with
collapsed tools and placed the update action below them. The Device landing now
opens with a shared SecureX card containing the saved device-protection status,
assessment time, expandable coverage and the explicit refresh control. The
status uses the existing neutral, information, review and positive tones.
App access and App Lock are near the top, followed by special access, visible
apps and system facts.

The card reports the device-protection domain. App-permission and special-access
observations remain in their existing Device panels. The button runs the
existing explicit health refresh, which reads device settings, visible apps and
default-network posture and writes a limited local summary. The scope caption
explains this before the tap. Opening the tab reads the saved state. Progress is
driven by the existing provider stages, and an initial read failure shows a
retry action instead of an empty assessment state. This reuses the Phase 9
health policy, storage and navigation boundaries.

## Remaining before release

1. Give app-permission and special-access findings a direct entry point from
   the Device summary. Keep Android Settings handoffs contextual and verify that
   a new explicit assessment is required to confirm a changed setting.
2. Surface App Lock readiness at its entry point using real service state.
   Verify setup, denial/revocation, biometric cancellation, PIN fallback,
   recovery, rotation, process death and relock across supported OEMs.
3. Validate the installed screen in Arabic and English, light and dark, with
   large fonts, narrow and landscape layouts, and TalkBack. Check granted,
   denied, filtered and unavailable observations and external Settings return.
4. Close the current-build signed delivery and Play Accessibility declaration
   gates in the [Phase 9 release ledger](../release/phase-9-gates.md).

An optional manual device-hardening checklist could guide users to Android
updates and settings. Keep manual guidance separate from observed checks and
avoid unsupported patch-age or device-safety claims.

## Verification

The debug app built, lint passed for Analyze and Security Score, and all 17
Security Score host tests passed. Two Compose tests cover explicit refresh,
the visible read scope and retry after a failed read. ADB reported zero
connected targets. The visual comparison used earlier captures and current
source. The updated layout and device acceptance matrix still need a native
visual run.

The unsigned release build remains unverified. The first R8 attempt hit a
Java native-memory failure. The 768 MB retry reached R8 and exhausted free
space on the workspace drive.
