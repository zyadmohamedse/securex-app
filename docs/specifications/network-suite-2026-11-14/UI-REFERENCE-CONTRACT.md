# UI reference contract — Network suite

Status: proposed implementation target, 2026-11-14. These are build instructions for the later Astra High design pass, not evidence that the UI or proposed features already work.

## 1. Reference authority and owner corrections

Approved boards (relative to repository root):

1. `output/network-premium-concepts-2026-11-14/01-overview-scan-results.png`
2. `output/network-premium-concepts-2026-11-14/02-app-control-traffic.png`
3. `output/network-premium-concepts-2026-11-14/03-tools-devices-options.png`
4. `output/network-premium-concepts-2026-11-14/04-speed-ip-dns.png`

Use these as the visual composition reference. Older Network designs are not the target.
The user approved this direction, then explicitly corrected the headers. Priority:
**user's header/shortcut amendments -> truthful implemented behavior -> these boards -> incidental generated-image details.**

The boards have generation inconsistencies (pill versus underline tabs, different Back directions, duplicate brand/settings rows on the diagnostics board, a few duplicated navigation affordances). They are not instructions to preserve inconsistencies. Normalize shared components as specified here. Sample IP, labels, rates, counts, progress and green results MUST NOT enter production as hard-coded data.

“Match exactly” means matching the approved hierarchy, proportions, spacing, colors, icon treatment and behavior after the explicit corrections, at real Android sizes. It does not mean using a raster screenshot as the screen, reducing fonts to fit, or keeping broken Arabic/image-generation artifacts.

## 2. Navigation proposal to record before implementation

Recommended change D-NAV: adopt the boards' four top-level destinations (Home, Device, Network, Content), with Network containing Overview, Activity and Tools. Keep Settings discoverable as a **labeled Settings entry on Home**, including Data Controls through the existing Settings route. The user's rejection of a lone header gear must not remove Settings access.

This changes ADR-0011's five-root presentation. Write an explicit ADR-0011 amendment describing destination migration and Back/share ownership before implementing the four-root bar. Keep stored health domains, shared-intake behavior, route ownership and data controls unchanged. This is the minimal necessary Home change, not a Home redesign or another roadmap phase. If the navigation proposal is not enacted, retain the existing bar temporarily and mark visual acceptance incomplete; do not quietly call five roots an exact reproduction of the boards.

Root Network tabs:
- **Overview / نظرة عامة:** current connection, scan, master app-blocking control, compact activity and tool entry points.
- **Activity / النشاط:** observed app traffic and blocked-rule activity with meaningful time scope.
- **Tools / الأدوات:** local devices, speed test, public IP, scan options, DNS and router guides.

All detail screens:
- Use one compact page header and system-compatible Back.
- Hide global bottom navigation while focused on a detail task, as in the boards.
- Returning restores the previous Network subtab and nonsensitive scroll/filter state.
- System/predictive Back behaves as visible Back. If rule edits are dirty, offer save/discard/cancel without storing an inventory as navigation state.
- No duplicate navigation graph in a feature, no feature-to-feature dependency.
- Root selection/state survives rotation using coded route/filter state only. Observed traffic, SSIDs, device identities and results do not go into SavedStateHandle or persistent navigation arguments.
- Android Settings return restores the relevant guide/result. It never automatically resolves a finding.

## 3. Header correction: mandatory on every screen

Root header, physical layout:
- SecureX wordmark on physical left, X in identity gold.
- On the opposite side, title **الشبكة** grouped with a meaningful Wi-Fi/network icon.
- No standalone Settings gear, no second “الشبكة” headline below the header.
- The three Network subtabs begin immediately below the header with appropriate spacing.

Detail header:
- Same compact brand position where space allows.
- Page title and relevant feature icon form one readable group; Back has its own 48dp target.
- Feature icon is noninteractive unless it performs a documented action; decorative semantics are excluded to avoid repeated TalkBack announcements.
- If Back + title + logo cannot fit at narrow widths/large type, allow the title within the header to wrap or put the branding on a restrained separate header line. Never truncate the only page identity or duplicate it in the body.
- Back direction mirrors correctly by locale. The image generator's left-facing RTL arrow is not authoritative.
- Each page needs a distinct meaningful icon: network, app grid/shield, activity pulse, devices, speed gauge, globe, DNS/book, sliders.

This recovers vertical space used by the images' redundant header/title stacks. Spend it on readable controls and useful above-fold content, not a larger decorative hero.

## 4. Shared design system

Extend the existing SecureX tokens/components; avoid a parallel palette or a one-off style per screen. Proposed starting values, subject to actual Android font/inset validation:

Existing components are reuse points, not a requirement to preserve the rejected geometry. If a current shared component cannot produce the approved composition, deliberately extend its API or update the appropriate semantic token with regression checks. Do not force the new screens into the old layout and call it reference fidelity; record any change affecting other screens before making it.

| Element | Target |
|---|---|
| Baseline test viewport | 390 x 844dp portrait, physical insets respected; also 360 x 800 and 320dp narrow |
| Page gutter | 20dp at baseline, 16dp narrow |
| Vertical rhythm | 4/8/12/16/24/32dp semantic spacing |
| Main title | 22–26sp, bold Arabic font already licensed/bundled or a verified replacement |
| Group title / row title | 17–20sp / 15–17sp |
| Supporting text | 13–15sp, legible contrast; no important instructions in tiny footnotes |
| Icon size | 22–24dp rows, 32–48dp featured illustration |
| Minimum interactive target | 48dp, rows grow with text |
| CTA height | 52dp minimum, intrinsic height grows |
| Group radius | 14–16dp, consistent across screens |
| Surfaces | warm porcelain background, white groups, subtle separators |
| Primary control | existing identity gold, dark text |
| Positive observation | green check AND textual result, not green color alone |
| Review/error | amber/red according to actual severity; no decoration that labels neutral devices malicious |
| Numeric typography | Latin digits in every locale, tabular where useful |
| Hostnames/IPs/app names | isolated LTR where applicable, never reversed by RTL |
| Long values | selectable/wrappable in details, bounded ellipsis only in summary with access to full value |

Reuse or extend SecureXMasthead, design-system buttons, labeled toggleable rows, navigation indicators and semantic color roles. Avoid nested independent cards for every text line. Charts are native Canvas/Compose components with accessible summary, not remote web views.

Light/dark: one component tree and identical geometry. Derive dark role colors from the existing palette, test actual role pairings. Gold is identity/action, not a fake metallic material. No gradient shimmer, neon, glass panels or rasterized text.

Root subtab selection uses one shared treatment everywhere: compact yellow tonal selected surface with dark text, others plain. Do not mix underline/pill within the same control. Bottom navigation uses one selection shape and icon weight across all roots. Text labels remain visible.

## 5. Screen inventory and component map

### N01 — Overview

Order:
1. Corrected single header.
2. Overview / Activity / Tools control.
3. Compact connection summary group.
4. Primary Scan button and secondary Scan Options.
5. App blocking group.
6. Activity teaser.
7. Small devices/tools shortcuts where they fit without compression.
8. Global navigation.

Connection summary:
- Observed encryption/status on reading-leading side; modest Wi-Fi mark opposite.
- Below it: network name, band, encryption in three aligned columns; at large font, reflow into rows.
- Actual scoped result and observation time; never display prior network's result as current.
- Before first scan, show a neutral invitation to scan. After a network change, show needs-refresh state, not the old green check.
- Name redacted: use generic “Wi-Fi” plus optional information affordance; not repeated unavailable error labels in every column.
- When Android reports a VPN as the default network, display the VPN path and mark Wi-Fi fields unavailable. A later approved own-VPN adapter may show the backing link only when the service positively tracks that same network for its upstream sockets. Label it as the backing connection, clear it on handover, and keep the health scan scoped to the default network. Third-party VPNs use the generic VPN presentation.
- Do not replace SSID/band/encryption with last scan/check-range information.

App blocking group:
- Exactly one labeled master activation switch on Overview.
- Mode shown in one short line: Block selected / Allow selected only.
- App icon strip reflects actual selected rule set, with clear distinction between allowed and blocked mode.
- If zero selected apps: meaningful app/shield empty-state icon and correct mode-specific copy. No blank decorative box.
- Manage Apps row is a navigation action, not a second activation control.
- At normal font, scan and app blocking remain visible in first viewport. At accessibility sizes, scrolling is expected and preferable to shrinking.

Activity teaser:
- Use observed recent rate/counters only when the actual monitor is ready.
- When only discard firewall is running, show blocked packets, not invented upload/download.
- Monitoring off: compact “View activity / Enable monitoring” entry, not fake 0 traffic presented as measurement.

### N02 — Scanning

- Header, bounded progress visualization, current step, completed checks, Cancel.
- Real work events drive progress. Fast OS reads may finish together; animations settle without arbitrary per-check delays.
- A determinate percentage/count only if the plan has a known denominator. Use indeterminate motion for work without a meaningful fraction.
- Passed rows green; in-progress yellow; pending neutral; unavailable distinct in details.
- Cancellation closes work, remains responsive, and is not a completed assessment.
- Respect reduced-motion settings.
- Network identity/permission changes interrupt correctly and preserve an actionable retry, not stale passes.

### N03 — Results

- Clear scoped headline/icon, observation time/network context.
- Confirmed positive checks use explicit green marks.
- Actionable findings appear before optional details with one safe direct action each.
- Do not claim whole-network safety from one HTTPS probe or reported Wi-Fi encryption.
- No “safe score” invented from counts. Optional check omission does not become success.
- If useful checks could not run, concise scope information must remain discoverable without making unassessed tests look passed.
- Follow existing health policy and historical finding semantics. Opening Settings is not proof of resolution.
- Extra Security / Private DNS is a secondary guide entry, not a failed security test merely because a provider was not configured.

### N04 — Manage Apps

- Read-only active/inactive status; no duplicated master switch or Activate button.
- Mode selection with explicit semantics; mode changes while active follow the validated policy, not arbitrary UI assumptions.
- Arabic/English app-name/package search, debounce if needed; bound inventory work.
- Filters All / Allowed / Blocked with counts from the actual filtered scope.
- Initially 20 items in dataset view; Show 10 More adds 10, preserving query/filter and scroll. Images show only the rows fitting a phone, not a six-app product limit.
- Label each toggle according to its actual mode; all switches must unambiguously mean whether that app can use the internet.
- Save changes is the sole bottom CTA. Off state saves disabled rules; active state uses validated live-update flow.
- Busy/error/retry clearly distinct. Stop remains available from Overview; no permanent spinner.
- Batch async app icons, stable item keys; show reliable placeholder while loading.
- Fixed footer respects IME and system bars; it must not obscure last row.

### N05 — Activity overview

- Root Network header/subtabs; time window; active/off/error status.
- Small real traffic chart, separately labeled upload/download totals.
- Sorted app rows with icons, measured bytes and relative bars.
- Rule-blocking counts separate from transmitted data and threat claims.
- Chart labels identify window and units; rates use bps, byte totals use B/KB/MB per defined numeric formatter.
- “Last hour” means measured samples within that window since monitor started; do not fill earlier time with fabricated zeros.
- Explicit monitor start/stop controls belong here, with one shared service behind both features. These are NOT another app-blocking master switch.
- If blocking off but monitor on, show that distinction. Do not call a still-running monitor VPN “VPN off.”
- Group unidentified/shared UID traffic truthfully.

### N06 — App activity detail

- Header/app identity and time scope.
- Upload/download summary, connections/blocked tabs.
- Observable destination IP, optional domain with provenance, protocol, time and policy decision.
- No HTTPS URL paths or traffic contents.
- IP-only destination does not become suspicious.
- “Block app internet” uses the single rule controller: in BLOCK_SELECTED add the known package; in ALLOW_SELECTED remove it. If a complete shared-UID group is involved, explain the group and route through Manage Apps rather than pretending one package can be isolated. If blocking is off, save only after an explicit edit and route to the Overview activation switch; do not silently start blocking. If there is an unsaved draft, revision conflict, ambiguous identity or unsupported live transition, open Manage Apps with context instead of overwriting rules. A failed save retains the draft and reports failure. Do not create a quarantine store in this phase.
- No persistent app identity in navigation args; resolve transient selection or show a recoverable expired-context state.

### N07 — Tools

- Devices is visually prominent as a separate utility.
- Diagnostics rows: Speed, Public IP, Scan Options.
- Extra Security rows: Private DNS, Router Settings, with manual/self-service badge.
- Do not start a scan, lookup or speed download on entry.
- Hide unavailable unreleased features from normal production navigation; a development build may show an explicitly labeled prototype, not polished fake results.
- New tools can be added as rows without changing Overview proportions.

### N08 — Devices

- Current permitted Wi-Fi scope; Refresh/Discover.
- Count “visible devices,” never all connected devices.
- Device name/type only from attributable evidence; same host/services deduplicated.
- Current phone and gateway labels only when positively identified.
- Unknown device is neutral and not a security finding.
- Discovery count includes a clear scope/coverage affordance.
- No “kick device” button unless a separately implemented authorized router integration exists.
- State when network changes, isolation prevents discovery, permission is denied, or result is empty.
- Refresh button cancels/replaces only through the bounded coordinator, no overlapping sweeps.

### N09 — Scan Options

- Basic passive observations separated from optional active probes.
- A setting toggle does not replace consent or owned-network authorization.
- Endpoint scope and router ownership explanation are short, specific and only where relevant.
- Save behavior and lifetime are consistent with the accepted ADR; do not show durable saved options if they are memory-only.
- No list of disabled optional tests inflating result counts.

### N10 — Speed Test

- Start/Cancel/Retry states, measured download/upload/latency with accurate units.
- Before starting, show expected maximum data use and relevant metered-network confirmation.
- If capped before saturation, label limited result rather than maximum connection capacity.
- No automatic first test on entry or network change.
- Real result provenance includes provider, timestamp, transport, and whether local monitoring was on, under expandable details.
- Completion is diagnostic, not security success.

### N11 — Public IP

- Copyable LTR public address, version, approximate country/region and ISP/ASN if supported.
- Missing city is not filled using fabricated sample geolocation.
- A map is optional; no map SDK or tracking service solely to reproduce the placeholder outline.
- Keep “Private DNS/local blocking does not change your IP” compact and factual.
- Explicit refresh with provider disclosure; no leak verdict from local geolocation.
- IPv4/IPv6 distinctions, VPN effect and source endpoint under Details.

### N12 — Private DNS / Extra Security guide

- Corrected compact header.
- Verified provider choices, no default that implies paid/provider endorsement.
- Vertically connected numbered steps; amber connectors and clear spacing.
- Isolated LTR code-style hostname, explicit Copy.
- Deepest supported Settings action, with accurate route-aware caption.
- Follow PERMISSIONS-SETTINGS.md; do not promise exact field launch on unsupported Android/OEM.
- User returns to same guide position. Completion not self-certifying.
- Router advice remains separate expandable content with comparable step styling; no scan result from reading or ticking steps.

## 6. Interaction and engine state consistency

The UI must represent two independent user intentions sharing one Android VPN engine:
- App blocking enabled/disabled.
- Traffic monitoring enabled/disabled.

Four combinations must be designed and tested. Turning off blocking while monitoring remains active must remove blocking policy without falsely reporting the VPN stopped. Stopping monitoring while blocking remains active must preserve blocking. If transitioning to/from the forwarding engine is not yet validated, do not expose a switch combination that silently breaks access; keep feature unavailable and say why.

Activation has loading/success/failure states. The switch reflects actual effective state and an explicitly labeled pending change; it must not imply success before establishment. Preserve saved/last-applied rules on error, but distinguish them from verified effective enforcement. If Android has established a replacement TUN before native engine startup fails, the old routing is not automatically preserved: show failed/off or verified restoration according to the recovery result. Never label the old rules active merely because they remain on disk.

Data counts, green indicators and timers are sourced from UiState; composables contain no security decisions. Never use mock data as a silent fallback after platform/provider failure.

## 7. Fidelity and implementation acceptance

Before coding:
1. Read this contract and the four boards with an image viewer.
2. Map each region to existing/new shared Compose components.
3. Record intentional corrections (header, normalized tabs, RTL Back, provider/coverage truth).
4. Create the component token set and screen-state inventory before assembling pages.

After coding:
- Render each of the 12 baseline screens at the same 390x844dp logical viewport, fixed locale/theme/font. Keep synthetic fixture data in test/debug source sets only.
- Compare region by region against the appropriate board: header, tab bar, hierarchy, feature grouping, actions, row geometry, numbers and footer.
- Provide a local gallery with reference and native render side by side and recorded deviations. No browser mockup substituted for actual Compose output.
- Add AR/EN, light/dark, 320dp/narrow, landscape, 1.3x and 2.0x font-scale checks.
- Assert TalkBack labels/roles/state, reading order, visible focus, switch semantics, 48dp target and contrast.
- Verify system insets, keyboard, back stack, rotation, process death, provider/offline/denied states.
- Device acceptance includes repeated taps, successful/cancelled system dialogs and real Settings fallback paths.
- Generated images are not measured accessibility evidence or detection/performance tests.
- Do not claim exact pixel equivalence across OEM font rendering. Record final accepted screenshots at named device sizes.

Deliver the implementation guide explaining what changed, why, reused components, files, test commands/results and outstanding real-device evidence. No deployment-ready label until applicable feature and release gates pass.

