# SecureX code, Android, design and testing audit

Date: 7 October 2026. Scope: current working tree, including uncommitted Phase 3/4 implementation. Review only: no application source changes.

## Judgment and ratings

**Overall: 7.5/10 for the implementation through Phase 4.** The project has a strong, explainable foundation and good separation. It needs targeted correctness, reliability and accessibility fixes plus device validation. A rewrite is not justified by the reviewed code. This rating is a professional assessment, not a measured quality percentage or an arithmetic average of unrelated categories.

| Aspect | /10 | Basis |
|---|---:|---|
| Architecture and separation | 9 | Pure Kotlin domain/model; adapter ports; independent features; app-owned cross-feature navigation. |
| Code hygiene and readability | 8 | Small, focused files and typed outcomes; recent code uses dense expressions, wildcard imports and positional constructors more often. |
| File sizes and organization | 9 | Largest handwritten Kotlin file 226 lines; median 32. No oversized controller or ViewModel. |
| Algorithms and input correctness | 7 | Bounded inputs, conservative rules and host checks; confirmed SMS extraction changes valid URLs. |
| Scalability and maintainability | 8 | Detector replacement and reusable design system are well placed; dependency policy has no independent automated guard. |
| Privacy and security engineering | 8.5 | No INTERNET/READ_SMS; opt-in host-only storage; backup exclusions; no sensitive logging found. Lifecycle/privacy claims still need device verification. |
| Reliability and error handling | 6.5 | History failures and detector failures handled; preference startup/write failures lack a recovery path. |
| UI design and information hierarchy | 7.5 | Consistent brand tokens and conclusion/reasons/actions; SMS results become long and repeat full URL cards. |
| Accessibility and RTL | 6.5 | Mirrored arrows, scalable text, touch sizes and result live region; brand contrast defect and unlabeled history switch. |
| Automated testing and CI | 6.5 | 52 passing tests with meaningful domain/storage cases; no Compose/instrumented tests, no coverage report, narrow Android simulation. |
| Documentation and phase traceability | 8 | ADRs and learning guides exist; README and some teaching material still describe earlier wiring. |
| A/B testing readiness | 2 | No variants, participant results, experiment assignment or analysis protocol found. Not required by the completed roadmap phases; excluded from the overall judgment. |

The overall score assesses implementation quality within the authorized phase scope. It does not claim production readiness, phishing detection accuracy, or completion of future health/network/app-trust features.

## Scope and evidence

Reviewed application/core/feature Kotlin, build conventions and module build scripts, manifests, resource/theme configuration, tests, roadmap, six ADRs, learning guides and the active brand/content/navigation specifications. Inspected the URL/SMS result design reference PNGs. Those PNGs are prototypes, not screenshots of the running Android app.

Inventory: **96 production Kotlin files + 7 convention-plugin Kotlin files**, **4,837 combined lines**, and **17 test files**. Generated `build/` sources are excluded. Twelve handwritten Kotlin files exceed 100 lines; none exceeds 226. The separate ignored `SecureX-ML/` repository is outside this Android-app audit and was not reviewed or modified. Archived designs are not the current UI source of truth.

The Phase 0/0.5 master planning PDFs were not found among the available app-repository planning files. Compliance with them was assessed through their recorded requirements in AGENTS.md, the roadmap and ADRs; independent PDF-to-code traceability remains unverified.

Supporting inventory: CSV (`../../output/audit-source-inventory.csv`). Small reproduction program: AuditProbe.java (`../../output/AuditProbe.java`). It invokes existing compiled domain code; it does not change production behavior.

## Verification

Executed the repository's required debug build, Android unit tests, pure Kotlin tests and lint:

```text
assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test lintDebug
```

The first attempt hit Windows native memory/pagefile exhaustion. Retrying with the existing `tools/low-memory-tests.init.gradle.kts`, one worker, no parallel task execution and a 768 MB Gradle heap succeeded in 1m 5s. No system memory configuration was changed.

- Build: successful.
- Test reports: **52 tests, 0 failures/errors, 0 skipped**, across 17 suites. Some unchanged tasks used existing up-to-date/cache results; this was not a forced rerun of every test.
- Android lint across reports: **0 errors, 4 warnings**. Three CameraX version notifications and one `UseKtx` suggestion. A version notification is not evidence of a vulnerability or a reason to upgrade blindly.
- Merged debug manifest: CAMERA and an app-specific AndroidX receiver permission; **no INTERNET or READ_SMS**. MainActivity is the only exported activity; Compose PreviewActivity is non-exported.
- Source scan: no sensitive application logging found. Release rules strip Log.v/d/i; warn/error logging remains prohibited by project policy.
- Resource key comparison: observed Arabic-only brand/language names are explicitly non-translatable, rather than missing translations.
- Direct domain probes reproduced SMS extraction losses below.
- Direct contrast calculation reproduced the dark brand-tone failure below.

Logs: initial failure (`../../output/audit-gradle.log`), successful verification (`../../output/audit-gradle-low-memory.log`). Lint report: [app report](../../app/build/reports/lint-results-debug.html).

No physical-device, live-camera, TalkBack, process-death, screenshot, performance benchmark or release-build verification was completed. The local ADB server failed to start, so no device status was established. Passing unit tests does not establish detection accuracy. No branch coverage percentage can be stated: no coverage report was generated.

## Prioritized findings

### F1 — P1: Preferences have no startup or write failure recovery

Evidence: `core/data/.../preferences/DataStoreUserPreferencesRepository.kt:25`, `app/.../MainActivityViewModel.kt:33`, `app/.../MainActivity.kt:40`, `feature/settings/.../SettingsViewModel.kt:46`, and `feature/onboarding/.../OnboardingViewModel.kt:18`.

The DataStore flow is mapped directly into startup state with no error handling. Startup has only Loading/Ready, and the splash waits for Ready. A read/corruption exception therefore has no recoverable UI path; an uncaught coroutine failure can terminate the app. Theme/onboarding writes similarly launch without a failure state or retry. This is a confirmed gap in the exception path, not a device-reproduced corruption incident.

Fix: define an explicit startup failure/retry path and typed write errors; preserve cancellation. Choose and document corruption behavior instead of silently resetting all settings. In particular, history consent must stay OFF if it cannot be established. Test read exceptions, write failures and navigation only after successful onboarding persistence. Android documents [DataStore error and corruption handling](https://developer.android.com/topic/libraries/architecture/datastore).

### F2 — P2: SMS extraction changes the URL being assessed

Evidence: `core/domain/.../sms/SmsUrlExtractor.kt:10` and `:15`.

Reproduced by executing the existing compiled extractor:

| Message content | Extracted candidate |
|---|---|
| `example.com?token=ABC#section` | `example.com` |
| `https://example.com/a_(b)` | `https://example.com/a_(b` |
| `https://example.com/reset?` | `https://example.com/reset` |

The parser itself preserves the first URL's query and fragment. The loss happens earlier: the scheme-less regex includes a suffix only when it begins with `/`, and blanket `trimEnd` removes characters that can belong to a real path/query. All three cases report zero omissions. Even though current rules focus on hosts and abstain conservatively, the result is attached to different content, and a future URL detector could analyze the wrong path/query.

Fix: preserve candidate spans and support query/fragment after a bare host. Distinguish surrounding prose punctuation from balanced URL characters; ambiguous cases should be explicit rather than silently rewritten. Add regression cases for bare queries/fragments, balanced parentheses and valid trailing punctuation. Retain bounded extraction and the five-link limit.

### F3 — P2: Dark brand tone uses an inaccessible icon/text shade

Evidence: `core/designsystem/.../component/Tone.kt:22`, `theme/Color.kt`.

`Tone.BRAND` pairs `garnetSoft` with `garnet` in both themes. The dark pair `#A83C58` / `#3A1E28` is **2.47:1**. The already-defined dark `garnetText` (`#EE9DB3`) yields **7.24:1** on that surface. Current NavRow/ChoiceCard consumers use the accent for icons; the public tone contract also permits text. Thus it fails the stated project contract and needs correction even though row titles use the separate ink token.

Fix: use `garnetText` for the accent, then test the actual semantic color pairings in both themes. Normal text requires [4.5:1 contrast](https://www.w3.org/WAI/WCAG22/Understanding/contrast-minimum.html); the project also explicitly requires accessible text/icon status shades.

### F4 — P2: SMS link results omit the canonical destination host

Evidence: `feature/smsscanner/.../SmsScannerScreen.kt:83–88` and `core/ui/.../res/values-en/strings.xml` (`ui_evidence_userinfo_body`).

The standalone URL screen shows destination host and original/analytical forms. SMS displays `link.url` and a generic verdict card only. For `https://google.com@example.com`, the user-info explanation says to check the host shown above, but this flow does not render `example.com` as the destination host. This weakens the explanation for a deception indicator the domain correctly detects.

Fix: render the canonical host for assessed SMS links with the same shared presentation used by URL results, and keep technical URL forms as secondary detail. Add a UI assertion using a user-info URL.

### F5 — P2: History consent switch lacks its own accessible label

Evidence: `feature/settings/.../HistoryScreens.kt:73–80`.

The label/supporting text live in a sibling Column, while Switch is the separately toggleable node. No semantics associates the label with that switch. It can expose state/role without communicating what consent it controls when focused directly. This is a source-level semantics finding; actual TalkBack output remains untested.

Fix: make the labeled Row the single toggleable control with Role.Switch and remove the nested switch click handler, or explicitly label the switch. Verify label, state, focus order and one activation target with a semantics test and TalkBack. See Android's [Compose semantics guidance](https://developer.android.com/develop/ui/compose/accessibility/semantics).

### F6 — P3: Onboarding copy offers choices that do not exist

Evidence: `feature/onboarding/.../SetupScreen.kt` and both localized `strings.xml` files.

The screen says “Choose what to check” and “You can change these choices later,” but its rows are informational, with no selections or saved choices. It also calls planned device/network features “Available checks.” This is a misleading expectation even though their destination screens honestly show placeholders.

Fix the copy to describe the introduction and distinguish available checks from planned checks. No new preference architecture is needed to fix this.

### F7 — P3: CI does not run on every branch push

Evidence: `.github/workflows/android.yml:6–7`.

Push events are filtered to `main`; pull requests also run. The project rules and learning guide say every push. A feature-branch push without a PR receives no check. Either broaden the trigger to match the rule or explicitly revise the documented policy. CI presently checks debug behavior, not release shrinking or device behavior.

### F8 — P3: Documentation still describes earlier production behavior

Evidence: `README.md:11`, Phase 1 teaching flow, and `core/ml/.../fake/FakeSmsThreatDetector.kt` comment.

README reports Phase 2; the roadmap reports Phase 4. Earlier teaching passages still describe the fake detector as current wiring, while DetectorModule now binds both unavailable detectors. Unused legacy fakes also remain in the main source set. They are not currently bound, so this is not evidence of simulated inference in the active app.

Fix current-status documentation, clearly label historical examples, and decide whether old demo fakes should move to test/debug-only code or be removed. Preserve useful test fixtures.

## Structure, hygiene and scalability assessment

The architecture is appropriate for this app: presentation depends inward, domain policies own verdicts, and SMS reuses URL analysis without calling another feature. Gradle currently prevents imports from modules outside each feature's declared classpath. However, the convention plugin does not reject a future developer adding a forbidden dependency; “architecture enforced by Gradle” describes today's graph, not a permanent policy check. A small dependency validation check would protect the boundary as the app grows.

There is no file-size problem. `Cards.kt` at 226 lines is a cohesive component collection; `RiskVerdictView.kt` at 173 lines is a reasonable shared renderer. Splitting every 100-line file would make navigation through the code harder. Review responsibility count and branching before enforcing an arbitrary line limit.

Use cases, parser/rules and storage adapters are separated well. MainDispatcherRule is used in feature ViewModel tests and ViewModels are constructed after rule setup. Models use enums and typed outcomes; screens do not implement security decisions. Camera lifecycle plumbing in a route composable is an Android integration responsibility, not inherently a clean-architecture violation.

Recent implementation is more compressed than the foundation: wildcard imports, multiple statements on a line and long positional model constructors reduce explainability. Prefer named arguments on multi-field security models and normal multiline control flow. This is maintainability work, not a reason to add more architectural layers. ktlint/detekt were explicitly deferred to Phase 9, so their absence is not a broken phase requirement.

Input caps (2,048/6,000 UTF-16 units), a five-link analysis limit and 100-entry history cap keep work bounded. Room insert/trim occurs in a transaction and consent/deletion operations use a mutex. No network, DNS or redirect lookup was found. Rules use explicit domain comparisons rather than naive trusted-name substring decisions.

Performance concerns remain hypotheses: local parsing/regex/rules execute on the caller's Main coroutine; SMS regexes are recompiled during each evaluation; camera frames allocate a fresh byte array and copy pixels individually. These are bounded and there is no benchmark showing a user-visible stall. Profile before optimizing; any real detector must uphold the main-safe interface contract. History composes all 100 rows eagerly, and SMS can compose five full verdict trees: use lazy rendering/compact summaries if measurement or large-text review justifies it.

The limited brand list, mixed-script scope and phrase-rule false positives are documented ADR limitations. Do not represent them as complete reputation, confusable-character or intent detection. Do not alter thresholds/security meaning during a cosmetic refactor.

## Phase-by-phase review

| Phase | Assessment | /10 |
|---|---|---:|
| 0 / 0.5 | Recorded requirements reviewed through roadmap/ADRs; original planning PDFs unavailable. | Not independently rated |
| 1 — Foundation | Strong modular structure, typed vocabulary, correct navigation ownership and ML boundary. Historical fake-flow documentation needs clarification. | 8.5 |
| 2 — Platform | Functional preferences/locales/themes/onboarding; preference failures, dark brand contrast and misleading setup copy remain. | 7 |
| 3 — URL/QR/history | Good parser, conservative policy, redaction, consent and transaction tests. Live camera, permission recovery, repeated shares and lifecycle remain unverified. | 8 |
| 4 — SMS | Reuses domain URL analysis and preserves conservative outcomes; candidate rewriting and destination presentation need correction. | 7 |
| 5 onward | Intentionally unimplemented placeholders; not assessed as completed features. | Not rated |

Each implemented phase has a learning guide, and the roadmap explicitly records pending device and study review. Build completion should not be described as full validation. No next phase was started by this audit.

## Designer assessment

The code consistently uses SecureX tokens, bundled Arabic fonts, mirrored directional vectors and shared cards/notes. Sensitive links receive explicit LTR display in results; SMS text uses content direction. Critical states use words as well as color. The no-score-before-assessment rule is respected.

The app code simplifies the reference designs: the masthead does not recreate the approved wordmark/signal motif/floating lead-card composition, and UNCERTAIN is rendered inline rather than as the distinct screen requested by `CONTENT-AND-STATES.md`. These are design deviations, not proven usability failures. Document/approve the intended simplification before treating design fidelity as complete.

Results currently include engine/policy versions in the primary reading flow. Keep these available under technical details if they do not help users decide. SMS shows the full message and repeats reasons, actions, engine details and privacy footer for every link; a summary with per-link expansion would reduce cognitive load while preserving disclosure. Status-colored feature rows before assessment can also be confused with actual findings; verify their meaning with users.

Small supporting sizes (11 sp) follow the brand, but require actual device review. Large font sizes, landscape, narrow screens, keyboard visibility, mixed Arabic/Latin numbers and timestamps, screen-reader grouping and button wrapping were not visually validated. A code-only review cannot certify their rendering.

## Testing gaps and A/B plan

The existing tests are useful: parser rejection, IDNs, domain boundaries, cancellation, model abstention, invalid/failed/omitted SMS links, share MIME/size restrictions, redaction and actual Room retention are covered. The QR test uses synthetic clean luminance images; it does not test the camera plane adapter, stride/crop/rotation/device behavior. Robolectric share/Room tests use API 28, leaving the supported 26-to-current platform range largely unverified.

Highest-value next checks:

1. Regression tests for F2 and actual color-pair tests for F3.
2. Startup preference error and write-failure tests; onboarding duplicate taps and success-only navigation.
3. Compose tests for host presentation, consent-switch semantics, input/result/clear flows and no analysis before confirmation.
4. Device scenarios: cold/warm/repeated shares, share during onboarding/QR, rotation, process death, tab restoration, camera denial/permanent denial/no rear camera, cancellation and clear during work.
5. Arabic/English × light/dark × large fonts, plus TalkBack and real QR under different orientations/lighting.
6. Before release: release APK/shrinking verification, dependency/release requirements review and measured device performance. Detection-quality evaluation belongs to later real-model work and cannot be replaced by app unit tests.

**No actual A/B testing was performed.** No participants or two implemented alternatives were available. Recommended first experiment: A = current expanded SMS result; B = concise message verdict + coverage + canonical link hosts, with expandable per-link evidence. Keep all security decisions and warnings identical.

Use synthetic messages/URLs and collect no participant message content. Give Arabic and English readers equivalent tasks: identify the true destination, explain why UNCERTAIN is not a pass, identify an omitted check and choose the recommended next step. Counterbalance variant order with different but matched tasks to reduce learning effects. Primary outcome: correct comprehension; secondary outcomes: task completion, time and perceived effort. Begin with a small formative study to find comprehension failures; it cannot establish a statistically reliable winner. A later randomized comparison needs a predeclared minimum meaningful improvement and sample-size plan. Do not add INTERNET permission or remote telemetry to run this study; local moderated observation is sufficient.

## Recommended order of work

Fix F1–F5 within the existing phases, correct copy/docs/CI policy, and complete device/accessibility checks. Then reassess before starting Phase 5 or integrating real models. Preserve the existing module structure and conservative verdict behavior. The core issue is validation and a few concrete defects, not excessive file sizes or a fundamentally wrong architecture.
