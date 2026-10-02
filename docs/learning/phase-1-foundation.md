# Phase 1 Learning Guide: Application Foundation

> Read this with the code open. Every link below is a real file. Plan about 3–4 focused sessions.
> Goal: you can explain *what* each part does, *why* it is there, and *how* a tap on "Analyze" becomes a result.

---

## ⏳ Your open homework (carried into Phase 2)

You chose to do these together with the Phase 2 exercises. Answer them in your own words, in
writing or aloud, and send them to Claude for review.

**Question 1: The URL flow (teach-back).**
Without looking at section 2, explain step by step what happens from the moment you tap
**"Analyze link"** until the result appears on screen. Your answer should mention:
1. Where the text you typed is kept, and why the screen itself makes no decision.
2. What the ViewModel does first, and why it uses `viewModelScope`.
3. What the use case checks, and what happens to an invalid link.
4. Why the use case talks to an *interface* (`UrlThreatDetector`) instead of a class.
5. How Hilt decides which detector to use, and in which file that decision lives.
6. What the fake detector returns, and why its default answer is "uncertain".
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
                                                              FakeUrlThreatDetector (core:ml)
                                                              later: LiteRtUrlThreatDetector
```

---

## 2. Code tour: what happens when you tap "Analyze"

Follow these files in order. This is the most likely question in your defense.

| # | Where | What happens |
|---|---|---|
| 1 | [UrlScannerScreen.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerScreen.kt) | You type a link. The text lives in `rememberSaveable` (pure UI state). Tapping the button calls `onAnalyze(input)`. The screen makes **no decisions**. |
| 2 | [UrlScannerViewModel.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/UrlScannerViewModel.kt) | `analyze()` launches a coroutine in `viewModelScope`, sets the state to `Loading`, and calls the use case. |
| 3 | [AnalyzeUrlUseCase.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt) | Validates the input (empty? too long? `javascript:`? no host?). An invalid input returns `InvalidInput` and **never reaches the detector**. |
| 4 | [UrlThreatDetector.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/detector/UrlThreatDetector.kt) | The use case calls the **interface**. It does not know which class is behind it. |
| 5 | [DetectorModule.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) | Hilt looks up which class implements the interface: currently `FakeUrlThreatDetector`. |
| 6 | [FakeDetection.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/fake/FakeDetection.kt) | Waits 700 ms (so you can see Loading), then returns a `ThreatSignal` labeled `DEVELOPMENT_STUB`. |
| 7 | [RiskVerdictPolicy.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt) | Turns the signal (evidence) into the final `RiskVerdict`: adds severity and recommended actions. **The model never decides alone.** |
| 8 | back in the ViewModel | The outcome becomes `UrlScannerUiState.Success(result)` or `Error(reason)`. |
| 9 | [RiskVerdictView.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt) | Compose redraws: the development label, the verdict, the reasons and the next step. [VerdictPresentation.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt) turns codes into Arabic or English text. |

**Try it:** type `https://test-phishing.example.com`, `test-suspicious`, `test-clean`, `test-error`, or any normal link (→ UNCERTAIN).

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
   - Make `FakeDetection` add it when the input contains `test-suspicious`.
   - Add Arabic and English titles in `core/ui` strings, then extend `VerdictPresentation.kt`. The compiler will tell you where, because `when` must be exhaustive.
3. **Write a test.** In `AnalyzeUrlUseCaseTest`, add a case proving `"HTTPS://EXAMPLE.COM"` is accepted.
4. **Break the rule on purpose.**
   - In `UrlScannerViewModel.kt`, add `import com.securex.core.ml.fake.FakeUrlThreatDetector` and build.
   - Read the error, then delete the line.
   - Explain in one sentence why this error is a *good* thing.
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
