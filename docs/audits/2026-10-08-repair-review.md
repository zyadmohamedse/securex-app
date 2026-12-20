# SecureX audit repair review

Date: 8 October 2026. Scope: repair the five priority findings from the 7 October audit and improve
the weaker aspects of the implemented Phases 1–4. Existing uncommitted phase work was preserved.
No Phase 5 implementation, real/simulated ML integration, network permission or destructive data reset.

## Finding closure

| Finding | Repair | Regression evidence |
|---|---|---|
| F1: preference startup/write failures | Explicit startup failure/retry; settings errors; onboarding busy/failure/success-only navigation. Corruption reaches the caller and never silently resets consent. | Startup read/retry/share/cancellation; settings read/write/language failure; onboarding failed/repeated/canceled saves; actual corrupt DataStore file. |
| F2: changed SMS URLs | Preserve bare-domain queries/fragments, URL punctuation and query variants; remove only explicit balanced prose wrappers. | Extraction edge cases and the existing parser/SMS policy suites. |
| F3: dark brand contrast | Map brand tone to `garnetText`; test the actual tone mapping in both palettes. | Semantic foreground/background contrast assertions at 4.5:1. |
| F4: missing destination host | Shared `UrlDestinationView` in URL and SMS results; canonical host and LTR URL text. | Compose deceptive-userinfo result test, with evidence expansion and visible safe actions. |
| F5: consent accessibility | One labeled toggleable row with switch role; disabled on unreadable consent. | Compose labeled switch, one callback, disabled state, Arabic/dark/large-text action and deletion cancellation. |

Implementation is complete; verification results are recorded below. Tests prove specific regression
behavior, not all operating-system, accessibility or security-detection behavior.

## Additional repairs

- Convention plugins reject forbidden production project-module dependencies and production use of
  shared testing fixtures. The app remains the composition root; no new architectural layers.
- Legacy simulation fixtures moved from the main ML source set to test sources. Production uses
  unavailable detectors until later authorized integration.
- Camera luminance copying handles offsets, row/pixel strides and truncated buffers in a tested pure
  helper, with bulk row copying where applicable. No change to QR decoding/rotation policy.
- SMS phrase regexes are compiled once per rules instance, retaining the exact expressions and
  evidence/policy behavior. No thresholds or trusted-domain list changes.
- Compact per-link SMS evidence reduces repetition while keeping decisions, coverage and safe actions
  visible. Engine/policy versions remain available under technical details. Long button labels can wrap.
- Setup copy describes implemented behavior and marks planned checks neutrally. README, roadmap,
  ADR-0007 and learning guides explain current wiring and approved presentation decisions.
- CI covers every branch push/PR and includes release shrinking. JVM crash diagnostics are ignored.
- `AGENTS.md` contains the prevention rules; `CLAUDE.md` points to it. File/function sizes are review
  prompts, not quotas that force unhelpful fragmentation.
- A synthetic, local comprehension-study protocol and blank observation template now exist. The two
  shared renderer modes are available; participant preparation/execution remains a human study task.

## Verification

The complete debug build/unit-test/lint run passed in 5m 55s:

- **78 tests across 23 suites, 0 failures/errors, 0 skipped** (previous audit: 52 tests). Seven are
  Compose interaction/semantics cases. Changed behavior tests executed; unchanged tasks used cache or
  up-to-date results. This is not a forced fresh execution of every historical test.
- **Android lint: 0 errors, 3 warnings**, all CameraX dependency-freshness notices (previous audit: 4).
  The UseKtx issue was fixed. Dependency updates need compatibility validation; these notices are not
  confirmed security defects.
- Merged debug manifest: CAMERA and the app-specific AndroidX receiver permission; no INTERNET or
  READ_SMS. MainActivity is the sole exported activity; PreviewActivity is non-exported. Test-manifest
  dependencies stay in test source sets.
- No sensitive application logging found. Largest handwritten Kotlin file: **227 lines**. Shared
  result rendering remains cohesive at 207 lines; file size is not a reason to add architectural layers.
- ADB started successfully; **no connected device**. No device results are claimed.

- **Release APK build and R8 shrinking: passed**. The release/final-UI/lint run completed in 10m 29s;
  the default configuration cache was stored successfully. The unsigned APK is a local verification
  artifact, not a signed/published Play release. Release manifest contains only MainActivity as an
  exported activity and the same minimal permissions.
- **Compose v2 recheck: all seven UI cases passed again**, with the current StandardTestDispatcher
  based test API. Final unit-test reports still total 78 passing tests, no skips.

- **Architecture guard negative probe: passed**. A temporary init script injected
  `:feature:settings -> :core:data` into `implementation`; configuration failed with the expected
  `Forbidden production dependency` message. No project build file was changed. The probe's Gradle
  failure is the expected rejection, not a broken normal build.

Earlier attempts hit Windows
virtual-memory exhaustion, an interrupted tool session, or a heap too small for dex packaging. Two
invalid imports in a new test were corrected. No system memory settings changed.

Logs live in `output/audit-repair-*.log`. Reproduction uses the repository commands plus one worker,
no parallel execution/configuration cache, in-process Kotlin compilation and the existing low-memory
test init script. These command-line limits do not alter production behavior.

Key evidence: `output/audit-repair-passing-checks.log`,
`output/audit-repair-release-and-final-ui.log`, and `output/audit-repair-architecture-guard.log`.
The release/final-UI run exercised the default configuration cache; the earlier debug run disabled it.

## Rating scope and remaining gates

**Overall implementation reassessment: 8.4/10**, up from 7.5. Ratings assess the reviewed Phases 1–4
code and verified regressions, not production certification. They are an engineering judgment, not
measured percentages or a promise that later phases will score above 8.

| Aspect | Before | After | Basis / limit |
|---|---:|---:|---|
| Architecture and separation | 9 | 9.2 | Existing boundaries plus a production dependency guard. |
| Code hygiene/readability | 8 | 8.5 | Focused error states/helpers, explicit imports in repaired rendering, historical fixtures isolated. Dense legacy expressions remain a review prompt. |
| File sizes/organization | 9 | 9 | Largest file 227 lines; cohesive responsibilities. |
| Algorithms/input correctness | 7 | 8.5 | URL integrity regression tests; bounded work; tested plane bounds/strides; cached unchanged regexes. Detection accuracy and device speed are separate. |
| Scalability/maintainability | 8 | 8.7 | Shared destination presentation, guarded module edges, replaceable adapters and regression gates. |
| Privacy/security engineering | 8.5 | 8.7 | Consent failure stays fail-closed; no silent reset; production simulations removed; unchanged minimal persistence/permissions. Device lifecycle checks pending. |
| Reliability/error handling | 6.5 | 8.5 | Read/write/retry/cancellation states and duplicate-save guards with negative tests. |
| UI information hierarchy | 7.5 | 8.3 | Host-first link fields, expandable evidence/technical versions, visible safe actions, accurate copy and wrapping labels. Visual fidelity and comprehension remain unmeasured. |
| Accessibility/RTL implementation | 6.5 | 8.2 | Actual contrast mapping passes both themes; labeled switch and Arabic/dark/large-text semantics tests. This is not a full WCAG/TalkBack certification. |
| Automated testing/CI | 6.5 | 8.3 | 78 tests, seven UI regressions, all-branch CI and added release gate. No coverage percentage or broad device matrix claimed. |
| Documentation/traceability | 8 | 8.8 | Current status, ADR, phase learning updates and canonical prevention rules. Original planning PDFs unavailable. |
| A/B study readiness | 2 | 7.5 | Defined variants, matched tasks, counterbalanced assignment, safety rubric and private observation template. Participant/device preparation and execution remain. |

All assessed implementation categories exceed 8. A/B readiness improved substantially, but it does
not honestly reach the same evidence level yet. To raise it further, prepare/run the defined study
with participants and document comprehension failures and corrective iterations; code edits cannot
produce that evidence. The original overall rating excluded A/B readiness, and this reassessment
keeps that same scope. Completed participant/A/B validation is **not rated: no results exist**.

Phase reassessment: Phase 1 **9**, Phase 2 **8.5**, Phase 3 **8.3**, Phase 4 **8.4** for implementation.
Their device/study validation remains pending; Phase 0/0.5 PDFs and future phases are not independently rated.

The following remain unverified and cannot honestly be closed by code changes:

1. Physical-device Arabic/English, light/dark, narrow/landscape, large-text and TalkBack review.
2. Real camera/lighting/rotation, permission recovery, repeated shares, onboarding shares,
   tab restoration, cancellation and process-death privacy/lifecycle checks.
3. Device performance measurements; bounded input does not substitute for profiling.
4. Participant comprehension and A/B outcomes. The protocol is preparation, not an experiment result.
5. Independent traceability against the original Phase 0/0.5 PDFs, which were unavailable in this repo.
6. Real detection quality, deliberately deferred to later model work.

The reduced result density is a reasoned design choice, not an A/B-proven improvement. The wordmark
and masthead illustration fidelity still need visual review. Do not label the app release-ready or all
phases fully validated on the strength of unit tests, a build, or a review score.

See [implementation record](../engineering/audit-repairs.md), [prevention rules](../../AGENTS.md), and
[study protocol](../testing/ab-study.md).
