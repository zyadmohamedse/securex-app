# SecureX: consumer experience reset and mobile-security landscape

19 October 2026 · Research and proposed corrections · Android source unchanged

## 1. Decision brief

The owner's complaint identifies a product problem: SecureX asks a novice to interpret a technical report before helping them do a recognizable task. Consistent colors and reusable components have not produced a clear journey. The app needs changes to hierarchy, interaction and capability communication across the product, not another coat of paint.

Five changes should lead the repair:

1. Put **Check a link / Scan QR / Check a message** before the health summary on Home. Follow with a compact, real device-status summary and one next action. Before assessment, show a clear invitation rather than a large report explanation.
2. Start permission review from **Camera / Microphone / Location / Contacts / Messages**, then show actual app icons and names in that selected group. Keep other sensitive access discoverable. Stop presenting an aggregate review count as a list of dangerous apps.
3. Make Network a readable view of **what Android reported, when, and what to do next**. Explain unavailable fields individually. Do not simulate certainty or network-attack detection to avoid an honest unknown.
4. Teach through **a visual example, a recognizable object and a concrete next step**. Move repeated background explanations into optional detail while retaining critical uncertainty, scope, destination host and safety advice beside the result.
5. Make onboarding a short optional demonstration. Ask for Camera when the user chooses QR; do not collect unrelated permissions at startup.

These are design recommendations, not a measured usability winner. The owner has supplied valuable first-person evidence; a novice study still needs recruitment and observation. No invented app-quality rating closes that gap.

## 2. Scope, assumptions and evidence

### What was actually reviewed

- Current working-tree source for Home, Device/Content, URL, QR-related entry, SMS, permission inspection, Network, health/results, Actions, timeline, awareness, onboarding and Settings; detector bindings, manifests, app-inspection models, permission Settings routing and the passive-network adapter.
- Roadmap status; ADRs 0008–0011; v3 design rules/tokens and reproducible reference package; prior 7/8 October regression audits; current Phase 9 release ledger and navigation/action study protocol.
- Public primary product/help/store/maintainer sources across **27 product families and three platform reference families**. These are 30 comparative profiles, not 30 installed and tested apps. Kaspersky/Avira and other version-specific evidence has explicit limitations. Bouncer and Lookout are two additional historical references, excluded from that count.
- **Eight published screenshots were visually inspected**: ESET, Bitdefender, Malwarebytes, NetGuard, Apple, iVerify, TrackerControl and Rethink. Other products have documented interaction descriptions or proposed lessons, not invented visual observations.
- A register of 72 sources with URLs, evidence type and access date. Some findings rely on indexed vendor text; the register flags the Avira direct-reader failure and older/version-specific material. Source availability and product availability are different questions.

### What was not established

This audit did not control the owner's running emulator or phone, identify its installed APK hash, trace its frame timing, install competitor apps, purchase subscriptions or run detection tests. Existing repository device evidence was inspected and preserved as historical evidence; it was not rerun. The original Phase 0/0.5 PDFs were not found in the available repository planning files. Their recorded requirements in AGENTS.md, roadmap and ADRs constrain the recommendations; independent PDF-to-plan verification remains open.

Assumptions: this request authorizes research, documentation and the standalone HTML report; app implementation will follow in bounded reviewable steps. Existing phases and policy remain authoritative. The report does not approve new permissions, Internet access, ML work, new scoring, durable inventories, remote telemetry or Phase 10. Proposals affecting navigation/design geometry or capability scope need explicit ADR/design-contract updates before Android implementation. This plan itself is not that accepted amendment.

### Evidence labels

| Label | Meaning |
|---|---|
| Owner report | The experience described in this conversation; not a population measurement. |
| Code-confirmed | The current source supports this behavior/structure; exact installed build remains unverified. |
| Visual reference | A published screenshot or repository reference was inspected; it can be older than today's app. |
| Vendor documented | A help/product/store source describes the feature; no independent accuracy/performance claim. |
| Proposal | An interaction or implementation recommendation, pending design and device validation. |
| Pending | Hands-on, OEM/API, novice, accessibility or performance evidence still needed. |

## 3. Why the current experience fails

| Finding | Evidence and consequence | Correction | Acceptance evidence |
|---|---|---|---|
| F01 — Home begins with a report | `HomeScreen.kt` renders HealthSummaryCard, scope copy and refresh before quick actions. A novice sees an abstraction before a job. v3 Home reference confirms the large first card. | Task shortcuts first, compact assessment entry second, one source-backed next action third. | Novice can find link/QR/message without scrolling at baseline text; all remain reachable at large text. |
| F02 — Permission work has no useful starting point | `reviewApps()` includes any grant, positive enabled access or declared special access. Reported 156/73 counts are owner observations, not reproduced data. The queue implies 73 decisions without explaining priority. | Capability-first groups; neutral counts; one group at a time. Full list remains secondary. | Every observed grant projects into the correct group; no declaration is represented as enabled access or a threat. |
| F03 — Apps are visually interchangeable | `InspectorAppRow` uses `SecureXIcons.Apps` for every app; `InspectedApp` has a transient label but no app-icon presentation path. | Platform-loaded app icon plus OS label, with a fallback and package detail for ambiguous names. | Missing icon, duplicate label, uninstalled app and work-profile limits handled without expanding inventory. |
| F04 — Review leads to another explanation screen | Permission detail renders scope, identity, multiple notes and written steps, then app Settings. | Selected category → app row → concise handoff sheet with a 2–3-step illustration and one Open app settings action. | User reaches the best supported system route and knows what remains to tap; launch failure recoverable. |
| F05 — A toggle expectation exceeds consumer authority | Current navigator uses ACTION_APPLICATION_DETAILS_SETTINGS; no revocation capability. | Honest Manage action. Test narrow public special-access routes when supported. Do not draw a fake grant switch. | No UI implies that SecureX has changed a grant; recheck occurs only on explicit user action. |
| F06 — Network repeats itself | `WifiAnalyzerScreen` combines summary, fact cards, storage note, refresh/settings, retained-issue rows and HealthCheckList. Same facts can occupy multiple layers. | One compact connection diagram; one row per fact; separately labeled previous findings and unavailable observations. | Each current fact appears once in primary view; previous timestamps and uncertainty stay visible. |
| F07 — Unknown values look like a failed scan | Adapter intentionally has limited API/default-network observations; the current fact card emphasizes generic `checkStatus`. | Explain specific state and reason: older Android, VPN hides underlying Wi-Fi, no network, redacted field, failed read or unsupported type. Use only reasons actually known. | No guess about an OEM restriction; unknown is never translated to protected. |
| F08 — Some detection capability is absent | `DetectorModule` binds UnavailableUrlThreatDetector and UnavailableSmsThreatDetector. Local rules still run; no real ML model is integrated. | Concise “Local checks only” coverage and uncertainty beside the result; specific supported evidence; real integration remains a separate evaluated handoff. | Copy exactly matches the engine and policy. No fictional confidence or stronger verdict. |
| F09 — Message results multiply report blocks | SMS loops over links, reusing host and verdict presentations; each can repeat substantial guidance. | Message-level summary, visible global safe advice, compact link rows with every canonical host, selected-link detail. | Distinct URL variants, failures and omitted-link counts remain visible; no warning buried. |
| F10 — Device labels overlap | Device has Privacy and App indicators rows pointing to the same permission destination without distinct entry state. | Give the same feature typed entry modes: permissions overview vs special-access overview; preserve shared implementation. | A user selecting either label arrives at the promised information; Back retains nonsensitive category context. |
| F11 — Actions is another report | Actions begins with full health summary and a note, then filters and multiline finding rows/buttons. | Show one actionable finding first, then grouped list; missing coverage separate; explicit observation time. | Existing ordering/severity/source preserved; opening Settings never clears a finding. |
| F12 — Onboarding exists but mainly explains | Welcome is title/body/start; setup is list descriptions plus privacy note. It does not demonstrate the jobs. | Optional step-by-step visual demonstration with a skip route and a first useful task. | Saving failure/retry and success-only completion remain; denial never traps the user. |
| F13 — Awareness is a stack of articles | `AwarenessScreen` renders multiple SecureXNote bodies. | Short visual scenarios with a decision and reveal; contextual tips attached to an actual result. | Synthetic offline examples are labeled learning exercises, never simulated detector evaluation. |
| F14 — Persistent chrome consumes space | Accepted v3 roots reserve masthead, a 48dp Settings row and 80dp navigation plus system insets. On small screens this competes with the task. | Preserve five destinations and Settings access, but measure content budget and prototype compact/adaptive alternatives. | Update ADR-0011/design contract before implementation; AR/EN labels, focus and large text remain accessible. |
| F15 — Smoothness is not yet diagnosed | Owner reports poor feel. Release ledger records older frame overruns and incomplete large-list/profile-gain work. Those measurements do not establish this installed build's cause. | Verify artifact/build mode, record traces for real journeys and optimize observed bottlenecks. | Matched physical-device release/benchmark measurements, traces and regressions; no fake scan delay. |

The common failure is not “all text is bad.” A host name, a danger label, a short reason and the next action are essential. The problem is repeating explanations at the same visual weight as decisions. An icon without a label can be just as confusing as a paragraph.

## 4. Product principles that guide every correction

**Recognize → decide → act → verify.** Show a recognizable task or object; reveal only the evidence needed for the present choice; make one action explicit; verify the result with a real assessment. Do not celebrate a Settings launch as resolution.

Use three presentation layers. Layer 1 contains the task/result, essential uncertainty and safe action. Layer 2 contains the short reason and relevant scope. Layer 3 contains evidence, policy versions and background material. This changes disclosure order, not security policy. In large text it is acceptable to scroll; clipping or shrinking important content is not.

Give icons a job. Camera identifies a permission group; an actual app icon identifies an app; arrows show a real route; a lock conveys only the particular observed fact. Pair status colors with labels and shapes. Avoid shield illustrations that imply protection services SecureX does not provide.

Draft copy budget: one short title, one result/benefit sentence and one next action in the primary task block. This is an editorial target, not a fixed line limit or a reason to truncate Arabic. Keep native text growth and optional detail. Do not hide a critical warning, incomplete coverage or an omitted-link warning to hit a density target.

## 5. Reworked journeys for every existing feature

### 5.1 Home: let a user do something immediately

Proposed first viewport: physical-left wordmark and short greeting/context; “What would you like to check?”; three labeled tool controls; compact “Device check not run” or a real last-assessment line; one action such as Review device settings. No overall score or protective green hero.

After assessment, summary values must come from current coverage and retained findings, not made-up progress. A useful task shortcut must not trigger a health assessment. Store a bounded coded summary only after explicit refresh; disclose that storage beside the action. Show an independent storage/save failure if assessment facts were read but not saved. Existing errors/loading states must survive the visual simplification.

Home should not duplicate every category row already present in navigation. Keep direct quick tools, the next source-backed action and a discoverable path to full details. A shorter Home is useful only if novices still find permissions, Settings and Actions.

### 5.2 Permissions: category first, app second, choice third

Proposed overview groups: Camera, Microphone, Location, Contacts, Messages; remaining Phone/Media/Calendar under an equally discoverable “Other access” section. Special access gets its own section because accessibility, notification access, administration, overlay and unknown-app installation are different observations and controls. This is presentation emphasis, not a claim that the other categories are harmless.

Each category shows a meaningful glyph, neutral count of observed visible apps and up to a few recognizable icon previews. Tapping opens the full group; count badge and “View all” prevent hidden overflow. One app may occur in multiple groups. Group counts therefore cannot be summed into a unique app total. Empty means “No grants observed in visible apps,” not “No app can use this.” Explain scope once at the group header.

Group page: app icon + OS name + specific observed capability + Manage. No repeated multi-permission paragraph per row. Search is useful within a large group, with stable sorting and a view-all mode. Use lazy rows; don't replace the 73-item list with 73 heavyweight cards. Selection of a category can be nonsensitive restored state; selected package identity stays in the session.

Handoff sheet: selected app and capability at the top; one line on impact (“Turning this off may stop taking photos in this app”); a short illustrated route **App info → Permissions → Camera**; Open app settings. The illustration is a guide, not a screenshot of the actual OEM UI. If we cannot guarantee a direct permission page, say so before launching. On return, keep the session's place and show “Recheck access”; no automatic scan and no optimistic success toast.

Implementation: project the existing `grantedClusters` into group UI state without adding another inventory or classifier. Load bounded icon thumbnails from already visible packages through a presentation/platform adapter in the allowed module graph; keep Bitmap/Drawable/Context out of pure model/domain. Memory-only icon cache scoped to the inspection session; no disk cache, package logs or whole-inventory preload. Handle missing icon/package and placeholder fallback. Labels are bounded/transient, package ID disambiguates in detail, and a spoofed logo/name never establishes trust. Any domain-port change or new module needs explicit review and an allowed-edge rule.

### 5.3 Permission control: feasible and infeasible versions

| Option | What is supported | Decision for SecureX |
|---|---|---|
| Display grants already observed for visible apps | Existing metadata can support grouped read-only review, with known scope limits. | Recommended now; no extra sensitive permission. |
| App Settings handoff | Public ACTION_APPLICATION_DETAILS_SETTINGS targets an app package. OEM settings content varies. | Reliable baseline; improve the surrounding visual guidance and launch failure. [S61](https://developer.android.com/reference/android/provider/Settings) |
| Public special-access settings | Overlay/install/listener/accessibility/security actions have different contracts and some caller-only restrictions. | Evaluate each action/API separately; use only documented target semantics and tested fallback. [S61](https://developer.android.com/reference/android/provider/Settings) |
| Universal app + Camera exact deep link | AOSP contains permission-management intents, but relevant entries are hidden/SystemApi rather than a normal public SDK guarantee. | Do not promise or hardcode hidden permission-controller components. An OEM-specific improvement is a separately tested optional route, not universal support. [S63](https://android.googlesource.com/platform/frameworks/base/+/master/core/java/android/content/Intent.java) |
| Toggle another app's runtime grant | DevicePolicyManager control requires device/profile owner or delegated authority and has further sensor restrictions. A regular app does not receive it by being a security app. | No direct switch in current consumer SecureX. [S62](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPermissionGrantState(android.content.ComponentName,%20java.lang.String,%20java.lang.String,%20int)) |
| Accessibility automation | Some tools automate system UI with extra access; it is a distinct mechanism subject to policy, consent, fragility and security review. | Not a shortcut authorized by this report. Re-evaluate necessity and policies only for a separate proposal. [S64](https://support.google.com/googleplay/android-developer/answer/16558241) |
| Root, ADB, Shizuku or enterprise enrollment | Different privilege models, onboarding and support burden. | Outside this consumer plan; do not require these to make permission review usable. |

A switch can truthfully control a SecureX setting or a real firewall rule. It cannot merely animate a permission that did not change. Camera/Microphone are sensitive, but a permission is not inherently unjustified: photography, calls, navigation and accessibility can be legitimate uses. Ask “Do you use this feature in this app?” rather than instructing everyone to revoke everything.

### 5.4 Network: useful without pretending to inspect the Internet

Before check: one connection illustration and “Read connection details”; short scope/storage line beside the action. Current refresh also assesses device/apps/network and saves a coded health summary. Keep that scope explicit until a separately approved nonpersisting network-only workflow exists. A relabeled “Network scan” would be inaccurate.

After check: a simple **Phone → default connection → Android connectivity report** diagram. The final node must not say “Internet safe.” Show a source timestamp and a short scope label: “Default network at last check.” Offer one primary safe action only when justified, e.g. Review Wi-Fi settings for a recorded open-link finding. Do not advise disabling an existing VPN just to reveal Wi-Fi information.

Fact rows should use plain, specific values: “VPN connection reported”; “Android reported Internet connectivity”; “System Private DNS: active/inactive/not available”; “Wi-Fi link type: reported value/not available.” VPN/DNS are information, not PASS/FAIL. PSK/EAP remains a broad personal/enterprise type, not exact WPA2/cipher strength. OS validation is reachability, not router trust or interception testing. [S66](https://developer.android.com/reference/android/net/wifi/WifiInfo.html#getCurrentSecurityType()), [S72](https://developer.android.com/develop/connectivity/network-ops/reading-network-state)

| Situation | Primary presentation | Explanation/action |
|---|---|---|
| Older than API 31 | Wi-Fi link type unavailable | “This Android version doesn't expose it through this check.” Optional device settings guide. |
| VPN is the default transport | VPN reported; underlying Wi-Fi unavailable | Do not infer the underlying network's encryption or identify its router. |
| No default network | No connection to assess | Offer connection settings and explicit recheck, not a failed-security badge. |
| Unsupported/vendor type or missing data | Link type not available | State only what is known; don't claim a missing permission without evidence. |
| Optional private-DNS read fails | Preserve other facts; DNS unavailable | Local retry guidance; no whole-result reset. |
| Retained earlier finding | “Previously observed [time]” in a separate section | “Not confirmed by this check; may describe an earlier connection.” |
| Repeated read failure on supported device | Recoverable check failure | Retry; collect nonsensitive reproduction metadata during testing, not raw network identifiers. |

Do not erase missing coverage to create a comforting screen. Avoid leading with an entire dashboard of unavailable tiles: group these into a concise “Not available in this check” section while retaining its count, reason and access to every field. No new network probe, SSID, router scan or location permission follows automatically from a complaint about unknowns. Richer network protection would require a justified ADR-0009 revision, INTERNET/privacy review, implementation and evidence.

### 5.5 Device protection and health

Start with observable items such as screen lock and the current existing checks, using recognizable icons and short state labels. Separate an observation that warrants review from an unavailable check and from Android version/patch information. Don't introduce patch-age danger thresholds or supported-OS assertions absent an approved policy.

Give one observed finding a direct action; move policy version/coverage provenance into detail. Keep assessment time, missing coverage and previous findings visible enough to interpret the result correctly. Rename UI labels for ordinary language only at the resource layer; persisted codes/domain mapping stay stable. Do not convert “review observed” into “phone infected.”

### 5.6 URL and QR

Input: recognizable link field and Paste action; brief privacy line; optional synthetic example clearly labeled demonstration. Disable repeated Analyze taps while real work is running, expose cancel and recovery. Never read clipboard without the user's action.

Result: canonical destination host in isolated LTR; existing verdict and essential limitation; one strongest safe next action; short reason/evidence preview and optional detail. A visual host emphasis can reveal `brand.example.attacker.test` without changing URL extraction/normalization. Do not highlight a “brand” fragment as verified identity. Preserve original path/query/fragment/encoding for analysis, never silently open a suspicious destination.

QR: a camera frame with an opaque readable instruction panel; contextual Camera rationale; actual system request only after the choice; useful paste alternative for denial/no camera. Decode → canonical destination → explicit analysis remains clear. Non-URL QR needs its own supported-content message, not a security failure. Avoid artificial scan animation/delay; release camera resources on background/exit and test real permission/lifecycle flows.

### 5.7 Pasted/shared message review

Use “Check a message” rather than promising inbox monitoring. Share/paste is the input. Result shows the existing message-level verdict, the current local-check coverage and the strongest advice first. Keep the message collapsed by default but available in the transient session.

Use compact per-link rows with a canonical host for every valid result, including when the summary is collapsed. Keep per-link status and critical advice reachable without a maze. Show failed/invalid/omitted candidates explicitly; a row with no result cannot look cleared. Different URLs on the same host may produce distinct analysis and must not be deduplicated by host. No SMS history, inbox permission, notification access or device-health contribution is added.

### 5.8 Actions and finding detail

Top level: source-backed next action, grouped remaining findings, missing assessments and optional temporary content guidance as separate sections. Preserve existing severity/time/stable-ID order; visual grouping must not create a new prioritization policy. “Review” is more honest than “Fix all.” A short “Why now?” line can reveal source and timestamp; retained network findings always identify their historical limit.

Detail: object/finding → observed state/time → consequence in plain language → one supported settings action → explicit confirming check. “Opened settings” is navigation feedback, not resolution. No Mark fixed, dismissal, snooze or second mutable task database is proposed. Content advice remains transient and cannot be reconstructed from host-only history.

### 5.9 Timeline and URL history

Timeline should group coded assessment changes by assessment date, with a compact icon and event title. Expanded detail explains changes between observations, not an exact event time. Preserve latest-100 bound, migration, atomic snapshot/event writes and serialized health deletion.

URL history remains opt-in, redacted and labeled as limited saved information. Show recognizable host, verdict/time where actually stored, and deletion. Don't imply a redacted host entry can reopen the full original analysis or reproduce a full URL. Empty/off/read-error states remain distinct. No long translations get ellipsized to hide the destination.

### 5.10 Settings, data controls, privacy and awareness

Settings: short grouped rows and current selections; test discoverability from every root. A Settings placement change requires ADR-0011 amendment. Data Controls: one labeled toggleable row for URL-history consent, inline save state/error/retry, explicit deletion scope and confirmation. Health deletion must not alter URL consent. Long legal/privacy detail is legitimate here; offer a short visual data map first: input in memory, optional redacted URL history, coded health snapshots, no app-owned Internet transmission.

Awareness: a small offline scenario (“A parcel message asks you to pay”) with an illustration and two choices, followed by one short explanation and a safe verification step. All examples are synthetic, manually authored and not detection output. Contextual education should be available beside an actual finding. No feed, engagement streak, daily fear notification or remote analytics is needed.

### 5.11 First-run walkthrough and permission timing

Proposed path: **Choose language → see three jobs → try one optional synthetic demonstration → choose your first real task**. Keep Skip available and make replay accessible from Settings. Use the same geometry/components in both themes; actual product copy is in Arabic default resources plus English resources.

| Moment | Visual cue and short rationale | Request/access |
|---|---|---|
| Welcome | Link, QR and message examples, one benefit each | None. No account or startup permission wall. |
| User chooses Try QR / Scan QR | Camera frame; “Camera lets you read a QR code.” | Request CAMERA in context; explicit Not now/paste alternative. |
| User chooses message check | Share-to-SecureX illustration | No READ_SMS; accept selected shared/pasted text. |
| User chooses link check | Paste or share link illustration | No clipboard permission prompt; clipboard read only on Paste. |
| User chooses device/network check | Small local-summary/storage cue | No extra sensitive permission for current passive facts. ACCESS_NETWORK_STATE is normal manifest access. |
| User chooses Save redacted history | Example of stored host-only entry and its limit | Explicit opt-in; OFF by default; state persists only after successful save. |

Do not make a novice grant Camera merely to reach Home. Denial is a normal user choice. Permanent denial offers a user-initiated app settings route; don't repeatedly prompt. Preserve loading/failure/retry on onboarding completion; navigation follows a successful save. [S65](https://developer.android.com/training/permissions/requesting)

## 6. Competitive synthesis: what to learn and what to reject

### Six patterns with strong relevance

1. **Permission category → apps → detail.** Panda and ESET document this pattern; Android permission manager supplies an authoritative native version. This is a direct structural answer to the owner's 73-app queue. It does not prove those apps are misusing access. [S14](https://help.eset.com/ems/11/en-US/security_audit_application_audit.html), [S24](https://www.pandasecurity.com/homeusers/downloads/docs/product/help/pd/en/043.htm), [S56](https://support.google.com/android/answer/13530434?hl=en), [S57](https://support.google.com/android/answer/9431959?hl=en)
2. **A local action on a recognizable row.** Malwarebytes' inspected iOS screen pairs feature names/icons with Activate/Chat; NetGuard pairs app icons with real connection controls. SecureX should adopt recognition and action locality while being explicit about its own authority. [S18](https://help.malwarebytes.com/hc/en-us/articles/31589740920731-Malwarebytes-for-Android-and-iOS-Quick-Start-Guide), [S44](https://netguard.me/)
3. **Problem → concrete fix.** The dated iVerify Android image makes settings actions visible near issue state. SecureX can do this with its existing findings, without copying compromise/secure labels. [S36](https://www.iverify.com/blog/iverify-basic-is-now-on-android)
4. **Contextual activation.** Bitdefender shows a focused setup state and illustrated benefits, then guides platform access. SecureX needs a much smaller least-permission version around Camera, not an Accessibility/SMS setup wall. [S04](https://www.bitdefender.com/consumer/support/answer/42907/), [S05](https://www.bitdefender.com/consumer/support/answer/106015/)
5. **Separate OS platforms and editions.** ESET's network-version limit, Sophos managed/unmanaged distinction and Avast's replacement rollout show why old feature lists are unreliable. [S07](https://support.avast.com/en-en/article/4270/), [S08](https://support.avast.com/en-eu/article/Mobile-Security-FAQ/), [S13](https://help.eset.com/ems/12/en-US/), [S34](https://support.home.sophos.com/hc/en-us/articles/360041259751-Sophos-Intercept-X-For-Mobile-Guide-for-Sophos-Home-customers)
6. **Distinguish code, grants and activity.** Exodus reports ingredients; SecureX reads grants; Android/Apple system tools can show access history; TrackerControl/PCAPdroid observe network activity. These are different evidence types, not interchangeable UI labels. [S41](https://trackercontrol.org/), [S46](https://emanuele-f.github.io/PCAPdroid/quick_start.html), [S52](https://reports.exodus-privacy.eu.org/en/), [S56](https://support.google.com/android/answer/13530434?hl=en), [S59](https://support.apple.com/en-ie/102188)

### Competitor features SecureX currently lacks

| Feature family | Competitor examples | Current SecureX | Future decision |
|---|---|---|---|
| Permission categories and app icons | Panda, ESET; Android/Apple native views | Grants exist, category-first overview and real app icons absent | High-value repair using present observations; bounded transient icon adapter. |
| Short illustrated contextual guides | Bitdefender setup, iVerify action guidance | Mostly text notes/steps | High-value UI/content repair; validate novice comprehension. |
| Automatic app malware protection | Bitdefender/ESET/Norton/others | Not implemented; local URL/SMS rules are different | Separate threat model, engine, update/evaluation and visibility/release review. No model work in this task. |
| Background scam text/notification filtering | Bitdefender, Malwarebytes, Avast One | Selected paste/share only | Sensitive access, store policy, background reliability and privacy scope decision. |
| URL reputation / live phishing blocking | Major suites, Sophos | Offline local checks; no live reputation | INTERNET/backend or update-source ADR and data-minimization design. |
| Local tracker blocking / per-app firewall | TrackerControl, Rethink, NetGuard, DuckDuckGo, Lockdown | No traffic service or VPN | VpnService, foreground lifecycle, routing/leak/battery tests, one-VPN coexistence and privacy review. |
| Rich network/traffic diagnostics | PCAPdroid/Rethink; suite-specific inspectors | Passive default-network facts | Explicitly deferred; active capabilities must earn permissions and claims. |
| Breach/identity monitoring | McAfee, F-Secure, major suites | No identity processing or account | Online service, consent, region/support model; low fit for offline-first core. |
| Authenticator / secrets vault | Sophos tools; suite vaults | Not implemented | Large separate security/recovery responsibility; defer unless core scope changes. |
| Anti-theft / parental control / app lock | Several suites, version-dependent | Not implemented | Different privilege/reliability and product goals; no automatic parity backlog. |
| Sensor-usage timeline | Android/Apple system; Privacy Dashboard app claims | Grant snapshot only | Prefer native guidance; extra observation history requires justified capability/privacy decision. |
| Overall score | Some suites including Malwarebytes/Quick Heal | Deliberately deferred | Do not add to improve appearance; needs an approved calibrated policy and evidence. |

Borrow workflows, not unsupported security claims. Do not add cleaners, battery “boosters,” giant scan percentages, alarmist counters or paywall-driven “issues” just because competitors bundle them. Each new feature must answer a real user job, identify the required data/authority, define its failure states and prove its limits.

### Platform and implementation reality

An iOS “security app” is not automatically a cross-app antivirus scanner. Third-party apps are sandboxed and must use explicitly provided system services. System Safety Check and App Privacy Report have a different authority level. VPN/network extensions, browser tools, identity services and computer-assisted analysis can provide real but different protections. Vendor marketing is not enough to infer the mechanism. [S59](https://support.apple.com/en-ie/102188), [S60](https://support.apple.com/en-euro/guide/personal-safety/-ips2aad835e1/web), [S67](https://support.apple.com/en-au/guide/security/sec15bfe098e/web)

Similarly, a no-root Android firewall uses a real traffic pathway such as VpnService; it does not gain Camera grant control. Existing VPN use creates compatibility questions. New network features would also change SecureX's no-INTERNET contract. No competitor feature silently overrides ADRs 0008–0011. [S44](https://netguard.me/), [S46](https://emanuele-f.github.io/PCAPdroid/quick_start.html), [S48](https://duckduckgo.com/duckduckgo-help-pages/p-app-tracking-protection/is-app-tracking-protection-a-vpn), [S49](https://duckduckgo.com/duckduckgo-help-pages/privacy-pro/vpn/app-tracking-protection)

## 7. Smoothness: investigate the right build and journey

Separate three complaints: **rendering jank**, **waiting for work**, and **mental effort**. Permission grouping reduces decision overload, but does not automatically improve frame timing. Animation can hide neither a slow metadata read nor confusing navigation.

1. Record the installed build/artifact, device, API, refresh rate, font/display scale and build mode. Compare release/benchmark artifacts, not only debug runs in Android Studio. Existing profile packaging is not proof of a delivered gain. [S68](https://developer.android.com/develop/ui/compose/performance), [S69](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview)
2. Trace cold start, Home→QR, permission inspection and 200-item/group scrolling, return from Settings, message with the maximum supported link count, language recreation and root navigation. Include low-end physical-device evidence and the owner's device when available.
3. Measure frame timing/overrun distribution and user-visible time to ready with the repository benchmark setup. Keep the device/build/scenario matched; retain traces and failures. The 18 October gate ledger records older cold-start/frame evidence but current installed-build behavior remains unmeasured here.
4. Optimize only demonstrated bottlenecks: memory-only bounded icon thumbnails off main, stable keys, lazy group/app lists, minimal state reads, no repeated expensive projection during scrolling, cancellation and no hidden assessments on tab changes.
5. Use native press/ripple feedback and existing motion tokens. Real work determines completion; no fake percentages, artificial scan time or looping “secure” celebration. Respect system motion settings. Keep the primary task location stable across loading/error/result transitions.

## 8. Implementation sequence inside existing phases

This is a proposed sequence of repair packets within existing Phases 3–9. Do not create a new giant phase, start Phase 10, migrate navigation libraries, rebuild the database or replace the architecture to solve information hierarchy.

| Packet | Deliverable | Dependencies / acceptance |
|---|---|---|
| A — Evidence and interaction prototype | Confirm installed build/screens; agree task-first Home, category-first permissions, network states and onboarding using synthetic fixtures. | Record novice tasks and unchanged verdict/health rules. Update ADR-0011/design rules for any shell/geometry changes before app code. ADR-0010 clarification for transient icon handling; no broader visibility. |
| B — Home + permissions | Task order, grouped grants, app icons, app/special entry modes, tested handoff guidance. | Focused projection/icon/ViewModel/Compose tests; missing app/icon, duplicates, empty/partial/failed inspection, cancellation, busy taps. No sensitive saved state. |
| C — Network + device results | Single-source fact presentation, reason-aware unavailable states, compact coverage, current/previous separation. | Preserve normalized facts and existing policy outputs. Test API gates, VPN, optional-read isolation, no connection, stale finding, network switch, save/read failure. |
| D — Content + onboarding + awareness | URL/QR/SMS compact result hierarchy; contextual Camera; skippable demonstration and visual learning cards. | Canonical hosts, extraction correctness/limits, critical advice, denial/recovery, cancellation, repeated share, rotation/process death and save-failure gates. No model simulation. |
| E — Actions + history + Settings | Finding-first actions, grouped timelines, concise data map and consent flow. | Same snapshot truth, timestamps, ordering, migration/atomic deletion/consent tests; return from Settings is not resolution. |
| F — Quality and formative validation | AR/EN, theme/font/window/focus/TalkBack; measured performance and novice findings. | Debug build, focused tests, lint, release R8 and current-build device matrix. Write/update Phase 9 learning guide after app coding; don't claim current validation from browser fixtures. |

For each packet, inspect and explain planned changes/assumptions before coding; keep changes reviewable; build/test/lint and record what actually ran after app changes. Architectural options must be explained to the owner. Retain existing edge guards, detector swap point, pure Kotlin vocabulary, coded outcomes and transient content. Learning material should explain projection versus authority, grant versus use, confidence versus severity and why explicit rechecks matter.

## 9. Validation and research plan

Use the existing `docs/testing/navigation-action-center-study.md` as the base. Proposed matched tasks: find apps with Camera; identify whether a grant means misuse; reach a permission choice through supported Settings; return and recheck; interpret VPN with unavailable Wi-Fi; interpret an earlier network finding; analyze a synthetic message without inbox access; deny Camera and use paste; find data deletion and distinguish URL consent.

Predefine comprehension, not visual preference, as primary: correct task completion **and** correct interpretation of scope/time/uncertainty/next step. Record wrong turns, help requests, dangerous misinterpretations and time as supporting observations. Compare existing vs proposed interaction with matched synthetic facts and counterbalanced/randomized order; separate navigation and result-layout experiments. Do not count a small pilot as proof of a winner or invent a target percentage after seeing results.

Recruit Arabic- and English-reading novices, some with accessibility/large-text needs. Record anonymous participant codes and configuration locally; no personal URLs/messages, app inventories or network identifiers. Run a formative round, repair observed failures, then repeat with new participants where possible. A confirmatory study needs a sample-size rationale and analysis plan; no participants were recruited in this task.

Device matrix: current owner phone/emulator plus at least another OEM; supported older API paths 26/28, 30, 31+; VPN and no-connection; work-profile filtering as applicable; light/dark and Arabic/English; narrow/landscape and large font/display scale; TalkBack focus and state announcements; real QR camera permission denial/grant/reentry; repeated share; rotation/background/process death; save/read failure and deletion serialization. Report missing cells explicitly.

Safety invariants must survive every design comparison: no SAFE verdict; unknown is not pass; every URL result shows canonical host LTR; historical network finding is not current-network identity; opening Settings is not resolution; no content verdict contributes to device health; no raw content or inventory persists for continuity; consent remains explicit/off-by-default at the storage boundary.

## 10. What this deliverable changes

Only new research/report files and their generator are added. Android source, manifests, dependencies, ADR authority, roadmap phase status and existing working-tree changes are untouched. The visual report contains proposed interactive demonstrations with synthetic data, not a new app UI and not a working security engine.

This research does not close the release gates. The current ledger already distinguishes historical phone evidence, owner-observed TalkBack, pending current-build checks, novice-study gaps, OEM gaps and unsigned/signed delivery. Those distinctions remain valid.

## 11. Repository evidence map

Paths below are repository-relative to make the document portable. They identify the inspected source; the working tree is evolving, so line numbers are not treated as frozen.

- Home: `feature/home/src/main/kotlin/com/securex/feature/home/HomeScreen.kt`
- Permission list/projection: `feature/permissioninspector/src/main/kotlin/com/securex/feature/permissioninspector/PermissionInspectorScreen.kt` and `PermissionInspectorViewModel.kt`
- App rows/handoff guidance: `InspectorAppRow.kt`, `InspectorPermissionDetail.kt` in that feature; `app/src/main/kotlin/com/securex/navigation/InspectorSettingsNavigator.kt`
- Grant vocabulary: `core/model/src/main/kotlin/com/securex/core/model/AppInspection.kt`
- Passive observations: `core/data/src/main/kotlin/com/securex/core/data/health/AndroidNetworkPostureProvider.kt`
- Network presentation: `feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/WifiAnalyzerScreen.kt`; `core/ui/src/main/kotlin/com/securex/core/ui/health/NetworkFacts.kt`
- Unavailable models: `core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt`
- Results: `feature/urlscanner/.../UrlScannerScreen.kt`, `feature/smsscanner/.../SmsScannerScreen.kt`, `core/ui/.../verdict/RiskVerdictView.kt` (full paths follow the module/package structure above)
- Other flows: `feature/analyze/.../DeviceScreen.kt`, `AnalyzeScreen.kt`; `feature/onboarding/.../WelcomeScreen.kt`, `SetupScreen.kt`; `feature/securityscore/.../ActionCenterScreen.kt`, `HealthTimelineScreen.kt`; `feature/settings/.../SettingsScreen.kt`, `PrivacyScreen.kt`; `feature/awareness/.../AwarenessScreen.kt`
- Constraints: `docs/adr/0008-health-coverage-and-storage.md`, `0009-passive-network-posture.md`, `0010-scoped-application-inspection.md`, `0011-security-navigation-and-action-center.md`; `new designs/DESIGN-RULES.md`, `new designs/redesign-v3-2026-10-12/README.md` and `src/tokens.json`
- Regression/evidence: `docs/audits/2026-10-07-code-audit.md`, `2026-10-08-repair-review.md`; `docs/release/phase-9-gates.md`; `docs/testing/navigation-action-center-study.md`

## 12. Competitor dossiers and source register

The reproducible generator appends all 32 dossiers and the 72 linked sources below. Every dossier separates feature claims, documented/observed flow, implementation knowledge, transferable lesson and limits. Public documentation does not reveal proprietary internals; where a mechanism is unknown it is not invented.

<!-- GENERATED-DOSSIERS -->

### 01. Norton Mobile Security / 360

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Documented

**Features.** Android: App Advisor, malware/web checks, Wi-Fi alerts, reports and scam tools. iOS: web, Wi-Fi, device and scam protections; feature parity is not assumed.

**UI and journey.** Published feature descriptions organize protection into named modules and a report card. Exact current dashboard layout was not visually audited.

**Implementation evidence.** App reputation and scam services exceed SecureX's passive, offline scope. Public descriptions do not reveal the complete detection algorithm.

**Lesson for SecureX.** Make the next action identifiable by task and show a concise observation summary.

**Limits.** Do not copy broad protection language, report-card scores or cloud-backed results. Tier, region and OS affect availability.

Sources: [S01: Norton Android product](https://us.norton.com/products/mobile-security-for-android), [S02: Norton iOS product](https://us.norton.com/products/mobile-security-for-ios).

### 02. Bitdefender Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Visual + documented

**Features.** Android combines malware checks, web/scam protection, app anomaly detection and account privacy. iOS has web/scam setup using platform configuration.

**UI and journey.** Inspected Android activation screenshot: one OFF state, one Turn On button, three illustrated benefits and labeled bottom navigation. Help describes warning → detail → practical advice.

**Implementation evidence.** Android help explicitly requires connectivity for activation/cloud malware scanning. Scam setup uses sensitive access; iOS Web Protection uses VPN configuration.

**Lesson for SecureX.** Teach one action at a time; use a small alert summary with one meaningful next step.

**Limits.** Warning history and automatic SMS/notification inspection are outside current SecureX. A VPN configuration is not evidence that every app is protected.

Sources: [S03: Bitdefender Android features and cloud requirement](https://www.bitdefender.com/consumer/support/answer/2503/), [S04: Bitdefender Android Scam Protection setup](https://www.bitdefender.com/consumer/support/answer/42907/), [S05: Bitdefender iOS Scam Protection setup](https://www.bitdefender.com/consumer/support/answer/106015/), [S06: Bitdefender iOS Web Protection](https://www.bitdefender.com/consumer/support/answer/2059/).

### 03. Avast One / legacy Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Documented; transition checked

**Features.** New Avast One documents Smart Scan, scam tools, VPN, breach alerts and vault functions. Android additionally documents App Lock and cleanup.

**UI and journey.** Current help uses Explore → named feature and feature-specific setup. Legacy Mobile Security references must be marked historical; new installs are being transitioned.

**Implementation evidence.** Docs distinguish a local VPN for Web Guard from the separately configured VPN product. Availability is rolling out; paid features differ.

**Lesson for SecureX.** Separate available features from features needing setup, and explain the benefit at activation time.

**Limits.** Do not inflate disabled optional features into device-danger findings. Legacy screenshots cannot establish today's navigation.

Sources: [S07: New Avast One Android/iOS getting started](https://support.avast.com/en-en/article/4270/), [S08: Avast Mobile Security legacy transition](https://support.avast.com/en-eu/article/Mobile-Security-FAQ/).

### 04. AVG AntiVirus / Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Documented

**Features.** Android: scanning, web controls, App Lock, breach-related and photo features. iOS product emphasizes network/privacy tools, VPN and protected photos.

**UI and journey.** Help describes named feature entry, explicit setup and per-app App Lock sliders. These sliders control AVG's lock feature, not Android camera grants.

**Implementation evidence.** App locking and web protection have their own mechanisms and permission requirements. Their visual switches are not proof of OS privilege.

**Lesson for SecureX.** Show state at the object the user recognizes: an app row with a clearly named action.

**Limits.** Marketing references to iPhone malware removal do not establish cross-app antivirus access; verify the actual mechanism against the iOS sandbox.

Sources: [S09: AVG Android FAQ](https://support.avg.com/SupportArticleView?l=en&urlName=android-avg-antivirus-faq), [S10: AVG Android flow](https://support.avg.com/SupportArticleView?l=en&urlName=use-android-avg-antivirus), [S11: AVG iOS product](https://www.avg.com/en-us/mobile-security-for-iphone-ipad).

### 05. Avira Antivirus Security

**Platform:** Android; iOS offering needs separate recheck · **Family:** Security suite · **Evidence:** Indexed vendor evidence

**Features.** Android product lists antivirus, privacy advisor and VPN-related protection.

**UI and journey.** The product positions Security, Privacy and Performance as broad tool areas. The current app's exact screen geometry and routing were not inspected.

**Implementation evidence.** A permission advisor can display metadata; that alone cannot determine necessity or misuse. Published feature presence is not a performance measurement.

**Lesson for SecureX.** Keep privacy tasks discoverable as a category with concise summaries.

**Limits.** Direct web-reader access failed. Do not rely on old anti-theft lists or assume Android/iOS parity; hands-on review remains open.

Sources: [S12: Avira Android product](https://www.avira.com/en/free-antivirus-android/).

### 06. ESET Mobile Security

**Platform:** Android · **Family:** Security suite · **Evidence:** Visual + documented

**Features.** v12 lists antivirus, anti-phishing, audit/report, App Lock, payments and anti-theft. Network Inspector is explicitly limited to Android 12 or older.

**UI and journey.** Inspected dashboard: dominant scan action; modules grouped under Security, Privacy and Device. v11 Application Audit documents category → app → permission detail.

**Implementation evidence.** Audit can organize permission observations without being a revocation API. Network capability support changes with Android versions.

**Lesson for SecureX.** Use categories to reduce a long decision list; expose one clear primary task.

**Limits.** Do not copy 'protected' as a whole-device guarantee or advertise an older network feature as universally available.

Sources: [S13: ESET Android v12 features](https://help.eset.com/ems/12/en-US/), [S14: ESET Application Audit v11](https://help.eset.com/ems/11/en-US/security_audit_application_audit.html).

### 07. Kaspersky for Android

**Platform:** Android; other-platform scope not established here · **Family:** Security suite · **Evidence:** Version-limited documentation

**Features.** Historical My Apps documentation covers app permissions and unused-app review. Newer installation help describes alternative app stores and sensitive setup.

**UI and journey.** My Apps splits Permissions from Apps. The inspected v11.85 text restricts that feature to Android 5–12; no current permission-control screen was validated.

**Implementation evidence.** Product documentation about managing permissions is not proof of direct cross-app API access; system routing or privileged configurations need verification.

**Lesson for SecureX.** Permission-first and app-first views can coexist without one giant queue.

**Limits.** Availability depends on country/distribution/version. Treat this as a historical pattern until a current supported build is verified.

Sources: [S15: Kaspersky My Apps v11.85](https://support.kaspersky.com/kisa/android_11.85/en-US/211815.htm), [S16: Kaspersky Android installation v11.122](https://support.kaspersky.com/help/Kaspersky/Android_11.122/en-US/95086.htm).

### 08. Malwarebytes Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Visual + documented

**Features.** Current mobile offering includes Scam Guard, web/text protections, VPN and identity-related tools; Android adds threat scanning.

**UI and journey.** Inspected iOS dashboard: compact security rows, recognizable icons and an Activate/Chat action per row. Quick-start describes feature slides and contextual activation.

**Implementation evidence.** Scam Guard accepts submitted text, URLs or screenshots. That is a data-processing capability and must not be assumed offline; full internals are not public.

**Lesson for SecureX.** Use small task rows and contextual guidance; accept user-shared content instead of demanding inbox access.

**Limits.** Do not reproduce its score or VPN upsell as a SecureX health finding. Feature and identity-service availability vary by platform and plan.

Sources: [S17: Malwarebytes mobile product](https://www.malwarebytes.com/mobile), [S18: Malwarebytes Android/iOS quick start](https://help.malwarebytes.com/hc/en-us/articles/31589740920731-Malwarebytes-for-Android-and-iOS-Quick-Start-Guide), [S19: Malwarebytes Scam Guard](https://www.malwarebytes.com/solutions/scam-guard), [S20: Malwarebytes July 2026 mobile release](https://www.malwarebytes.com/press/2026/07/28/malwarebytes-mobile-security-reimagines-scam-protection-to-tackle-todays-threats).

### 09. McAfee Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Vendor product

**Features.** Mobile product advertises scam defenses for messages/email/video, VPN, identity monitoring and personal-data services.

**UI and journey.** Product is organized around personal information and scam outcomes. Current in-app navigation and deepfake flow were not visually inspected.

**Implementation evidence.** Identity/dark-web monitoring requires service infrastructure and user identity data; no equivalent exists in SecureX.

**Lesson for SecureX.** Describe the user problem before the technology: suspicious message, exposed account, changed setting.

**Limits.** Do not interpret cross-platform product copy as identical functionality on every phone or as evidence of accuracy.

Sources: [S21: McAfee mobile product](https://www.mcafee.com/en-us/antivirus/mobile.html).

### 10. Trend Micro Mobile Security

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Vendor product

**Features.** Android description includes app, web and Wi-Fi protection. iOS description includes harmful-site blocking, ad/tracker blocking and network guidance.

**UI and journey.** Consumer page separates Android and iOS use cases. A full current feature journey and settings route were not visually inspected.

**Implementation evidence.** Network and web protection need mechanisms beyond SecureX's passive OS snapshot; implementation details require a dedicated capability review.

**Lesson for SecureX.** Use recognizable everyday outcomes; keep platform limitations local to the relevant tool.

**Limits.** Enterprise feature matrices were excluded from consumer parity claims. Cleaner/optimizer features do not automatically belong in SecureX.

Sources: [S22: Trend Micro consumer mobile product](https://www.trendmicro.com/en_us/forHome/products/mobile-security.html).

### 11. F-Secure Total

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Vendor product

**Features.** One suite groups device, privacy, identity and scam protection. Android privacy advisor is explicitly listed.

**UI and journey.** Product taxonomy separates related concerns; exact current mobile dashboard was not inspected.

**Implementation evidence.** VPN, breach monitoring and scam services introduce network/service dependencies. Android-only permission features do not imply iOS permission inventory.

**Lesson for SecureX.** Keep a permission-review destination near other device privacy tasks.

**Limits.** Do not import a subscription bundle wholesale or imply that installing the app changes permissions.

Sources: [S23: F-Secure Total](https://www.f-secure.com/us-en/total).

### 12. Panda Dome for Android

**Platform:** Android · **Family:** Security suite · **Evidence:** Documented interaction

**Features.** Privacy Auditor groups apps by access such as location, accounts, camera or microphone; app removal is documented. Scan flow is separate.

**UI and journey.** Privacy Auditor → permission group → app. This directly supports the owner's requested category-first direction; no current screenshot was inspected.

**Implementation evidence.** Help's Delete action concerns app removal, not a native per-permission toggle. SecureX can group its already observed grants without broader visibility.

**Lesson for SecureX.** Make Camera/Microphone/Location the entry points, then show recognizable app identities.

**Limits.** Category membership is not proof of malicious behavior. Do not copy a destructive Delete default or whole-device scanning promise.

Sources: [S24: Panda Android privacy auditor](https://www.pandasecurity.com/homeusers/downloads/docs/product/help/pd/en/043.htm), [S25: Panda Android scan workflow](https://www.pandasecurity.com/homeusers/downloads/docs/product/help/pd/en/042.htm).

### 13. Dr.Web Security Space

**Platform:** Android · **Family:** Security suite · **Evidence:** Versioned manual

**Features.** v12.9 manual separates scanner, ongoing protection, firewall, filtering, anti-theft and Security Auditor.

**UI and journey.** Feature-based manual structure provides a reference for keeping different jobs distinct. Current app screens were not visually audited.

**Implementation evidence.** Firewall/filtering controls are separate security engines and services; their presence cannot be replicated by restyling passive facts.

**Lesson for SecureX.** Keep an audit observation distinct from a protection service and from a remediation action.

**Limits.** Manual features vary by version and distribution. Do not confuse desktop or Android TV feature lists with phone behavior.

Sources: [S26: Dr.Web Android v12.9 manual](https://cdn-download.drweb.com/pub/drweb/android/pro/HTML/en/hmcontent.htm).

### 14. Quick Heal Mobile / Total Security

**Platform:** Android · **Family:** Security suite · **Evidence:** Versioned docs + product

**Features.** Docs distinguish free Mobile Security from premium Total Security and list privacy advisor, anti-spyware, reports and additional tools.

**UI and journey.** v24 release notes document a redesign and security/privacy score. Exact current UI was not visually inspected.

**Implementation evidence.** The suite includes capabilities with substantial runtime access and service requirements; score policy is vendor-specific.

**Lesson for SecureX.** Separate available, setup-needed and premium/planned capabilities clearly.

**Limits.** A vendor score is not a calibrated SecureX policy. Do not add cleaners or battery savers to make the app appear more powerful.

Sources: [S27: Quick Heal v24 changes](https://docs.quickheal.com/docs/quick-heal-mobile-security-24/whats-new/), [S28: Quick Heal Android product](https://us.quickheal.com/android-mobile).

### 15. G DATA Mobile Security

**Platform:** Android · **Family:** Security suite · **Evidence:** Product + privacy documentation

**Features.** Android protection includes malware scanning, phishing defense and permission analysis; privacy documentation breaks down processing by component.

**UI and journey.** Feature modules are the documented entry structure; no current screenshot flow was inspected.

**Implementation evidence.** Permission analysis, scanning and web defenses are different capabilities with distinct data-processing boundaries.

**Lesson for SecureX.** Explain each tool's scope with a small visual summary and a specific action.

**Limits.** Do not assume installer reputation, app safety or minimal data collection merely from a permission list.

Sources: [S29: G DATA Android product](https://www.gdata-software.com/mobile-security-android), [S30: G DATA mobile privacy policy](https://www.gdata-software.com/privacy/mobile).

### 16. TotalAV mobile apps

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Vendor product

**Features.** Android product covers app threat checks and privacy tools. iOS page separately advertises VPN, dangerous-site blocking and security checks.

**UI and journey.** Platform-specific product descriptions show why one 'scan' label can conceal different operations. Exact current UI was not inspected.

**Implementation evidence.** iOS security checks are not evidence of access to arbitrary app files; interpret against Apple's sandbox.

**Lesson for SecureX.** Use precise action names such as Check link or Review settings.

**Limits.** Exclude promotional rankings and anonymity absolutes. Current subscriptions and exact scan contents require device review.

Sources: [S31: TotalAV Android product](https://www.totalav.com/app/android?forceLang=en), [S32: TotalAV iOS product](https://www.totalav.com/app/ios?forceLang=en).

### 17. Sophos Intercept X for Mobile

**Platform:** Android + iOS · **Family:** Security suite · **Evidence:** Edition-specific documentation

**Features.** Unmanaged consumer and managed enterprise editions are distinct. Android documents malware checking; iOS tools include OS advice, authenticator and QR checking.

**UI and journey.** Named tools and advisor functions keep separate jobs discoverable. Current screens were not visually inspected.

**Implementation evidence.** Enterprise enrollment, remote management and consumer tools do not share the same authority or capabilities.

**Lesson for SecureX.** A small toolkit can deliver value without pretending every platform has the same scanner.

**Limits.** Do not import managed-device remediation privileges into a consumer application. Compatibility copy on older pages needs fresh device checks.

Sources: [S33: Sophos Android overview](https://docs.sophos.com/esg/sixm-android/help/en-us/index.html), [S34: Sophos unmanaged vs managed editions](https://support.home.sophos.com/hc/en-us/articles/360041259751-Sophos-Intercept-X-For-Mobile-Guide-for-Sophos-Home-customers), [S35: Sophos iOS tools](https://www.sophos.com/en-gb/free-tools/ios-security-app).

### 18. iVerify Basic

**Platform:** Android + iOS · **Family:** Guided security · **Evidence:** Visual + documented

**Features.** Consumer toolkit offers security guidance and device checking; enterprise threat-hunting claims are a separate scope.

**UI and journey.** Inspected 2024 Android image: issue state, concrete fixes, scan action and health rows. iOS store listing confirms the consumer product exists.

**Implementation evidence.** Threat-hunting and forensic capabilities cannot be inferred from the Basic screenshot; advanced services are separate.

**Lesson for SecureX.** Connect an observed problem to a short fix row and contextual guide.

**Limits.** Screenshot is dated 2024, not a 2026 live session. Do not copy 'Device Secure/Compromised' labels without corresponding evidence.

Sources: [S36: iVerify Android launch](https://www.iverify.com/blog/iverify-basic-is-now-on-android), [S37: iVerify Basic iOS listing](https://apps.apple.com/us/app/iverify-basic/id1466120520).

### 19. Certo Mobile Security / AntiSpy

**Platform:** Android; iPhone workflow differs · **Family:** Guided security · **Evidence:** Vendor guide; naming caveat

**Features.** Guides describe Android spyware checks, system advice and camera/microphone/location permission review. iPhone deep scans can involve a computer.

**UI and journey.** Permission review starts with privacy-sensitive capabilities; device and computer-assisted workflows must be distinguished.

**Implementation evidence.** A computer-assisted iPhone scan is not an iOS app accessing all other apps. Current branding and scan types need confirmation.

**Lesson for SecureX.** Use app identity and sensitive capability as the review unit.

**Limits.** Do not promise spyware detection from SecureX grant metadata or treat generic phone symptoms as a diagnosis.

Sources: [S38: Certo Android/iPhone scan paths](https://www.certosoftware.com/insights/can-someone-spy-on-me-through-my-phone-camera/), [S39: Certo permission review](https://www.certosoftware.com/insights/i-clicked-on-a-phishing-link-now-what/), [S40: Certo current help center](https://www.certosoftware.com/support/).

### 20. TrackerControl

**Platform:** Android app; separate iOS research reports · **Family:** Network privacy · **Evidence:** Visual + maintainer docs

**Features.** Monitors/blocks app tracker connections; full and Play Slim editions differ. iOS reports identify embedded SDK signatures.

**UI and journey.** Inspected timeline: app icons, recent activity and blocked/allowed destinations; drill-down sits behind a concise summary.

**Implementation evidence.** Android uses a local VPN interface; static SDK presence is different from observed transmission. Full blocking is edition-specific.

**Lesson for SecureX.** Recognizable app rows and layered drill-down are useful interaction references.

**Limits.** Traffic logging, maps and background monitoring conflict with today's SecureX scope. A company country is not proof of a data transfer.

Sources: [S41: TrackerControl](https://trackercontrol.org/).

### 21. Rethink DNS + Firewall

**Platform:** Android · **Family:** Network privacy · **Evidence:** Visual + maintainer docs

**Features.** DNS controls, per-app firewall rules and connection monitoring; additional routing options depend on version.

**UI and journey.** Inspected published dark home image groups Apps, DNS and Firewall with log access. Image is dim; not evidence of real-device contrast quality.

**Implementation evidence.** Android VPN-based networking and resolver configuration enable controls; they are not ordinary runtime permission toggles.

**Lesson for SecureX.** Separate connection facts from active controls and advanced logs.

**Limits.** Needs network access, VPN lifecycle and a privacy/ADR decision. The FAQ may lag current routing modes; no implementation-parity claim.

Sources: [S42: Rethink DNS + Firewall](https://rethinkdns.com/app), [S43: Rethink FAQ](https://www.rethinkdns.com/faq).

### 22. NetGuard

**Platform:** Android · **Family:** Network privacy · **Evidence:** Visual + maintainer docs

**Features.** Per-app Wi-Fi/mobile-data allow/deny controls with optional connection logs; no root required.

**UI and journey.** Inspected repository screenshot: real app icons, compact list, separate network icons and expandable app rows.

**Implementation evidence.** Local VPN forwarding makes its network switches real. They do not revoke Camera/Microphone or authenticate a network.

**Lesson for SecureX.** Real icons improve recognition; controls need clear labels and an explicit controlled object.

**Limits.** Published screenshot uses an older Android style. Icon-only controls need accessibility review; VPN occupancy and feature-edition differences matter.

Sources: [S44: NetGuard](https://netguard.me/), [S45: NetGuard privacy](https://www.netguard.me/privacy/).

### 23. PCAPdroid

**Platform:** Android · **Family:** Network privacy · **Evidence:** Maintainer guide

**Features.** No-root connection capture/monitoring and PCAP export; advanced TLS analysis has extra requirements.

**UI and journey.** Guide documents Play button → Android VPN confirmation → running capture. Current full screen layout was not visually audited.

**Implementation evidence.** VpnService receives app traffic locally. HTTPS content remains encrypted without additional interception setup; app attribution can be unknown.

**Lesson for SecureX.** Make session start/stop and scope explicit for any future advanced tool.

**Limits.** Expert packet analysis is a poor novice default. Raw traffic, logs and TLS interception are outside SecureX's current privacy contract.

Sources: [S46: PCAPdroid quick start](https://emanuele-f.github.io/PCAPdroid/quick_start.html), [S47: PCAPdroid limits](https://emanuele-f.github.io/PCAPdroid/faq.html).

### 24. DuckDuckGo App Tracking Protection

**Platform:** Android feature; browser available on iOS · **Family:** Network privacy · **Evidence:** Vendor help

**Features.** Android app-tracker blocking inside the browser app; separate VPN privacy product.

**UI and journey.** Documented flow distinguishes tracker blocking from the VPN feature. Current activity screen was not visually inspected.

**Implementation evidence.** Uses Android's VPN interface locally; only DuckDuckGo's own VPN shares that interface according to its help.

**Lesson for SecureX.** Explain what a privacy control actually blocks and show an understandable scope.

**Limits.** Do not label a local VPN interface as an encrypted remote tunnel, or assume another VPN can run alongside it.

Sources: [S48: DuckDuckGo tracking protection](https://duckduckgo.com/duckduckgo-help-pages/p-app-tracking-protection/is-app-tracking-protection-a-vpn), [S49: DuckDuckGo VPN coexistence](https://duckduckgo.com/duckduckgo-help-pages/privacy-pro/vpn/app-tracking-protection).

### 25. Lockdown Privacy

**Platform:** iOS; separate Mac app · **Family:** Network privacy · **Evidence:** Maintainer product

**Features.** On-device tracker/ad/badware blocking and a separate Secure Tunnel VPN product.

**UI and journey.** Two distinct protection modes are central to the product explanation. Current iPhone settings flow was not visually audited.

**Implementation evidence.** Local blocking and a remote encrypted tunnel solve different problems; mobile extension/system configuration is required.

**Lesson for SecureX.** Keep observed VPN presence, local filtering and remote privacy distinct in copy.

**Limits.** Neither mode proves whole-device safety. Current extension internals and compatibility require hands-on verification.

Sources: [S50: Lockdown Privacy](https://lockdownprivacy.com/), [S51: Lockdown firewall explanation](https://lockdownprivacy.com/firewall).

### 26. Exodus Privacy

**Platform:** Android report ecosystem / web · **Family:** App privacy research · **Evidence:** Maintainer website

**Features.** Searchable APK-analysis reports expose known embedded tracker signatures and permission declarations.

**UI and journey.** Search app → version-specific report → trackers/permissions. Website organization is visible in the retrieved page; mobile app layout was not audited.

**Implementation evidence.** Static analysis describes code ingredients; it does not prove runtime collection, granted permission or maliciousness.

**Lesson for SecureX.** Version/scope labels prevent an app report from sounding timeless or definitive.

**Limits.** An offline static-signature feature would require data provenance, updates and separate scope approval; don't equate tracker count with a risk score.

Sources: [S52: Exodus report platform](https://reports.exodus-privacy.eu.org/en/).

### 27. Privacy Dashboard by Rushikesh Kamewar

**Platform:** Android · **Family:** App privacy research · **Evidence:** Developer listing

**Features.** Developer describes camera/microphone/location indicators, access timelines and a 24-hour dashboard, especially for older Android devices.

**UI and journey.** Listing describes permission/app detail and a timeline. No current app screenshot was visually inspected.

**Implementation evidence.** Access history requires observation mechanisms beyond a one-time grant snapshot; the listing alone does not validate their accuracy.

**Lesson for SecureX.** Permission categories are a strong mental model; access time must be labeled only if truly observed.

**Limits.** Do not fabricate 'used camera recently' from a grant. Android's native dashboard already serves supported devices; extra monitoring needs justification.

Sources: [S53: Privacy Dashboard app listing](https://play.google.com/store/apps/details?id=rk.android.app.privacydashboard).

### 28. Android Privacy Dashboard / Permission Manager

**Platform:** Android system · **Family:** Platform reference · **Evidence:** Platform help

**Features.** System-level permission review includes category views and access history on supported versions; choices include foreground/one-time/deny where supported.

**UI and journey.** Permission type → app → platform choice. Android 12 and 13+ history windows differ in the referenced guide.

**Implementation evidence.** System UI has authority a regular third-party app lacks. OEM routes and names vary.

**Lesson for SecureX.** Adopt category-first review and hand users to the system for authoritative choices.

**Limits.** Do not promise these exact screens on every API/OEM or duplicate their privileged access history.

Sources: [S56: Android Privacy Dashboard](https://support.google.com/android/answer/13530434?hl=en), [S57: Android permission choices](https://support.google.com/android/answer/9431959?hl=en).

### 29. Samsung Security and Privacy

**Platform:** Galaxy system · **Family:** Platform reference · **Evidence:** OEM help

**Features.** Security/privacy settings consolidate permission manager and camera/microphone/clipboard controls.

**UI and journey.** OEM documents grouped privacy settings and permission-manager entry; exact user's current One UI route was not exercised.

**Implementation evidence.** Preinstalled system components have a different trust/privilege context than SecureX.

**Lesson for SecureX.** Provide short OEM-aware navigation guidance backed by tested devices.

**Limits.** A Galaxy shortcut does not establish a public intent for Pixel/other OEMs. Test fallback behavior rather than guess components.

Sources: [S58: Samsung Security and Privacy](https://www.samsung.com/us/support/answer/ANS10002544/).

### 30. Apple App Privacy Report + Safety Check

**Platform:** iOS system · **Family:** Platform reference · **Evidence:** Visual + platform help

**Features.** App Privacy Report shows sensor/data and network activity; Safety Check reviews sharing and can reset privacy access.

**UI and journey.** Inspected report: real app icons, last access, grouped sensor/network sections and progressive detail. Safety Check is a separate guided system workflow.

**Implementation evidence.** System-level authority and first-party observability cannot be reproduced by an arbitrary iOS app.

**Lesson for SecureX.** Use recognizable objects, grouped access and one-step-at-a-time remediation guidance.

**Limits.** Do not copy network bars into SecureX without network observations, or imply an Android app can perform Safety Check's account actions.

Sources: [S59: Apple App Privacy Report](https://support.apple.com/en-ie/102188), [S60: Apple Safety Check](https://support.apple.com/en-euro/guide/personal-safety/-ips2aad835e1/web), [S67: Apple runtime sandbox](https://support.apple.com/en-au/guide/security/sec15bfe098e/web).

### 31. Bouncer — historical permission-control reference

**Platform:** Android; current availability unverified · **Family:** Historical · **Evidence:** Developer statement only

**Features.** Developer portfolio describes changing the permission experience with simpler temporary-permission behavior.

**UI and journey.** Current app flow was not validated; included because it resembles the owner's toggle expectation.

**Implementation evidence.** This source does not establish which mechanism, OS versions or privileges support current revocation.

**Lesson for SecureX.** Investigate the intended interaction, then verify its mechanism before promising parity.

**Limits.** Not a verified current competitor or justification for Accessibility/ADB/root access. Unrelated apps named Bouncer were excluded.

Sources: [S54: Sam Ruston portfolio / Bouncer](https://samruston.com/).

### 32. Lookout consumer business — historical reference

**Platform:** Historical Android/iOS business · **Family:** Historical · **Evidence:** Acquisition announcement

**Features.** 2023 announcement describes sale of the consumer mobile-security business to F-Secure.

**UI and journey.** Historical brand recognition is not evidence of a current standalone feature set or UI.

**Implementation evidence.** Consumer and enterprise products must not be mixed in a parity matrix.

**Lesson for SecureX.** Track ownership/version changes before copying a competitor list.

**Limits.** Current Lookout Life availability, migrations and features were not established. Excluded from current-product counts.

Sources: [S55: Lookout consumer-business acquisition announcement](https://security.lookout.com/news-release/lookout-announces-acquisition-of-its-consumer-mobile-security-business-segment).

## 13. Primary-source register

Access date for all entries: 19 October 2026. Product/help pages and indexed snippets are not independent verification.

- **S01** [Norton Android product](https://us.norton.com/products/mobile-security-for-android) — vendor product.
- **S02** [Norton iOS product](https://us.norton.com/products/mobile-security-for-ios) — vendor product.
- **S03** [Bitdefender Android features and cloud requirement](https://www.bitdefender.com/consumer/support/answer/2503/) — vendor help.
- **S04** [Bitdefender Android Scam Protection setup](https://www.bitdefender.com/consumer/support/answer/42907/) — vendor help + inspected screenshot.
- **S05** [Bitdefender iOS Scam Protection setup](https://www.bitdefender.com/consumer/support/answer/106015/) — vendor help.
- **S06** [Bitdefender iOS Web Protection](https://www.bitdefender.com/consumer/support/answer/2059/) — vendor help.
- **S07** [New Avast One Android/iOS getting started](https://support.avast.com/en-en/article/4270/) — vendor help; updated 9 September 2026.
- **S08** [Avast Mobile Security legacy transition](https://support.avast.com/en-eu/article/Mobile-Security-FAQ/) — vendor help; legacy/version warning.
- **S09** [AVG Android FAQ](https://support.avg.com/SupportArticleView?l=en&urlName=android-avg-antivirus-faq) — vendor help.
- **S10** [AVG Android flow](https://support.avg.com/SupportArticleView?l=en&urlName=use-android-avg-antivirus) — vendor help.
- **S11** [AVG iOS product](https://www.avg.com/en-us/mobile-security-for-iphone-ipad) — vendor product; broad marketing claims not independently verified.
- **S12** [Avira Android product](https://www.avira.com/en/free-antivirus-android/) — indexed vendor product; direct web-reader open failed.
- **S13** [ESET Android v12 features](https://help.eset.com/ems/12/en-US/) — vendor help + inspected screenshot.
- **S14** [ESET Application Audit v11](https://help.eset.com/ems/11/en-US/security_audit_application_audit.html) — vendor help; version-specific.
- **S15** [Kaspersky My Apps v11.85](https://support.kaspersky.com/kisa/android_11.85/en-US/211815.htm) — historical vendor help; Android 5–12 limitation.
- **S16** [Kaspersky Android installation v11.122](https://support.kaspersky.com/help/Kaspersky/Android_11.122/en-US/95086.htm) — vendor help; distribution-specific.
- **S17** [Malwarebytes mobile product](https://www.malwarebytes.com/mobile) — vendor product.
- **S18** [Malwarebytes Android/iOS quick start](https://help.malwarebytes.com/hc/en-us/articles/31589740920731-Malwarebytes-for-Android-and-iOS-Quick-Start-Guide) — vendor help + inspected iOS screenshot.
- **S19** [Malwarebytes Scam Guard](https://www.malwarebytes.com/solutions/scam-guard) — vendor product.
- **S20** [Malwarebytes July 2026 mobile release](https://www.malwarebytes.com/press/2026/07/28/malwarebytes-mobile-security-reimagines-scam-protection-to-tackle-todays-threats) — vendor announcement.
- **S21** [McAfee mobile product](https://www.mcafee.com/en-us/antivirus/mobile.html) — vendor product.
- **S22** [Trend Micro consumer mobile product](https://www.trendmicro.com/en_us/forHome/products/mobile-security.html) — vendor product; separate Android/iOS descriptions.
- **S23** [F-Secure Total](https://www.f-secure.com/us-en/total) — vendor product.
- **S24** [Panda Android privacy auditor](https://www.pandasecurity.com/homeusers/downloads/docs/product/help/pd/en/043.htm) — vendor help; category grouping documented.
- **S25** [Panda Android scan workflow](https://www.pandasecurity.com/homeusers/downloads/docs/product/help/pd/en/042.htm) — vendor help.
- **S26** [Dr.Web Android v12.9 manual](https://cdn-download.drweb.com/pub/drweb/android/pro/HTML/en/hmcontent.htm) — vendor manual; 7 May 2026.
- **S27** [Quick Heal v24 changes](https://docs.quickheal.com/docs/quick-heal-mobile-security-24/whats-new/) — vendor help; version-specific.
- **S28** [Quick Heal Android product](https://us.quickheal.com/android-mobile) — vendor product.
- **S29** [G DATA Android product](https://www.gdata-software.com/mobile-security-android) — vendor product.
- **S30** [G DATA mobile privacy policy](https://www.gdata-software.com/privacy/mobile) — vendor privacy documentation.
- **S31** [TotalAV Android product](https://www.totalav.com/app/android?forceLang=en) — vendor product.
- **S32** [TotalAV iOS product](https://www.totalav.com/app/ios?forceLang=en) — vendor product.
- **S33** [Sophos Android overview](https://docs.sophos.com/esg/sixm-android/help/en-us/index.html) — vendor help.
- **S34** [Sophos unmanaged vs managed editions](https://support.home.sophos.com/hc/en-us/articles/360041259751-Sophos-Intercept-X-For-Mobile-Guide-for-Sophos-Home-customers) — vendor help; updated 18 October 2026.
- **S35** [Sophos iOS tools](https://www.sophos.com/en-gb/free-tools/ios-security-app) — vendor product; verify current compatibility on device.
- **S36** [iVerify Android launch](https://www.iverify.com/blog/iverify-basic-is-now-on-android) — vendor announcement + inspected 2024 screenshot.
- **S37** [iVerify Basic iOS listing](https://apps.apple.com/us/app/iverify-basic/id1466120520) — developer store listing.
- **S38** [Certo Android/iPhone scan paths](https://www.certosoftware.com/insights/can-someone-spy-on-me-through-my-phone-camera/) — vendor guide; not independent spyware evaluation.
- **S39** [Certo permission review](https://www.certosoftware.com/insights/i-clicked-on-a-phishing-link-now-what/) — vendor guide.
- **S40** [Certo current help center](https://www.certosoftware.com/support/) — vendor help; product naming may vary.
- **S41** [TrackerControl](https://trackercontrol.org/) — maintainer product + inspected screenshot.
- **S42** [Rethink DNS + Firewall](https://rethinkdns.com/app) — maintainer product + inspected screenshot.
- **S43** [Rethink FAQ](https://www.rethinkdns.com/faq) — maintainer help; some descriptions may reflect older versions.
- **S44** [NetGuard](https://netguard.me/) — maintainer product + inspected repository screenshot.
- **S45** [NetGuard privacy](https://www.netguard.me/privacy/) — maintainer privacy statement.
- **S46** [PCAPdroid quick start](https://emanuele-f.github.io/PCAPdroid/quick_start.html) — maintainer guide.
- **S47** [PCAPdroid limits](https://emanuele-f.github.io/PCAPdroid/faq.html) — maintainer guide.
- **S48** [DuckDuckGo tracking protection](https://duckduckgo.com/duckduckgo-help-pages/p-app-tracking-protection/is-app-tracking-protection-a-vpn) — vendor help.
- **S49** [DuckDuckGo VPN coexistence](https://duckduckgo.com/duckduckgo-help-pages/privacy-pro/vpn/app-tracking-protection) — vendor help.
- **S50** [Lockdown Privacy](https://lockdownprivacy.com/) — maintainer product.
- **S51** [Lockdown firewall explanation](https://lockdownprivacy.com/firewall) — maintainer product.
- **S52** [Exodus report platform](https://reports.exodus-privacy.eu.org/en/) — maintainer website; static-analysis reports.
- **S53** [Privacy Dashboard app listing](https://play.google.com/store/apps/details?id=rk.android.app.privacydashboard) — developer store listing.
- **S54** [Sam Ruston portfolio / Bouncer](https://samruston.com/) — developer statement; current store availability not verified.
- **S55** [Lookout consumer-business acquisition announcement](https://security.lookout.com/news-release/lookout-announces-acquisition-of-its-consumer-mobile-security-business-segment) — historical 25 April 2023 announcement; not current feature parity.
- **S56** [Android Privacy Dashboard](https://support.google.com/android/answer/13530434?hl=en) — platform help.
- **S57** [Android permission choices](https://support.google.com/android/answer/9431959?hl=en) — platform help.
- **S58** [Samsung Security and Privacy](https://www.samsung.com/us/support/answer/ANS10002544/) — OEM help.
- **S59** [Apple App Privacy Report](https://support.apple.com/en-ie/102188) — platform help + inspected screenshot.
- **S60** [Apple Safety Check](https://support.apple.com/en-euro/guide/personal-safety/-ips2aad835e1/web) — platform help.
- **S61** [Android public Settings actions](https://developer.android.com/reference/android/provider/Settings) — platform API.
- **S62** [DevicePolicyManager permission authority](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPermissionGrantState(android.content.ComponentName,%20java.lang.String,%20java.lang.String,%20int)) — platform API.
- **S63** [AOSP permission-management intents](https://android.googlesource.com/platform/frameworks/base/+/master/core/java/android/content/Intent.java) — platform source; hidden/SystemApi is not public SDK support.
- **S64** [Play sensitive APIs and Accessibility policy](https://support.google.com/googleplay/android-developer/answer/16558241) — store policy; future-effective changes require date checking.
- **S65** [Android contextual runtime permissions](https://developer.android.com/training/permissions/requesting) — platform guidance.
- **S66** [WifiInfo security type](https://developer.android.com/reference/android/net/wifi/WifiInfo.html#getCurrentSecurityType()) — platform API; API 31+.
- **S67** [Apple runtime sandbox](https://support.apple.com/en-au/guide/security/sec15bfe098e/web) — platform security documentation.
- **S68** [Compose performance](https://developer.android.com/develop/ui/compose/performance) — platform guidance.
- **S69** [Macrobenchmark](https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview) — platform guidance.
- **S70** [AV-TEST Android product cohort](https://www.av-test.org/en/antivirus/mobile-devices/) — lab sampling context; no score copied or transferred to SecureX.
- **S71** [Android package visibility](https://developer.android.com/training/package-visibility) — platform API guidance.
- **S72** [Android passive network state](https://developer.android.com/develop/connectivity/network-ops/reading-network-state) — platform API guidance.
