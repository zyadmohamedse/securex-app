# Phase 9 follow-up: device evidence and UI inspection

Date: 12 October 2026. Read with [Phase 9](phase-9.md), the
[UI audit](../audits/2026-10-12-ui-ux-audit.md) and [release gates](../release/phase-9-gates.md).
This is repair/validation within Phase 9. Phase 10 and the major redesign have not started.

## What changed and why

The owner reported confusing camera permission UI, unclear history scope, a weak OFF-switch
appearance, abrupt language changes, long app lists and poorly structured results. These are
qualitative usability observations. Passing automated tests does not disprove them.

We made two bounded production improvements: a visible OFF-switch illustration and clearer URL
history scope. We added independent evidence tools to preserve the current UI before redesign.
We did not change risk policies, health coverage, storage consent or detector availability.

## Code tour

| File / area | Responsibility | Choice and lesson |
|---|---|---|
| `core/designsystem/.../component/SecureXSwitchIndicator.kt` | Draw the passive consent switch using existing theme tokens | A parent labeled toggleable row owns the single interaction and accessible state. Giving the decorative switch another click handler would create competing controls |
| `core/designsystem/.../ToneContrastTest.kt` | Check the colors the switch actually wires together | Test thumb/track and OFF outline/track in both palettes; testing unrelated palette constants would miss a component wiring mistake |
| `feature/settings/.../HistoryScreens.kt` | Use the shared illustration inside the existing labeled consent row | Presentation remains in the feature; consent and busy/error guards remain in the existing ViewModel/repository |
| `feature/settings/src/main/res/values*/strings.xml` | Explain the empty history | Only future opted-in URL analysis creates host summaries. Device, network, app and SMS checks do not populate this list; enabling it cannot recreate earlier results |
| `app/src/androidTest/.../ReleaseNavigationDeviceTest.kt` | Test the real app with the public Compose v2 custom rule | Keep the component-only ActivityScenario intent so it matches production intent sanitization. Select tab text plus Selected semantics rather than an ambiguous heading |
| `app/src/androidTest/.../StorageBoundaryDeviceTest.kt` | Exercise actual phone SQLite and DataStore | Use UUID-named isolated files, not the owner's databases. Verify OFF-by-default, bounded retention, host-only summaries, independent health deletion, and a real original-schema migration |
| `app/src/androidTest/assets/health-v1.json` | Supply the original exported Room schema | A migration test must start with the real old layout, not a newly created database mislabeled as old |
| `benchmark/.../CameraPermissionDeviceTest.kt` | Drive denial/recovery from an independent process | Revoking CAMERA can kill the target app. External instrumentation survives, then restores the original grant in `finally`. Granting through shell checks resume recovery, not the OEM toggle interaction |
| `app/src/debug/.../UiAuditActivity.kt` | Host synthetic screen states inside the existing navigation shell | Debug-only, nonexported, no Hilt/repositories/detectors. Use existing serialized destinations; no new module relationships or production route |
| `feature/*/src/debug/.../UiAuditFixtures.kt` | Bridge to each feature's internal stateless screen | App cannot call internal feature composables directly. A tiny debug bridge preserves feature boundaries without making production screen APIs public |
| `feature/urlscanner/.../QrScannerScreen.kt` | Allow its module's debug bridge to render permission/error UI | Visibility changes from private to internal only. The gallery never starts the live camera |
| `app/src/androidTest/.../UiAuditCaptureTest.kt` | Export overlapping viewports, dialog roots, expanded details and visible element bounds | Capture Compose content rather than the phone screen to exclude notifications and camera frames. Semantics are layout evidence, not spoken-feedback proof |
| `tools/build_ui_audit_gallery.py` | Build a local HTML viewer and catalogue from PNG/JSON pairs | No dependencies or remote assets. Embed JSON so the viewer works without a network fetch; render labels with textContent, not executable HTML |
| `build.gradle.kts` | Include new debug/test Kotlin and benchmark code in style checks | Keep the historical baseline disclosed; format touched files rather than exempting new code or growing the baseline |
| `app/build.gradle.kts` | Add Room/DataStore to androidTest dependencies | Tests can construct isolated storage adapters; these are test dependencies using existing catalog versions, not new production architecture edges |
| `app/build.gradle.kts` bundle language setting | Keep Arabic and English resources together in the delivered bundle | Offline language switching must not depend on a later Play language download. Disable language splits, preserving other packaging choices |

All audit fixture verdicts are explicitly synthetic presentation states. They are not a detector,
trained model, simulated production ML or evaluation dataset. The real detector remains unavailable.
The fixture engine/policy says `ui-fixture`; it must never be used to claim model effectiveness.
The supplemental verdict styles reuse generic fixture confidence/evidence/engine fields to inspect
enum-driven presentation. They are not policy-produced combinations; do not interpret their text
as production security findings or infer policy inconsistencies from those synthetic screenshots.

## Why the previous camera report stays visible

The owner clarified that SecureX showed its own “Allow camera” page, not Android's permission
dialog. The real granted-camera reentry test passed twice. The separate denial test passed after
test-harness launch/selector repairs: revoke, Android deny, recovery UI, OS settings, restored grant,
return/resume, permission page gone. Earlier failing harness attempts are retained locally.

This proves those specific journeys on this phone. It does not reproduce or explain the owner's
earlier symptom, so it remains an unreproduced report. No speculative permission workaround was
added to production. Camera preview/QR/rotation/background were owner-observed; real lighting,
other OEMs and additional language/theme combinations remain untested.

## Storage tests explained

The first device test creates a separate URL history database, health database and consent store.
Without opt-in, saving produces no row. After opt-in, 105 synthetic analyses retain only the latest
100 host summaries. Deleting health clears health and timeline without changing URL consent or
history. Disabling consent blocks new rows; explicit URL-history deletion empties that isolated
database and leaves consent off. Cleanup closes databases and cancels the DataStore scope first.

The second test creates an actual v1 SQLite file using the exported schema and identity hash,
inserts the original coded snapshot, then opens it with the production migration. The timestamp
and recorded policy survive, and no historical timeline events are invented. Both tests passed on
the phone. They do not prove signed-build updates, backup/transfer or interrupted OEM deletion.

Real process death is separate from Activity recreation. For synthetic URL and SMS shares, the
app was backgrounded, its own process killed by `am kill`, absence confirmed, then launched into a
different process. Raw markers were absent afterward. The failed initial SMS delivery attempt is
retained; a corrected single-argument share passed. No PIDs or raw owner content were retained.

## Reading the screenshot evidence

Normal configurations cover 49 screen/state fixtures in Arabic/light, Arabic/dark, English/light
and English/dark. Six stress configurations cover 17 critical fixtures: Arabic/dark and English/light
at 2x composition font scale, Arabic/light and English/dark in a 320dp container, and Arabic/dark
and English/light in actual Activity landscape. Three additional ON/result style fixtures are
captured separately across the same configurations. Use the matrix JSONs for actual completion.

Large text is a composition override, not an OEM global display-scale test. A narrow container is
not a second physical handset. Landscape uses the Activity's real orientation. All callbacks in
these fixtures are inert; functional navigation, storage and permissions need the separate tests.

Files stay under ignored `docs/testing/private/ui-audit/2026-10-12/final/`. The local `gallery.html`
supports configuration/screen/text filters. Open a capture to inspect its visible labels, roles,
selected/toggle/disabled states and pixel rectangles; clickable rectangles can be overlaid.
Scroll pages overlap; expanded sections and modal roots are separate captures. A filename is a
viewport/state, not a unique user journey. The catalogue counts pairs, not test cases.

Rebuild the viewer after pulling captures:

```powershell
python tools/build_ui_audit_gallery.py docs/testing/private/ui-audit/2026-10-12/final
```

Audit-capture instrumentation (after installing debug and androidTest APKs):

```powershell
adb shell am instrument -w -r -e class com.securex.UiAuditCaptureTest -e auditConfig en-light com.securex.app.test/androidx.test.runner.AndroidJUnitRunner
```

Each mode must return `OK (1 test)`; a missing file, capture bound failure or instrumentation error
is incomplete evidence. Never silently describe all screens as checked at every stress setting.

## What the audit means for the redesign

Read the audit's screen-family table before editing. The key design problems are hierarchy,
discoverability and information density. Permission data needs meaningful groups, summaries and
explicit settings actions without inventing a malicious-app ranking. Result pages need visible
verdict, destination, uncertainty and a safe next step; technical details can be expandable.

AppCompat locale changes recreate the Activity. A future continuity repair should preserve only
nonsensitive route/UI state and use considered transitions; storing raw input to make navigation
feel smoother would violate the privacy design. Large Arabic labels need layout adaptation, not
smaller forced text or removal of destination names.

No numerical usability rating or A/B winner is justified. Match synthetic tasks and predefined
comprehension measures using the existing study protocol when the owner begins manual redesign.

## Verification and open evidence

The final debug/test/benchmark build, style gate and debug lint passed. Seven real-app device tests
passed, plus the external camera denial/recovery test. The focused switch contrast/settings suite
passed 20 tests. The prior full Phase 9 suite remains 176 tests / 52 suites, zero failures/skips;
it is historical evidence rather than a claim that every suite was rerun for these UI-only changes.
See the final device record for release shrinking/privacy results and retained failed attempts.

Final packaging rerun passed in 1m 48s: debug APK, shrunk unsigned release APK, unsigned AAB,
debug lint (zero issues) and style. Static privacy gate passed again. Compiled ART assets are
9,959 and 1,096 bytes in this final unsigned release; their source collection rules are unchanged.
See [artifact hashes and verification](../testing/phase-9-final-verification.json). The debug APK
was regenerated after the bundle-only configuration change; the exact earlier installed APK hash
was not recorded, so it is not invented. The viewer's JavaScript syntax, embedded 760 JSON records
and corresponding images were checked; no browser interaction or spoken-feedback pass is claimed.
The repository-wide diff whitespace check still reports two existing extra EOF blank lines in
`feature/analyze` AR/EN string files outside this follow-up's edits. It is recorded as existing
formatting debt, not described as a clean whole-repository diff.

Packaging choice follows [Android's language-change guidance](https://developer.android.com/guide/app-bundle/configure-base#handling_language_changes),
checked 12 October 2026. The tradeoff is retaining both small language resource sets locally rather
than depending on an on-demand language library/download. No INTERNET permission is added.

TalkBack is Android's spoken screen reader. Visual checking and semantics assertions cannot prove
what it announces. The owner subsequently completed a manual TalkBack test on 12 October and
reported that it works in SecureX. This closes the initial missing-listener observation with an
owner-observed overall pass. Itemized Arabic/English announcements, selected state, Settings/Back
focus, switch on/off/disabled state and result-host order were not separately transcribed; preserve
that scope limit and recheck after redesign.
Other API/OEM/work-profile, delivered signing/backup, participant and public policy/contact gates
remain explicit. The owner’s OFF-switch concern has a bounded repair; the major usability issues
remain a planned manual redesign, not silently marked closed by the capture suite.

## Learning exercises

1. Trace the consent row from screen to ViewModel to repository. Identify the storage opt-in guard
   and explain why the switch illustration does not own a second click handler.
2. Compare `home` first viewport with its later viewports. Find the useful next action and explain
   how to prioritize it while preserving coverage and privacy limitations.
3. Inspect an Arabic large-text capture. Separate translation correctness from available layout
   space. Propose adaptation without shrinking the user's chosen font.
4. Compare the migration and process-death tests. Explain why neither replaces a delivered-build
   update test or an actual listener's TalkBack report.
5. Read a synthetic verdict fixture and the real detector interface. Explain why a rendered result
   is evidence about presentation only and provides no detection-accuracy metric.
