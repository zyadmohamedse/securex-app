# Model handoffs — bounded execution prompts

**2026-11-14.** The owner requested GPT-6 Astra High for this specification, GPT-6.1 Sol Medium for later implementation, then GPT-6 Astra High for the exact UI pass. These are future work instructions, not a claim that this chat's model changed or those passes ran. Provenance is in [EVIDENCE.md](EVIDENCE.md).

## 1. GPT-6.1 Sol Medium — functional implementation

Use the following prompt with the repository attached and the explicitly selected model/effort:

> Implement the owner-approved Phase9 Network extension in `E:/Projects/SecureX`, one bounded slice at a time. Read AGENTS.md and the full package in `docs/specifications/network-suite-2026-11-14/`, beginning with index/SPEC/FEATURES, plus their referenced ADRs and regression context. Inspect current code and working-tree changes first. Preserve unrelated changes; do not reset/stash/delete them or start Phase10.
>
> Before coding, show concrete planned files/behavior, assumptions and the current gate matrix. Begin with S0/S1 in DELIVERY-ACCEPTANCE: decisions, typed ports, readiness/consent/coordinator state, correct Settings routes and safe compatibility repairs. Carry out authorized reversible work and tests without repeatedly asking the owner to approve the same action. Record the explicit owner-selected four-root navigation amendment before its implementation: Home/Device/Network/Content, labeled Settings entry on Home, preserved existing Settings/Data Controls route. Remove Network's lone gear and duplicate headline; group semantic icon/title opposite fixed-left SecureX. Do not silently preserve five roots and call it the accepted design.
>
> Features are specified, not all cleared for production. D2 LAN discovery and D6 active DNS require exact approved scope amendments. D3/D4 forwarding and traffic observation require reviewed source/license/artifact/ABI, pre-egress/protect/bind, UID, IPv6, DNS, accounting, resource and failure evidence. Firestack is the first debug spike candidate only. D5 requires a real owner-operated fixed HTTPS origin, deployment owner, privacy/retention/license and cost/rate-limit evidence. Do not invent a hostname, select a free API, install a production dependency or broaden permission scope to bypass a gate. Keep the feature unavailable and report the specific missing evidence while continuing independent authorized slices.
>
> Reuse existing modules and exact targets from SPEC. Preserve the current discard firewall, saved selected-package rules, v1/v2 semantics, missing-file BLOCK_SELECTED default and boot restoration. Implement one serialized service/controller. Monitoring is independent consent and never auto-restarts from firewall state. Do not build another VPN or handwrite an IP stack. Initially allowed modes are existing discard and, after its gate, monitor-only; combined mode stays unavailable if affirmative package-group completeness/policy enforcement cannot be established. Filtered PackageManager results do not establish completeness. No QUERY_ALL_PACKAGES, guessed trusted UID list or silent allow-unknown workaround.
>
> Implement committed-versus-pending configuration and stop/restore behavior exactly as SPEC's durability amendment. Test crash points, post-establish engine failure and save failure. A file of previous rules is not proof of current enforcement. Existing discard mode still requires stopping before mode changes or removing the final block-selected entry. Show actual effective state and pending/error state separately. Preserve enabled firewall independently when observation stops, and stop metadata immediately on consent withdrawal.
>
> F1 follows fixed scoped NSD plus bounded approved local connect algorithm, no unscoped fallback/sweep beyond bounds. F2 reuses existing Wi-Fi policy and correct pre29/pre31 guards. F3 collects real TUN-boundary facts, limits objects/flows, never payload history or fake app bytes. F4 uses the selected network's normal resolver and the existing fixed HTTPS endpoint with platform TLS verification. Report observable outcomes and omit hijack verdicts. F5/F6 follow the fixed capped server protocol and literal-response validation; mock servers remain test fixtures only. Do not use protected engine sockets to force user diagnostics around a VPN.
>
> Implement optional first-start capability education and Skip, just-in-time grants, OS resume recheck and distinct consent kinds per PERMISSIONS-SETTINGS. No bulk prompt or stale persisted grant truth. Use supported exact public Settings routes where available; otherwise typed nearest-category fallback with remaining instructions. There is no public ACTION_PRIVATE_DNS_SETTINGS or public startCaptivePortalApp in the inspected SDK. Do not fabricate hidden intents. Header and guide amendments precede later visual matching.
>
> All screens are stateless UiState renderers, Arabic default and English resources, shared theme tokens, labeled controls. Keep safe primary results/actions visible, missing observations explicit and all network/tool data transient. Existing health policy, coverage/history, refresh/delete serialization and URL consent remain unchanged. Legacy active probes and new tools share one diagnostic admission gate. Rotation may reattach; genuine background/navigation away cancels foreground diagnostics. No auto-I/O on recomposition, page opening or process restoration.
>
> Build focused positive/error/cancellation/semantics tests, run the applicable `tools/verify.ps1` suites including lint/ktlint/release shrinking, and record real results. Do not claim device enforcement from JVM doubles. Update Phase9 learning/README/roadmap/accepted ADR amendments and list unavailable/release gates. Stop after the authorized slice or phase scope is fulfilled; never start Phase10. The final report must distinguish functional implementation, host verification, device evidence, endpoint/dependency gates and native visual work still pending.

First-turn concrete output should be a short inspected plan with S0/S1 file targets and explicit blockers, followed by safe implementation. The implementer should not return only a plan when code work is authorized. If another current task owns the same files, coordinate before mutation and keep this phase bounded.

## 2. Implementation completion packet required before Astra visual work

- Current revision/diff and implemented slice/capability matrix.
- Actual public state/port definitions, available/unavailable code paths and all effective/pending VPN combinations.
- Accepted ADR amendments and unresolved engine/provider/UID/runtime limits.
- Host commands/reports and physical test evidence with failures/pending rows.
- Screen inventory N01–N12 including idle/loading/partial/denied/unsupported/error/expired context and large text.
- Native Compose renders using test/debug-only synthetic fixtures, never production fake success.
- Learning guide and exact reference paths/hashes. No standalone browser implementation offered as the Android result.

## 3. GPT-6 Astra High — exact native UI pass

Use this prompt only after the functional packet above is available:

> Implement the accepted SecureX Network UI in the Android Compose app in `E:/Projects/SecureX` using the completed functional state contracts. Read AGENTS.md, the impeccable and Material3 skills as applicable, `new designs/DESIGN-RULES.md`, the reproducible v3 design rules, and the entire `docs/specifications/network-suite-2026-11-14/` package. Inspect the four actual PNG boards in `output/network-premium-concepts-2026-11-14/`; do not infer their design from filenames or earlier mockups. Use UI-REFERENCE-CONTRACT as the normalized screen/component/state checklist.
>
> The owner selected four roots Home/Device/Network/Content and a labeled Home Settings entry. Confirm its ADR0011 amendment and preserve Settings/Data Controls/back/share access. Root Network uses Overview/Activity/Tools. Fixed-left SecureX keeps its gold X; title and semantic network icon group opposite it. Remove the standalone Network gear and repeated title. Detail headers have correct locale Back and one title. These owner corrections override conflicting board pixels. Numbered Private DNS/router guide steps, copyable isolated-LTR hostname and truthful supported Settings/fallback path must be implemented before judging fidelity.
>
> Match hierarchy, spacing, proportions, typography, grouping, icon treatment and action placement in native components, using existing SecureX shared tokens. Normalize board inconsistencies rather than copy broken arrows/tabs or sample data. Both themes use one component tree and identical geometry. Use shared navigation and shape tokens. When existing tokens cannot reproduce the approved composition, document and verify a shared component or token update with regression checks on affected screens. Do not rasterize screens, hard-code UI strings/colors, shrink translations or substitute a web preview.
>
> Keep functional behavior and all engine/provider gates. Do not turn unavailable into fabricated traffic/devices/speed/IP or invent a security score to resemble an image. Show known/unknown/partial/failure states truthfully. Preserve single Overview blocking switch, separate Activity monitoring action, save-only Manage Apps and current20/+10 list behavior. Do not put business/security logic in composables or relax consent/lifecycle policies.
>
> Implement N01–N12 with localized state fixtures in test/debug sources. Render at390x844dp and compare each board region against actual Compose output. Build a local side-by-side gallery with intentional owner corrections and remaining deviations. Validate Arabic/English, light/dark,320dp, landscape,1.3x/2.0x font, insets/IME, TalkBack labels/roles/order,48dp targets and actual contrast pairings. Exercise dialogs, Back/Settings return, rotation/process death and disabled/error/partial states, not just attractive success screens.
>
> Run required build/unit/lint/ktlint/release checks and applicable physical checks. Update Phase9 learning and report measured fidelity/device evidence candidly. Never claim pixel-exact OEM behavior or production readiness without the necessary native/device/engine/endpoint evidence. Do not start another roadmap phase.

## 4. Review stop conditions

Stop the affected capability, keep independent safe work moving, and report the concrete unresolved decision/evidence if:

- An engine cannot guarantee pre-egress protection/policy, IPv6/DNS behavior, bounded memory or ownership semantics.
- A combined firewall mode requires guessing completeness/trust from filtered package lists.
- Exact operational endpoint/privacy/quotas cannot be supplied or inspected.
- New permissions, target SDK upgrade, provider, traffic storage, ML, health policy or new module become necessary.
- An implementation contradicts the accepted ADR or would silently broaden an earlier consent.

Do not treat ordinary reversible tests, fixes or previously authorized work as new permission gates. Do not ask the owner to approve an unprepared deployment or engine adoption: first produce the concrete diff, source/license/device evidence and reviewable decision record available within this scope.
