# Gallery redesign phase 1 · Network

This is the first workspace in the [five-phase design plan](gallery-redesign-plan.md). The existing security roadmap remains in Phase 9. The production Network destination now owns three root views. Its bottom bar stays visible across Overview, Activity and Tools. SecureX Settings opens from the bottom bar. Android connection settings remain available on findings and in the DNS guide.

| Gallery target | Native behavior |
| --- | --- |
| Board 1 · Overview | Wi-Fi symbol, last observed assessment, three connection facts, scan and options, current app rules, activity and device/tool entries. Android can withhold individual facts. The last scan timestamp belongs to the stored observation. |
| Board 1 and revised board 21 · Scan and results | The dial uses the illustrated router, 60 ticks, active sector and radio pulse. Session state selects the current row. Only selected work appears. Saving, cancellation, incomplete checks, previous warnings and the details disclosure retain their existing meanings. |
| Board 2 · App management and activity | Rule state, mode selection, search, filters, package icons, toggles and explicit Save. Activity separates measured rule drops from uploaded/downloaded bytes. A user can choose a visible app and open its rules. |
| Board 3 · Tools, devices and options | Devices shows Android-reported names and addresses and a bounded result count. The search action still requires per-session authorization. Options separates the basic check from optional permissions and returns to the invoking workspace on Save. |
| Board 4 · Diagnostics | Speed and public IP show their measurement layouts with a truthful unavailable state. Their HTTPS origin is unconfigured. The DNS guide copies the selected Google or Cloudflare hostname and opens the existing system handoff. [Cloudflare Android hostname reference](https://developers.cloudflare.com/1.1.1.1/setup/android/). |
| Boards 19 and 21 · Resolver | The separate consented lookup retains the fixed destination, Android connection scope and in-memory result. DNS work has its own animated instrument. |

### How to follow the changes

Start with `NetworkRoute.kt` for Back, subtab selection and focus. `NetworkGallery.kt` contains the root header and tools. `NetworkWorkDial.kt` draws in the gallery’s 200-unit coordinate system and scales the drawing to the Compose canvas. Only the tracer and waves move on a timer. Networking and security decisions remain in their existing adapters and policies.

The November 25 pass uses bolder Almarai headings, warmer high-contrast surfaces, the larger Wi-Fi mark, a scan icon, native app icons and a switch matching the board's thumb direction. The palette and heading scale apply across the Network workspace. Native tap targets and the existing shared bottom navigation determine the minimum geometry.

Overview and Activity sample the system's device-wide download and upload byte counters. Activity charts the live rate across interfaces. The app breakdown shows Android's local aggregates for the selected hour or day after an explicit Usage Access grant. Shared UIDs can combine usage for multiple installed packages. The list and graph clear on backgrounding. The measurement scope is recorded in [ADR-0019](../adr/0019-local-network-traffic-totals.md).

The November 26 pass connects the speed and public IP screens to the versioned HTTPS client. The path handles consent, cancellation, network changes, partial measurements and IP copying. The service is in [tools/network-measurements](../../tools/network-measurements/README.md). It requires an owner deployment and an approved build-time origin. The app shows HTTPS response time, transfer rates, public egress, ASN organization and approximate country when an enabled deployment returns them.

The per-app Blocked screen can request a foreground view of Android-attributed discarded TCP/UDP attempts. Restricted or unknown UID attribution produces incomplete coverage. History expires when watching stops. The Connections screen continues to show traffic-byte totals. Allowed destination history requires a verified forwarding engine. See [ADR-0021](../adr/0021-foreground-blocked-attempts.md).

Settings follows Content and uses an outlined gear. The owner chose a title-led header for Network and focused pages, with the brand wordmark on Home and onboarding. Network tools use smaller gutters and less space between cards.

The comparison follow-up rebuilds Activity’s rank rows, chart grid and axes, and its two expandable actions. The chart plots actual device counter deltas at sampled elapsed times. Android 12 and newer can use one default interface when visible and eligible. Other readings use the labeled aggregate. The history disclosure shows the latest device samples in memory. The Public IP workspace also shows local interface addresses without a remote request.

On 27 November the Activity cards gained tighter internal spacing. The Speed test centers the download result and pairs upload with latency. The IP tool shows copyable addresses and compact provider and country rows when available. With no configured measurement service, Speed test can show Android-reported Wi-Fi link rates and Public IP can show local addresses. Neither reading depends on an internet request. The [remaining work inventory](network-remaining-work.md) separates hosted features, Android capability limits, and physical device checks.

### Acceptance

The fourteen-comment design pass removes the standalone app picker. Ranked apps open their own Usage and Blocked tabs. Usage groups Android’s reported bytes by time interval. Blocked shows only attempts attributed by the firewall while watching. The DNS dial shows the query and reply states with vector artwork, and Private DNS links its numbered steps with a visible rail. Public IP groups its two metadata rows. Device discovery labels the scanning phone using its address from the same Wi-Fi scope. No address is saved. The changes also refine the chart axes, section spacing, primary scan action and shared positive palette.

The debug APK and 156 tests passed, including the shared contrast test. Network and data lint reported zero errors and five warnings. The refreshed gallery has 21 comparisons and a motion preview assembled from 12 distinct dial renders. The local Wi-Fi reading appears under Speed Test as an alternate state. ADB showed no attached handset, so discovery and reported traffic still need a live check.

The browser-comment pass keeps only the two rates in the Overview Activity row. Scan stages and completed checks use shorter supporting labels with visible spacing. Cancel, Done and Scan again are anchored in the footer. The app rules page shows a bordered active or inactive state, compact filters and shorter rows with a 48 dp minimum touch target. Activity uses Last 5 minutes, Last hour and Today. Tap a chart interval to see its download and upload totals. Android usage estimates and scope appear under History. The refreshed gallery includes both firewall states and a chart interval selection.

The debug APK, 58 Network tests and 97 domain tests passed. Network and data lint reported zero errors and five warnings. The render test exercises a preset and taps a time interval. Both screenshots of firewall status and the interval screenshot use fixtures. ADB showed no connected handset for a live usage comparison.

The 29 November pass aligns the DNS overview, confirmation, progress and result with the approved boards. Confirmation names the exact host. The result displays the count and duration only when the resolver returned answers. Private DNS setup places Copy beside the selected hostname and keeps the Android Settings handoff explicit. Speed plots the average rate in each measured download interval against its monotonic end time. Public IP moves local interface addresses into Connection details when public results are available. The no-service screens continue to surface facts Android supplies locally. Scan Options separates the two basic checks with a divider and keeps Save anchored in the footer.

The debug APK, 58 Network tests, 96 domain tests and four measurement protocol tests passed on 29 November. Network and data lint reported zero errors and five warnings. The updated comparison (`../../output/network-fidelity/index.html`) includes all 23 views, with Arabic light and dark and narrow English large-text renders. At the narrow English setting, long hostnames can wrap. No handset was connected for live testing. The [remaining checks](network-remaining-work.md) cover real measurements, connection history and discovery.

The November 28 pass compares the Arabic renders for Activity, App activity, Devices, Scan options, Speed and Public IP with the corresponding panels in the supplied boards. Clock labels identify when rates were sampled. Monotonic elapsed time still determines throughput. App activity includes the selected package name, usage period, connection details and a footer action for its firewall rule. When the firewall is inactive, the action saves the rule and opens the activation disclosure. A cancelled VPN prompt leaves the firewall inactive. Network discovery uses Android 14's direct-network browse and per-service callbacks, limited to 16 services and the existing eight-second search. Handset checks still need a known advertiser and an allowed and blocked app. The Public IP result draws a country silhouette when the reported country has an outline. The bundled geometry was derived from [Natural Earth Admin 0 Countries at 1:110m](https://www.naturalearthdata.com/downloads/110m-cultural-vectors/110m-admin-0-countries/), simplified to a 240 by 160 viewport. No map service or location permission is involved.

28 November verification passed for the debug APK, 57 Network tests, 10 navigation tests and three measurement-service tests. Network and data lint completed with zero errors and five warnings. The 23-view comparison (`../../output/network-fidelity/index.html`) includes the completed renders after three visual passes. Network uses Almarai ExtraBold for Arabic headings and headline metrics. The gallery identifies remaining visual differences, including two-minute live rates, empty allowed-connection history, aggregate app usage and partial device discovery. ADB showed no attached handset.

27 November checks passed for the debug APK, 31 targeted Network tests including native rendering, and Network lint. The 23-view comparison (`../../output/network-fidelity/index.html`) uses production composables with fixture data in Arabic and English, with light and dark variants. The app navigation test compile ran out of temporary-disk space. Automatic permission review timed out for the retry on the project drive. ADB reported no connected handset. Phase 1 remains open for end-to-end device checks and the [remaining features](network-remaining-work.md).

The 26 November fidelity follow-up includes a 21-view comparison (`../../output/network-fidelity/index.html`) of the native Network composables against the reference. The panels use synthetic test state. The debug build, Network and domain unit tests, navigation tests, and Network and data-module lint passed. The comparison records remaining visual differences and keeps live measurement, allowed destination history and physical device acceptance open.

26 November checks passed for the debug APK, 56 Network tests, 10 navigation tests, six protocol and header tests, three Worker tests, and Network and data-module lint. Review the updated Overview (`../../output/network-gallery/26-nov-overview.png`) and Activity (`../../output/network-gallery/26-nov-activity.png`) alongside the reference. A deployed origin and live handset verification are pending. Allowed destination history remains open.

25 November host checks passed for the debug APK, 56 Network tests, 95 domain tests and Network lint. Native Compose captured seven states in each theme for Arabic and narrow English with large text. The Overview (`../../output/network-gallery/revised-overview.png`) and Activity (`../../output/network-gallery/revised-activity.png`) comparison images use fixture values. Android Usage Access and live capture still need a device run.

Physical handset comparison with the gallery, TalkBack, landscape, permission handoffs and OEM-specific Settings still need validation. Generated-image pixels, system text shaping and OS bars differ across phones; a debug build alone does not demonstrate pixel parity.

## Activity chart reference follow-up

The 6 December chart uses the supplied shallow plot, flat background, left axis,
gold download line and charcoal upload line. The time labels align with the
boundaries of the Android intervals. Arithmetic and time-window selection still
use the original byte totals. Rounded joins stay between adjacent readings, and
an unreported window breaks each line. Larger text gets more vertical room and
fewer clock labels when needed. The same chart appears in per-app activity.
Chart close-up and reference (`../../output/activity-chart-reference/index.html`)

The debug APK and Network lint passed. The portrait Android render verified
interval selection and the period picker. The 320dp English large-text test
passed and captured both themes. The comparison uses six sample intervals,
so its line shapes and axis values differ from the reference.
