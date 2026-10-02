# SecureX — Build & Learning Roadmap

> Living document. First written 2026-10-01 after reading **Phase 0 (Master Planning)** and
> **Phase 0.5 (Detection & Threat Specification)**. It turns those decisions into an ordered
> build plan and pairs each build step with what you need to learn to defend it.
>
> Status: **Phase 2 implemented (2026-10-02).** Phase 1 and Phase 2 homework (teach-back + exercises)
> are open in `docs/learning/`. Palette updated to "Black Gold + Garnet" with accessible text shades.
> Decisions D1–D7 approved. The brand kit in `new designs/` makes Arabic the default language and
> defines no dark palette yet, so Phase 1 is light-only (dark theme moves to Phase 2).
>
> Repository layout: this folder is the **app repo**. `SecureX-ML/` (inside this folder) is a
> **separate git repo** for the Python model work and is ignored by the app repo's `.gitignore`.
> Finished model packages (section 5) get copied into `core/ml` when they are integrated.

---

## 0. How we work

**Roles** (from Phase 0, §26): you are the product owner and the learner. Claude Code is the
implementation engineer. Claude does not redesign the architecture or define security policy
on its own. When a new instruction conflicts with Phase 0/0.5, Claude flags it and you decide.

**The loop for every phase**

1. **Propose:** Claude inspects the repo, shows the exact changes, and lists assumptions and conflicts.
2. **Decide:** you approve or change the decisions.
3. **Build:** Claude implements in small commits. Build, tests and lint must pass, and failures are reported, never hidden.
4. **Learn:** Claude writes `docs/learning/phase-N.md`, which contains a code tour, the concepts used, defense Q&A and 2–4 exercises for you to do yourself.
5. **Teach-back:** you explain the main flow back in your own words, and Claude corrects any gaps.
6. **Close:** the phase ends there. The next phase never starts automatically. (This follows Phase 0's "understand before merge" rule.)

---

## 1. Where we are

| Item | State |
|---|---|
| Phase 0 / 0.5 planning | Complete (the two PDFs). These are the source of truth. |
| Repository | Only `design/` exists: branding (v3 "signal mark" icon + wordmark) and 18 UI concept boards. No Android project and no git yet. |
| Machine | No JDK, no Android SDK, no Android Studio. **C: has 0.2 GB free and E: has 5.7 GB free**, so the app cannot be built yet. See Step 0. |
| ML models | You are building them in parallel. The app is built against interfaces, and the models plug in later (section 5). |

---

## 2. The architecture on one page

### 2.1 Three layers and one rule

```
PRESENTATION   Compose screens · ViewModels · UiState            feature:*
      │  depends on ↓
DOMAIN         models · use cases · ports (interfaces)           core:model, core:domain   (pure Kotlin, no Android)
      ▲  implemented by
ADAPTERS       ML runtime · Android APIs · Room · DataStore      core:ml (later: core:data …)
```

**The rule:** dependencies point *inward*. The domain never knows about Android, databases or
TensorFlow Lite. Each adapter *implements* an interface that the domain defines.

**Plain-language version:** the domain is the brain and the rulebook. It says "I need someone
who can judge a URL" (an interface) without caring who does it. Adapters are the suppliers: a
fake today, a LiteRT model tomorrow. Screens only talk to the brain.

### 2.2 Modules created in Phase 1

| Module | Kind | Responsibility |
|---|---|---|
| `app` | Android app | App shell: Hilt application, `MainActivity`, root navigation, bottom bar. |
| `core:model` | pure Kotlin | Shared security vocabulary: `Verdict`, `Severity`, `Confidence`, `Evidence`, `RiskVerdict`, `SecurityDomain`, `SecurityIssue`, `CapabilityAvailability`, `CheckOutcome` … |
| `core:domain` | pure Kotlin | **Ports** (`UrlThreatDetector`, `SmsThreatDetector`), **use cases** (`AnalyzeUrlUseCase`) and **policy** (`RiskVerdictPolicy`). |
| `core:ml` | Android lib | **The ML slot.** Phase 1 holds the fake detectors plus the Hilt binding. Later it holds the LiteRT adapters, preprocessors and model files. It is the *only* module that will ever depend on an ML runtime. |
| `core:designsystem` | Android lib | SecureX theme: colors from the brand, signal colors (safe/caution/risk/info/neutral), type, spacing, shapes, base components. |
| `core:ui` | Android lib | Shared composables that understand domain models, for example the verdict card and the feature placeholder. |
| `feature:home` | feature | **Health** tab (dashboard). Placeholder in Phase 1. |
| `feature:analyze` | feature | **Analyze** tab hub that launches URL, SMS and Wi-Fi. |
| `feature:settings` | feature | **Settings** tab. Placeholder. |
| `feature:urlscanner` | feature | URL analyzer. **The full demo flow is built in Phase 1.** QR joins it in Phase 3. |
| `feature:smsscanner` | feature | SMS analyzer. Placeholder. |
| `feature:wifianalyzer` | feature | Wi-Fi / network posture. Placeholder. |
| `feature:permissioninspector` | feature | Privacy + application trust. Placeholder. |
| `feature:securityscore` | feature | Security health breakdown. Placeholder. |
| `feature:awareness` | feature | Security tips. Placeholder (see decision D3). |

**Deferred until they have real content** (avoids empty modules):

| Module | Arrives in | Purpose |
|---|---|---|
| `core:data` | Phase 2 ✅ (DataStore) / Phase 3 (Room) | Persistence. |
| `core:security` | Phase 3 (moved from 2) | Redaction and the logging policy. |
| `core:common` | Phase 3 | Dispatchers, shared utilities. |
| `core:testing` | Phase 2 ✅ | Shared fakes and fixtures. |

**Dependency graph** (the compiler enforces it):

```
app ──► feature:* ──► core:ui ──► core:designsystem
 │          │    └──► core:domain ──► core:model
 │          └───────► core:model
 └──► core:ml ──► core:domain ──► core:model
```

Feature modules do **not** depend on `core:ml`. If a screen tries to `import` anything from the ML
module, the build fails. That is the architecture enforcing itself, and it makes a strong point
in the defense.

### 2.3 The ML slot (where your models will go)

```
UrlScannerScreen ─► UrlScannerViewModel ─► AnalyzeUrlUseCase ─► UrlThreatDetector   (interface, core:domain)
                                                                      ▲
                                             core:ml binds exactly ONE implementation:
                                               Phase 1:  FakeUrlThreatDetector   (clearly labeled DEVELOPMENT STUB)
                                               Later:    LiteRtUrlThreatDetector (preprocessor + .tflite model)
```

Swapping the fake for the real model means adding one new class in `core:ml` and changing one
line in `core:ml/.../di/DetectorModule.kt`. The screen, ViewModel and use case do not change.
This is Phase 0's "swap test".

The detector returns a `ThreatSignal`, which is *evidence*. `RiskVerdictPolicy` in the domain
turns that evidence into the user-facing `RiskVerdict`. This implements Phase 0.5 **U-05/M-13**:
the model provides evidence and the policy owns the verdict. The UI never sees probabilities,
tensors, tokenizers or model file names.

---

## 3. Decisions to confirm before Phase 1

Your Phase 1 prompt and your Phase 0/0.5 documents disagree in a few places. The prompt also
says *"do not silently make major architectural decisions"*, so each one is listed here with a
recommendation.

| # | Topic | Prompt says | Phase 0 / 0.5 says | Recommendation |
|---|---|---|---|---|
| D1 | Navigation | Placeholder screens for 7 features | **D-08 (LOCKED):** 3 tabs (Health / Analyze / Settings). **D-09:** URL quick action on the dashboard. The UI concepts match. | **3-tab shell**, with all 7 screens reachable inside it. Health links to Score, Permissions, Wi-Fi, Tips and "Analyze a link". Analyze links to URL, SMS and Wi-Fi. Both documents are satisfied. |
| D2 | Verdict names | `SAFE / SUSPICIOUS / PHISHING / UNKNOWN` ("such as") | **C-11 / U-08:** never promise absolute safety. **S-14 / C-10:** UNCERTAIN is allowed. | `NO_SIGNIFICANT_RISK / SUSPICIOUS / PHISHING / UNCERTAIN`. This keeps the same meaning without promising safety. |
| D3 | Awareness feed | Feature #7 | Phase 0 §14: deferred, with education embedded in explanations instead | Create a **cheap placeholder now** and decide the content later. If kept, the content should be bundled offline bilingual tips with no network feed. Update the Phase 0 record either way. |
| D4 | Module list | `core/common, model, ui, designsystem, data, security` | Phase 0 §14 includes a `:domain` module | **Add** `core:domain`: SMS must reuse URL analysis (S-06) without features calling each other (D-11). **Add** `core:ml` to isolate the ML runtime. **Defer** `common/data/security` until they have content. **Add** `feature:analyze` + `feature:settings` for the tabs. |
| D5 | minSdk | not stated | Deferred to an ADR (D-18) | **26 (Android 8.0), provisional**, recorded in ADR-0002. It covers almost all active devices, includes the security APIs we need, has native `java.time`, and supports a vector-only adaptive app icon. It is a one-line change later. targetSdk/compileSdk will be **36** (the Play requirement from Phase 0.5). |
| D6 | applicationId | not stated | not stated | `com.securex.app` for now. **It becomes permanent once uploaded to Play**, so it must be finalized before the first upload. |
| D7 | Arabic | not mentioned for Phase 1 | **D-02 (LOCKED):** first-class, not an afterthought | English + Arabic strings and RTL support **from day one**. No hard-coded UI text, and the domain returns *codes*, not sentences, so the UI can translate them. |
| — | Error state | `Error(message: String)` | Arabic support | `Error(reason)` as a typed enum, translated by the UI through string resources. |
| — | Device Protection | no module | One of the 4 health domains (§0.5.6) | Gap noted. It gets a home in Phase 5 (likely the health/score feature). |

---

## 4. The roadmap

Each phase lists what gets built, which Phase 0/0.5 decisions it implements, what you learn, and when it is done.

### Step 0: Your machine and repository (you, roughly 1–2 hours)

1. **Free disk space.** Get C: to at least 10 GB free. Windows itself needs this, and Android Studio
   writes caches to `C:\Users\…\AppData` even when installed elsewhere. Get E: to at least 20 GB free.
   Claude can run a read-only scan that shows which folders use the most space.
2. **Install Android Studio** (latest stable, from developer.android.com/studio). In the setup
   wizard, set the **SDK location to `E:\Android\Sdk`**.
3. Set the Windows user environment variable **`GRADLE_USER_HOME = E:\Android\gradle-home`**. This
   keeps the multi-GB Gradle cache off C:.
4. **Use your Android phone instead of the emulator.** The emulator costs about 6–8 GB of disk and
   3–4 GB of RAM, and you have 15 GB of RAM. To enable USB debugging, go to Settings → About phone →
   tap *Build number* 7 times → Developer options → *USB debugging*. A real phone is needed later
   anyway for Wi-Fi and permission testing.
5. Create a **private GitHub repository** as a backup. With an almost-full C: drive, losing work is a real risk.
6. Tell Claude "Step 0 done". Claude then verifies the toolchain from the terminal (JDK, SDK, and `adb` seeing your phone).

### Phase 1: Application foundation (the current prompt)

* **Build:**
  * Gradle multi-module setup with a version catalog and convention plugins.
  * Hilt, Navigation Compose (type-safe routes), and the 3-tab shell.
  * A theme based on your brand colors.
  * 7 placeholder screens plus the hub and Settings.
  * The core domain models, the detector ports with fakes, and the full URL demo flow.
  * Unit tests.
  * `CLAUDE.md` (architecture rules that every future AI session must follow).
  * ADR-0001 (architecture and modules), ADR-0002 (minSdk), ADR-0003 (ML boundary).
  * `docs/learning/phase-1.md`.
* **Privacy from day one:** the app declares **no INTERNET permission** (so it is provably offline),
  backups are disabled, and debug logging is stripped from release builds.
* **Implements:** D-10, D-11, D-15, U-05, C-01…C-15 (vocabulary), D-08/D-09 (navigation), D-02 (Arabic).
* **You learn:** how to read Kotlin, Gradle modules and the version catalog, Compose basics
  (composables, state, recomposition), ViewModel + StateFlow + UiState, coroutines (`suspend`,
  `viewModelScope`), dependency injection with Hilt, navigation, and the dependency rule.
* **Done when:** `assembleDebug`, `test` and `lint` all pass, the app runs on your phone, and you can
  explain the URL flow end to end.

### Phase 2: Platform foundation (design, language, settings) ✅ done 2026-10-02

> **As built:** onboarding, Settings with six sub-screens, DataStore, per-app language, light/dark
> theme, splash, CI. **Moved:** `core:security` → Phase 3 (nothing sensitive stored yet);
> ktlint/detekt → Phase 9. See ADR-0004.

* **Build:**
  * A design-system pass based on the concepts: type scale, bundled fonts with Arabic support, signal colors and components.
  * Arabic localization, RTL, and an in-app language switch.
  * DataStore for theme, language, onboarding and consent.
  * The Settings screen (concept 17) and the first-run setup (concepts 02 and 06).
  * `core:security` (redaction and the logging policy).
  * Static analysis with ktlint/detekt, and optionally a GitHub Actions build.
* **Implements:** D-02, Phase 0 §10 (visual direction), §23 (privacy).
* **You learn:** design tokens, localization and RTL, DataStore + Flow, Android resources, and privacy engineering basics.

### Phase 3: URL + QR analyzer (complete except the model)

* **Build:**
  * URL parse, validate and normalize, keeping the original and analytical forms distinct (U-06).
  * Deterministic and heuristic evidence:
    * an IP-address host
    * punycode/IDN and mixed-script lookalikes
    * deep subdomains
    * `@` tricks
    * an unusual port
    * shorteners
    * brand words outside their real domain
  * Risk policy v1 (versioned).
  * A result screen with three explanation layers (U-09, concept 05).
  * Entry paths:
    * paste
    * Android "Share to SecureX"
    * a local clipboard suggestion
    * QR codes via CameraX
  * The QR decoder choice gets its own ADR: ZXing or ML Kit bundled, a privacy and size trade-off.
  * Non-URL QR content reported honestly (U-13).
  * Optional redacted history in Room that respects U-12 (no raw query strings or tokens).
  * `core:security` (redaction, logging policy), moved here from Phase 2.
  * History, Data controls and "Clear history" (with confirmation) become real.
* **You learn:** URL anatomy and phishing techniques, homoglyph attacks, intents and exported
  components, CameraX, Room basics, and testing a policy.

### Phase 4: SMS analyzer (complete except the model)

* **Build:**
  * Paste and Share-in input with **no READ_SMS** (S-20…S-22), and conservative normalization.
  * URLs found in a message reuse `AnalyzeUrlUseCase` (S-06).
  * Explainable bilingual evidence tags: urgency, OTP request, credential request, payment pressure, impersonation and suspicious link.
  * An abstain/UNCERTAIN result (S-14).
  * The result screen (concept 15).
  * Message text is never persisted (S-17, S-18).
* **You learn:** social-engineering tactics, Arabic text in Unicode (diacritics and normalization
  pitfalls), Play's SMS policy, and the trade-off between rules and ML.

### Phase 5: Security Health engine + Device Protection + Dashboard

* **Build:**
  * `CapabilityAvailability` kept separate from `CheckOutcome` (C-12, C-13).
  * Device checks: secure lock screen, Android version and patch age, developer options/ADB.
  * Findings stored in Room as `SecurityIssue`.
  * `CalculateSecurityHealth`: deterministic and versioned, **no score before assessment** (D-13), with coverage visible.
  * The `RunSecurityHealthRefresh` orchestrator (D-15, concept 03).
  * The real Dashboard (concepts 01/18), the issue detail screen (concept 14), and the "Security score" breakdown.
* **You learn:** Android system APIs, orchestration with partial failure, Room relations and
  migrations, and scenario tests for scoring policy.

### Phase 6: Network / Wi-Fi posture

* **Build:**
  * A capability matrix by API level.
  * A runtime-permission flow (location / `NEARBY_WIFI_DEVICES`) that degrades gracefully.
  * Checks for:
    * open or weak security type
    * captive portal
    * validated connectivity
    * VPN and private-DNS state, where Android exposes them
  * **No Evil-Twin or MITM claims** (N-07, N-08).
  * The screen from concept 12.
* **You learn:** runtime permissions, `ConnectivityManager`, the Wi-Fi security protocols
  (Open/WEP/WPA2/WPA3), and how to word security uncertainty honestly.

### Phase 7: Permission Inspector / Application Trust

* **Build:**
  * A package-visibility ADR: `<queries>` versus `QUERY_ALL_PACKAGES`, which is a release gate (A-11).
  * Permission clusters.
  * Special access: accessibility, overlay, device admin, notification listener, and install-unknown-apps.
  * Install source (API 30+).
  * New-app detection, using WorkManager only if it is justified.
  * Findings in the Privacy and App Trust domains (concepts 11, 13).
  * The app never says "malware detected" (A-17).
* **You learn:** the Android permission model, PackageManager, special app access, background
  limits and WorkManager.

### Phase 8: Timeline, score presentation, awareness

* **Build:**
  * A redacted `TimelineEvent` and "Recent changes" on the dashboard (concept 16).
  * Score presentation (grade, phrase or number), decided by testing with real users rather than guessing.
  * Awareness content if D3 keeps it.
* **You learn:** event modeling, data retention, and UX validation.

### ML track (in parallel; you lead, Claude integrates)

For each model (URL first, then SMS):

1. You deliver a **model package** (section 5).
2. Claude builds the adapter in `core:ml`: a Kotlin preprocessor, a LiteRT runner, and the mapping from model output to `ThreatSignal`.
3. **Parity test:** the same golden inputs must give the same preprocessed tensors and outputs in Python and in Kotlin.
4. **On-device benchmark:** latency p50/p95, peak memory, model load time and APK size.
5. Swap the Hilt binding. The UI does not change.
6. Update the model card and the "Models & policy versions" entry in Settings.

The earliest useful point is after Phase 3 (URL) and Phase 4 (SMS). A raw adapter can be plugged in any time after Phase 1.

### Phase 9: Quality, hardening, release preparation

* Instrumented and UI tests.
* An OWASP MASVS review and an audit of exported components.
* R8 configuration.
* A baseline profile.
* Accessibility checks (TalkBack, large fonts).
* An RTL check and a low-end device test.
* A privacy policy page.
* The Play **Data Safety** answers.
* App signing.
* Internal and then closed testing tracks.

### Phase 10: Graduation package

* Report chapters mapped to the ADRs and learning docs.
* Architecture diagrams.
* ML experiment logs and metrics.
* A demo script with prepared inputs.
* Defense rehearsal using the question bank (section 7).

> **Deadline:** if your defense date is close, the cut order is: Phase 8 extras → Phase 7 scope
> (reduce to permission clusters) → Wi-Fi extras. URL, SMS, Health and the ML integration are the
> academic core (D-03: quality over feature count).

---

## 5. ML handoff contract (what your model work must produce)

This is what lets your models "just attach" later. Every item can be prepared now, while you train.

| Deliverable | Content |
|---|---|
| `model.tflite` | LiteRT is the default runtime (Phase 0 §21). ONNX only if an ADR justifies it. State the quantization used (fp32/fp16/int8). |
| `io_spec.json` | Input tensor name, shape and dtype (for example `int32[1, 256]`), the output tensors, and **the order of the classes**. |
| `preprocessing_spec.md` + version id | Every step from the raw string to the tensor, in exact order, plus any vocab or tokenizer files. It must be reproducible in Kotlin. |
| `thresholds.json` | How a raw score maps to a class and to a `Confidence` of LOW/MEDIUM/HIGH. Chosen on the **validation** set, never the test set. |
| `golden_vectors.json` | 50–200 examples, each with the raw input, the expected preprocessed tensor and the expected output from Python. These drive the Android parity test. |
| `model_card.md` | Task, classes, datasets and their licenses, and a split strategy that avoids leakage (URL: split by domain; SMS: remove near-duplicates). Test metrics: precision, recall, F1, PR-AUC and FPR at the chosen threshold. **Separate Arabic, English and mixed slices for SMS** (S-08, S-10). Known failure cases. |

**Practical advice while you train** (this does not choose your model):

1. **Export early.** In week 1, export a tiny untrained version of your architecture to `.tflite`
   and run it on a phone. Unsupported ops are the most common late surprise.
2. **Preprocessing must be portable.** For URLs, character-level encoding or hand-written lexical
   features are easy to reproduce in Kotlin. For SMS, the **tokenizer is the biggest integration
   risk**. Choose a model whose tokenizer is either embedded in the model's metadata (supported by
   on-device text-classifier tooling) or simple enough to port and verify with golden vectors.
   Avoid ops that need the heavy "Select TF ops" runtime unless you accept the size cost.
3. **The model gives evidence and does not decide.** Deliver scores and thresholds. The app's
   policy combines them with rule-based evidence (U-05).
4. **Report honestly** (Phase 0 §02). Measured numbers, including weak ones, plus an improvement plan.

---

## 6. Learning kit

### 6.1 Kotlin reading kit

These are the constructs you will see in Phase 1:

`val` / `var` · `fun` · `class` · `data class` · `enum class` · `sealed interface` · `object` / `data object` ·
`interface` · nullable types `String?` with `?.` and `?:` · `when` · lambdas `{ x -> … }` ·
extension functions · `suspend fun` · annotations (`@Inject`, `@HiltViewModel`, `@Composable`) ·
generics `List<Evidence>` · `StateFlow<T>`.

Each one is explained with examples taken from *our* code in `docs/learning/phase-1.md`.

### 6.2 Recommended resources (pick units just-in-time, not the whole course)

- **Android Basics with Compose** (official, free): developer.android.com/courses/android-basics-compose
- **Now in Android** (Google's reference app). SecureX's module structure follows the same ideas: github.com/android/nowinandroid
- **Kotlin tour**: kotlinlang.org/docs/kotlin-tour-welcome.html

### 6.3 Exercises (Phase 1 examples)

1. Change the brand primary color token once and watch every screen update. This teaches what a design system is for.
2. Add a new `EvidenceType`, make the fake detector return it, and show it in English and Arabic. This teaches the path from model to UI and how translation works.
3. Add a new trigger to the fake detector and write a unit test for it. This teaches use-case testing.
4. **Break the rule on purpose:** import something from `core:ml` inside `feature:urlscanner` and read the compile error. This teaches how module boundaries enforce the architecture.

---

## 7. Defense question bank (seed; grows every phase)

1. Why native Kotlin + Compose and not Flutter or React Native?
2. Explain MVVM using your URL screen.
3. What is Clean Architecture, and how does your project *enforce* it rather than just follow it?
4. What is dependency injection? Why Hilt? How do you swap the fake detector for the real model?
5. Walk us through everything that happens after the user taps **Analyze**.
6. Where is the ML model? What happens if it fails or is unsure?
7. Why doesn't the model decide the verdict directly?
8. How do you guarantee privacy? *(Show the manifest: no INTERNET permission.)*
9. Why don't you read the SMS inbox automatically?
10. Why can't SecureX scan all files like an antivirus?
11. How is the security score calculated, and why is there no score before the first check?
12. How did you evaluate your models? Why do false positives matter so much in security?
13. How does Arabic support work technically, in the UI and in the model evaluation?
14. How do you test the app?

Each learning doc adds answers written in plain language.

---

## 8. Release path

**Google Play (after graduation, or before if time allows):**

- A developer account (one-time fee).
- **New personal accounts must run a closed test with a minimum number of testers (currently 12) for 14 days** before production. Re-check the current rule.
- A privacy policy URL. A GitHub Pages page is enough.
- The Data Safety form. If we stay offline, we can honestly declare that no data is collected or shared.
- Target API 36.
- Declarations for restricted permissions (`QUERY_ALL_PACKAGES`).
- Play App Signing.

**Name check:** "SecureX" was the name of a Cisco security product (retired 2024). Before the
public launch, check trademark and store-name conflicts, and consider a distinctive store listing name.

**Apple / iOS (honest assessment):**

- Kotlin + Compose for Android does **not** run on iOS as-is.
- Several SecureX features are **impossible on iOS** because Apple does not allow them:
  - inspecting other apps' permissions or listing installed apps
  - detailed Wi-Fi security info
  - device posture beyond basics
- Some features are possible on iOS: URL/QR analysis, and SMS filtering through Apple's Message Filter extension. An iOS SecureX would be a smaller, different product.
- **What we do now to keep the door open:** `core:model` and `core:domain` are pure Kotlin with no
  Android code, so they can later become Kotlin Multiplatform modules shared with an iOS app.
- iOS must not influence V1 scope.

---

## 9. Top risks

| Risk | Mitigation |
|---|---|
| Machine cannot build (disk, toolchain) | Step 0 before any code. |
| ML timeline slips | The app works with labeled fakes, so the demo never blocks. The defense still needs real metrics, so start export tests early. |
| SMS tokenizer parity (Python vs Kotlin) | Golden-vector parity tests. Choose a tokenizer strategy early. |
| Play policy (package visibility, SMS) | Already designed around it (share/paste, release gates). Revalidate before release. |
| Scope creep near the deadline | Cut order in section 4. D-03. |
| AI-generated code drifting from the architecture | `CLAUDE.md` rules, ADRs, and module boundaries that the compiler enforces. |
