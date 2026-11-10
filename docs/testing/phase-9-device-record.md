# Phase 9 physical-device evidence record

Created: 2026-10-10. Resumed: 2026-10-11 and 2026-10-12. Connected device: Samsung SM-A155F, Android 14 / API 34. No serial, app inventory,
network identifier, private message or participant identity is included. This is one device, not
multi-OEM validation. Pending results are not passes.

Device observations in this record concern 11–12 October builds. The
[17 October repair review](../audits/2026-10-17-engineering-repair-review.md) records newer host
evidence; the owner deferred device checks on that repaired build. Earlier notes retain their dates.

The owner requested postponement before any Phase 9 instrumentation, profile collection or performance
measurement ran. Only connection/API/model/installation presence were observed. All remaining phone
checks stayed open during postponement. On 2026-10-11 the owner explicitly reconnected the phone and
authorized resuming them. The entries below distinguish attempts, observed evidence and pending work.

## Resumed session: 11 October 2026

- Updated the debug app and its test APK in place; no uninstall, data reset or consent change.
- Original three-test suite failed at activity launch, before the test bodies ran.
  A second full run after explicit unlocked confirmation also failed all three at PRE_ON_CREATE.
  This does not establish a navigation/share failure. A test-only UnconfinedTestDispatcher probe
  failed the same way and was reverted; no speculative production fix was made.
- A normal shell launch completed successfully; the owner confirmed SecureX was visible/unlocked.
  This is diagnostic launch evidence, not a controlled performance measurement.
- An independent read of this installed package found no INTERNET, READ_SMS, ACCESS_FINE_LOCATION
  or QUERY_ALL_PACKAGES declaration. It did not read other installed apps.
- Separated installed-permission assertions from the Compose rule and added a minimal actual
  ActivityScenario lifecycle probe in DeviceStartupTest; build/lint/style passed. The component-only
  launch repair then passed startup, installed permissions and repeated shares. Navigation reached
  its assertions but a duplicate tab/heading label made the text-only selector ambiguous; narrowed
  the selector to nodes with Selected semantics. Final focused retry passed (1 test); together all four device regressions passed.
- Benchmark target updated without clearing data. External harness install rejected its unsigned
  custom variant. Added explicit existing-debug-key signing to that test variant; rebuild/style and
  APK v2 signature verification passed. Startup and navigation collectors subsequently passed;
  five cold-start and five tab-frame measurements passed. See actual artifact/metric records below.
- Supplied a synthetic example.com QR fixture for owner camera observations. No private camera
  screenshots or frames are collected. Owner replied “yes all good” to the scan, link input,
  example.com destination and camera rotation/background recovery checklist. These are owner-reported
  observations. Whether the optional deny-then-allow prompt actually occurred was not separately
  confirmed, nor were language/theme/font cells.

| Check | Observed result |
|---|---|
| ADB connection / API / model | Verified via ADB after owner connected phone |
| Existing app installation | SecureX already installed; no app data reset authorized/performed |
| Real-app navigation/Settings/privacy/recreation | Passed actual device test after component-only launch and selectable-tab selector repairs |
| Repeated synthetic shares / sanitized Activity intent | Passed actual instrumentation after intent-matching repair |
| Installed permission boundary | Four prohibited declarations absent; standalone instrumentation passed |
| Startup/profile generation | Startup/navigation collection passed; actual rules integrated and release profile assets verified |
| Real process death / raw input nonrestoration | Pending; ActivityScenario.recreate is not process death |
| AR/EN / both themes / large text / landscape visual fit | Pending full manual matrix |
| TalkBack announcement/focus | Pending listener observation |
| Camera real QR / denial / background / rotation | Owner reports scan/input/host/rotation/background good; exact denial sequence and matrix cells unconfirmed |
| Settings OEM routing / work profile / unsupported scope | Pending |
| Health/URL deletion and consent / restore/transfer | Pending delivered-build verification |

Keep raw local test output under ignored `build/` or `docs/testing/private/`. Benchmark traces can
include machine/process context; do not commit them. Record aggregate timings and synthetic task
results only. Never dump inventories, message text, network names or device identifiers into reports.

Record each actual matrix cell with language/theme/font/window/API/build/operation/result/limit.
Do not fill unobserved cells by assuming that an English/default-font automated pass covers them.

## Test-harness repair rationale

ActivityScenario compares intent action/data/type/categories. MainActivity intentionally replaces its incoming intent with a component-only intent to avoid retaining shared content. The default launcher-shaped test intent stopped matching; PRE_ON_CREATE was the monitor state, not evidence that production startup froze. Tests now use an explicit component-only intent. The Compose custom rule uses its public legacy constructor, with a disclosed deprecation warning. The boolean StandardTestDispatcher constructor is internal, but final jar inspection found the public v2 custom-rule factory. Migrate and re-run on the next device session; no unexecuted migration pass is claimed. Production code and privacy behavior were unchanged.

Compose navigation selects text AND presence of Selected semantics, distinguishing the tab from a same-named screen heading. The external UIAutomator journey clicks the label's actual clickable/selected parent and verifies selected state. Both fixes retain the checks rather than skipping them.

Final evidence: output/phase-9-device-intent-repair-tests.log (3 passes, 1 ambiguous-selector failure); output/phase-9-device-navigation-final.log (focused retry passes); output/phase-9-device-tab-selector-build.log (build/style passes); output/phase-9-device-intent-repair-build.log (test/benchmark build, style and lint pass). Raw output remains ignored/local.

## Actual profile and performance evidence

Collection: AndroidX Macrobenchmark 1.4.1; Samsung SM-A155F / Android 14 / API 34; Arabic;
nondebuggable, nonminified benchmark variant with the existing debug certificate. Startup and the
fixed Device/Network/Content/Actions/Home journey passed. No raw content, inventory, camera or
consent mutation was part of the collector. The runner clears generated outputs per invocation;
the first startup artifact had to be recollected after the navigation run. Successful artifacts were
then retrieved before the timing run. Traces remain on the test device, not committed or pulled.

[Profile provenance](phase-9-profile-provenance.json) contains hashes and source counts. Navigation
had 20,725 rules; startup had 18,481; exact sorted/deduplicated union has 23,758. Actual source rules
are in app/src/main/baseline-prof.txt and app/src/main/startup-prof.txt. Release R8 build passed in
2m 21s; unsigned APK contains assets/dexopt/baseline.prof (9,969 bytes) and baseline.profm
(1,105 bytes). Static manifest/schema/backup/logging/R8 gate passed again. This proves packaging,
not installation through Play, API 26/27 behavior or a measured performance gain.

[Aggregate timings](phase-9-performance-aggregates.json): both benchmark tests passed with
CompilationMode.None, five cold starts and five fixed-tab iterations. Timing excludes no measured
sample; these are runner aggregates. Initial-display median 1,071.00 ms; minimum 1,054.78 ms;
standard deviation 27.84 ms. Frame CPU p50/p90/p95/p99: 9.33 / 17.84 / 24.40 / 52.41 ms.
Frame overrun p50/p90/p95/p99: -2.84 / 7.64 / 15.99 / 42.47 ms. Positive upper-percentile overruns
are a remaining performance finding, not a smoothness pass or a justified >8/10 rating.

Limits: one device/build; nonminified benchmark target differs from delivered shrunk release;
thermal/battery/background load was not controlled. The host release build ran concurrently.
No matched profile-on/off comparison, large-inventory-list benchmark or before/after optimization
was performed. A faster result or A/B winner is not claimed.

## Session closure

Ordinary debug APK restored with install -r and successfully opened (shell Status: ok). App data
and consent were preserved. Owner was told the phone can be disconnected; remaining listener,
visual matrix, process-death, OEM/work-profile, delivered storage/backup and participant checks stay
open. No Phase 10 work or publishing occurred. The test APKs remain installed for future sessions.

Recorded logs are ignored under output/: phase-9-device-navigation-profile.log,
phase-9-device-startup-profile-final.log, phase-9-device-performance.log and
phase-9-profile-release-build.log. Device IDs in benchmark command suggestions were redacted.

## Resumed session: 12 October 2026

Owner authorized finishing checks and capturing the current UI for a later major redesign.
The owner clarified previous accessibility checks were visual; TalkBack spoken feedback was not
tested. The repeated camera request was SecureX's own permission page, not the OS dialog.

| Check | Observed result | Limits |
|---|---|---|
| Public v2 Compose custom rule | Five real-app tests passed; final expanded suite seven passed, no skips | One API 34 phone, debug installation |
| Startup / declared permissions | Resumed activity and prohibited-permission tests passed | No SDK/runtime certification |
| Share / navigation / recreation | Repeated shares, sanitizer, five tabs, Settings/privacy/Back and recreation passed | Listener focus and subjective continuity separate |
| Granted camera reentry | QR reentry twice had no Allow-camera UI | Earlier owner report unreproduced; no guessed production patch |
| Actual camera denial/recovery | External test passed: revoke, OS deny, recovery UI, OS settings, grant, resume hides request | Two prior harness failures retained. Grant restored in finally. Shell grant does not prove OEM toggle interaction |
| Real process death | URL and SMS own process confirmed dead/new after normal restart; raw markers absent | Initial SMS share delivery failed then corrected; no owner raw content/PIDs retained |
| Actual-phone storage | Isolated Room/DataStore OFF default, opt-in, latest 100 host summaries, independent health deletion and URL deletion passed | Owner stores never opened; no delivered update/backup/transfer proof |
| Actual original-v1 migration | Exported v1 schema opened through production migration; timestamp/policy preserved, no invented timeline | Isolated test DB, not signed-build delivery |
| Layout baseline | Ten base plus ten supplemental instrumentation runs passed; 760 PNG/JSON pairs | Synthetic fixture states, inert callbacks, no real inventory/camera frames; scope below |
| Focused UI/contrast | 20 settings/switch contrast tests passed | Semantics and contrast cannot establish spoken feedback/usability |
| Final debug/test/benchmark/style | Builds and style gate passed | Historical style baseline remains disclosed |
| Release shrinking | R8 passed in 3m 5s alone after prior daemon disappearance | Unsigned artifact, no Play-delivered performance gain |
| Static privacy / negative probes | Manifest/schema/backup/logging/R8 gate and six probes passed | First probe invocation import error retained; corrected direct invocation passed |

Layout matrix: four normal AR/EN light/dark modes cover 49 fixtures. Six stress modes cover 17
critical fixtures (2x composition font, 320dp content container, real Activity landscape); three
additional ON/result-style fixtures cover all ten. Captures include overlapping scroll pages,
expanded details and modal roots. Bounds/text/roles/state are layout evidence, not a TalkBack pass.
Actual Arabic large-text tab crowding remains a finding even though capture completed.
See [UI audit](../audits/2026-10-12-ui-ux-audit.md),
[base matrix](phase-9-ui-capture-matrix.json), [supplement](phase-9-ui-capture-supplement.json),
[process death](phase-9-process-death.json) and [code tour](../learning/phase-9-ui-audit.md).

Production changes: passive OFF-switch visibility using theme tokens, clearer AR/EN history scope,
and offline bilingual bundle packaging. No security policy, stored consent or permission request
policy changed. The QR screen's visibility is module-internal for debug fixtures only. The gallery
is nonexported and debug-only; real camera preview is never captured. Actual inventory was not read
or retained for the gallery. Test-created databases/preferences were isolated and cleaned up.

Local logs: phase-9-final-device-regressions.log; phase-9-camera-denial-device-final.log and earlier
denial attempts; phase-9-ui-matrix-*.log; phase-9-ui-supplement-*.log; phase-9-ui-supplement-build.log;
phase-9-final-release-build.log; phase-9-ui-fixes-release.log (failed attempt);
phase-9-final-release-privacy*.log. These transcripts and private images are ignored, not published.

Still open: broader TalkBack language/theme/state coverage, other API/OEM/work-profile and global
display-scale combinations, lighting/camera matrix, delivered signing/update/backup, matched
profile gains and large-list performance, participant study, release identity/contact/public policy
and Play gates. Owner's major redesign is a separate later manual-testing task. These gaps prevent
claiming fully validated Phase 9 or a justified numerical quality rating.

Final language-packaging repair verification: debug APK, shrunk unsigned release APK, unsigned
AAB, lintDebug and ktlintCheck passed together in 1m 48s. Final debug lint has zero issues. Static
privacy gate passed again. Final ART assets are 9,959 / 1,096 bytes, with source rules unchanged;
the previous 11 October packaging remains historical evidence. Artifact hashes and explicit
installed-build identity limits are in [final verification](phase-9-final-verification.json).
The viewer's JavaScript syntax, 760 embedded records and matching image files were checked.
No rendered-browser interaction claim is made. Phone automation ended with MainActivity launched;
the guided TalkBack question was subsequently answered by the owner as recorded below.

### Owner TalkBack confirmation — 12 October

After activating TalkBack and receiving instructions for selecting versus activating controls,
the owner reported: “i have done with the talkback test it working in the app”. Record this as an
owner-observed manual spoken-feedback pass on the connected phone, separate from the earlier
visual-only checks. No confusing app announcement was reported in this reply. The response does
not provide an itemized transcript or confirm every language/theme/control-state combination;
those details are not invented. TalkBack's final enabled/disabled state was not reported. No further
phone automation is needed for this confirmation. Recheck spoken focus/labels after the redesign.
