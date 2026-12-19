# SecureX — Build & Learning Roadmap

**18 December · Phase 9 graduation Stage 4B** · [Home follow-ups and app access](learning/phase-9-graduation-stage-4b.md). Existing decision rules and consent boundaries remain in effect. Stage 5 remains separate.

**16 December · Phase 9 graduation Stage 4A design review** — [Phone design and usability checklist](graduation/stage-4a.md). [4A.1 and 4A.2 evidence](../new%20designs/stage-4a/README.md) is ready. The owner approved [revised B2](../new%20designs/stage-4a/art-direction/README.md) with the same standard for nested pages. [4A.4](learning/phase-9-graduation-stage-4a.md) covers Home and the shared controls. [4A.5](learning/phase-9-graduation-stage-4a.md#results) covers results, scoped findings, Android handoff, explicit recheck and dated changes. [4A.6](learning/phase-9-graduation-stage-4a.md#device) covers Device, app permissions, manual guidance and App Lock through recovery and disable. [4A.7–10](learning/phase-9-graduation-stage-4a.md#final-review) cover Network, Content, first use, Settings and integrated host review. Offline Android gallery (`output/graduation-stage-4a/final/SecureX-4A.html`). Hardware and participant evidence remain open. Stage 5 remains paused.

**15 December · Phase 9 graduation Stage 4** — [Five workspaces and host checks](learning/phase-9-graduation-stage-4.md). Physical verification and the candidate freeze remain open.

**15 December · Phase 9 graduation Stage 3** — [Explicit recheck and saved evidence](learning/phase-9-graduation-stage-3.md). [Checklist](graduation/README.md). The physical walkthrough remains open.

**14 December · Phase 9 graduation Stage 2** — [Checklist and decision rules](graduation/README.md) · [Shared assessment and verification](learning/phase-9-graduation-stage-2.md). New checks use health-coverage-5. The Android Settings and recheck journey remains in Stage 3.

**9 December Phase 9 navigation polish** · [Navigation motion](learning/phase-9-navigation-motion-2026-12-09.md) adds short transitions for workspace switches, focused pages, and nested content flows.

**9 December Phase 9 maintenance:** The [Device Permissions and Network traffic repair](learning/phase-9-permission-traffic-2026-12-09.md) replaces the app review count with reported enabled special access and shows small measured traffic values on Overview and Activity.

**7 December Phase 9 maintenance:** See the [engineering and handset test record](learning/phase-9-engineering-cleanup-2026-12-07.md) for the URL fallback repair, device test updates and remaining verification.

**APK malware catalog version 3 (Phase 9)** supports up to 200,000 records.
The standard catalog combines 85 ESET fingerprints with 124,685 Droidware
v2 malware-labeled fingerprints. The private debug build can also use
916 Zimperium indicators. The bulk catalog with verified 2026 sample dates
awaits a qualifying data source.
[Catalog and feed assessment](learning/phase-9-apk-malware.md).

**APK malware catalog version 2 (Phase 9)** shipped 67 verified fingerprints and
documents an independent coverage benchmark and a harmless demo fixture.
[Catalog and benchmark](learning/phase-9-apk-malware.md).

**20 November APK malware check (Phase 9):** Content compares the selected APK
with a bundled catalog of documented malicious Android files. See the
[catalog and validation guide](learning/phase-9-apk-malware.md).

**15 November APK inspection (Phase 9):** Content adds an on-demand check for
one Android installer. It compares a supported publisher signature and explains
declared accessibility and SMS access. See [ADR-0018](adr/0018-pre-install-apk-inspection.md)
and the [implementation and validation guide](learning/phase-9-apk-inspection.md).

**19 December Network follow-up (Phase 9)** — [Stage 4B](learning/phase-9-graduation-stage-4b.md) covers the revised result summaries, advertised devices, and consented graduation-build speed and public IP checks. The [earlier suite guide](learning/phase-9-network-suite.md) records the November scope.

**9 November Network experience follow-up (Phase 9):** the [implementation and usage guide](learning/phase-9-network-simplified-2026-11-09.md) describes the basic result, optional diagnostics, selected-app blocking and scope of firewall activity. Suspicious-activity detection remains a separately reviewed capability.

**9 November Network-only Phase 9 closeout:** The [checkup inventory and validation record](learning/phase-9-network-closeout-2026-11-09.md) separates implemented scans, deferred research and remaining physical tests. Returning from the scan panel now cancels active work.

**7 November URL phishing scope amendment:** [ADR-0016](adr/0016-server-backed-url-phishing-detection.md) allows an explicit server-backed link scan. Backend capture and a measured detection benchmark precede Android integration.

**3 November Network-only Phase 9 repair:** [field-test repair guide](learning/phase-9-network-repair-2026-11-03.md)
and amended [ADR-0015](adr/0015-local-app-internet-firewall.md) cover explicit TUN stop,
live rule edits, minimal private saved configuration and normal-boot restoration, plus
the owner-selected top scan layout and inactive-draft distinction. Scoped Samsung API 34
observations exist; reboot, full enforcement, OEM/TalkBack and store gates remain open.
This does not start Phase 10 or extend packet inspection/monitoring capabilities.

**29 October Network-only Phase 9 amendment:** [ADR-0014](adr/0014-explicit-network-security-test.md) supersedes the older no-INTERNET/passive-only assumption for explicit, optional gateway and fixed-endpoint HTTPS tests. No score or background monitoring. See [the repair guide](learning/phase-9-network-actions.md). Other page work and Phase 10 remain unstarted.

**22 October fidelity recheck:** correcting presentation gaps in the first port remains
in Phase 9. See [the correction and comparison guide](learning/phase-9-consumer-fidelity-correction.md).
Host evidence does not establish universal pixel equality or physical-device acceptance.

**21 October consumer UI port:** owner-authorized application of the achieved consumer design
remains in Phase 9. Settings replaces the Actions tab; findings/data/appearance are composed
inline without changing policies. See [the implementation guide](learning/phase-9-consumer-native-port.md).
Device, accessibility, camera and App Lock acceptance remain explicit gaps.

**Owner-requested extension, 21 October 2026:** implement App Lock under Device (explicit native implementation authorization), alongside icon/polish fixes. This bounded extension does not start another roadmap phase automatically. See [ADR-0013](adr/0013-app-lock-capability-proposal.md) and the [learning/acceptance guide](learning/phase-9-app-lock-extension.md). Device enforcement, biometric/OEM behavior and Play release acceptance remain separate gates; no claim of OS-level confidentiality or model evaluation is added.

> Living document. First written 2026-10-01 after reading **Phase 0 (Master Planning)** and
> **Phase 0.5 (Detection & Threat Specification)**. It turns those decisions into an ordered
> build plan and pairs each build step with what you need to learn to defend it.
>
> Status: **Phases 1–8 implemented with documented scope limits; real models, device validation and study review pending.** Phase 1 and Phase 2 exercises plus the nine-step
> URL-flow teach-back are deferred to the Phase 3 study review, at the owner's request.
> Palette updated to "Black Gold + Garnet" with accessible text shades.
> Remaining-phase plan updated 2026-10-08: Device / Network / Content navigation and a unified
> Action Center are implemented in Phase 8 (ADR-0011). Phase 9 host hardening is implemented and checked;
> physical-device checks resumed on 2026-10-11 and release acceptance remains open;
> see `docs/learning/phase-9.md` and `docs/release/phase-9-gates.md`. Phase 10 has not started.
> Overall health scores/grades are deferred beyond this plan by owner decision. See `docs/learning/phase-8.md` for verification and evidence gaps.
> Phases 1–4 audit repairs (2026-10-08): see `docs/learning/audit-repairs.md` and
> `docs/audits/2026-10-08-repair-review.md`. Device and participant validation remain explicit gates.
> Device/permission/network repair follow-up (2026-10-16): see the
> [audit walkthrough](learning/platform-scan-audit-and-repairs.md) and
> [finding register](audits/2026-10-16-platform-scan-audit.md). Repairs stay in existing Phases 5–9;
> no new scan capability, permission, health score or model integration. Device acceptance remains open.
> The [deeper second-cycle guide](learning/platform-scan-audit-cycle-2.md) records five additional
> repairs in those same phases, regression evidence and the latest host/device validation limits.
> [Cycle 3](audits/2026-10-16-engineering-audit-cycle-3.md) assesses software engineering quality
> and provides a [repair plan](learning/engineering-audit-cycle-3.md). The subsequent
> [repair review](audits/2026-10-17-engineering-repair-review.md) and
> [implementation guide](learning/engineering-repairs-cycle-3.md) record all nine findings,
> host evidence and the revised 8.4/10 judgment. Device/runtime evidence stays pending; no new phase starts.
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
4. **Learn:** the implementation engineer writes `docs/learning/phase-N.md`, with a code tour,
   concepts, defense Q&A and exercises for you to do yourself.
5. **Teach-back:** you explain the main flow in your own words and the engineer corrects gaps.
   At your request, the Phase 1 and 2 exercises and URL-flow teach-back are deferred to the
   Phase 3 study review; the implementation work is still complete.
6. **Close:** the next implementation phase starts only when you request it.

---

## 1. Where we are

| Item | State |
|---|---|
| Phase 0 / 0.5 planning | Complete (the two PDFs). These are the source of truth. |
| Repository | Phases 1–8: local URL/QR/SMS rules, opt-in redacted URL history, coverage-first health, scoped app inspection, five destinations, Actions, bounded coded health changes and offline awareness. Real models, physical-device review and participant studies remain pending. |
| Machine | Android Studio, JDK and Gradle cache are available on E:. See Step 0 for setup details. |
| ML models | You are building them in parallel. The app is built against interfaces, and the models plug in later (section 5). |

---

## 2. The architecture on one page

### 2.1 Three layers and one rule

```
PRESENTATION   Compose screens · ViewModels · UiState            feature:*
      │  depends on ↓
DOMAIN         models · use cases · ports (interfaces)           core:model, core:domain   (pure Kotlin, no Android)
      ▲  implemented by
ADAPTERS       ML runtime · Android APIs · DataStore · Room later  core:ml, core:data
```

**The rule:** dependencies point *inward*. The domain never knows about Android, databases or
TensorFlow Lite. Each adapter *implements* an interface that the domain defines.

**Plain-language version:** the domain is the brain and the rulebook. It says "I need someone
who can judge a URL" (an interface) without caring who does it. Adapters are the suppliers: a
an explicitly unavailable detector today, a LiteRT adapter after model handoff. Screens only talk to the brain.

### 2.2 Modules created in Phase 1

| Module | Kind | Responsibility |
|---|---|---|
| `app` | Android app | App shell: Hilt application, `MainActivity`, root navigation, bottom bar. |
| `core:model` | pure Kotlin | Shared security vocabulary: `Verdict`, `Severity`, `Confidence`, `Evidence`, `RiskVerdict`, `SecurityDomain`, `SecurityIssue`, `CapabilityAvailability`, `CheckOutcome` … |
| `core:domain` | pure Kotlin | **Ports** (`UrlThreatDetector`, `SmsThreatDetector`), **use cases** (`AnalyzeUrlUseCase`) and **policy** (`RiskVerdictPolicy`). |
| `core:ml` | Android lib | **The ML slot.** Production currently reports unavailable models; fakes are test-only. Later it holds owner-delivered LiteRT adapters, preprocessors and model files. It is the *only* module that may depend on an ML runtime. |
| `core:designsystem` | Android lib | SecureX theme: colors from the brand, signal colors (safe/caution/risk/info/neutral), type, spacing, shapes, base components. |
| `core:ui` | Android lib | Shared composables that understand domain models, for example the verdict card and the feature placeholder. |
| `feature:home` | feature | **Health** tab (dashboard). Placeholder in Phase 1. |
| `feature:analyze` | feature | **Analyze** tab hub that launches URL, SMS and Wi-Fi. |
| `feature:settings` | feature | **Settings** tab. Placeholder. |
| `feature:urlscanner` | feature | URL analyzer. **The full demo flow is built in Phase 1.** QR joins it in Phase 3. |
| `feature:smsscanner` | feature | SMS analyzer implemented in Phase 4, except the real model. |
| `feature:wifianalyzer` | feature | Wi-Fi / network posture. Placeholder. |
| `feature:permissioninspector` | feature | Privacy + application trust. Placeholder. |
| `feature:securityscore` | feature | Implemented coverage-first health breakdown and issue details; legacy module name does not imply a numeric score. |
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
  * `docs/learning/phase-1-foundation.md`.
* **Privacy from day one:** core analysis remains local; optional network tests use INTERNET only after explicit session consent (ADR-0014),
  backups are disabled, and debug logging is stripped from release builds.
* **Implements:** D-10, D-11, D-15, U-05, C-01…C-15 (vocabulary), D-08/D-09 (navigation), D-02 (Arabic).
* **You learn:** how to read Kotlin, Gradle modules and the version catalog, Compose basics
  (composables, state, recomposition), ViewModel + StateFlow + UiState, coroutines (`suspend`,
  `viewModelScope`), dependency injection with Hilt, navigation, and the dependency rule.
* **Implementation complete:** `assembleDebug`, unit tests and `lintDebug` pass. The URL-flow
  teach-back and exercises are intentionally deferred to the Phase 3 study review.

### Phase 2: Platform foundation (design, language, settings) ✅ done 2026-10-02

> **As built:** onboarding, Settings with six sub-screens, DataStore, per-app language, light/dark
> theme, splash, CI. **Moved:** `core:security` → Phase 3 (nothing sensitive stored yet);
> ktlint/detekt → Phase 9. See ADR-0004.

* **Build:**
  * A design-system pass based on the concepts: type scale, bundled fonts with Arabic support, signal colors and components.
  * Arabic localization, RTL, and an in-app language switch.
  * DataStore for theme and onboarding; Android/AppCompat stores the language choice. Consent
    storage is deferred until a feature actually needs it.
  * The Settings screen (concept 17) and the first-run setup (concepts 02 and 06).
  * `core:security` (redaction and the logging policy) is deferred to Phase 3.
  * Android lint and a GitHub Actions build; ktlint/detekt are deferred to Phase 9.
* **Implements:** D-02, Phase 0 §10 (visual direction), §23 (privacy).
* **You learn:** design tokens, localization and RTL, DataStore + Flow, Android resources, and privacy engineering basics.

### Phase 3: URL + QR analyzer (complete except the model)

> **Implementation added 2026-10-05:** offline URI/IDN parsing, evidence rules, conservative
> policy v1, layered results, explicit clipboard paste, share intake through the launcher,
> CameraX + ZXing QR scanning, core:security host-only redaction, and opt-in Room history
> (latest 100 summaries) with consent and confirmed deletion. See ADR-0005 and
> [the detailed learning guide](learning/phase-3.md). Build and all 36 unit tests pass;
> lint passes with zero errors and three CameraX dependency-version notifications.
> live-camera, permission, share-lifecycle and RTL checks require a connected phone.
> The URL detector explicitly reports an unavailable model; current results use local rules.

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

> **Implementation added 2026-10-05:** multiline input, explicit clipboard paste, app-level
> URL/SMS share routing, conservative NFC/search normalization, limited bilingual phrase evidence,
> up to five distinct reused URL checks with omitted/failed coverage, layered results and clear/edit.
> No inbox permission, raw-text persistence, SMS link history or simulated inference.
> SMS uses an explicit unavailable detector and policy 1.1; rules alone abstain or request review.
> See ADR-0006 and [the file-by-file learning guide](learning/phase-4.md), with a matching PDF.
> Build and all 52 unit tests pass. Lint has zero errors; SMS has no issues. Remaining warnings:
> three CameraX version notifications and one existing URL-module KTX style suggestion.
> Device share/clipboard/lifecycle, RTL, large-text and TalkBack validation plus study remain pending.
> Phases 5–6 were subsequently requested together; they are implemented and verified sequentially.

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

> **Implementation added 2026-10-08:** bounded Room health snapshots, device observations,
> coverage counts, refresh/retry, dashboard, issue details and confirmed health-only deletion.
> Coverage-first policy explicitly approved by the owner; numeric grade deferred beyond the remaining plan (ADR-0011).
> Debug build, 98 unit tests and lint passed before Phase 6 began. See ADR-0008 and
> [Phase 5 learning guide](learning/phase-5.md). Physical-device checks remain pending.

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

> **Implementation added 2026-10-08:** passive default-network facts integrated with the shared
> health engine, network coverage, issue actions and a capability matrix. ADR-0009 records the
> least-permission adjustment: the chosen APIs need normal ACCESS_NETWORK_STATE, so no unnecessary
> location/NEARBY_WIFI_DEVICES runtime prompts are introduced. Such a flow remains deferred until
> a justified capability requires it. See [Phase 6 learning guide](learning/phase-6.md).
> Device/OEM/network scenario checks and participant studies remain pending.
> Debug build, all 119 unit tests and lint passed with zero errors (four dependency freshness notices).
> Full release build and R8 also passed after generated-file cleanup resolved a disk-space failure.

* **Build:**
  * A capability matrix by API level.
  * A permission strategy that degrades gracefully. Location / `NEARBY_WIFI_DEVICES` prompts are
    deferred for the selected passive APIs (ADR-0009); denial/unknown/unsupported reads stay unassessed.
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

Implemented with scoped capabilities (ADR-0010): visible launcher-app permission grants,
declared special capabilities, positive reported accessibility/admin/notification access,
and manual Settings review of all five special-access categories;
API 30+ reported installer and first-install timestamp; session-only newly-visible comparison.
Comprehensive enabled-access detection and durable/background new-install monitoring are deferred.
No QUERY_ALL_PACKAGES, stored inventory or WorkManager. Aggregate Privacy/App Trust findings join
health-coverage-3; zero observations never pass. See `docs/learning/phase-7.md` for validation.
Local gates passed: 144 regression tests, debug assembly, release R8/resource verification and
lint with zero errors. Device/OEM, TalkBack and participant-study checks remain pending.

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

### Phase 8: Security navigation, Action Center, timeline and awareness

**Implemented 2026-10-10; device/participant acceptance pending.** Read the
[Phase 8 code and learning guide](learning/phase-8.md) for changes, verification and gaps.
Owner-authorized planning update, 2026-10-08. Read
[ADR-0011](adr/0011-security-navigation-and-action-center.md), the
[validation protocol](testing/navigation-action-center-study.md) and the
[planning learning guide](learning/remaining-phase-design-plan.md).
This explicitly replaces the former score-presentation task; overall scores/grades remain deferred.
No new online analysis, traffic inspection, discovery, background app monitoring or permissions.

* **8A — Categorize and navigate:**
  * Five labeled destinations: Home, Device, Network, Content, Actions. Settings is an accessible
    toolbar action on each primary screen plus a visible Home row; retain History/Data Controls routes.
    Validate Arabic label space/RTL, large text and Settings discovery before accepting the shell.
    Evaluate the same destinations in a wider-window rail without an automatic library migration.
  * Device presents DEVICE_PROTECTION / PRIVACY / APPLICATION_TRUST separately inside its category;
    Network retains NETWORK; Content hosts existing URL, QR and SMS tools. Keep Home quick analysis
    shortcuts and direct share intake so this adds no mandatory step to frequent tasks.
  * Preserve all existing security policies, check ownership, coverage, timestamps, stored codes and
    consent. Test mapping parity, old snapshots and correct tab/back/share ownership. Reuse existing
    modules, shared components and app-wired callbacks; no feature-to-feature dependency or rewrite.
* **8B — Unified Action Center:**
  * Project existing recorded health findings with category filters, stable deduplication and
    severity/time/ID ordering. Show reasons, observation time, current unknown state and safe actions.
    Missing coverage is an assessment opportunity, not a fabricated threat. No finding is a safety guarantee.
  * Reuse validated settings/detail actions with recoverable launch failure. Opening/returning from
    Settings cannot resolve a finding; a confirming explicit assessment is required. Retained network
    findings cannot claim to identify the current network. No new dismiss/mark-fixed state or auto-scan.
  * Keep content guidance separate and session-only, sourced from available existing results; never
    save raw content or infer actions from host-only history. Original results retain critical advice.
    Individual content verdicts do not change device health. Distinguish initial/loading/error/empty states.
* **8C — Bounded timeline and existing optional awareness:**
  * Redacted health `TimelineEvent` / Recent changes (concept 16), latest 100 coded events only,
    produced by successful explicit health refreshes. First assessment establishes a baseline;
    identical refreshes create no duplicate changes and unknown observations cannot resolve findings.
  * Define fields and real Room migration before coding; commit snapshot/events atomically, share
    refresh/deletion serialization and clear health events with confirmed health deletion. Preserve
    URL-history consent. No raw URLs/SMS, app inventory, network identity or background monitoring.
    Describe changes between assessments, not the exact time system settings changed.
  * Bundled offline awareness content if D3 keeps it; lower priority than navigation and safe actions.
* **Acceptance:** mapping/policy parity, state/interaction/navigation tests, build, unit tests, lint,
  release shrinking, migration/deletion checks where timeline storage changes, and the protocol's
  applicable bilingual/accessibility/device checks. Carry unavailable device/participant evidence
  explicitly into Phase 9; do not call the design user-validated or invent a winner/rating.
* **You learn:** information architecture versus module architecture, projections, navigation state
  and privacy, event modeling, migrations, retention and comprehension testing. Write `learning/phase-8.md`
  after implementation with a code tour, exercises, test results and pending evidence. Complete steps
  within Phase 8 sequentially; Phase 9 still starts only on the owner's request.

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

Owner-authorized UI refinement, 14–15 October 2026: implement the final v3 shared geometry,
fixed-left gold-X wordmark, focused/adaptive navigation, Settings utility, concise result/coverage
cards, transient app review/search/details and connected QR/URL/SMS flows. This supersedes the
earlier Phase 8 toolbar placement through the explicit ADR-0011 amendment. Keep all domain/privacy
policies and existing phases. Record code explanations and host/device gaps in
[the UI implementation guide](learning/phase-9-ui-redesign.md); real-device and novice UX acceptance
remain required. This does not begin the graduation package in Phase 10.

12 October follow-up: seven final real-app tests, external camera denial/recovery, URL/SMS real
process death and twenty synthetic UI-capture runs passed. The UI audit records broad usability
findings and Arabic large-text tab crowding for the owner's later manual redesign. Read the
[follow-up learning guide](learning/phase-9-ui-audit.md). The owner separately completed TalkBack
and reports it works in SecureX. Captures do not replace spoken feedback; broader accessibility,
participant/OEM/delivered-release gates remain open, and Phase 10 remains unstarted.

Implementation/evidence: [Phase 9 guide](learning/phase-9.md), [ADR-0012](adr/0012-release-hardening-and-device-tests.md),
[release gate ledger](release/phase-9-gates.md). Hardening implementation does not close unobserved
physical/OEM/accessibility/participant or owner-controlled signing/hosting/Play gates.

Read ADR-0011 and execute [navigation/Action Center validation](testing/navigation-action-center-study.md)
alongside existing result, health and app-inspection protocols. Keep numerical scoring deferred.

* Close pending Phase 1–8 device/OEM/lifecycle checks or record explicit release limitations/blockers.
* Validate five-destination findability, Settings/Data Controls discovery, correct back/tab/share
  ownership and process recreation without saving sensitive inputs. Test action launch failures,
  retained findings, no automatic resolution and clear health/timeline deletion without consent changes.
* Run Arabic/English, light/dark, large-font, narrow/landscape and wider-window accessibility checks.
  Use the same destination structure across window sizes; assess real TalkBack focus and selected states.
* Run formative tree/prototype tests and separate navigation/action comparisons using synthetic tasks,
  counterbalanced assignment and predefined comprehension/safety measures. Report actual observations
  and limitations; only a separately designed confirmatory study can support a stronger comparison claim.
* Measure startup, tab switching and list rendering against a recorded physical low-end-device baseline.
  No implicit assessment/read on navigation; no claimed speed/battery gain without measurements.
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
* Write `docs/learning/phase-9.md` with evidence, regression coverage and remaining release gates.

### Phase 10: Graduation package

* Report chapters mapped to the ADRs and learning docs.
* Architecture diagrams.
* ML experiment logs and metrics.
* A demo script with prepared inputs.
* Defense rehearsal using the question bank (section 7).
* Explain the three UI categories versus the four internal health domains, app-wired navigation,
  shared finding projections and separate content verdicts. Document ADR-0011's alternatives/trade-offs.
* Include actual navigation/comprehension/accessibility/performance evidence and unresolved gaps;
  no invented A/B winner, overall score, model metric or whole-device protection claim.
* Update screenshots/route maps to match the implemented shell; identify legacy illustrative prototype
  assets. Write `docs/learning/phase-10.md` and a repeatable demo including unknown/error/expired states.

> **Deadline:** if your defense date is close, the cut order is: Phase 8 timeline/awareness extras → Phase 7 scope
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
8. How do you guarantee privacy? *(Show bounded network scope, explicit consent and absence of content uploads; ADR-0014.)*
9. Why don't you read the SMS inbox automatically?
10. Why can't SecureX scan all files like an antivirus?
11. Why does SecureX show assessed/pass/review/unassessed coverage, and why is an overall score deferred?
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
- The Data Safety form. Review the actual artifact and optional endpoint metadata before any collection/sharing declaration.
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
| ML timeline slips | Production reports unavailable models and limited local-rule coverage; no simulated ML. The defense still needs real model metrics, so start owner-led export tests early. |
| SMS tokenizer parity (Python vs Kotlin) | Golden-vector parity tests. Choose a tokenizer strategy early. |
| Play policy (package visibility, SMS) | Already designed around it (share/paste, release gates). Revalidate before release. |
| Scope creep near the deadline | Cut order in section 4. D-03. |
| AI-generated code drifting from the architecture | `CLAUDE.md` rules, ADRs, and module boundaries that the compiler enforces. |

23 October installed-device repair: see [Phase 9 feedback repair](learning/phase-9-device-feedback-repair.md). Source and device evidence are separate; pending acceptance checks are listed there.


23 October Phase 9 App Lock repair: device-bound verifier migration, compact app selection/search and strong-biometric/independent-code recovery replace phone-PIN reset. See [follow-up evidence](learning/phase-9-app-lock-latency-recovery.md); device/release acceptance remains explicitly scoped there.

Phase 9 lock-input polish remains in the existing repair scope: see [pattern and rejection feedback](learning/phase-9-lock-input-feedback.md). No credential/storage/permission change; physical acceptance awaits the owner’s phone.

24 October Phase 9 App Lock service/entry repair: [lifecycle and automatic-entry guide](learning/phase-9-lock-service-entry.md). Current verification and physical acceptance are scoped there.

24 October Phase 9 rotation continuity repair: [lock rotation guide](learning/phase-9-lock-rotation.md). No new biometric scanning mode; physical-sensor-after-cancel is explicitly unimplemented.

24 October existing Phase 9 shared default icon contrast repair: [guide and evidence](learning/phase-9-default-icon-contrast.md). Includes pending-phone rotation repair; does not start another phase.

24–25 October existing Phase 9 scan/result usability audit: [scan and dashboard guide](learning/phase-9-scan-usability-audit.md).
Shared progress/failure, retained findings, app-domain projection, explicit saved-overview update and
content cancellation remain within current policy/storage boundaries. Host evidence and pending
physical/participant/model checks are recorded separately; Phase 10 remains unstarted.

25 October owner-requested visual follow-up: [visual scan feedback](learning/phase-9-visual-scan-feedback.md)
replaces numerical-first output with actual read stages and concise domain states. It preserves the
functional-audit policy and storage contract; phone and human usability evidence remain pending.

28 October owner-requested Network usability repair: [implementation and evidence](learning/phase-9-network-usability.md).
The page leads with a circular scan control, concise protection state and visible actions. Technical
facts are optional; app display numbers use 0–9. Owner-steered security additions include an
informational default-link proxy observation (coverage policy 4) and six manual router-hardening
topics. No active vulnerability test or numerical risk score is implied.
[Capability follow-up](research/network-capability-follow-up.md) records that remaining
request and its ADR/evaluation dependencies. Other pages and Phase 10 remain unstarted.

27 October phone follow-up: [installed-device record](testing/2026-10-27-device-acceptance.md).
Verified current APK installed with data preserved; two postponed rotation/repository tests passed.
Final same-APK replacement left the own service enabled/bound, not crashed, without grant toggling.
Owner-selected-app biometric/rotation and scan-to-dashboard acceptance still await human feedback.

2 November owner-requested Phase 9 Network protection extension: [ADR-0015](adr/0015-local-app-internet-firewall.md) and [implementation guide](learning/phase-9-network-firewall.md). Live UI, explicit local app firewall and two bounded gateway service checks; no malware-monitoring or release-readiness claim. Phase 10 remains unstarted.

10 November Phase 9 Network polish adds a [guided Private DNS setup](learning/phase-9-network-release-polish.md) with Android Settings handoff. Suspicious-activity monitoring remains a separate prototype.

The five-workspace gallery redesign starts with Network. The owner authorized Home in gallery phase 2 on 29 November. Home illustrates the saved assessment and provides direct review of the featured recorded finding. The release roadmap phase numbering and security policies continue to apply. [Gallery plan](learning/gallery-redesign-plan.md) · [Home redesign](learning/phase-2-gallery-home.md)

Gallery phase 3 brings the Device workspace into the approved boards 03–09, including the focused scan and saved result, findings, permissions, safety guidance and App Lock. Physical-device acceptance is tracked in the [Device redesign guide](learning/phase-3-gallery-device.md).

Gallery phase 4 ports the Content landing page and the focused Link, QR, Message and APK states. The [Content redesign guide](learning/phase-4-gallery-content.md) records the source-board comparisons and remaining device acceptance.
