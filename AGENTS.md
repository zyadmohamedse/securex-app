# SecureX — rules for AI-assisted development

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

### UI reference consistency and localization (owner-requested v3 refinement)
- Before redesign implementation, read [`new designs/DESIGN-RULES.md`](new%20designs/DESIGN-RULES.md)
  and the reproducible references in `new designs/redesign-v3-2026-10-12/`. V1/V2 generated images
  are exploratory history; never infer sizing, copy or per-theme layout from them.
- Light/dark versions of the same screen must use one component tree and identical geometry:
  spacing, typography, card/control corners, icon sizes and navigation indicator bounds. Theme
  changes colors only. Use shared design-system components rather than theme-specific screen layouts.
- Keep the SecureX wordmark on the physical left in both Arabic and English, outside the mirrored
  content cluster. Never center or mirror it. RTL/LTR reading order, Back/forward icons, navigation
  order and start alignment adapt to locale; canonical hosts/URLs remain isolated LTR.
- The SecureX X is always identity gold `#FFC629` in both light and dark modes. Only the word's
  foreground adapts to its surface. Do not tint the full logo or substitute garnet for the X.
- Use one selected-navigation indicator component everywhere: normal reference target 64 × 32dp,
  16dp radius; no page-specific shape, scale or padding. Card/control radius targets are 17/11dp.
  Validate these against real Android font scaling/insets; do not equate exported pixels with dp.
- Long translations and large text reflow and grow controls; do not shrink fonts or clip labels.
  Validate Arabic/English, light/dark, narrow/landscape and large-text versions together, including
  nested QR/URL/SMS, permission, device/network and Settings flows. Preserve nonsensitive locale
  navigation/focus continuity without persisting raw content or inventories.
- The references do not amend domain/privacy rules. Proposed Settings placement and focused/adaptive
  navigation require an explicit ADR-0011 update before app implementation and real-device validation.

## Testing
- ViewModel tests use `MainDispatcherRule` and fakes from `core:testing`; create the ViewModel inside the test (`by lazy`), after the rule.
- CI (`.github/workflows/android.yml`) runs build, unit tests and lint on every push.

## Quality gates for every later phase (audit lessons)
- Target a justified rating above 8/10 in each applicable aspect; never invent a score, coverage,
  device result, detection metric or A/B winner to meet that target. Record remaining evidence gaps.
- Treat `docs/audits/2026-10-07-code-audit.md` and `docs/audits/2026-10-08-repair-review.md` as regression context. A phase
  must not reintroduce a closed finding. Repair work stays in the existing phases unless the owner requests another.
- Preference/storage reads need loading, success and recoverable failure states. Writes need busy,
  failure and retry behavior. Navigate only after a successful save; guard repeated taps.
- Propagate CancellationException. Never translate cancelled work into a result or an ordinary error.
  Never print sensitive exceptions or silently reset a corrupt shared preference file. Unreadable consent
  is not permission to store data; preserve OFF-by-default and explicit opt-in at the storage boundary.
- Extraction is not normalization: preserve URL paths, queries, fragments, encodings and valid
  punctuation. Remove only proven surrounding prose delimiters; test balanced parentheses, bare-host
  queries/fragments, distinct query variants, Unicode and limits. Disclose extraction limitations.
- Every URL result, including SMS-extracted links, must show the canonical destination host with
  LTR presentation. Reuse shared components; explanation text must match the fields actually visible.
- Test the color pairs components actually use in both themes. Use `...Text` accents on tinted
  surfaces. Contrast tests must catch token wiring mistakes, not merely assert palette constants.
- Every interactive node needs a meaningful accessible label, role and state. A switch's sibling text
  is not automatically its label: use one labeled toggleable row. Test semantics and disabled states.
- Keep primary result/coverage/safe action visible; technical versions may be expandable. Test
  expanded content as well. Do not hide a critical warning to improve visual density or conversion.
- Copy describes today's behavior. Do not promise choices, stored settings or checks that are not
  implemented. Mark planned features explicitly. Keep README, roadmap, ADRs and learning guides current.
- Module edges are guarded by convention plugins. Do not bypass the guard, add feature-to-feature
  dependencies or place `core:testing` in production. New modules require an explicit allowed-edge rule.
- Prefer named arguments for security/result constructors, explicit imports and normal multiline
  control flow. Review files around 300 lines and functions around 60 lines for mixed responsibilities;
  these are review prompts, not arbitrary splitting quotas. Explain cohesive exceptions.
- Keep work bounded at entry points. Cache immutable regexes, preserve original vs analytical forms,
  and keep CPU-heavy domain work main-safe. Optimize only with evidence; never change verdict policy as
  a performance or formatting cleanup. Test camera buffer bounds/strides independently of QR decoding.
- Add focused regression tests for changed behavior and negative/error/cancellation paths. Include
  Compose semantics/interaction tests for critical controls, result fields and consent. Stateless preview
  fixtures and unit doubles are not model evaluation. No simulated ML in production source sets.
- CI runs on every branch push and PR and verifies debug build, unit tests, lint and release shrinking.
  Use the existing low-memory test script when needed; do not change the user's system memory settings.
- Before calling a phase fully validated, record Arabic/English, light/dark, large-text, narrow/landscape,
  TalkBack, real camera/permissions, repeated-share and rotation/process-death results as applicable.
  JVM UI tests do not replace device checks. Pending checks must be visible in the phase guide.
- A/B studies use matched synthetic tasks, unchanged security decisions, counterbalanced/randomized
  assignment, a predefined comprehension metric and privacy-preserving observations. No raw user
  messages/URLs, remote telemetry or new INTERNET permission. Small pilots do not prove a winner.

## Health and network regression rules (Phases 5–6)
- Read `docs/adr/0008-health-coverage-and-storage.md` and `docs/adr/0009-passive-network-posture.md`.
  Coverage-first reporting is approved; do not invent patch-age cutoffs, OS support status or overall weights.
- Only explicit refresh persists the bounded health snapshot. Failed/unknown checks cannot resolve
  earlier findings; refresh and confirmed health deletion must share serialization. Preserve URL consent.
- Version the coverage policy and distinguish it from an older recorded assessment policy/timestamp.
  New checks missing from old snapshots are unassessed, never retroactively passed.
- Passive network facts refer to the default network only. Do not infer underlying Wi-Fi through VPN,
  exact PSK/EAP strength, router identity, provider trust, app/VPN DNS or every-app traffic protection.
- No network scans, probes, identifiers or extra runtime permissions without a justified capability
  and ADR update. Do not request a sensitive permission merely to complete an old roadmap checkbox.

## Application inspection regression rules (Phase 7)
Phase 7 regression context: read `docs/adr/0010-scoped-application-inspection.md`. Launcher visibility
is partial; requested permission is not granted permission, declared special capability is not
enabled access, reported installer is not trust, and newly visible is not newly installed.
Public enabled-service/admin/listener observations are positive facts only; missing, filtered or
denied observations never establish disabled access. Overlay/install checks remain caller-only.
Keep app identities transient; persist aggregate health codes/counts only. No broad package permission,
durable inventory or background monitoring without a justified ADR and privacy/release review.

## Remaining-phase navigation and action rules (ADR-0011)
- Read `docs/adr/0011-security-navigation-and-action-center.md` and the updated Phase 8–10 roadmap.
  Device / Network / Content are UI categories, not replacement stored domains or a new risk engine.
  Preserve health/verdict policy, stored codes, coverage, timestamps, scope and consent. Content verdicts
  never contribute to device health. Overall health scores/grades remain deferred beyond this plan.
- Implement the planned five labeled destinations with discoverable Settings/Data Controls, Home quick
  analysis and correct tab/back/share ownership. Validate AR/EN large-text labels; the old three-tab
  prototype is historical. Restore only nonsensitive navigation state, never raw content or inventories.
- Actions projects existing findings; it does not create a second mutable truth store. Unknown/error
  cannot resolve an earlier finding. Opening/returning from Settings is not proof of resolution.
  Show observation time and limits, especially historical network findings. Keep missing coverage and
  temporary content guidance separate; no new durable content history, dismiss state or auto-scan.
- A future health timeline is bounded/local/coded and created by successful explicit refresh only.
  Require a real tested migration, atomic snapshot/event writes and serialized health deletion;
  preserve URL consent. No inferred exact change time, raw identifiers or background surveillance.
- Follow `docs/testing/navigation-action-center-study.md`. Research supports the plan, not a claimed
  usability winner. Record participant/device gaps and write each phase's learning guide after coding.

## Commands (Windows, Git Bash)
```bash
export JAVA_HOME="/e/Android/Android Studio/jbr" GRADLE_USER_HOME="E:/Android/gradle-home"
./gradlew assembleDebug                 # build
./gradlew testDebugUnitTest :core:domain:test :core:model:test :core:testing:test   # unit tests
./gradlew lintDebug                     # Android lint
```
