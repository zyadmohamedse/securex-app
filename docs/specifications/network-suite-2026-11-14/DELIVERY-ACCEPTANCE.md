# Delivery sequence and acceptance evidence

**Proposed Phase 9 extension, 2026-11-14.** This is the work order for [SPEC.md](SPEC.md) and [FEATURES.md](FEATURES.md), not a claim of completed implementation. Do not start Phase 10. Keep existing dirty work intact; inspect status before editing and report only this task's changes.

## 1. Ordered slices

Each slice starts with inspected targets, planned changes, assumptions and gate status. It ends with usable localized UI, focused tests, host verification, a reviewable diff and a Phase 9 learning update. Documentation/interface/spike progress may proceed while a dependent production capability is gated. Do not block safe foundational work waiting for an unspecified provider, and do not enable the provider-dependent result screen with synthetic output.

| Slice | Concrete work and existing targets | Completion / stop gate |
|---|---|---|
| S0 — record decisions | Review D1–D7; write dated ADR amendments for accepted scope only; resolve four-root migration and Settings on Home; create capability gate/evidence matrix | Do not alter accepted ADR decisions by implication. D1 visual direction is owner-selected; engineering forwarding/discovery/provider limits remain proposals requiring their explicit decision records. No network capability enabled. |
| S1 — safe contracts and access | Add typed ports/models, shared operation coordinator, consent/readiness reducers and test fakes in existing modules. Extend `SetupScreen`, onboarding navigation, Settings navigator and Network route. Move touched platform Wi-Fi display reads out of composables with API guards | No new network I/O. Existing flows, grants, app-control activation, save-before-navigation and consent defaults pass. Existing active probes use the same diagnostic gate. |
| S2 — factual Wi-Fi/DNS presentation | Reuse provider/policy, add per-field availability and guide states; implement exact Settings outcomes/fallback text. Active DNS only after D6 amendment; passive and existing HTTPS behavior independently usable | No new risk engine or attack inference. Pre29/pre31 compatibility, consent, TLS, cancellation and network-change tests pass. |
| S3 — discovery compatibility spike then adapter | Verify Network-scoped NSD/public SDK/API behavior and bounded connect classification on controlled owned Wi-Fi; implement approved F1 behind capability gate | D2 signed off; bounds/privacy documented. Unsupported platforms/modes honestly unavailable. No broad scan substituted for an unsupported scoped API. |
| S4 — forwarding dependency spike | Firestack first, exact source/toolchain/license/ABIs; keep spike debug-only. Use existing service and `LocalTunnelEngine` boundary. Verify protect/bind, policy-before-egress, accounting, DNS, IPv6, failure and limits | Evidence in DEPENDENCY-READINESS is still pending until actually collected. Failed candidate does not ship. No ad hoc native TCP/IP stack, unreviewed second VPN or live production fake. |
| S5 — controller and firewall transition hardening | Add committed/pending durability, generations, explicit intent/effective state, mode transitions, stop/recovery and boot migration tests around `AndroidInternetFirewall`, `InternetFirewallService`, `FirewallRuleStore`, `FirewallBootReceiver` | Preserve existing rule semantics and v1/v2 migration; no monitor restart from stored firewall flag. Post-establish failure and failed-stop-save behavior have truthful states. No blanket catch-and-success. |
| S6 — observation and optional combined mode | After engine gate, connect bounded accumulators, UI rates, app details and optional DNS association. Start with monitor-only plus existing discard mode. Enable combined mode only after D3 policy/attribution gates | UID package completeness cannot be assumed. Unsupported combined mode is visibly unavailable. No rule enforcement regression or fake forwarded totals. |
| S7 — real endpoint/client contract | Finalize D5 origin/privacy/cost/deployment and server protocol; implement capped speed/public-IP clients and parser tests using fixtures, then run controlled deployment acceptance | Before actual endpoint approval, only adapters/tests and unavailable feature states complete. Endpoint mocks do not satisfy deployment. No app secret, free API substitution or undisclosed fallback. |
| S8 — compose suite and navigate | Bind all approved functional states to Network Overview/Activity/Tools and focused routes, correct single header, four roots/Settings on Home after ADR0011 amendment | Existing shared-intake/back/history behavior, accessible actions and critical results remain correct. No unfinished controls disguised as working features. |
| S9 — Astra visual pass | Inspect all four boards, apply owner header/guide amendments first; reuse shared tokens, produce native render comparison gallery and test whole state matrix | Functional contracts fixed first. Exact reference claim requires native screenshot/device evidence and listed deviations, not image-generation output. |

S4 may be researched while S1–S3 proceed, but no production engine migration depends on an unreviewed spike. Within this task, do not spawn further agents or change model settings unless explicitly authorized by the owner. A code implementer may reorganize cohesive files; may not change policy, native engine, endpoint, permission or storage architecture as an undocumented convenience.

## 2. Definition of capability readiness

Track each capability as `NotImplemented`, `DebugSpike`, `ImplementedUnavailable`, `HostVerified`, `DeviceVerified` and `ReleaseApproved` in the learning guide; do not collapse these into one green Done. Include exact revision, build variant, Android/API/device and evidence path. No aggregate score substitutes for missing evidence.

Production navigation hides unimplemented unreleased tools. An already exposed tool whose runtime prerequisites fail remains visible with a truthful unavailable/error action. Debug builds can show explicitly labeled prototypes with test-only fixture data. The injected production implementation returns typed unavailable where a gate is closed; it never substitutes a successful fake. No runtime remote switch, remote-configurable origin or automatic download is introduced.

Allowed initial shipping combinations are unchanged discard firewall and existing probes plus independently approved tools. Monitor-only requires successful forwarding evidence; combined blocking+monitoring requires its additional accepted policy and ownership evidence. A closed forwarding gate does not remove the existing app control or claim it observes transmitted bytes.

## 3. Regression test ownership

| Layer | Existing tests to preserve/extend | New behavior evidence |
|---|---|---|
| Pure domain/model | `NetworkPosturePolicyTest`, `NetworkProbeConsentTest`; shared health/consent policy tests | Coordinator admission/cleanup, epoch invalidation, versioned consent, traffic policy, capped arithmetic and request validation. No Android imports. |
| Android data | `core/data/src/test/kotlin/com/securex/core/data/health/NetworkPostureProviderTest.kt`, `WifiSecurityMappingTest.kt`, `NetworkFactIsolationTest.kt`, `NetworkProbeAdapterTest.kt`, `NetworkActiveProbeTest.kt` | API branches, exact fixed requests, denial/unsupported facts, DNS worker guard, discovery scope/bounds, cancellation/late response, endpoint parser/status/caps. |
| Firewall | `core/data/src/test/kotlin/com/securex/core/data/network/FirewallRulesTest.kt`, `FirewallServiceStopTest.kt`, `DiscardTunnelTest.kt` in the same `core:data` test package | Store migration, missing-file default, uncommitted restore refusal, mode safety, queue/generation, engine close/restore, stop-save failure, fake protected dialer denied egress. Actual native enforcement is a device gate. |
| Presentation | `feature/wifianalyzer/src/test/kotlin/com/securex/feature/wifianalyzer/NetworkTestSessionTest.kt`, `NetworkPostureViewModelTest.kt`, `InternetAccessViewModelTest.kt`, `NetworkRepairTest.kt`, `NetworkScreenTest.kt`, render/presentation/numbering tests | Every tool state, wrong-epoch suppression, all four VPN intent states, zero/partial/denied results, disabled semantics, effective-vs-pending rules, no restart from recomposition/rotation. |
| Onboarding/settings | `feature/onboarding/src/test/kotlin/com/securex/feature/onboarding/OnboardingViewModelTest.kt`, `ConsumerOnboardingTest.kt`; app `HealthSettingsNavigatorTest`, `InspectorSettingsNavigatorTest` | Optional grants/skip, upgrade, save failure, exact app URI, fallback category instructions, false rationale handling, no prompt on resume, no auto-start after OS return/process death. |
| Shell | `app/src/test/kotlin/com/securex/ui/NavigationShellTest.kt`; `app/src/androidTest/kotlin/com/securex/ReleaseNavigationDeviceTest.kt` | Four roots, labeled Home Settings/Data Controls, former Settings destination migration, root/detail Back, share ownership, empty restored sensitive detail, RTL/large labels. |

New test names should reflect behavior rather than mirror implementation fields. Place reusable fakes in `core:testing`, imported only as testImplementation. Construct ViewModels inside tests after `MainDispatcherRule` initialization. Add positive, negative/error and cancellation cases. Do not replace real API compatibility tests with a single mocked happy path.

## 4. Commands and host gates

Read `tools/verify.ps1` before invoking it; use its supported parameters and existing low-memory controls. Inspected Host suite includes `assembleDebug`, `testDebugUnitTest`, pure tests in `:core:domain`, `:core:model`, `:core:security` and `:core:testing`, plus `:build-logic:convention:test`, `:core:domain:jacocoTestReport`, `lintDebug` and `ktlintCheck`. Release suite includes `assembleRelease`. Run the applicable suite, then inspect its reports and exit codes. Do not change the user's system memory or suppress a failing gate broadly.

Equivalent Gradle commands, using the repository's Windows/Git Bash environment:

```bash
export JAVA_HOME="/e/Android/Android Studio/jbr" GRADLE_USER_HOME="E:/Android/gradle-home"
./gradlew assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:security:test :core:testing:test lintDebug ktlintCheck
./gradlew assembleRelease
```

Run focused tests during development, then required suites once the slice is ready. Repeat only for new changes/failures. Preserve CI on every branch push and PR; final release shrinking must include the selected engine artifact and all shipped ABIs if any. Dependency locks/verification origins and notices are part of the gate, not disabled to download a convenient AAR. Unsigned or debug-signed release assembly is not evidence of a signed production install; report signing and device gaps accurately.

## 5. Physical and platform acceptance matrix

Record a result per applicable row as passed/failed/not run with date and evidence. Synthetic test data is mandatory for shareable screenshots; no real user traffic inventory/addresses in reports.

| Dimension | Required cases |
|---|---|
| Platform | API26/28 legacy tool branches; API29 attribution minimum; API31 Wi-Fi security; API33 notification/NSD; target36 on API37. Target37 is a separate migration. Include real OEM Settings behavior on Pixel and Samsung or document the absent device. |
| Visual/accessibility | All N01–N12 screens, Arabic/English, light/dark identical geometry, 320dp/narrow, baseline390dp, landscape, 1.3x/2.0x text, TalkBack labels/roles/state/order, 48dp targets, contrast of actual token pairings. |
| Lifecycle | Rotate during slow requests, genuine app background, navigation away, process death, boot, force stop, notification denial, VPN revoke/replacement, 30 start/stop/transition cycles, late callbacks and failed restore. |
| Network | Wi-Fi, cellular, metered/unknown meter, offline, captive portal, client isolation, another VPN, Private DNS, IPv4/IPv6/dual stack, IPv6-only/NAT64 if supported, loss/handover, DNS failure and TLS rejection. |
| Privacy/consent | No automatic request on opening tool/setup, wrong/outdated/unreadable consent, explicit ownership scope, no raw logs/files/notifications, withdrawal immediately stops observation, health clear preserves URL consent and rule state, rules contain only authorized selected packages. |
| Forwarding | Source/pin matches artifact; pre-egress rules; protect/bind false denies egress; live revisions close affected flows; unknown/shared UID limits; public API owner proof; DNS preserved; native memory/FD bounds; 4KiB/16KiB page-size devices. |
| External services | Actual reviewed origin, certificate/redirect/header/body contracts, deployment/log retention, IPv4/IPv6 ingress, upload acknowledgment, rate limits, actual counted capped data and no automatic replay. |

Tests involving external networks or devices use networks the tester owns or is authorized to test. Limit packet captures to controlled synthetic endpoints and remove raw identifiers from durable acceptance artifacts. Do not claim a failed probe proves absence or compromise.

## 6. Proposed performance budgets and evidence

These are **PROPOSED targets**, not measurements or permission to alter security policy. Use a named representative low/mid-range physical Android device and release-like build; record baseline, protocol and result.

- Tool cancellation UI under 250ms; close owned I/O under1s where platform supports it. Explicitly record resolver worker exceptions to hard deadlines.
- Main-thread work avoids packet processing, DNS/parsing and app inventory/icon decoding. UI publications at most once/second during monitoring; interaction should remain responsive under the hard flow/metadata limits.
- Metadata <=16MiB plus engine buffers <=64MiB, inventory <=2MiB, forwarding flows <=1,024. Show peak measurements and how the hard limit is enforced, including native allocations/copies.
- Idle monitor screen-closed study: 30min idle baseline and30min monitor, same device/network/screen/workload. Report CPU, memory, FDs and battery observation with method; do not invent a universal battery percentage from short noisy runs.
- Controlled throughput study: matched 5 runs without/with monitor per supported protocol/family, same endpoint/network and fixed capped payload. Report medians and ranges. Proposed overhead review target <=15% median throughput loss and <=20ms added median HTTP response time; investigate deviations, do not silently relax bounds or claim all networks match.
- After30 repeated session transitions, FD count returns within a documented stable baseline band and no accumulating threads/native buffers. Memory may have runtime caching; demonstrate bounded steady behavior rather than requiring an impossible exact heap equality.

If a target fails, record the cause, user consequence and corrective action or explicit release hold. Performance work cannot weaken unknown-UID rules, network consent, IPv6 coverage or failure reporting merely to improve a benchmark.

## 7. Learning and final handoff evidence

Update `docs/engineering/phase-9.md` with a concise entry and, if needed, link a focused companion `docs/engineering/phase-9-network-suite.md` containing the port/adapter flow, state machines, data lifetimes, exact source files, why no model/scoring was added, tests and pending device gates. Check actual existing Phase9 guide naming before adding links. Keep README, roadmap and ADRs accurate about implemented vs planned/unavailable features.

Final implementation report names delivered slices, actual enabled capabilities, code changes, commands/results, physical tests and remaining blockers. Include dependency/provider decision record and a visual comparison gallery when available. No 8/10 rating is invented to satisfy the repository quality target; justify qualitative readiness with evidence and list gaps. Do not call six capabilities production-complete when the engine, endpoint, signed-release or device matrix is still pending.
