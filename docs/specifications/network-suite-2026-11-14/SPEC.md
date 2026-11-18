# Network suite: engineering contract

**Version:** proposal 1, 2026-11-14. **Phase:** 9 extension only. **Audience:** implementation engineer, owner learning Android, later visual implementer and reviewer.

## 1. Scope, authority and assumptions

The product is a privacy-first Android tool for ordinary users to inspect specific facts, control app internet access and perform deliberate diagnostics. The six features in [FEATURES.md](FEATURES.md) are useful even when observations are incomplete. A failed connection is not an attack; an unknown device is not an intruder; a local VPN is not an anonymity service.

Read repository `AGENTS.md`, ADRs 0008–0011 and 0014–0016, `docs/ROADMAP.md`, the October 7/8 audits, and the existing Phase 9 network learning records before implementation. This specification proposes amendments where necessary; it does not retroactively expand an existing consent. The November 14 boards supersede older Network composition as directed by the owner. Domain policy, health storage, Arabic default, fixed-left gold-X identity and architectural edges remain binding.

Assumptions to expose in the implementation plan:

- Existing checkout and existing modules are reused. No new module, feature-to-feature dependency, ML, remote packet tunnel, TLS interception, root requirement, hidden API or broad package enumeration is proposed.
- Inspected build configuration is compileSdk **37**, targetSdk **36**, minSdk **26**. API availability and target-dependent permission behavior are different questions. No target upgrade is bundled into this work.
- Production support for monitoring begins at API 29 because public connection-owner attribution is available there. API 26–28 keep the existing discard firewall and other supported tools; monitoring explains its unsupported state.
- The base scan remains passive health refresh plus separately opted-in existing probes. Discovery, traffic observation, DNS requests, speed and public-IP lookup do not start when a tab opens or a process restarts.
- New tool results do not enter health scores, findings, timeline or URL history. Existing health reads/refresh/deletion retain their current source of truth and policy versions.
- First implementation uses app-private memory only for tool data. No export, durable device alias, historical traffic database, cloud analytics, alerting, malware classifier or domain blocklist is included.
- Numbers proposed below are engineering limits and measurement budgets, not claims of achieved performance or validated security thresholds.

## 2. Baseline and precise reuse map

Paths below are relative to the repository root; `src/main/kotlin/com/securex/` is abbreviated only where a module path makes ownership clear. Verify current signatures before editing because this specification is a dated snapshot.

| Existing file / area | Inspected behavior | Required reuse / targeted change |
|---|---|---|
| `core/domain/src/main/kotlin/com/securex/core/domain/health/NetworkPosturePolicy.kt` | Wi-Fi, portal, validated connectivity, VPN, Private DNS and proxy codes; PSK/EAP strength unassessed | Keep durable policy unchanged. New analyzer projects these facts without calling PSK automatically WPA2 or weak. |
| `core/data/src/main/kotlin/com/securex/core/data/health/AndroidNetworkPostureProvider.kt` | Default-network snapshot; excludes VPN from Wi-Fi inference; API-31 security mapping; optional fact failures isolated | Reuse facts/mapping and independence guarantees. No scan API or location access merely for a nicer header. |
| `core/data/src/main/kotlin/com/securex/core/data/health/AndroidSecureConnectionProbe.kt` | Fixed Google HTTPS endpoint, normal TLS, no redirects, 4s connect/read, 10s foreground wait, single-worker in-flight guard | Preserve existing endpoint and semantics. Extract shared cancellation/network-scope mechanics only when tested; do not widen its destination input. |
| `core/data/src/main/kotlin/com/securex/core/data/health/AndroidRouterSecurityProbe.kt`, `GatewayUpnpProbe.kt` | Authorized default private IPv4 gateway only, bounded services | Reuse existing service tests unchanged. Discovery is a separate capability and consent, not a loop around this gateway adapter. |
| `core/domain/.../health/RouterSecurityProbe.kt`, `SecureConnectionProbe.kt` | Typed ports and explicit authorization wrappers | Preserve current codes and consent semantics; add separate ports for new tools. |
| `core/data/src/main/kotlin/com/securex/core/data/network/InternetFirewallService.kt` | One foreground VpnService; `createDiscardTunnel`; IPv4/IPv6 routes; read-and-discard worker; explicit close; generation-aware updates | Retain class/manifest identity. Introduce internal engine interface and keep discard engine. Add forwarding engine only after D3 gate. The current dummy DNS address belongs only to discard mode. |
| `core/data/.../network/AndroidInternetFirewall.kt` | Controller/status, bounded launcher+three-helper selector, saved-rule restoration, live edits | Evolve single serialized controller; do not add competing traffic service/controller that can establish another TUN. Keep existing `InternetFirewall` compatibility facade until callers migrate. |
| `core/data/.../network/FirewallRuleStore.kt` | Atomic no-backup v1/v2 file; v1 allowlist migration; fresh-install block-selected; corrupt config visible | Preserve file and migration, selected packages and enabled semantics. Do not store traffic or inventories here. Monitoring consent is not the firewall enabled flag. |
| `core/data/.../network/FirewallBootReceiver.kt` | Normal boot restore of explicitly enabled firewall rules | Restore existing discard firewall only. Never infer monitoring opt-in from the previous firewall enabled bit. |
| `core/domain/.../network/InternetFirewall.kt` | Firewall modes/status/state, app data, bounded list expansion | Preserve callers and `ALLOW_SELECTED`/`BLOCK_SELECTED` behavior. Add new session/command models separately rather than relabeling discarded packets as bytes. |
| `feature/wifianalyzer/.../InternetAccessViewModel.kt`, `InternetAccessScreen.kt` | Draft app choices, mode/filter/search/save, first 20 then +10 | Reuse selection/save behavior and tests. Keep single activation control on Overview; a draft never silently starts the VPN. |
| `feature/wifianalyzer/.../InternetActivityScreen.kt` | Aggregate discarded-packet activity only | Retain this truthful presentation in discard mode. New observed traffic UI explicitly distinguishes engine, start time, incomplete scope and retained window. |
| `feature/wifianalyzer/.../NetworkPostureViewModel.kt` | Serialized shared health refresh, transient optional probe session, cancellation/generation | Keep health controller. Add dedicated tool ViewModels and shared operation coordinator; avoid growing this class into a network framework. |
| `feature/wifianalyzer/.../NetworkRoute.kt` | Root/focused panels, VPN launcher, stop-on-exit probes, saved nonsensitive panel code | Add typed route/panel ownership and lifecycle guards; keep callbacks wired from app. No raw IP/SSID/domain/package inventory in saved route args. |
| `feature/wifianalyzer/.../NetworkLinkDetails.kt` | Public default-network callback and transient SSID/band/security inside Compose | Move platform observation to `core:data` port when touched. UiState carries typed observations; screen stays stateless. Keep redactions and unregister behavior. |
| `NetworkHubScreen.kt`, `NetworkPresentation.kt`, `NetworkTestResults.kt`, `NetworkScanDetails.kt`, `NetworkProtectionPanels.kt` | Existing overview/result/protection projections | Reuse truthful scopes and current optional diagnostics while replacing composition in Astra visual slice. No duplicate independent health projection. |
| `core/ui/.../health/NetworkFacts.kt`, `NetworkCheckupProjection.kt`, `HealthStateController.kt` | Shared result/coverage presentation | Extend only reusable presentation mapping; raw tool observations remain session-only. Historical findings remain visible with original timestamp. |
| `app/.../navigation/SecureXNavHost.kt`, `HealthSettingsNavigator.kt`, `InspectorSettingsNavigator.kt` | Cross-feature callbacks and public Settings attempts/fallback | Keep OS launches in app; follow permission/Settings contract. Return typed launch outcome rather than a success boolean where a fallback needs different copy. |
| `app/.../navigation/TopLevelDestination.kt`, `app/.../ui/SecureXApp.kt` | Current five-root shell and focused Network hiding | Adopt the owner-requested Home/Device/Network/Content roots after recording ADR-0011 amendment; expose labeled Settings on Home, preserve existing Settings/Data Controls route and test route/back/share migration. |
| `feature/onboarding/.../SetupScreen.kt`, `OnboardingViewModel.kt`, `navigation/OnboardingNavigation.kt` | Camera optional action with resume recheck; firewall/App Lock explanation; save-before-navigation | Extend feature explanation and independent activation actions; reuse busy/error/retry. No bulk first-run permission request. |
| `core/model/.../preferences/UserPreferences.kt`, `core/data/.../preferences/DataStoreUserPreferencesRepository.kt` | Theme/onboarding preferences; shared DataStore also has other consumers | Preserve keys and OFF-by-default behavior. Add versioned capability consent through a dedicated repository backed by the existing singleton store, no corruption reset. |
| `core/data/.../di/DataModule.kt` | Hilt bindings and singleton DataStore | Bind each new adapter/port here or a focused `NetworkDataModule.kt` in the same package. Reuse one DataStore instance. |
| `core/data/src/main/AndroidManifest.xml`, `app/src/main/AndroidManifest.xml` | Normal network permissions, protected VPN service, no backup, cleartext disabled | Keep service identity/permissions. Add only documented capability-required declarations after permission review. Never enable global cleartext for DNS/captive checks. |
| `core/testing/.../FakeInternetFirewall.kt` | Shared test double | Extend compatibility fake; add deterministic new-port fakes in this test-only module. No fabricated production measurements. |

## 3. Proposed decision amendments

Each accepted decision needs a dated amendment with exact limits, data fields, consent, device evidence and remaining release gates. Do not mark a capability accepted merely because its interface compiles.

| Decision | Existing boundary being amended | Proposed concrete default | Stop condition |
|---|---|---|---|
| D1 navigation | ADR-0011 five roots | Owner-selected four roots: Home / Device / Network / Content; labeled Settings on Home; corrected header; Network Overview/Activity/Tools local tabs | Record explicit ADR-0011 amendment before code. Until then existing five-root code is interim, not visual acceptance. |
| D2 discovery | ADR-0009 no scans; ADR-0014 gateway-only active scope | Foreground owned/default-Wi-Fi discovery, bounded mDNS service discovery plus fixed TCP reachability; no credentials or banner extraction | Approval missing, permission unavailable, VPN/default scope ambiguous, unsupported subnet/network type. |
| D3 forwarding | ADR-0015 discards without parsing/forwarding | One service, optional reviewed forwarding engine with local protected sockets and per-flow rules | Candidate license/security/ABI/IPv6/DNS/UID/stop tests fail. Existing discard engine remains available. |
| D4 traffic data | ADR-0015 aggregate discarded counters only | Explicit session observation; memory-only bounded metadata, DNS names when directly observed; no payload logs, TLS parsing or durable history | Consent unreadable/outdated or engine cannot enforce approved rule semantics. |
| D5 external utilities | ADR-0014 one fixed HTTPS destination | Owner-controlled allowlisted HTTPS service for capped speed and public-IP/country/ASN; no identifiers in request | Exact host/terms/retention/budget/response contract absent. Feature reports unavailable, no demo data. |
| D6 DNS diagnostics | Existing passive Private DNS/portal and optional HTTPS only | Explicit resolver query to fixed approved hostname; factual response/latency; no IP-set security comparison | Network change, unsupported API, TLS/endpoint failure are unconfirmed. |
| D7 consent | HTTPS and network-owner consent currently session-only | Preserve those defaults. Save versioned monitoring disclosure choice and permission education only; speed/IP remain per-run confirmation | Never migrate old HTTPS consent into new endpoints or monitoring. |

## 4. Module and file design

Keep modules unchanged. Model vocabulary goes in `core:model/.../network/`; pure orchestration/ports in `core:domain/.../network/`; Android and engine adapters in `core:data/.../network/`; presentation in `feature:wifianalyzer`; app owns cross-feature and OS navigation.

Suggested new files (implementation may split cohesive types while preserving ownership):

| Module | Targets |
|---|---|
| `core:model` | `NetworkToolModels.kt`, `DiscoveryModels.kt`, `TrafficModels.kt`, `DiagnosticModels.kt`, `NetworkCapabilityConsent.kt` |
| `core:domain` | `NetworkContextRepository.kt`, `NetworkOperationCoordinator.kt`, `NetworkCapabilityConsentRepository.kt`, `DiscoverLocalDevices.kt`, `ObserveNetworkTraffic.kt`, `RunDnsDiagnostics.kt`, `RunSpeedTest.kt`, `ReadPublicIp.kt`, `NetworkSessionController.kt` |
| `core:data` | `AndroidNetworkContextRepository.kt`, `AndroidLocalDeviceDiscovery.kt`, `AndroidDnsDiagnostics.kt`, `HttpsSpeedTestClient.kt`, `HttpsPublicIpClient.kt`, `DataStoreNetworkCapabilityConsentRepository.kt`; internal `vpn/LocalTunnelEngine.kt`, `DiscardTunnelEngine.kt`, `ForwardingTunnelEngine.kt`, `ConnectionAttribution.kt`, `TrafficAccumulator.kt`, `ObservedDnsParser.kt` |
| `feature:wifianalyzer` | `NetworkSuiteUiState.kt`, `DeviceDiscoveryViewModel.kt`, `TrafficViewModel.kt`, `NetworkToolsViewModel.kt`, `DeviceDiscoveryScreen.kt`, `TrafficOverviewScreen.kt`, `AppTrafficScreen.kt`, `DnsDiagnosticsScreen.kt`, `SpeedTestScreen.kt`, `PublicIpScreen.kt`, localized `network_suite.xml` |
| `core:testing` | `FakeNetworkContextRepository.kt`, `FakeNetworkTools.kt`, `FakeNetworkSessionController.kt`, controllable monotonic clock and consent fakes |

The native dependency, if chosen, is a `core:data` implementation detail. It cannot leak packet buffers, Android `Network`, descriptors or JNI types into pure modules. Versions/pins live in the catalog/lock mechanism, licenses in notices, and ABI packaging/16-KB page alignment must pass the release gate. If a future native wrapper genuinely requires a new module, propose its allowed edge first; do not bypass `ArchitectureGuard`.

## 5. Typed contract sketch

These signatures establish semantics, not a requirement to paste an uncompiled code sample. All codes map to localized resources. Opaque tokens have no stable external meaning and are never serialized.

```kotlin
@JvmInline value class NetworkEpoch(val value: Long)
@JvmInline value class OperationId(val value: Long)
enum class NetworkPath { DEFAULT_WIFI, DEFAULT_CELLULAR, DEFAULT_VPN, OTHER, NONE }
enum class ToolFailure {
    NO_NETWORK, NETWORK_CHANGED, UNSUPPORTED, PERMISSION_REQUIRED,
    AUTHORIZATION_REQUIRED, CONSENT_REQUIRED, BUSY, VPN_CONFLICT,
    TIMEOUT, IO_UNAVAILABLE, RATE_LIMITED, ENDPOINT_UNCONFIGURED,
    RESPONSE_INVALID, STORAGE_UNAVAILABLE, ENGINE_UNAVAILABLE
}
enum class Completion { COMPLETE, PARTIAL_LIMIT, INTERRUPTED }
data class ObservationTime(val wallClockMillis: Long, val elapsedRealtimeMillis: Long)
data class ToolScope(val epoch: NetworkEpoch, val path: NetworkPath)
sealed interface ToolRun<out T> {
    data object Idle : ToolRun<Nothing>
    data class Running(val id: OperationId, val stage: ToolStage) : ToolRun<Nothing>
    data class Result<T>(val id: OperationId, val scope: ToolScope,
        val observedAt: ObservationTime, val completion: Completion, val value: T) : ToolRun<T>
    data class Failed(val id: OperationId, val reason: ToolFailure) : ToolRun<Nothing>
    data class Cancelled(val id: OperationId) : ToolRun<Nothing>
}
```

`ToolStage` is a closed set of actual stages, e.g. `RESOLVING`, `DISCOVERING_SERVICES`, `CHECKING_ADDRESSES`, `MEASURING_LATENCY`, `DOWNLOADING`, `UPLOADING`, `FINISHING`. Use a separate capability description for disabled/planned tools. Do not overload `Failed` to mean user cancellation. Coroutine cancellation propagates; the owning reducer explicitly publishes `Cancelled` after invalidating that operation ID.

`NetworkContextRepository.context` is a `StateFlow` of current path, opaque epoch, metered state and field availability. Android adapter retains `Network` and route/link addresses privately. Public display fields (sanitized SSID, band, reported security) are transient typed data. Epoch changes when the active route/network or relevant local link configuration changes; use monotonic generation, not SSID equality. A network callback is observation, not an assessment/save trigger.

```kotlin
interface NetworkCapabilityConsentRepository {
    val state: Flow<ConsentReadState>
    suspend fun save(choice: VersionedCapabilityChoice): ConsentWriteResult
}
interface LocalDeviceDiscovery {
    fun discover(request: DiscoveryRequest): Flow<DiscoveryEvent>
}
interface DnsDiagnostics {
    suspend fun run(request: DnsDiagnosticRequest): DnsDiagnosticResult
}
interface SpeedTestClient {
    fun run(request: SpeedTestRequest): Flow<SpeedTestEvent>
}
interface PublicIpClient {
    suspend fun lookup(request: PublicIpRequest): PublicIpObservation
}
interface NetworkSessionController {
    val state: StateFlow<NetworkSessionState>
    suspend fun execute(command: NetworkSessionCommand): NetworkCommandResult
}
```

Requests contain the expected epoch, current explicit authorization token and versioned approved endpoint ID where required. They do not accept arbitrary URL/port/subnet/server inputs. Domain use cases validate readiness before invoking adapters; adapters independently recheck scope, consent where applicable and hard limits at the I/O boundary. Caller boolean values are not sufficient authority for a saved monitoring consent.

Exceptions from platform clients are converted to narrow codes without logging original messages. `CancellationException` is always rethrown. Only expected recoverable platform/network/parser exceptions become ordinary failure codes. Programmer errors are covered by tests; do not hide them in a blanket successful empty result.

### 5.1 Traffic ownership and control

```kotlin
enum class EngineMode { STOPPED, DISCARD_ONLY, LOCAL_FORWARDING }
enum class SessionStatus { OFF, STARTING, ACTIVE, UPDATING, STOPPING, FAILED }
sealed interface AppAttribution {
    data class Known(val uid: Int, val packages: Set<String>) : AppAttribution
    data class Unknown(val reason: AttributionGap) : AppAttribution
}
enum class FlowDecision { FORWARDED, BLOCKED_BY_RULE, BLOCKED_UNATTRIBUTED, ENGINE_DROPPED }
enum class DestinationSource { IP_ONLY, OBSERVED_DNS_CANDIDATE }
data class TrafficTotals(val uploadIpBytes: Long, val downloadIpBytes: Long,
    val blockedPackets: Long, val engineDroppedPackets: Long)
```

`NetworkSessionState` contains session ID, status, engine mode, **effective** rule revision, pending revision, firewall enabled, observation enabled, start time and coded failure. Rules and observation are separate intents. Overview firewall switch remains the app-blocking activation control; Activity has a clearly labeled observation start/stop action. Starting observation with blocking OFF forwards allowed traffic without inventing enabled blocking; stopping observation preserves an already-enabled firewall by an explicit engine transition. The foreground notification describes the active combination.

Commands serialize through one actor/mutex: `StartBlocking`, `StopBlocking`, `SaveRules`, `StartObservation`, `StopObservation`, `StopAll`, `ClearActivity`, `Revoke`, `UnderlyingNetworkChanged`. Completion acknowledges actual engine state, not request submission. Bounded command queue (capacity 16), coalesce duplicate reads/toggles and reject excess requests with BUSY; never queue an unlimited trail of taps. Stop/revoke has priority and invalidates stale generations.

Rule semantics in forwarding mode require owner acceptance with D3:

| Rule state | Known UID/package result | Unknown attribution |
|---|---|---|
| Blocking OFF | Forward | Forward; group as unattributed |
| BLOCK_SELECTED | Block when any mapped package is selected; otherwise forward | Drop with `BLOCKED_UNATTRIBUTED`; visibly warn that incomplete attribution may restrict other apps |
| ALLOW_SELECTED | Forward only when the complete visible package set for that UID is nonempty and all members are selected | Drop with `BLOCKED_UNATTRIBUTED` |

Shared UID means packet ownership cannot distinguish packages. Present the shared-identity limitation; do not claim one package is independently controlled. `getPackagesForUid` results can be visibility-filtered, including individual members of a shared UID. A nonempty result is not proof of completeness; neither launcher visibility nor the fixed helper queries prove it. The spike must produce affirmative documented evidence for any completeness assertion, otherwise classify ownership as unknown for enforcement. No `QUERY_ALL_PACKAGES`, guessed trusted system UID list or allow-unknown workaround is authorized. [AOSP package filtering implementation](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android16-release/services/core/java/com/android/server/pm/ComputerEngine.java)

The conservative unknown-drop policy changes behavior from the current package-routed discard firewall and requires explicit D3 acceptance. Keep the old discard mode available as the stable blocking option. Initial allowed production modes are `DISCARD_ONLY` and, after its separate engine gate, monitor-only `LOCAL_FORWARDING`. Combined monitoring+blocking remains unavailable until the D3 decision and ownership/enforcement/device evidence pass. If completeness cannot be proved sufficiently for usable correct enforcement, do not expose combined mode merely because dropping every unknown flow is technically conservative. Starting observation while blocking is on then offers an explicit stop-blocking choice; refusing keeps blocking untouched. Mode changes/removing the final selected-block entry retain the existing stop-first requirement unless a later explicit ADR amendment changes it.

### 5.2 Durable rules, command completion and crash recovery

This is a proposed D3 storage amendment for S5, not permission to reinterpret existing v1/v2 files silently. Extend the existing atomic no-backup store to a bounded **v3 envelope** with `committedRules` (mode, selected packages, enabled, monotonic revision) and `transitionPending` (boolean). It stores no monitoring intent, engine mode, traffic or inventory. Retain the current selected-package bound. Migrate v1 to its original allow-selected meaning, v2 to its explicit mode, and missing-file fresh installation to disabled block-selected. A corrupt/unknown-version file is a visible read failure, never overwritten with enabled defaults. Make migration atomic and test actual on-disk fixtures.

- **Boot/sticky restore:** restore only readable committed `enabled=true` rules with `transitionPending=false`, VPN preparation still valid and permitted service start. Restore the discard engine only. If pending=true, remain off with recoverable “previous change was interrupted”; do not apply either an uncommitted new selection or automatically restore the previous enabled policy. The user can review saved committed rules and explicitly activate. This conservative crash behavior is an explicit change from blind restoration, requiring the ADR amendment.
- **Start or active update:** first write an envelope with old committed rules and pending=true; if this fails, do not begin the engine mutation. Then establish/apply the requested rules and verify effective enforcement, including closing newly blocked live flows before acknowledgment. Finally atomically commit the new rules and pending=false. If final commit fails, report actual effective state plus save failure, block further edits, and offer retry-save or Stop. Pending remains true, so a new process cannot silently restore an uncommitted policy. Never report the save successful before the final commit.
- **Failure before TUN replacement:** if the old engine is positively still effective, report old effective revision and restore its committed envelope with pending=false. If that repair write fails, report persistence failure/pending; do not claim restart recovery is guaranteed.
- **Failure after successful establish:** old effective routing is not assumed alive. Tear down the broken engine; restore the previously enabled discard policy only after current VPN authorization and successful establishment. Commit old enabled rules/pending=false only after actual verified restoration. Otherwise show inactive/failed and persist disabled state where possible. Raw exception messages are not displayed/logged.
- **Save while off:** atomically commit disabled selected rules directly; never prepare/start VPN or set enabled=true. Draft remains on failure. The UI navigates after successful save only.
- **Stop:** invalidate ingestion/commands and close live TUN/engine promptly, independently of slow storage. In the serialized writer, persist disabled committed rules and pending=false. Keep selections unless the existing explicit clear-selection action applies. Report OFF only for actual closed engine, plus a separate stop-save failure if persistence failed. A failed disk write cannot guarantee the prior enabled record disappeared; tell the user it may resume after restart and offer Retry save and the exact VPN Settings route to revoke access. Never auto-restart in the current process while this unresolved stop command exists. A subsequent process cannot infer an unpersisted stop, so no stronger promise is allowed. Treat this failure as a release-tested error path, not a successful clean stop.
- **Consent withdrawal/monitor stop:** immediately disable ingestion/clear activity regardless of a preference write result. Failed withdrawal persistence stays visibly pending/retry and cannot restart monitoring in the current process; future monitoring still requires explicit activation and readable current-version consent. If firewall remains on, transition to verified discard mode using the same pending protocol. Notification Stop always stops both intents and attempts the durable firewall disable.

Record every asynchronous result with engine generation and command ID. A pending flag is never proof a specific engine is currently active. Test process death after each write/establish/commit boundary, concurrent stop/update, repeated retry, file corruption and failed migration. No second configuration store or hidden automatic policy fallback.

## 6. Operation lifetime and concurrency

- One active foreground diagnostic group across discovery, DNS, speed, IP and existing active probes. Integrate legacy `NetworkPostureViewModel` active-probe admission into this same coordinator; two independent guards would still permit overlapping work. Shared passive health refresh retains its existing serializer. Busy result names the running tool and offers Cancel; it does not silently stop blocking.
- Speed is exclusive with other explicit probes/discovery. Passive traffic collection may continue, and the speed result states it includes device/app/VPN overhead. Never stop another app's VPN or force traffic around it.
- Existing direct gateway/HTTPS test restrictions while the local discard VPN is running remain. Offer explicit Stop blocking and rerun; no silent stop/restart. Forwarding-mode compatibility requires the separate scope/device gate; until then retain that restriction. Only engine forwarding sockets use `VpnService.protect`/underlying binding. User diagnostics must never borrow that protected path to bypass VPN routing; an unverified route remains unavailable.
- Foreground diagnostics cancel on leaving their focused route or genuine app background; preserve only completed in-memory result while its ViewModel lives. Use an app/process foreground owner with configuration-change-aware handoff, not every Activity `ON_STOP` as unconditional background. Rotation reattaches the retained ViewModel/job without restart; distinguish it using lifecycle/configuration signals, never a fixed arbitrary grace timer alone. Test a slow request across rotation and a genuine Home/app-switch event. Permission/Settings external handoff occurs before starting diagnostics. Process death cancels all diagnostics and never restores I/O.
- Traffic observation alone may continue under the existing foreground VPN service after leaving its screen, with persistent notification and Stop. It stops on revoke, consent withdrawal, explicit stop, unrecoverable engine failure or process death. It does not automatically restart after boot/process recreation. Firewall restoration remains independently approved.
- Every network-bound request captures epoch, verifies it before first I/O, watches loss/change, closes work on change, and verifies again before publishing. A completed old result becomes visibly historical; it is never relabeled current. No re-use of old network-owner authorization after epoch change.
- Use structured coroutines with injected I/O dispatcher and monotonic clock. Register callbacks once, unregister in `finally`; close sockets/streams/file descriptors even on parse failure. Never use `GlobalScope`.
- Cancellation publishes promptly (UI target under 250 ms), closes owned I/O (target under 1s). A platform DNS call can outlive caller cancellation: retain its single in-flight guard until actual worker exit and reject new work; do not accumulate executors or claim a guaranteed kernel timeout.
- Store monotonic times for duration/rates and wall time for display. Clock changes do not generate negative rates. Positive bytes and bounded accumulators use checked/saturating `Long`; counters never wrap into negative UI.

## 7. Data lifecycle and storage contract

| Data | Location / lifetime | Deletion / restrictions |
|---|---|---|
| Existing health snapshot/timeline | Existing Room schema and refresh policy | Existing confirmed health clear; no tool results inserted; URL consent unchanged. |
| Existing firewall selection/mode/enabled | Existing atomic no-backup file | Preserve current behavior/migration; only explicit operational package selection, no inventory expansion. |
| Onboarding completion / feature education | Existing DataStore, nonsensitive versioned keys | No Android grant booleans as source of truth; normal read/write failure states. |
| Monitoring disclosure consent | Versioned capability choice in shared DataStore | OFF unless current version accepted and readable. Withdrawal stops metadata collection immediately; show save failure/retry without continuing collection. |
| Router/discovery ownership | Memory-only token bound to epoch and foreground session | Invalidated on network change, leaving session/process death; cannot be inferred from Wi-Fi grant. |
| HTTPS/speed/IP run consent | Memory-only per-run or current approved existing probe session | No blanket consent migration, background retry or provider fallback. |
| SSID, local addresses, service names, domains, public IP, geo, app labels/icons | App-private memory in bounded owning component | Never logs, Room, DataStore, saved state, crash attachments, notifications, backups, telemetry or clipboard automatically. |
| Traffic metadata | In-memory ring, one session, last 60 minutes maximum | Clear on observation stop, consent withdrawal, process death, explicit Clear activity; no background history. |
| Raw traffic payload | Forwarding buffers only | No capture file or retained HTTP/TLS bodies. Bounded DNS parsing reads only required message fields; release buffers after use. |

Traffic retention bounds: at most 2,048 flow summaries, 256 app/unknown groups, 360 ten-second chart buckets for the current hour, 1,024 DNS association entries with protocol TTL capped at 10 minutes, and a **16 MiB allocation budget for retained metadata** (excluding the engine's separately bounded forwarding buffers). Use fixed-capacity storage or conservative accounting before insert. Include capped UTF-8 strings, queues, indexes, and the maximum simultaneous snapshots or copies. Validate the accounting with overflow tests and measure heap/native peaks on device. Evict oldest detail first, maintain explicit `detailsTruncated` and dropped-observation counters, and keep session aggregate totals if safe. Unknown groups count once. UI shows “Observed since …” when less than an hour exists. A clear command serializes with ingestion, advances a data generation, resets counters/buckets and rejects late old-generation events.

No actual device inventory or sample destination is included in automated screenshots. Use synthetic debug/test fixtures, never production fallback data. User-requested Copy is allowed only for the displayed field, with ordinary Android clipboard handling and clear feedback. Data controls explain session-only traffic and distinguish clearing activity from clearing health or changing firewall rules.

## 8. External endpoint requirements

Recommended D5 is an owner-controlled service, not an unspecified free API. [DEPENDENCY-READINESS.md](DEPENDENCY-READINESS.md) evaluates candidates. Android release must contain a reviewed `EndpointDescriptor` with fixed HTTPS origin, allowed paths/methods, response schema version, operator name, privacy-policy link, declared server logging/retention, quotas, response byte limits and minimum supported app contract. No API secret may be embedded in the APK.

The service must not require account, device ID, SSID, app inventory, traffic destinations, location permission, cookies or content. Its operator necessarily sees source IP and ordinary request metadata. Disclose that fact before the run. Speed upload is newly generated arbitrary bytes, never packet payload or user file. Transport TLS uses ordinary hostname/chain verification. No redirects, cross-origin fallback, remote-configurable URL, permissive verifier or trust-all certificate.

Endpoint approval includes hosting cost, rate-limit behavior, abuse bounds, CDN cache/compression correctness, IPv4/IPv6 operation, access log configuration, GeoIP source/license/update process and server deployment owner. A repository interface with no reachable approved endpoint is **not** completed speed/IP functionality. Keep the capability unavailable with an honest explanation until deployment is demonstrated.

## 9. Test and evidence integration

Preserve and extend existing tests: `NetworkPosturePolicyTest`, `WifiSecurityMappingTest`, `NetworkFactIsolationTest`, `NetworkPostureProviderTest`, `NetworkProbeConsentTest`, `NetworkProbeAdapterTest`, `NetworkActiveProbeTest`, `DiscardTunnelTest`, `FirewallRulesTest`, `FirewallServiceStopTest`, `InternetAccessViewModelTest`, `NetworkTestSessionTest`, `NetworkPostureViewModelTest`, `NetworkRepairTest`, `NetworkScreenTest`, onboarding tests and navigation/Settings tests. Test observed behavior, not only constructors or copied constants.

ViewModels are created after `MainDispatcherRule`, preferably `by lazy`; fakes live in `core:testing` as testImplementation only. No device enforcement claim follows from Robolectric Builder-call assertions. See [DELIVERY-ACCEPTANCE.md](DELIVERY-ACCEPTANCE.md) for exact gates and learning deliverables.

## 10. Primary platform evidence

Consulted 2026-11-14; recheck at implementation/release because target/API behavior can change. Limits and architecture proposals elsewhere in this document are SecureX design decisions, not Android guarantees.

- [Android VPN guide](https://developer.android.com/develop/connectivity/vpn): one active VPN per user/profile and public service lifecycle/protection mechanism. Local forwarding still requires an actual IP-to-socket engine.
- [Connection owner UID API](https://developer.android.com/reference/android/net/ConnectivityManager#getConnectionOwnerUid(int,%20java.net.InetSocketAddress,%20java.net.InetSocketAddress)): API 29 TCP/UDP lookup for the active VPN, with invalid/denied outcomes. Unknown attribution is a normal state.
- [Android 10 privacy changes](https://developer.android.com/about/versions/10/privacy/changes#proc-net-filesystem): ordinary apps cannot depend on `/proc/net` access; ARP table parsing is not a viable modern baseline.
- [Local network permission](https://developer.android.com/privacy-and-security/local-network-permission): target-dependent API-37 enforcement; current target 36 does not justify declaring/requesting the new permission. Permission handling details are in the dedicated contract.
- [WifiInfo](https://developer.android.com/reference/android/net/wifi/WifiInfo#getCurrentSecurityType()): current security reporting and redaction constraints. A public security type does not establish router firmware, passphrase strength or every app's encryption.
- [NsdManager](https://developer.android.com/reference/android/net/nsd/NsdManager) and [DnsResolver](https://developer.android.com/reference/android/net/DnsResolver): public discovery/resolver APIs with version-specific overloads and cancellation behavior. Implementers must choose the overload supported by the current SDK/API branch and tested scope.
