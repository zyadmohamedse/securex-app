# Phase 9 — Network page usability repair

28 October 2026. Owner review found the installed Network page difficult to understand: a boxed
refresh control, technical VPN/DNS rows dominating the page, dense coverage language, little
actionable explanation and Arabic numerals. Work is limited to this page, plus the explicitly
requested app-wide 0–9 number convention. Other page redesigns and Phase 10 remain unstarted.

## Plan, assumptions and boundary

Read ADRs 0008, 0009 and 0011, current roadmap, audit regression notes, DESIGN-RULES and reproducible
v3/consumer references before implementation. Existing device/network refresh, policy, bounded local
storage, historical findings and consent remain authoritative. The initial UI repair introduced no
new checks. During implementation the owner delegated the choice of additional security work;
the final scope adds one passive proxy observation and manual router-hardening guidance, below.
The owner requested a score out of 100 and more security tests. Both conflict with the currently
accepted passive/coverage-only scope, and were flagged before coding. No arbitrary weights, fake
scan steps or active probes were introduced. [Capability follow-up](../research/network-capability-follow-up.md)
records what would need a separate reviewed decision.

The original PDFs were found in `Documentation/` and their relevant sections inspected during
this follow-up: Phase 0 pp.16/23 and Phase 0.5 pp.11–12. N-03/N-04/N-18/N-19 support observable,
actionable posture reporting without attack claims. Phase 0 leaves exact score weights/calibration
open; the later accepted ADRs explicitly defer scoring. Historical notes saying the PDFs were
unavailable describe their earlier inspection context, not their availability today.

No phone was connected when `adb devices -l` was checked. Baseline images in
`output/network-redesign/before/` are copied from the last visual-scan host checkpoint; they are
historical Compose renders, not new screenshots of the owner's live network.

## Changes and explanation

- A centered circular scan control uses the existing Wi-Fi symbol and shared color tokens. Its
  label sits outside the circle so translations and large text wrap. Busy/loading disables the
  action; indeterminate motion reflects real work without an artificial minimum scan duration.
- Primary output is a short Wi-Fi protection conclusion, icon and next step. Green is reserved
  for the existing policy's encryption PASS and refers only to the reported Wi-Fi link type.
  PSK/EAP/unknown data cannot become strong encryption, a clean network or a numeric score.
- Warnings and unresolved findings stay outside the details fold, with observation time and a
  direct explanation/action route. Historical or refreshing results cannot claim the alert
  describes today's network. Launching Settings never resolves an issue.
- VPN, DNS, sign-in/connectivity facts, coverage and technical limitations move into one collapsed
  Scan details control. They remain available without dominating the initial view.
- Progress groups consume actual provider IDs and completed readings. The network provider reads
  these together, so groups may finish together. Information/unknown is distinct from PASS. Other
  providers and atomic saving still finish the shared refresh; this scope is disclosed.
- New `NETWORK_PROXY` records only whether the default link advertises a web proxy. It does not
  inspect host/port/PAC details or make network requests. Presence and absence remain information,
  both NOT_ASSESSED; the UI offers a review action when configured without declaring an attack.
  Denied/missing/unsupported reads remain unknown and cannot erase independent connection facts.
- Six optional router-hardening topics provide security actions rather than performance trivia:
  modern encryption, admin password, firmware, unused WPS, remote administration/UPnP and device
  review/guest networks. They are explicitly manual, with no completion record or health impact.
  The app never claims to have read the router or discovered connected devices.
- Shared UI configuration retains Arabic/English and RTL while requesting Unicode `nu=latn`.
  Resource counts and `secureXNumber` follow it. A shared date formatter uses the same language
  and numbering system. The context wrapper retains the Activity chain; no global locale changes.
  Other pages change number/date formatting only, not layout or behavior.
  Existing Arabic numeral literals in display resources were also changed to 0–9. User input,
  identifiers, saved content and credential-validation rules are not transliterated.

The screen consumes UiState and callbacks. Feature-owned presentation maps existing normalized
codes; no platform reads or security policy live in composables. Shared design-system tokens,
palette pairs, wordmark, navigation and theme-independent geometry remain in use.

ADR-0009 documents the owner-steered extension. Coverage moves from `health-coverage-3` to
`health-coverage-4`; `NETWORK_PROXY` is appended without renaming any existing stored code. Old
snapshots do not gain a pass or a changed timestamp: the missing proxy check is unassessed, and
recorded/current policy versions remain distinct. The Room schema, original outcome thresholds,
finding rules, atomic snapshot/timeline writes, serialized deletion and URL consent stay unchanged.
An informational proxy change creates no risk finding or timeline assessment event.

The connection reader's optional proxy getter is isolated from Wi-Fi/DNS/connectivity failures.
No alternative Wi-Fi source was added: primary/secondary/default-network correspondence needs
real device evidence before introducing a fallback. No INTERNET or other permission was added.

## Verification

Final debug build, unit tests, lint, style, release/R8 and static privacy gates passed. Current
reports contain 359 tests in 93 suites, with zero failures/errors/skips. Lint reports zero errors,
11 warnings and two hints: plural-candidate heuristics, an existing API-level attribute and unused
resource, plus the library-scoped dynamic-locale warning. The app explicitly disables language
splits in `app/build.gradle.kts`; both in-app languages remain bundled. No warning-free claim is made.
Execution logs, APK checksum and 96 host captures are in `output/network-redesign/summary.json`.
Host captures use real Compose components with synthetic policy-generated codes, not a connected
network or vulnerability-detection evaluation. Tests cover warning/action disclosure, busy controls,
save failure/retry, historical alerts, offline/partial readings, progress and Latin digits in Arabic.
Additional tests cover proxy present/absent/missing reads on API 26/28/31, informational outcomes,
old coverage/policy compatibility, review action and the manual status of router guidance.

Phone follow-up: the owner connected the Galaxy A15 on 28 October. Installation used `adb install -r`
without clearing data. Read-back APK SHA-256 matched the packaged candidate:
`52fe97c0743aa4a1c57ccafb8ce2a6ef9b374800e98693a179627dfe3cab3961`.
The own accessibility service remained enabled/bound and not crashed; its grant was not toggled.
The installed Arabic/light/portrait page opened, one explicit refresh showed real work then
restored controls and advanced the saved timestamp, and the manual router guide expanded.
This is bounded interaction evidence, not a vulnerability-detection or usability study.

Remaining physical evidence: full AR/EN themes, large text, narrow/landscape, TalkBack/focus order, system
Settings launch/failure/return, actual VPN/Wi-Fi read availability, refresh/rotation/process death
and animation feel on the owner's phone. No participant study, usability rating, detection metric
or A/B winner is claimed. Wider vulnerability assessment and a calibrated score are not delivered
by this presentation repair.

## Implementation notes

A read finishing differs from a security check passing. Android can reveal an observation without
enough information for the policy to assess protection. The UI should make the useful conclusion
easy to find without turning missing evidence into a reassuring green result.

The circular button is a shared design primitive; the Network feature owns its label and busy
state. This keeps geometry reusable without putting network rules into the design system. Locale
numbering is also a shared presentation decision, independent of storage.

Follow a scan through `NetworkPostureViewModel.refresh` → shared `HealthStateController` →
`RunSecurityHealthRefresh` → platform readers → domain policies → atomic repository write →
UiState. The hero and detail components render that state; they do not perform the check. Some
render functions exceed the 60-line review prompt because each describes one fixed, cohesive
group of UI states or six advice topics; they contain no platform IO or mixed storage concerns.

Router advice sources reviewed: [FTC home Wi-Fi guidance](https://consumer.ftc.gov/articles/how-secure-your-home-wi-fi-network)
and [NSA home network practices](https://media.defense.gov/2023/Feb/22/2003165170/-1/-1/0/CSI_BEST_PRACTICES_FOR_SECURING_YOUR_HOME_NETWORK.PDF).
The proxy capability follows [Android LinkProperties](https://developer.android.com/reference/android/net/LinkProperties#getHttpProxy()).
These sources support guidance/capability boundaries, not a claim that this app detected those weaknesses.
