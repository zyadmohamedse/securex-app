15 December · [Graduation Stage 4](phase-9-graduation-stage-4.md) connects the five workspaces and separates saved findings, current protection and individual content checks.

15 December · [Graduation Stage 3](phase-9-graduation-stage-3.md) covers explicit verification and the pending device walkthrough.

14 December · [Graduation Stage 2](phase-9-graduation-stage-2.md) explains how saved evidence becomes scoped actions and coverage.

14 December · [Graduation Stage 1](phase-9-graduation-stage-1.md) records the agreed decision rules, baseline tests and expected differences before the policy changes.

29 October Network-only extension: [action/test implementation and limits](phase-9-network-actions.md)
and [pending phone matrix](../testing/network-actions-2026-10-29.md). The owner rejected the
28 October reading guide. ADR-0014 adds explicitly consented gateway/HTTPS tests; the candidate
has no live-phone acceptance, as the owner deferred phone checks. Other pages and Phase 10
remain outside this repair.

# Phase 9 — Quality, hardening and release preparation

See the [Network suite implementation guide](phase-9-network-suite.md) for the
14 November work on device discovery, Wi-Fi and DNS diagnostics, and navigation.

Deeper follow-up, 16 October 2026: [second-cycle investigation, repairs and validation](platform-scan-audit-cycle-2.md).

16 October 2026 scan repair follow-up: [walkthrough and verification](platform-scan-audit-and-repairs.md),
[finding register](../audits/2026-10-16-platform-scan-audit.md). No device was connected for this
follow-up; earlier device/TalkBack reports below do not establish acceptance of the repaired build.

Implementation date: 10 October 2026. The owner authorized Phase 9 after Phase 8 and connected a
Samsung SM-A155F / API 34 for testing. Phase 10 has not started. This guide distinguishes implementation,
execution evidence and release acceptance. Results are updated in section 8; pending is not passed.

Latest follow-up: **12 October 2026**. Seven final real-app regressions and the separate camera
denial/recovery test passed. URL/SMS real process death passed. Twenty layout-capture runs passed;
the local gallery has 760 synthetic PNG/semantics pairs with explicit matrix scope. The OFF-switch
illustration and history explanation were repaired. Read the
[follow-up code tour](phase-9-ui-audit.md) and [UI findings](../audits/2026-10-12-ui-ux-audit.md).
The owner subsequently completed TalkBack and reports it works in the app. Broader accessibility
matrix, other OEM/API/work-profile, participant and delivered-release gates remain open.

The owner postponed phone checks on 10 October, then reconnected and authorized validation on 11 October. Four real-device regressions passed after test-harness repairs; the owner reported successful QR/camera recovery, and actual ART profile collection ran. See the [device record](../testing/phase-9-device-record.md) for artifacts, measurements and remaining matrix gaps. A collected profile does not by itself establish packaged-profile performance improvement.

## 1. What this phase changes

Phase 8 built the navigation and Actions experience. Phase 9 adds ways to verify and safely prepare
that app for distribution: a bundled privacy policy, real Android instrumentation, an external ART
profile/performance harness, style regression checks, a release privacy gate and signing preparation.
It does not add a risk engine, overall score, ML model, network scan, background assessment or history
of raw content. Existing verdict/health policy and OFF-by-default URL consent remain unchanged.

The approved [roadmap](../ROADMAP.md), [ADR-0011](../adr/0011-security-navigation-and-action-center.md)
and prior audit closures govern the scope. [ADR-0012](../adr/0012-release-hardening-and-device-tests.md)
records the new test boundary and build/release choices. Phase 0/0.5 PDFs were unavailable; this guide
cannot claim independent traceability against them. Existing uncommitted Phases 1–8 work was preserved.

Read this guide together with:

- [MASVS-oriented review](../audits/2026-10-10-phase-9-masvs-review.md).
- [Release gate ledger](../release/phase-9-gates.md).
- [Actual device record](../testing/phase-9-device-record.md).
- [Signing and track runbook](../release/signing-and-tracks.md).
- [Conditional Play Data Safety draft](../release/data-safety-draft.md).

The app is still a graduation-project implementation with unavailable trained detectors. A successful
build does not establish phishing accuracy, whole-device safety, Play acceptance or user comprehension.

## 2. Architecture: production versus verification

```text
Production remains:
app -> feature:* -> core:domain -> core:model
                 -> core:ui -> core:designsystem
app -> core:data -> domain ports
app -> core:ml   -> detector ports (unavailable implementations)

Verification only:
app/src/androidTest -> actual MainActivity/Hilt graph + Android test APIs
:benchmark          -> public package/UI + Android Macrobenchmark APIs
root ktlint task    -> isolated CLI JVM, never app runtime
tools/*.py          -> local source/build artifact checks, never app runtime
```

`:benchmark` is a separate test APK, not another feature or service. It has no production project
imports or dependencies. The convention guard has an explicit rule for it and rejects production
edges into it. The test target is selected by `targetProjectPath`, not `implementation(project(...))`.
Its shell-profileable target variant is local-only; ordinary production release stays nonprofileable.

No feature reaches into storage to implement privacy disclosure. The privacy screen displays bundled
resource text and a Back callback. Consent/deletion remain in their existing ViewModels/domain ports.

## 3. Privacy disclosure and design

### Files and reading order

1. [`PrivacyScreen.kt`](../../feature/settings/src/main/kotlin/com/securex/feature/settings/PrivacyScreen.kt)
   is a stateless `@Composable`. `SettingsScaffold` provides the existing scrolling masthead and
   spacing. Seven `SecureXNote` sections use established icons/tokens, so both themes follow the brand.
2. [`privacy_strings.xml` Arabic](../../feature/settings/src/main/res/values/privacy_strings.xml) and
   [English](../../feature/settings/src/main/res/values-en/privacy_strings.xml) own every sentence.
   The headings explain local processing, content, retention, scoped observations, permissions,
   controls and release limits. Arabic remains the default resource directory.
3. [`SettingsScreen.kt`](../../feature/settings/src/main/kotlin/com/securex/feature/settings/SettingsScreen.kt)
   adds the privacy callback and a labeled row in Privacy and Data. The callback's default keeps
   historical preview/test call sites source-compatible; production wires the real route.
4. [`SettingsNavigation.kt`](../../feature/settings/src/main/kotlin/com/securex/feature/settings/navigation/SettingsNavigation.kt)
   adds a typed internal `PrivacyDestination`, its registration and callback. This is internal
   Settings navigation; it creates no feature-to-feature edge or raw route argument.
5. [`PrivacyScreenTest.kt`](../../feature/settings/src/test/kotlin/com/securex/feature/settings/PrivacyScreenTest.kt)
   scrolls through every disclosure in English/light and Arabic/dark. This checks reachability and
   resource wiring, not real TalkBack speech or complete visual fit.

The page says what happens today. Optional URL history stores at most 100 canonical destination hosts
plus coded verdict/confidence/time/versions. Host-only does not mean nonsensitive: an unusual visited
host may reveal interests. Full paths/query tokens/fragments and raw SMS are not intentionally stored.
Health uses one coded snapshot and 100 coded changes from explicit successful refresh. App identities
and detailed observations remain transient. No additional database encryption is claimed.

Turning history OFF stops new records; it does not silently delete existing records. Confirmed health
deletion clears health/events independently of URL consent. System settings receive a validated package
name when opening app details, never analysis text/results. The policy discloses that external interaction.
Keyboard, sharing-app, clipboard, system task-preview and OEM behavior are separate boundaries.

### Public policy artifact

[`export_privacy_policy.py`](../../tools/export_privacy_policy.py) parses the same two resource files
and renders [`privacy-policy.html`](../release/privacy-policy.html). `render(repository)` uses XML
parsing and HTML escaping, emits separate language/direction sections, and includes a draft banner for
unresolved identity/contact/URL. No JavaScript, font service, telemetry or remote asset is loaded.

Generating from resources avoids maintaining two subtly different descriptions of retention or consent.
It does not make the draft ready to publish. Final identity/contact/hosting are owner decisions and must
be filled consistently in the app, site and store listing. Review translations before distribution.
The host may process website visitor metadata; this differs from the offline app's own behavior.

## 4. Kotlin style gate and honest debt

[`build.gradle.kts`](../../build.gradle.kts) creates a resolvable `ktlint` configuration. Bundling
EXTERNAL and JAVA_RUNTIME attributes select runtime artifacts explicitly instead of ambiguous/shadowed
or source variants. The version is only in [`libs.versions.toml`](../../gradle/libs.versions.toml).
The dependency uses the documented `all` distribution with transitive resolution disabled. An earlier
thin-CLI attempt failed to load its runtime classpath; the standalone distribution resolves that tool
packaging problem without changing the app's Kotlin or libraries.
The CLI is isolated because adding a compiler-bound analyzer to this app's newer Kotlin can introduce
compatibility problems. Android lint and ktlint answer different questions.

`kotlinStylePatterns` covers app/core/features, handwritten convention code and Gradle scripts; generated
`build/` and `.gradle/` files are excluded. The separate ignored ML repository is not analyzed.

| Task | Responsibility |
|---|---|
| `ktlintCheck` | Fails on new violations relative to the checked-in debt baseline; explicitly fails if that baseline is absent |
| `ktlintReport` | Reports all current style debt without suppression; expected to fail while historical debt exists |
| `ktlintCreateBaseline` | Explicit one-time creation only; refuses overwrite and is never a CI dependency |
| `ktlintFormatPhase9` | Explicit formatter restricted to new Phase 9 handwritten Kotlin files; never rewrites unrelated phases |

[`.editorconfig`](../../.editorconfig) sets UTF-8, four spaces, final newline and Android code style.
Composable PascalCase names are allowed using the documented annotation exception. No security behavior
or language setting changes. The 256 MB CLI heap is a build-process choice, not an app memory setting.

A style baseline records exact existing file/rule/line violations; it does not prove the source is clean.
Review baseline changes, remove entries as code is improved and do not enlarge it automatically to make
CI green. A full formatter sweep would obscure the focused Phase 9 changes in an already uncommitted
tree. New handwritten verification/privacy files should satisfy the checker rather than enter that debt.

The initial retained baseline records **6,134 style entries across 176 historical files**. This is
style debt, not 6,134 security defects or a clean-code rating. New handwritten Phase 9 Kotlin files
are not in the baseline. Root/app/benchmark scripts were formatted and their stale entries removed.
Creation tolerates the CLI's violation exit while requiring an output file; the normal check must
independently pass and cannot create or overwrite that file.

`tools/phase-9-forbidden-edge.init.gradle.kts` is an explicit negative probe: it attempts a production
Settings → benchmark edge only during that invocation. `help` must fail with Forbidden production
dependency. No build file is edited and the probe is never applied to ordinary builds.

Detekt's current alpha release is built against Kotlin 2.3.21, while this app pins Kotlin 2.4.20.
Type-resolution integration remains deferred with this compatibility evidence. Do not downgrade the app
compiler or pretend the unchecked analyzer ran. Reassess when compatible releases exist.

## 5. Real-app device tests

[`app/build.gradle.kts`](../../app/build.gradle.kts) specifies AndroidJUnitRunner and adds dependencies
under `androidTestImplementation`. They do not become production runtime dependencies. The APK tests
use real MainActivity, Hilt bindings, navigation and feature resources rather than a synthetic NavHost.

[`ReleaseNavigationDeviceTest.kt`](../../app/src/androidTest/kotlin/com/securex/ReleaseNavigationDeviceTest.kt):

- `label(id)` reads the language actually used by the Activity. No English-only selector assumption.
- `awaitHome()` waits for primary navigation. Onboarding is a prerequisite, not silently completed by
  tests; the suite never clears app data or opts into history. A startup error remains a test failure.
- `allFiveTabsSettingsPrivacyAndRecreation()` selects all five tabs, asserts selected state, opens
  Settings and policy, checks Back ownership, then recreates the Activity on Actions. Activity recreation
  is a lifecycle check, **not** a process-death test or proof that all ViewModels expire.
- `externalTextIsRemovedFromActivityIntentAndRepeatedSharesOwnContent()` sends two synthetic URLs
  followed by a synthetic message through the real singleTop boundary. It checks Content ownership and
  removal of EXTRA_TEXT from the Activity intent. It does not evaluate phishing detectors or infer that
  no raw text exists anywhere in OS memory.

[`DeviceStartupTest.kt`](../../app/src/androidTest/kotlin/com/securex/DeviceStartupTest.kt) separates
startup from Compose's test clock. Its ActivityScenario probe checks a real resumed activity, while
`installedPackageHasNoInternetSmsLocationOrBroadVisibilityPermission()` uses the instrumentation's
target context without launching an Activity. Package inspection therefore does not depend on a
successful Compose-rule launch. It reads only this app's own requested permissions, not inventories.
The split followed actual device launch timeouts, not an effort to weaken the navigation assertions.

The timeout was caused by AndroidX ActivityScenario matching action/data/type/categories from its launcher intent after MainActivity had sanitized its stored intent to a component-only shape. Both tests now launch with a component-only explicit intent. Production sanitization stays intact. The repaired test uses the public legacy custom-rule constructor and its Unconfined clock; compilation reports a deprecation warning. The raw boolean StandardTestDispatcher constructor is internal, but final API inspection also found a public androidx.compose.ui.test.junit4.v2.AndroidComposeTestRule factory for a custom ActivityScenarioRule. Migration to that factory and another real-device run remain a small test-harness follow-up. The validated legacy rule is retained for this session rather than claiming an unexecuted clock migration passed. Production dispatchers are unchanged. No assertion was removed. The earlier Unconfined experiment was reverted because it did not fix intent matching.

Use a dedicated test installation. Existing consent is not changed, so an already opted-in installation
could record synthetic URL hosts after explicit analysis. These journeys do not tap Analyze or Refresh.
Tests can navigate/finish an Activity but never prove what a human TalkBack listener hears.

The phone is one Android 14 Samsung. API 26/28/30, other OEMs, work profiles, large/narrow/landscape
layouts, permission recovery and camera lighting remain separate matrix cells. Record only observed cells.

## 6. Baseline Profile and performance harness

### Build boundary

[`AndroidTestConventionPlugin.kt`](../../build-logic/convention/src/main/kotlin/AndroidTestConventionPlugin.kt)
applies `com.android.test`, the architecture guard, shared compile/target SDK and Java settings. Min SDK
28 is the test-tool floor; production remains min SDK 26. This does not drop older app support.
The plugin is registered in the convention build and catalog, and `settings.gradle.kts` includes the
test module. [`ArchitectureGuard.kt`](../../build-logic/convention/src/main/kotlin/com/securex/buildlogic/ArchitectureGuard.kt)
allows no project edges from the benchmark module and rejects edges into it from production.

[`benchmark/build.gradle.kts`](../../benchmark/build.gradle.kts) targets `:app` externally. Only the
benchmark variant is enabled; self-instrumenting tests run in their own process. App `benchmark` derives
from release, disables shrinking for source-name profile collection, uses the existing debug test certificate and is not debuggable. The
[benchmark-only manifest](../../app/src/benchmark/AndroidManifest.xml) enables shell profiling. The
ordinary release manifest has no profileable declaration. Never publish this test target.

The explicit ProfileInstaller dependency is benchmark-only, but AndroidX already brings its runtime
transitively into release builds. The first release gate found that library's DUMP-protected exported
tool receiver. The main manifest now removes it; the benchmark manifest restores its four fixed
collection/tool actions with DUMP protection. Production retains the sole-launcher-export rule.
Debug lint treats the removal directive as a missing component registration, so that exact removal
entry has `tools:ignore="MissingClass"`; no global lint rule is disabled. The built-manifest gate
independently checks absence, and benchmark merger checks verify the protected four-action receiver.
This changes tool access, not the library runtime's automatic profile handling. Collection uses unminified source method
names so R8 can map them into the real shrunk release. Startup measurements from this collection
target do not establish delivered shrunk-release performance. Play/profile installation behavior on
API 26/27 and delivered artifacts remains a gate; no exported production receiver is added silently.

### Code journey

[`PrimaryNavigation.kt`](../../benchmark/src/main/java/com/securex/benchmark/PrimaryNavigation.kt)
contains only a package constant and `primaryNavigation(device)`. UIAutomator searches exact AR/EN
primary labels with bounded waits, checks readiness, clicks the five tabs and waits for idle. The
journey does not inspect inventories, refresh findings, manipulate consent or touch camera/content.
On this phone the text label is a child while click/selected state belongs to its parent. The helper
therefore resolves that tab parent and verifies selected state after clicking; a plain clickable-text
selector failed and was replaced using observed accessibility structure, not a hard-coded coordinate.
It can read the bounded existing snapshot through normal screens; no new provider assessment runs.

[`BaselineProfileGenerator.kt`](../../benchmark/src/main/java/com/securex/benchmark/BaselineProfileGenerator.kt)
uses `BaselineProfileRule.collect` to obtain real ART method execution from a nondebuggable, nonminified installed
app. No model or handwritten method list is simulated. Startup and navigation are explicit critical
journeys. Keep generated profile provenance (artifact/test/device/API/date/build) and use only actual
output. Generation does not establish performance improvement; shipped profile inclusion and effect
need independent verification.

[`StartupBenchmark.kt`](../../benchmark/src/main/java/com/securex/benchmark/StartupBenchmark.kt)
uses five cold-start iterations with CompilationMode.None and StartupTimingMetric. This establishes
an uncompiled baseline under those device conditions. It does not establish tab/list frame timing or
an A/B profile gain. Battery/thermal/background load and developer settings influence the sample.
Report aggregate timing, iteration count and constraints; never call a single device a universal result.

[`NavigationBenchmark.kt`](../../benchmark/src/main/java/com/securex/benchmark/NavigationBenchmark.kt)
uses five FrameTimingMetric iterations across the same tabs. This measures the current journey's
rendered frames; it is not a 200-app inventory-list test or a security-analysis benchmark. Existing
snapshot shape and device state constrain interpretation. Large-list rendering remains separately pending.

To compare a generated profile properly, record matched startup runs using None and Partial with a
required packaged profile, counterbalance order and retain uncertainty/trace diagnostics locally.
Do not optimize based on guessed bottlenecks or change security policy for a benchmark score.

## 7. Static release/privacy and signing gates

### `release_privacy_check.py`

[`release_privacy_check.py`](../../tools/release_privacy_check.py) uses Python's standard library:

| Function / constant | Purpose |
|---|---|
| ANDROID / PERMISSIONS | XML namespace and exact reviewed release permission allowlist |
| TABLES | Explicit persisted-column allowlist, including health events and host-only URL history |
| BACKUP_DOMAINS | The five app data domains excluded by legacy and modern backup rules |
| `manifest_errors(root)` | Rejects permission changes, debug/backup/cleartext enablement, unexpected exports and external action/MIME expansion |
| `schema_errors(schema)` | Rejects new persisted tables/columns, including raw content or inventories |
| `backup_errors(root)` | Requires both cloud and device-transfer groups and full domain exclusions; rejects include rules |
| `audit(repository)` | Combines built release manifest, current exported schemas, backups, conservative production logging scan and R8 mapping evidence |
| `main()` | Resolves repo, reports only check names/paths and returns nonzero on unreadable evidence or violation |

No user source contents or sensitive exception text is printed. The lexical logging scan can produce
false positives in comments and cannot recognize every possible logger/alias; human review remains
necessary. The mapping existence check establishes available shrinking evidence, not artifact freshness
or protection against reverse engineering. Run after the current release build.

[`test_release_privacy_check.py`](../../tools/test_release_privacy_check.py) injects synthetic INTERNET,
debug/backup/cleartext, exported-provider, raw-content-column, unknown-table and missing-backup cases.
The negative probes must fail the relevant helper. These tests do not imitate ML or production detection.

[`HealthSettingsNavigatorTest.kt`](../../app/src/test/kotlin/com/securex/navigation/HealthSettingsNavigatorTest.kt)
checks every health action's fixed Android destination and absence of data/extras, then injects both
ActivityNotFoundException and SecurityException. It tests recoverable failures without mutating findings.

Manifest `usesCleartextTraffic=false` is defense in depth. No INTERNET permission is added, and no
network behavior is introduced. The old manifest/proguard comments were corrected: no absolute promise
that logging/backup can never leak. R8 strips v/d/i, but warning/error calls would survive; production
code must not log sensitive data regardless. No giant keep rules or policy weakening were added.

### Signing and CI

The app reads signing credentials only when `securex.signRelease=true`. All four SECUREX environment
variables must exist; the keystore file must be present. It then creates upload signing config. Missing
credentials fail closed. Nothing generates a permanent key, chooses an owner identity or uploads a
release automatically. Never put passwords in CLI arguments/chat/source or publish benchmark variants.
Signed builds also require --no-configuration-cache, so signing credentials are not cached in a
serialized configuration. This guard runs before reading the credential values.

[`.gitignore`](../../.gitignore) excludes key files, local credential files and private study records.
Ignore patterns do not remove already committed secrets; no secret was added. The existing CI runs on
every push/PR and now additionally runs style, test APK assembly and the static gate/negative probes.
Device execution is separate; CI compilation is not evidence of camera/TalkBack success.

Play signing/track workflows and Data Safety answers are prepared in `docs/release/`. The draft no
off-device collection answer follows reviewed current code, not just absence of INTERNET: transfers
to other apps and SDK behavior need artifact review. Do not claim local Room encryption or account
deletion when no account exists. Final public contact and hosting are unresolved owner choices.

## 8. Verification results and reproduction

Current-source unit reports contain **176 passing tests in 52 suites**, with zero failures, errors
or skips. Android lint passed: 15 current debug XML reports contain zero issues. This offline run
does not check for freshly published dependency updates or advisories. `ktlintCheck` passed against
the disclosed baseline of 6,134 historical entries in 176 files; new handwritten Phase 9 Kotlin
files have no baseline exemptions. Debug APK, real-app test APK, benchmark target, external benchmark
APK and unsigned shrunk release APK assembled. The final static release privacy gate passed after
the receiver repair. Phone testing resumed on 2026-10-11 with in-place APK updates; see the device record for current results.
Python negative probes: **6 tests passed**, including rejection of benchmark-only shell profiling
in production release. These results are separate from Phase 8's 172 tests.
Initial Gradle style setup exposed ambiguous variants; runtime attributes were corrected. The host's
E: drive then ran out of space during dependency download. Only app/build intermediates/tmp were
deleted after bounds checks; reports, mapping/APKs and source were retained. The owner freed 2 GB.
No system memory settings or shared SDK/cache deletion occurred.

Local evidence is retained in ignored `output/`: `phase-9-apks.log` (successful initial assembly),
`phase-9-final-checks.log` (all non-release gates completed; explicitly stopped during R8 memory
thrashing), `phase-9-release-retry.log` (successful fresh release, 5m 24s),
`phase-9-manifest-repair.log` (all affected APKs/R8 rebuilt; subsequently failed the removal-directive
lint check), `phase-9-lint-repair.log` (narrow annotation, lint passed in 1m 8s), and
`phase-9-release-privacy.log` (static gate passed). The lint annotation is tooling metadata only;
it does not change the packaged component graph. Do not describe the interrupted or lint-failed
combined commands as successful commands. Their completed tasks and later passing checks are
reported separately. Compiler/JDK deprecation and native-strip warnings remain; no fresh dependency
advisory audit or GitHub-hosted CI execution is claimed.

The synthetic architecture probe rejected `:feature:settings -> :benchmark` (28s); the signing probe
rejected a requested signed build with all four credentials absent (15s). These Gradle invocations
intentionally failed and their expected rejection messages were checked in
`output/phase-9-architecture-probe.log` and `output/phase-9-signing-probe.log`. An initial PowerShell
log assertion used ambiguous positional arguments; it was corrected to explicit LiteralPath/Pattern
and both messages were verified. Neither probe changes production dependencies or creates a key.
Successful owner signing and Play delivery remain untested.

Windows prerequisites: existing JBR, SDK and Gradle cache. Quote full `-D`/`-P` arguments in PowerShell:

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
./gradlew.bat assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test lintDebug ktlintCheck :app:assembleDebugAndroidTest :app:assembleBenchmark :benchmark:assembleBenchmark --no-daemon --no-configuration-cache --max-workers=1 --no-parallel '-Dorg.gradle.jvmargs=-Xmx1g -XX:ActiveProcessorCount=1 -XX:+UseSerialGC -XX:ReservedCodeCacheSize=64m -Xss512k' '-Pkotlin.compiler.execution.strategy=in-process' -I tools/low-memory-tests.init.gradle.kts
```

For Phase 9 R8, run `assembleRelease` separately with the same flags and `-Xmx1536m`. The combined
1 GB run completed all preceding gates but reached 98% old-generation occupancy and repeated full
collections during R8. Only its verified SecureX daemon was stopped; the fresh 1.5 GB release run
passed in 5m 24s before the final manifest repair. These flags affect compiler/test processes, not phone memory. Do not change system
memory settings. New-machine dependency resolution needs network access; cached runs can use --offline.
An incremental Phase 8 run used 512 MB, but rebuilding dex after generated-output cleanup filled that
heap in Phase 9. The full Phase 9 command therefore uses 1 GB; test JVMs still use the existing helper's
256 MB limit. No system memory setting is changed.

```text
python -m unittest discover -s tools -p test_release_privacy_check.py
python tools/release_privacy_check.py
python tools/export_privacy_policy.py
./gradlew :app:connectedDebugAndroidTest
./gradlew :benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.securex.benchmark.BaselineProfileGenerator
./gradlew :benchmark:connectedBenchmarkAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.securex.benchmark.StartupBenchmark
```

Complete onboarding on the dedicated device first. Device tests/profile collection do not create
consent or erase data. Local benchmark traces and device reports may contain system context; keep
them in ignored build/private paths and publish aggregate results only. A real process-death test
requires a distinct operation and cannot be inferred from ActivityScenario.recreate.

## 9. Remaining evidence and release gates

The gate ledger and device record remain authoritative for unfinished work. Participant comparison
is not performed by a code agent inventing observations. Follow the matched synthetic task protocol,
obtain consent, counterbalance language/order and record actual comprehension/safety failures.
No performance gain, A/B winner, numerical health score, model metric or quality rating is fabricated.

One phone cannot satisfy API/OEM/work-profile coverage. Real TalkBack needs a listener; camera needs
prepared QR targets and permission/lifecycle observation. Public contact/HTTPS policy, signing identity,
Play Console declarations and internal/closed track results remain owner/external gates.
Phase 9 can have implemented hardening with explicit release blockers; it must not be called fully
validated or release-ready while these remain. Phase 10 requires a separate owner request.

## 10. Learning exercises and defense questions

1. Explain why an instrumentation APK is different from a Robolectric test. Name one assertion each
   can establish, and one physical accessibility fact neither establishes automatically.
2. Trace Privacy row → callback → typed Settings route → stateless screen → localized resource.
   Explain why the screen never needs a repository or ViewModel.
3. Inject a synthetic rawSms column into a copied schema and run the helper. Why is an exact column
   allowlist stronger than checking for one particular forbidden field name?
4. Remove the style baseline in a temporary copy. Why must CI fail instead of silently rebuilding it?
   Explain how an ever-growing baseline could hide newly introduced debt.
5. Distinguish upload key, Play app signing key and debug benchmark key. Why is a unsigned engineering
   build not a uploadable release, and why should a requested signed build never silently fall back?
6. Trace the benchmark module's dependency rule. Why would app -> benchmark be wrong even though
   benchmark talks to the app's package at runtime?
7. Compare CompilationMode.None with profile-based compilation. Why does generating a method list
   not establish startup improvement? What conditions would a matched comparison need?
8. Explain why no INTERNET permission is helpful but insufficient for every Play Data Safety answer.
   Identify the validated package-name transfer and external keyboard/host boundaries.
9. Explain why host-only stored history can still be sensitive, why local Room encryption is not
   claimed and how independent deletion/consent controls reduce retention risk.
10. Give an honest defense statement: “The reviewed release has selected automated privacy invariants
    and regression tests; these are not a security certification or whole-device protection promise.”

## Sources checked for Phase 9

- [Android Test releases](https://developer.android.com/jetpack/androidx/releases/test).
- [Android Baseline Profiles](https://developer.android.com/topic/performance/baselineprofiles/create-baselineprofile).
- [Android benchmark releases](https://developer.android.com/jetpack/androidx/releases/benchmark).
- [Android app signing](https://developer.android.com/studio/publish/app-signing).
- [OWASP MASVS](https://mas.owasp.org/MASVS/).
- [ktlint CLI/integrations](https://ktlint.github.io/ktlint/1.8.0/install/cli/).
- [detekt release compatibility](https://github.com/detekt/detekt/releases).
- [Play Data Safety](https://support.google.com/googleplay/android-developer/answer/10787469).
- [Play user-data policy](https://support.google.com/googleplay/android-developer/answer/10144311).
- [GitHub Pages hosting](https://docs.github.com/en/pages/getting-started-with-github-pages/about-github-pages).

Checked 2026-10-10. These sources inform implementation/release preparation; they do not provide
SecureX device results, participant outcomes or legal/store certification.


## 11. Resumed physical-device session (11 October)

Four regressions passed on Samsung SM-A155F / Android 14: resumed activity, prohibited-permission
absence, repeated synthetic shares with EXTRA_TEXT removal, and five-tab/Settings/privacy/Back/activity
recreation. Original launch/selector failures and repairs remain in the device record. No app data was
reset and no consent was changed. The owner reported the synthetic QR scan, input destination and
camera rotation/background recovery as good; exact denial sequence was not separately confirmed.

Actual ART profile collection passed for startup and navigation. `app/src/main/startup-prof.txt`
contains 18,481 collected startup rules; `app/src/main/baseline-prof.txt` is the exact sorted unique
union of startup plus navigation (23,758 rules). These are generated code execution rules, not raw user
content. No rules were invented or manually guessed. The raw navigation artifact contained 20,725
rules. [Provenance](../testing/phase-9-profile-provenance.json) records SHA-256 hashes, collection tool,
APK hash, device/API, date, language and scope. The startup collector emitted a startup-profile file;
that actual output also contributes to the merged baseline. The runner clears its output directory
between instrumentation invocations, so each successful artifact must be pulled before the next run.

`baseline-prof.txt` guides ART compilation of executed methods; `startup-prof.txt` also identifies
startup code for build-time layout. R8 maps source names into the delivered release. Packaging and
speedup are separate checks: a successful collector alone proves neither. The timing harness runs
CompilationMode.None, so it is a baseline measurement rather than a profile gain comparison. See the
device record for actual aggregates, release packaging evidence and unresolved matrix cells.
Release R8 packaging passed after adding the actual rule files (2m 21s). The unsigned release APK
contains baseline.prof (9,969 bytes) and baseline.profm (1,105 bytes); the static release privacy
gate passed again. Five uncompiled cold starts had initial-display median 1,071 ms. Five tab-frame
iterations had CPU p95 24.40 ms and frame-overrun p95 15.99 ms, showing a remaining slow-frame
finding. Full aggregates and limitations are in the device record. No performance winner or >8/10
rating is justified from this sample. The regular debug app was restored and opened successfully;
the owner could disconnect the phone after that session. At that date, TalkBack, visual/font/window matrix, real process death,
additional OEM/API/work-profile checks, delivered storage/backup and study evidence remain open.

## 12. Resumed validation and UI audit (12 October)

The public v2 custom Compose rule is now used and rerun on the phone. Five startup/permission,
share/navigation/recreation and granted-camera reentry tests passed, then the final suite passed
seven tests after adding isolated actual-phone storage and original-schema migration checks.
The external camera test passed after two retained harness failures; permission was restored.
The owner's earlier in-app permission-page report remains unreproduced. Real process death passed
for synthetic URL and SMS, distinct from Activity recreation. No owner data was cleared.

All ten base and ten supplemental capture runs passed. Normal AR/EN light/dark cover 49 fixtures;
six large/narrow/landscape configurations cover 17 critical fixtures; three additional ON/result
styles cover all ten. The local 760-pair gallery includes scroll/expanded/modal-root images and
visible element rectangles. Synthetic fixtures and inert callbacks are presentation evidence only.
Arabic large-text tab crowding, dense app rows, first-viewport action placement and abrupt locale
continuity remain recorded usability findings for the owner's later manual redesign.

Focused switch/settings tests passed 20 tests. Debug/test/benchmark builds and style passed;
debug lint found one AppBundleLocaleChanges warning in the new debug gallery. That exposed the
release packaging requirement: bundle both supported languages with `enableSplit = false` so the
offline in-app picker does not require a later language download. Final packaging/lint evidence is
recorded in the device record. This is a packaging repair, not a language-transition redesign.

Release R8 passed in 3m 5s when run alone after an earlier concurrent daemon disappearance; failure
logs remain local. Static privacy invariants and six Python negative probes passed. The first Python
probe command used the wrong module import path and failed before executing the probes; running
the test file directly passed all six. No failed attempt is counted as success.

The follow-up guide explains every added code area, its responsibility, testing choice and limits.
The release ledger remains the current source for incomplete accessibility/OEM/participant,
signing/contact/hosting/Play and delivered-build gates. Phase 10 has not begun.

Final bundle-language repair rerun: debug APK, shrunk unsigned release APK, unsigned AAB,
lintDebug and ktlintCheck passed in 1m 48s; lint has zero issues. Static privacy gate passed again.
See [final hashes and scope](../testing/phase-9-final-verification.json). The exact installed debug
APK hash was not captured before the bundle-only rerun; the final host hash is labeled accordingly.

TalkBack follow-up, 12 October: the owner completed the manual spoken-feedback test and reported
that it works in SecureX. This is owner-observed evidence, not an automated semantics result.
No itemized announcement transcript or full language/theme/state matrix was supplied; recheck
those details after the UI redesign. The initial welcome-screen difficulty concerned TalkBack's
selection/activation gestures and is not recorded as a SecureX failure.

### Owner branding refinement — 14 October 2026

Added `SecureXWordmark` and two transparent approved-artwork resources to `core:designsystem`.
`Image` preserves the X's gold instead of applying an icon tint to the whole wordmark. Both source
images use the exact same X geometry/color; the word is dark on light surfaces and white on dark
surfaces. Current masthead uses a dark surface in both themes, therefore both use the white-word
asset. The brand source and active design rules now prohibit the historical light-mode garnet X.

The masthead's outer row is LTR only to anchor the brand physically left. Its inner Back cluster
restores the user's ambient direction. Titles and supporting copy retain locale direction. This
is a small shared-header repair, not the full v3 navigation/layout implementation or Phase 10.
The 112 × 32dp bitmap is independent of font scaling; visible title text still uses typography.
Its accessible name is the existing nontranslatable brand resource.

Debug build, existing unit tests, root style and debug lint passed using the existing low-memory
workflow. Gold-asset pixel inspection passed. No new mirror-of-implementation bitmap unit test was
added; new header/Back geometry, font/inset behavior and spoken announcements still need device
validation. See the [final UI reference audit](../audits/2026-10-14-final-ui-reference-review.md) for
the per-family review, generated evidence and honest limits of the requested 8.5+ UI/UX target.

The separate release build/shrinking gate also passed (4m 36s). Its log is
`output/2026-10-14-wordmark-release.log`; debug/unit/style/lint log is
`output/2026-10-14-wordmark-validation.log`. Device checks remain pending for this header repair.

### Final-reference UI implementation — 14–15 October 2026

The owner authorized implementation after approving the final reference. This remains Phase 9.
ADR-0011 was amended before coding to replace the toolbar with a root Settings utility and focused/
adaptive navigation. The complete code/concept learning record is
[the UI redesign guide](phase-9-ui-redesign.md), also available as
[an offline illustrated HTML guide](phase-9-ui-redesign.html). It covers the shared geometry, native
shell, transient permission search/details, QR confirmation, result/coverage hierarchy, safe actions,
regression tests and the remaining device/participant evidence. The earlier wordmark-only build and
old synthetic UI gallery do not validate this newer implementation.

Final host verification on 15 October passed debug assembly, root style, 182 unit tests (zero
failures/errors/skips), release assembly/R8 and the static release privacy gate. All 15 module debug
lint reports have zero remaining issues after a documented English plural-heuristic false positive
was suppressed at the resource. Six privacy-check regression tests passed. The final APK rebuild
and affected lint follow-up also passed; see the [UI verification record](../testing/phase-9-ui-redesign-verification.json)
for hashes, report paths and evidence limits. The offline guide was visually reviewed at desktop and
narrow widths. No connected phone or configured AVD was available; the new UI still requires the
device, TalkBack, camera/OEM Settings and novice-comprehension checklist in the detailed guide.

## Engineering repair follow-up — 17 October 2026

The [third-cycle repair guide](engineering-repairs-cycle-3.md) explains shared health state,
checked policy construction, stored-code contracts, cancellation/scale tests, architecture guards,
style cleanup and dependency/build integrity. See the [repair review and revised ratings](../audits/2026-10-17-engineering-repair-review.md)
for current evidence and pending device acceptance. Earlier results in this guide retain their dates.

## Engineering cleanup and handset testing · 7 December 2026

The [engineering and handset test record](phase-9-engineering-cleanup-2026-12-07.md)
explains the URL fallback, first-run instrumentation setup and benchmark navigation changes.
It contains the current evidence and the remaining handset and release checks.

## Device scan and Developer options review · 23 November 2026

The [revised gallery](../../new%20designs/app-journeys-2026-11-22/index.html) contains Arabic portrait proposals. The [scan motion study](../../new%20designs/app-journeys-2026-11-22/scan-motion.html) lets a reviewer choose a sample provider stage and pause the sweep. In Compose the existing refresh provider events should select each stage. A completed read can still produce a warning or an unavailable observation. The Home examples distinguish a first scan from a timestamped finding.

On the installed app, open **Device**, run a scan and choose **Scan details**. When USB debugging is the finding shown, the action can read **How to turn off USB debugging**. This opens the Device protection view. The owner reported being directed to Developer options despite already having it enabled. The code sent the standard Android Developer options intent. Device guidance repeated the same instruction as its button, and the navigator had a single launch target.

The revised Android action still requests the public Developer options page first. If Android rejects the launch or has no handler, SecureX tries the phone's general Settings page. An explicit phone-settings action also covers devices that accept the shortcut but land on an unhelpful page. Search there for **USB debugging**, change it if desired, then run an explicit scan to verify. Opening Settings leaves the finding as recorded.

The debug APK built. The three navigator tests passed, including missing-handler and denied-launch fallback. The full unit suite reported two failures in the Arabic and English native gallery fixtures while looking for a historical Device protection disclosure. Network-module lint reported a missing-permission error at the default-network callback. App lint passed on a retry with a 1 GB Gradle heap for that run. The securityscore feature’s lint and tests passed. Browser checks covered all 60 portrait layouts in both themes, stage selection, pause/resume, reduced motion and the narrow preview. Physical verification of the reported Settings landing page is pending because ADB found no connected device. Large text, English reflow and TalkBack for the proposed layouts also remain pending.

### Stage 4A design refinement · 16 December 2026

See the [review and verification record](phase-9-graduation-stage-4a.md#refinement-review--16-december-2026) for the revised native components, feature checks, captures and outstanding phone validation.
