# Phase 1 Learning Guide: Application Foundation

> Read this with the code open. Every link below is a real file. Plan about 3–4 focused sessions.
> Goal: you can explain *what* each part does, *why* it is there, and *how* a tap on "Analyze" becomes a result.

---

## ⏳ Your open homework (deferred to the Phase 3 study review)

You chose to skip the exercises for now. During the Phase 3 study review, answer this nine-step
URL-flow question and the Phase 1 and Phase 2 exercises together, in writing or aloud. Nothing
in this section needs an answer before that review. The questions stay here so they are easy to
find when you are ready.

**Question 1: The URL flow (teach-back).**
Without looking at section 2, explain step by step what happens from the moment you tap
**"Analyze link"** until the result appears on screen. Your answer should mention:
1. Where the text you typed is kept, and why the screen itself makes no decision.
2. What the ViewModel does first, and why it uses `viewModelScope`.
3. What the use case checks, and what happens to an invalid link.
4. Why the use case talks to an *interface* (`UrlThreatDetector`) instead of a class.
5. How Hilt decides which detector to use, and in which file that decision lives.
6. What the unavailable detector returns today, and why local rules never clear an ordinary URL.
7. What `RiskVerdictPolicy` adds, and why the model is not allowed to decide alone.
8. How the result becomes a `UiState`, and what the two possible outcomes are.
9. How the screen shows it, and how the same result appears in Arabic or English.

Then compare your answer with section 2.

**Question 2: The five exercises in section 6.** Do all five; exercise 4 (breaking the rule on purpose) is the most important one.

---

## 1. The big picture in one sentence

**Screens show state, ViewModels hold state, use cases decide, detectors judge, and Hilt connects them.**

```
UrlScannerScreen ──► UrlScannerViewModel ──► AnalyzeUrlUseCase ──► UrlThreatDetector (interface)
   (feature)             (feature)              (core:domain)            ▲
                                                                        │ Hilt binds
                                                              UnavailableUrlThreatDetector (core:ml)
                                                              later: LiteRtUrlThreatDetector
```

---

## 2. Code tour: what happens when you tap "Analyze"

Follow these files in order. This is the most likely question in your defense.

| # | Where | What happens |
|---|---|---|
| 1 | [UrlScannerScreen.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerScreen.kt) | You type a link. Sensitive text lives only in ViewModel memory, not saved state. Tapping Analyze invokes its callback. The screen makes **no security decisions**. |
| 2 | [UrlScannerViewModel.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerViewModel.kt) | `analyze()` launches a coroutine in `viewModelScope`, sets the state to `Loading`, and calls the use case. |
| 3 | [AnalyzeUrlUseCase.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt) | Validates the input (empty? too long? `javascript:`? no host?). An invalid input returns `InvalidInput` and **never reaches the detector**. |
| 4 | [UrlThreatDetector.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/detector/UrlThreatDetector.kt) | The use case calls the **interface**. It does not know which class is behind it. |
| 5 | [DetectorModule.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) | Hilt binds `UnavailableUrlThreatDetector` today; real models are not integrated. |
| 6 | [UnavailableUrlThreatDetector.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/UnavailableUrlThreatDetector.kt) | Reports missing model evidence. Parser/rules and policy perform the available local checks. The original Phase 1 fake now exists only in tests. |
| 7 | [RiskVerdictPolicy.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt) | Turns the signal (evidence) into the final `RiskVerdict`: adds severity and recommended actions. **The model never decides alone.** |
| 8 | back in the ViewModel | The outcome becomes `UrlScannerUiState.Success(result)` or `Error(reason)`. |
| 9 | [RiskVerdictView.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt) | Compose shows the verdict, coverage limits, reasons and next step. [VerdictPresentation.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt) maps codes to Arabic or English. |

**Try it today:** `https://google.com@example.com` produces a local review indicator; an ordinary
`https://example.com` remains UNCERTAIN. Original Phase 1 trigger words apply only to the test fixture,
not the running app. See the Phase 3/4 guides and [audit repairs](audit-repairs.md) for the evolved flow.

---

## 3. Concepts, explained with *our* code

### Modules (Gradle)
A **module** is a separately compiled piece of the app with its own `build.gradle.kts`. A module can only use what it declares as a dependency.

That's why [AndroidFeatureConventionPlugin.kt](../../build-logic/convention/src/main/kotlin/AndroidFeatureConventionPlugin.kt) not listing `core:ml` *physically prevents* screens from touching ML code. The architecture is enforced by the compiler, not just by good intentions.

- **[settings.gradle.kts](../../settings.gradle.kts)** lists all 15 modules.
- **[libs.versions.toml](../../gradle/libs.versions.toml)** is the version catalog: every library version in one place.
- **[build-logic/](../../build-logic/convention/src/main/kotlin/)** holds the convention plugins: shared "recipes", so each module's build file is about 5 lines.

### Layers and the dependency rule
- **Presentation** (`feature:*`): what you see.
- **Domain** (`core:domain`, `core:model`): the rules. It is pure Kotlin with no Android code (see [JvmLibraryConventionPlugin.kt](../../build-logic/convention/src/main/kotlin/JvmLibraryConventionPlugin.kt)).
- **Adapters** (`core:ml`): the replaceable suppliers.
- **The rule:** inner layers never know about outer ones.

### Port and adapter
A **port** is an interface the domain owns (`UrlThreatDetector`). An **adapter** is a class that implements it (`FakeUrlThreatDetector`, later the LiteRT one). It works like a wall socket and plugs: the domain defines the socket shape, and anything matching it can be plugged in.

### Use case
A class that performs **one business action** (`AnalyzeUrlUseCase`). It owns orchestration and validation, so the ViewModel doesn't have to.

### MVVM
- **Model:** the data (`UrlAnalysisResult`).
- **View:** the Compose screen.
- **ViewModel:** holds the screen state and survives screen rotation.

The View *observes* the ViewModel's `StateFlow` and redraws whenever it changes.

### UiState (a sealed interface)
[UrlScannerUiState.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerUiState.kt) lists every possible state: `Idle | Loading | Success | Error`. Because it is `sealed`, the compiler forces the screen to handle every case (look at the `when (uiState)` block), and impossible combinations like "loading and error" cannot exist.

### Coroutines
- A `suspend fun` can pause (for example, while a model runs) without freezing the screen.
- `viewModelScope.launch { }` starts that work and cancels it automatically when the screen is closed.
- The use case re-throws `CancellationException` so cancellation works correctly.

### Dependency injection (Hilt)
Classes **ask** for what they need in their constructor (`@Inject constructor(...)`) instead of creating it themselves. Hilt builds the objects and hands them over:
- `@HiltAndroidApp` ([SecureXApplication.kt](../../app/src/main/kotlin/com/securex/SecureXApplication.kt)) starts Hilt.
- `@AndroidEntryPoint` ([MainActivity.kt](../../app/src/main/kotlin/com/securex/MainActivity.kt)) lets the activity receive objects.
- `@HiltViewModel` creates ViewModels.
- `@Binds` decides which implementation fills an interface.

**Benefit:** tests pass in a `TestDetector` and the app passes in the fake, while the production code stays identical.

### Navigation (type-safe)
- Each screen has a `@Serializable` route object, for example `UrlScannerDestination`.
- [SecureXNavHost.kt](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt) is the map of all screens.
- Features expose callbacks (`onOpenUrlScanner`) and **never navigate to each other directly** (Phase 0 D-11).
- [TopLevelDestination.kt](../../app/src/main/kotlin/com/securex/navigation/TopLevelDestination.kt) defines the 3 tabs and keeps a separate history per tab.

### Compose and the design system
- A `@Composable` function describes UI *for a given state*. When the state changes, Compose redraws only what changed (this is called *recomposition*).
- [core/designsystem](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/) turns `new designs/assets/tokens/tokens.json` into code: colors, type scale (IBM Plex Sans Arabic), spacing, radii and components.

### Arabic first, and RTL
- `values/strings.xml` is **Arabic** (the default), and `values-en/strings.xml` is English. Android picks one based on the phone's language.
- `android:supportsRtl="true"` together with Compose mirrors the layout automatically.
- Arrows use `autoMirrored` so they flip direction in Arabic.
- The domain returns **codes** (e.g. `Verdict.PHISHING`), never sentences. That is what makes translation possible.

### Privacy by construction ([AndroidManifest.xml](../../app/src/main/AndroidManifest.xml))
- There is **no INTERNET permission**. We verified the *merged* release manifest: no library added one.
- Backups are disabled, through both `data_extraction_rules.xml` and `backup_rules.xml`.
- Only `MainActivity` is exported.
- Release builds strip debug logging ([proguard-rules.pro](../../app/proguard-rules.pro)), and R8 shrinks the APK from 13 MB to 1.6 MB.

---

## 4. Tests: what they prove

| Test | Proves |
|---|---|
| [AnalyzeUrlUseCaseTest](../../core/domain/src/test/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCaseTest.kt) | Invalid input never reaches the detector, and a crashing detector becomes an explicit failure rather than a fake result. |
| [RiskVerdictPolicyTest](../../core/domain/src/test/kotlin/com/securex/core/domain/policy/RiskVerdictPolicyTest.kt) | Every verdict gets an action, phishing is high severity, and the development label survives. |
| [FakeUrlThreatDetectorTest](../../core/ml/src/test/kotlin/com/securex/core/ml/fake/FakeUrlThreatDetectorTest.kt) | The fake is honest (UNCERTAIN by default) and its trigger words work. |
| [UrlScannerViewModelTest](../../feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/UrlScannerViewModelTest.kt) | State goes `Idle → Loading → Success`, and errors are typed. |

Note that the domain tests run **without a phone or emulator**, because the domain is pure Kotlin.

---

## 5. Defense Q&A (Phase 1)

**Q: Why so many modules?**
Each one is a boundary the compiler enforces. Features can't touch the ML module and the domain can't touch Android. That's verifiable, which "we promise to be careful" isn't. Convention plugins keep each module's build file to about 5 lines.

**Q: How do you swap the fake detector for the real model?**
Write `LiteRtUrlThreatDetector` in `core:ml` and change one `@Binds` line in `DetectorModule`. The screen, ViewModel and use case don't change. Tests already prove the use case works with any detector.

**Q: Why doesn't the ML model decide the verdict?**
Models make mistakes and produce uncalibrated scores. The model provides *evidence* (`ThreatSignal`), and a versioned, testable policy decides what the user sees. That lets us combine model output with rule-based evidence, control false positives, and explain results (Phase 0.5, U-05).

**Q: Why is there no "SAFE" result?**
No detector can guarantee safety. Claiming it would be dishonest and dangerous. We say "No significant risk detected", and we can say "Inconclusive" (C-11, S-14).

**Q: Prove the app is private.**
Show the merged manifest: there is no INTERNET permission, so Android itself blocks network access. Backups are disabled, release logs are stripped, and only one component is exported.

**Q: What is a coroutine, and why use one here?**
It's a lightweight way to run work without blocking the screen. Analysis may take time, especially with a real model, so it suspends instead of freezing the UI. `viewModelScope` cancels it automatically if the user leaves.

**Q: What happens if the detector crashes?**
The use case catches the exception and returns `AnalysisFailed`. The screen shows "The analysis could not be completed." We never show a made-up result. This is tested.

**Q: How does Arabic support work?**
Arabic strings are the default resources and English is in `values-en`. Compose mirrors the layout for RTL. The domain produces codes that the UI translates, and the font (IBM Plex Sans Arabic) covers both scripts.

---

## 6. Exercises (do them yourself; Claude reviews)

1. **Design-system power.** In [Color.kt](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Color.kt), change `gold` to another color and run the app. Every lead card changes. Revert it.
2. **New evidence type, end to end.**
   - Add `SUSPICIOUS_KEYWORD` to `EvidenceType`.
   - Extend a test-only fixture; never bind simulated detection in the app.
   - Add Arabic and English titles in `core/ui` strings, then extend `VerdictPresentation.kt`. The compiler will tell you where, because `when` must be exhaustive.
3. **Write a test.** In `AnalyzeUrlUseCaseTest`, add a case proving `"HTTPS://EXAMPLE.COM"` is accepted.
4. **Break the rule on purpose.**
   - In `UrlScannerViewModel.kt`, add `import com.securex.core.ml.UnavailableUrlThreatDetector` and build.
   - Read the error, then delete the line.
   - Explain in one sentence why this error is a *good* thing.
   - The production adapter belongs behind a domain port. Adding a forbidden `core:ml` production
     dependency is also rejected by the convention-plugin guard. Historical fakes live only in tests.
5. **Teach-back.** Explain section 2 (the 9 steps) aloud or in writing, in your own words, without looking.

---

## 7. Glossary
- **APK:** the installable app file.
- **R8:** shrinks and optimizes release builds.
- **Lint:** static analysis of the code and resources.
- **Hilt / Dagger:** the dependency-injection library and the code generator behind it.
- **KSP:** the compiler plugin that generates Hilt's code.
- **StateFlow:** an observable value holder.
- **Edge-to-edge:** the app draws behind the status and navigation bars.
- **RTL:** right-to-left layout.

## Android Studio source verification repair — 18 October 2026

Android Studio sync requested 91 library source JARs and the Gradle 9.8.0 source ZIP.
Their compiled dependencies were already recorded, but source archives need their own
SHA-256 entries. Gradle's report said checksums were missing, not mismatched.

Each cached source archive was hashed and compared with its official HTTPS repository's
SHA-256 sidecar or downloaded bytes before adding its exact artifact entry to
`gradle/verification-metadata.xml`. All 92 matched. All 1,280 previously reviewed artifact
entries remain unchanged, and no trust exemptions or verification bypasses were added.
The [source review record](../testing/android-studio-source-verification.json) records
the origins and hashes and links the previous and repaired metadata hashes. The older
origin report describes the earlier metadata; it is not a full review of the new file.

This illustrates why a command-line build can succeed while IDE sync fails: the IDE
also resolves source archives for library browsing and debugging. On future dependency
updates, review newly requested source archives too. Do not blindly approve all hashes
or disable verification. After the repair, use **File > Sync Project with Gradle Files**,
select the `app` run configuration and the intended emulator or connected phone, then Run.

Verification: all 92 official-origin comparisons, eight existing integrity-checker
regression tests and strict Gradle resolution of all 92 source artifacts passed. The
source resolution used isolated configurations so both coroutines versions were checked,
including the older version that ordinary conflict resolution would replace. Debug build,
Android unit-test tasks, domain/model/testing JVM tests and debug lint passed through
`tools/verify.ps1` with strict verification, offline mode and a 512 MB Gradle heap.
Gradle reported 895 tasks: 15 executed and 880 up-to-date; this is not a claim that cached
tests or lint analyses were freshly rerun. Logs are in `output/ide-sources-strict.log`
and `output/tmp/ide-sync-repair-retry/Focused.log`.

An initial combined host check crashed with a Java native memory allocation failure;
the sequential smaller-heap retry passed. An initial source-check harness also needed
online resolution and separate configurations for different versions of the same module.
Neither failure required weakening verification. No system memory settings were changed.
No Android Studio UI sync or device run is claimed here.

### Source verification follow-up — 18 October 2026

A subsequent IDE sync exposed 28 more missing source checksums. The first repair covered
only the artifacts in its failure report, not every source the IDE could request. The
follow-up inspected cached source archives for component versions already present in the
verification metadata and found 282 additional entries, including all 28 reported files.
All 282 matched official repository checksums or bytes before being added; all 1,372
previous entries were preserved. Sample source archives shared by Kotlin multiplatform
modules were checked against the filenames/URLs published in their module metadata.

The [follow-up origin record](../testing/android-studio-source-verification-followup.json)
records each artifact and its origin. This is a review of currently cached sources for
known component versions, not a guarantee about future dependency updates or source
archives that have not been requested. Strict verification remains enabled without
wildcard trust rules. App code, dependency versions and lockfiles were not changed by
this repair. Resync Android Studio after the checksum additions.

The owner then supplied a separate Groovy 4.0.33 failure. Both the source JAR and
`.module` file matched Maven Central. Gradle resolution also required Groovy BOM
`.module` and `.pom` metadata; both were independently verified before addition.
See the [Groovy review](../testing/android-studio-groovy-verification.json) and
[BOM review](../testing/android-studio-groovy-bom-verification.json). The latter records
the final metadata hash after all additions. All 1,658 entries are accounted for by the
original and incremental origin-review records.

Strict Gradle resolution passed for 345 directly named source/metadata artifacts,
including all 28 newly reported source files and both requested Groovy files; required
BOM metadata was verified during resolution. The 31 cross-module sample archives were
verified against their published HTTPS origins separately and are not claimed as covered
by this direct-classifier Gradle fixture. Eight integrity-checker regression tests passed.
The temporary fixture needed Guava's JVM variant and the Plugin Portal for build-plugin
sources; these adjustments were limited to the fixture, not app repository configuration.
The strict check log is `output/ide-sources-groovy-strict.log`.

The final debug build, Android unit-test tasks, domain/model/testing JVM tests and debug
lint passed through the low-memory script with strict verification, offline mode and a
512 MB heap. Gradle reported 899 tasks: 15 executed and 884 up-to-date. This does not
claim fresh execution of cached tests/lint. The log and invocation record are under
`output/tmp/ide-sync-followup/`; the final BOM review links this validation. Android
Studio UI sync and emulator/phone launch remain owner checks.

### Bundled Groovy family follow-up — 18 October 2026

The next IDE request was `groovy-ant:4.0.33`. Earlier cached-source checks only inspected
component versions already present in the verification file, so they missed additional
Groovy modules bundled inside the Gradle distribution. The correction enumerated all
11 `groovy*-4.0.33.jar` libraries in the installed Gradle 9.8.0 distribution and reviewed
each library's source JAR, `.module` metadata and POM against Maven Central. Any existing
cached bytes were compared too. This added 31 verified entries, including the two
reported `groovy-ant` files; all 1,658 earlier entries were preserved.

The [bundled Groovy review](../testing/android-studio-groovy-family-verification.json)
records the final metadata hash and each origin. Strict Gradle resolution passed for
378 directly named artifacts, including the complete bundled Groovy source/metadata set
and the previously checked sources. The log is `output/ide-groovy-family-strict.log`.
Eight integrity-checker regression tests passed. Verification remains strict with no
trust exemptions, and no app code, dependency versions or lockfiles were changed.
This covers the installed distribution's Groovy family, not every possible future
IDE dependency. Android Studio UI sync and device launch remain owner checks.

The final debug build, unit-test tasks and debug lint passed with strict verification,
offline mode and the existing low-memory script using a 512 MB heap. Gradle reported
899 tasks: 15 executed and 884 up-to-date; cached tests/lint were not freshly rerun.
The invocation record and log are under `output/tmp/ide-groovy-family/` and linked from
the bundled Groovy review.

### Android Studio copied-classpath locking repair — 18 October 2026

The later `debugRuntimeClasspathCopy` failure was dependency locking, not checksum
verification. AGP 9.4.1's `ModelBuilder.buildProjectGraphModel` copies the runtime classpath
and substitutes external modules with project dependencies to discover project variants.
Gradle 9.8.0 copies the resolution strategy too, so that transient configuration inherits
locking under a new name without corresponding saved lock state. Ordinary build tasks do
not request this IDE model, which explains why earlier CLI builds passed.

The shared policy now lives in `gradle/dependency-locking.gradle.kts`. Normal builds and
CI keep `STRICT`. Only requests explicitly marked with either Android IDE model property
use `DEFAULT`, which still enforces existing lock versions but permits the temporary
copies without inventing persisted lock IDs. A separate before-resolution guard requires
saved state for the original selected classpath, including when its listener is copied.
Missing real classpath locks therefore still fail during sync. This distinction follows
the [documented Gradle locking modes](https://docs.gradle.org/9.8.0/userguide/dependency_locking.html).
Temporary copied graphs do not acquire independent version locks in IDE mode; ordinary
application classpaths retain their saved constraints. Checksums stay enabled throughout.
No dependency versions, lockfiles or application behavior were changed by this repair.

`tools/test_dependency_locking.py` applies the actual policy to local synthetic Maven
artifacts. Command-line strict mode and both IDE model flags passed checks for valid
locks, missing original lock state, incompatible locked versions, repeated copies and
copies made after original resolution. CI now runs this regression; the local logs are
under `output/tmp/dependency-locking-regression/`. The initial synthetic fixture needed
a consumable project variant before it could represent AGP's project substitutions.

A separate Tooling API probe requested the real app's debug `ProjectGraph` twice and
its full `VariantDependencies` model with v2 IDE flags, offline mode and strict checksum
verification. All passed; see `output/ide-lock-model-check.log`. This verifies the actual
AGP model path that previously failed, while Android Studio UI completion and device
launch remain owner checks. The probe's initial full-model request lacked required
boolean parameters; initializing those parameters fixed the test client.

The debug build, Android unit-test tasks, domain/model/testing JVM tests and debug lint
passed with strict checksums, offline mode and the existing 512 MB verification setup.
The combined host invocation failed only its style task on one new overlong build-script
line; after wrapping that line, the focused style invocation passed. Host tasks were
mostly up-to-date, so these results do not claim fresh cached-test/lint execution.
Logs are under `output/tmp/ide-locking-host/` and `output/tmp/ide-locking-style/`.
The new regression script is portable across Windows and CI's Java executable names;
Linux execution remains CI evidence rather than a local result.

The final strict lock-completeness gate also passed for all selected classpaths in the
main and included builds, including debug/release/test graphs. No lock state was written.
See the [locking repair verification](../testing/android-studio-locking-verification.json)
for the policy hash, model and regression results, host-gate limits and successful
style/lock-completeness invocations.

### IDE memory defaults and Javadoc verification — 18 October 2026

Android Studio's subsequent 20:58 sync failed because its Gradle JVM ran out of native
memory, not because a task was marked `UP-TO-DATE`, `SKIPPED` or `NO-SOURCE`. The IDE log
reported a disappearing daemon, and `hs_err_pid2300.log` identified failed native
allocation with a 3 GB maximum heap and only 76 MB of available pagefile capacity at the
crash. CLI checks had used explicit smaller limits, which did not change Studio's old
project defaults. The project now defaults to a 512 MB heap, two active processors,
Serial GC, one worker, serial build/model execution and in-process Kotlin compilation.
These are project settings only; Windows RAM/pagefile settings were not changed. The
tradeoff is less concurrency, which can make builds slower. No device result is implied.

The next reported failure listed nine `-javadoc.jar` archives for
`:benchmark:benchmarkRuntimeClasspathCopy`. Sources and Javadoc are different artifacts
and each needs its own checksum. The follow-up reviewed all cached Javadoc archives for
component versions already in the verification file, finding 28 missing entries including
all nine reported files. All matched their official HTTPS origins before addition. All
1,689 previous entries were preserved and no trust exemptions were added. See the
[Javadoc origin review](../testing/android-studio-javadoc-verification.json).

An expanded Tooling API probe requested the real `ProjectGraph` and `VariantDependencies`
models for all 32 Android module/variant pairs, including the benchmark module, with
`additionalArtifactsInModel=true`. All passed offline with strict checksum verification
and the actual new project JVM/worker defaults; no JVM/worker overrides were supplied
by the probe. The log is `output/ide-all-models-javadoc.log`. This covers cached artifacts
available on this machine; it does not certify future downloads, complete availability
of every optional documentation archive, Android Studio's UI or emulator/phone launch.
Eight integrity-checker regression tests also passed.

The final debug build, unit-test tasks, lint and Kotlin style gate passed with strict
verification through `tools/verify.ps1`, offline mode and a 512 MB heap. Gradle reported
900 tasks: 16 executed and 884 up-to-date; cached tests/lint were not freshly rerun.
The log and invocation record are under `output/tmp/ide-javadoc-host/`; the Javadoc
review links this evidence and hashes the new project properties.

### Online IDE documentation review — 18 October 2026

The next sync downloaded three more Google Maven Javadocs: AndroidX Test core 1.5.0,
extension JUnit 1.1.5 and test-services storage 1.4.2. Each matched the official repository
before its checksum was added. The preceding offline model probe could verify cached
artifacts but could not discover archives downloaded later; its successful result was
not proof that all online IDE downloads were covered.

This follow-up requested all 32 Android module/variant `ProjectGraph` and
`VariantDependencies` model pairs online, with source/Javadoc/sample artifacts requested
and strict verification enabled. Blocked configurations exposed additional archives in
successive batches. Each batch was independently compared with official repository hashes
or bytes before updating metadata and rerunning the model probe. Twelve batches added
61 more archives beyond the three reported Javadocs. No checksum failures were ignored,
and app code, dependency versions, lockfiles and verification modes were unchanged.

The final online model probe passed all 32 pairs, including `:benchmark:benchmark`, using
the project's existing low-memory defaults. All 1,717 previously recorded entries were
preserved; the metadata now has 1,781 accounted-for artifact entries. The [online sync
verification record](../testing/android-studio-online-sync-verification.json) links the
incremental origin reports and records the final metadata hash. The final model log is
`output/ide-all-models-online.log`; per-batch logs are retained under `output/`.
Eight integrity-checker regression tests passed. These checks cover current repository
responses and dependency versions; optional missing documentation can remain unavailable.
Android Studio UI completion and emulator/phone launch remain owner checks.

The online-review follow-up's final debug build, unit-test tasks and debug lint also
passed with strict verification and the existing 512 MB verification script. Gradle
reported 899 tasks: 15 executed and 884 up-to-date. Cached tests/lint were not freshly
rerun. The invocation record and log are under `output/tmp/ide-online-host/` and linked
from the online sync verification record.
