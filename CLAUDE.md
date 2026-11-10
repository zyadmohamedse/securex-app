# SecureX — rules for AI-assisted development

Read [AGENTS.md](AGENTS.md) first. It is the canonical shared instruction file, including the
audit prevention rules and quality gates for future phases. If this older summary differs, AGENTS.md wins.
For remaining phases, also read ADR-0011 and the updated roadmap: category navigation and Actions
preserve existing policies; overall health scoring remains deferred. This is planned, not implemented.

SecureX is a privacy-first Android security-health app (graduation project, later Google Play). Local processing is the default. User-initiated URL phishing detection may require a backend under [ADR-0016](docs/adr/0016-server-backed-url-phishing-detection.md).
The owner is learning Android while building it: every change must be explainable.
Source of truth: Phase 0 / Phase 0.5 planning PDFs, `docs/ROADMAP.md`, `docs/adr/`, `new designs/` (brand kit).

## Working method
- Work one roadmap phase at a time. Before coding: inspect, show the planned changes, list assumptions.
  After coding: build, test, lint, report honestly, and write `docs/learning/phase-N.md`. Never start the next phase automatically.
- Never silently make a major architectural decision. If a request conflicts with Phase 0/0.5 or an ADR, flag it.
- Do not implement, train, download or simulate ML models. ML lives behind detector interfaces (see below).

## Architecture (enforced by Gradle module dependencies)
```
app ──► feature:* ──► core:ui ──► core:designsystem
 │          └──► core:domain ──► core:model        (pure Kotlin, no Android)
 ├──► core:ml ──► core:domain                      (detector implementations; only module allowed an ML runtime)
 └──► core:data ──► core:domain                    (DataStore preferences, per-app language adapter)
core:testing: shared fakes + MainDispatcherRule (testImplementation only)
```
- `core:model`: shared vocabulary (RiskVerdict, Evidence, Verdict, Severity, Confidence, SecurityIssue …). Pure Kotlin.
- `core:domain`: ports (`UrlThreatDetector`, `SmsThreatDetector`), use cases, policies. Pure Kotlin, no `android.*`.
- `core:ml`: detector implementations + `di/DetectorModule` (the single swap point fake → real model).
- `core:data`: storage/platform adapters implementing domain ports (`UserPreferencesRepository`, `AppLanguageController`).
- `feature:*`: presentation only (Screen, ViewModel, UiState, navigation). Features never depend on each other
  or on `core:ml`; cross-feature navigation goes through callbacks wired in `app/.../SecureXNavHost.kt`.
- New modules use the convention plugins in `build-logic/` (`securex.android.feature`, `securex.jvm.library`, …).
  Versions live only in `gradle/libs.versions.toml`.

## Domain rules (Phase 0.5)
- No `SAFE` verdict: use `NO_SIGNIFICANT_RISK`; `UNCERTAIN` is allowed (C-11, S-14).
- Detectors return `ThreatSignal` (evidence); `RiskVerdictPolicy` produces the user-facing `RiskVerdict` (U-05, M-13).
- Never expose probabilities, tensors, tokenizers or model file names outside `core:ml`.
- Severity ≠ confidence. Unassessed checks never count as passing. No score before assessment (D-13).
- Domain returns codes (enums), never user-facing sentences; the UI maps codes to string resources.

## Privacy & security rules
- App network use is limited to flows explicitly covered by an ADR. See ADR-0014 for Network tests and ADR-0016 for planned server-backed URL phishing detection.
- Never log URLs, message text, app inventories, Wi-Fi identifiers or results. Release builds strip `Log.v/d/i`.
- Do not persist raw SMS text or full URLs (query strings, tokens) by default.
- Only the launcher activity is exported; validate every external input.

## UI rules
- Arabic is the default language (`values/`), English in `values-en/`. No hard-coded UI text. RTL must work.
  Language switching uses AppCompat per-app locales (MainActivity is an AppCompatActivity).
- Light and dark palettes (`LightSecureXColors` / `DarkSecureXColors`) share token names; use `on…` tokens for text on
  colored surfaces and `…Text` status shades for text/icons (WCAG 4.5:1). Never hard-code colors in screens.
- Use `core:designsystem` tokens and components (SecureXMasthead, SecureXLeadCard, SecureXNavRow, SecureXNote …).
- No business or security logic in composables. Screens are stateless functions of a `UiState`.

## Testing
- ViewModel tests use `MainDispatcherRule` and fakes from `core:testing`; create the ViewModel inside the test (`by lazy`), after the rule.
- CI (`.github/workflows/android.yml`) runs build, unit tests and lint on every push.

## Commands (Windows, Git Bash)
```bash
export JAVA_HOME="/e/Android/Android Studio/jbr" GRADLE_USER_HOME="E:/Android/gradle-home"
./gradlew assembleDebug                 # build
./gradlew testDebugUnitTest :core:domain:test :core:model:test :core:testing:test   # unit tests
./gradlew lintDebug                     # Android lint
```
