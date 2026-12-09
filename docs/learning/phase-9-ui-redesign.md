# SecureX UI/UX implementation guide

## Shared tab headers, Home results and first use · 7 December 2026

The five root tabs use one `SecureXRootMasthead`. The header lays out the wordmark and title on
fixed physical sides, then restores the locale direction for the title itself. It uses the same
geometry in both themes and gives the title a full-width line at large font sizes.

Home uses the Quick checks illustration style for the summary and supporting links. The result
banner distinguishes completed checks with no findings, items to review and checks that could
not be assessed. The Device and Network rows each offer one action. Assessment details still
shows coverage and the saved reading remains visible if a new attempt fails.

Welcome opens Set up access through Next. The access page keeps Camera, Usage Access, internet
blocking and App Lock independent. Continue to Home saves onboarding completion even when all
choices are skipped. Returning users who already completed onboarding retain that preference.

The local review at `output/final-polish/first-run.html` shows the first-run sequence and sample
Home results. The Home and onboarding suites passed 33 tests, including RTL and LTR renders in
both themes, large text and landscape Home layouts, and continuing without enabling optional
access. Seven app-shell tests passed, including the physical-right title on all five tabs in both
languages. The debug APK built and passed signature verification. The device-test suite compiled
and Android lint reported zero errors and 15 warnings outside the changed files. Android system
prompts and real-device accessibility are separate verification.

**21 October consumer refinement:** the newer native port supersedes the old Actions-tab,
Settings-utility and inventory/navigation presentation below. See the
[consumer native port guide](phase-9-consumer-native-port.md) and amended design contract.

Phase 9 refinement · started 14 October 2026, continued 15 October · Africa/Cairo.

This guide explains the native Android implementation of the final v3 reference. It is a learning
guide and an implementation record, not a claim that usability has been measured at 8.5+/10.
Read it alongside [Phase 9](phase-9.md), [the design contract](../../new%20designs/DESIGN-RULES.md)
and [ADR-0011](../adr/0011-security-navigation-and-action-center.md).

## 1. What this phase changes

The old interface made people find a feature, read many paragraphs, and interpret raw records before
choosing an action. The new interface separates three questions: what was observed, what it means
within the available coverage, and what the user can do next. It uses the same visual system on
main pages, tools, findings, permission details and Settings.

| Before | Implemented direction | Why it helps |
|---|---|---|
| Tall dark header, tiny text brand and repeated introductory copy | Compact paper-surface header, approved wordmark physically left, localized Back/title cluster | More room for the task and a consistent place to recognize the page |
| Thin selected-tab stroke | One gold 64 × 32dp pill with a 24dp icon | Clear selection with stable bounds across pages/themes |
| Root tabs still visible inside a tool | Root navigation on roots; focused tools and details retain Back | Fewer competing choices while reading or entering content |
| Settings in a separate toolbar | Labeled neutral Settings utility above regular navigation | Discoverable without adding a sixth destination |
| Labels constrained at large font sizes | Adaptive, scrollable destination selector; stacked metrics/quick actions | Keeps readable labels rather than shrinking text |
| A long app inventory with every detail in each row | Review subset, counts, search, optional All view, lazy rows and nested access guidance | Reduces the first list while preserving visibility and scope limitations |
| Full message/URL and technical details competing with conclusions | Canonical host, verdict, coverage and guidance first; expandable secondary text | Less reading before reaching a useful next step |
| Plain camera rectangle | Live preview with gold corner guides, opaque instruction panel, decoded-host confirmation | A connected scan-to-review flow; scanning never opens a link |

The security policies, stored domains, detector boundaries, consent rules and health calculations
remain authoritative. This phase adds no ML model, internet permission, active network probing,
background monitoring, app inventory storage or automatic permission revocation.

## 2. How to read the code

Compose functions describe the current interface; they do not inspect the device or decide threats.
A ViewModel holds the current presentation state and calls existing use cases. A screen receives
state and callbacks. A callback such as `onAppSettings` means that the UI requests an action; the
app module decides which platform adapter to invoke.

```kotlin
val state by viewModel.state.collectAsStateWithLifecycle()
PermissionInspectorScreen(
    state = state,
    onSearch = viewModel::search,
    onFilter = viewModel::filter,
    onCluster = viewModel::focus,
    // Other callbacks are wired by the route and app graph.
)
```

This is an explanatory excerpt, not a complete call to paste. `collectAsStateWithLifecycle` observes
the state while the screen is active. `viewModel::search` is a function reference: the screen can
report an edit without knowing how state is stored. `copy` creates an updated immutable UiState.
The architecture remains `app → feature → core:ui → core:designsystem`, with domain ports for work.

## 3. Shared layout and geometry

`core:designsystem/component/Page.kt` defines two shells. `SecureXPage` keeps the masthead fixed and
scrolls its content separately. `SecureXLazyPage` uses `LazyColumn` for inventories, composing the
visible items as needed rather than drawing a full inventory inside one scrolling Column.

`Masthead.kt` lays out an LTR outer row containing the wordmark and a flexible content cluster.
Inside the cluster it restores `LocalLayoutDirection`: Back and the title follow Arabic or English
reading order. Narrow clusters and large text stack the controls/title. It uses real status-bar
insets; no illustration time, battery icon or screenshot bezel is copied into the app.
`MainActivity.kt` also switches status-bar icon appearance with the theme so white system icons
do not disappear on the new light header. Actual system-inset and bar appearance needs device checks.

`Wordmark.kt` displays untinted approved artwork. The X is always `#FFC629`. The word is dark on a
light surface and white on a dark surface. Theme selection changes the foreground asset, not the
dimensions, letterforms or position. Welcome and recovery now share the page family too.

| Shared token/component | Implemented purpose |
|---|---|
| `Dimens.kt` | 20dp page margin; 17dp card/hero and 11dp control corners |
| `Type.kt` | 20sp page heading, 17sp section, 15sp body/row, 13sp supporting copy, 12sp navigation label |
| `SecureXCard` | Paper surface, one border, 16dp content padding, 12dp stack gap |
| `SecureXMetrics` | Labeled values, semantic tones; horizontal normally, vertical at constrained widths/large fonts |
| `secureXNumber` | Formats count values with the current resource locale |
| `SecureXQuickActions` | Three direct content actions, with a vertical fallback |
| `SecureXDisclosure` | Labeled button with expanded/collapsed state and optional detail content |
| `SecureXPrimaryButton` | Centered readable label, at least 52dp high, shared control radius |
| `SecureXTextField` | Native label/error semantics; explicit LTR text direction available for URLs |

Pixels in exported reference PNGs are not dp. Compose controls can grow when text wraps. There is
one layout per component; light/dark swaps palette values only. Text on tinted surfaces uses the
matching `…Text` accent. The existing contrast regression checks cover the palette pairs used.

## 4. Navigation, Settings and Back

`app/ui/SecureXApp.kt` owns shell navigation. A root is identified by the actual typed destination,
not by a substring of a route. Regular roots show five labeled destinations and the Settings utility.
At width below 360dp or font scale above 1.3, a labeled Navigation entry opens a scrollable native
selector containing all destinations and Settings. It uses the shared pill, selection semantics and
localized labels. This native modal adapts the reference menu to Android dismissal and Back behavior.

`RootNavigation.kt` supplies `SecureXNavigationIndicator`, `SecureXDestinationRow` and
`SecureXUtilityRow`. `BottomBar.kt` reuses the same indicator. The selected pill is always 64 × 32dp,
radius 16dp; icon 24dp. Selection is also a semantic state, not just a color change.

Focused URL/QR/SMS, permission details, health findings and Settings routes hide root navigation.
The host preserves the owning destination and the existing share-event-ID behavior: Back does not
reopen consumed content, repeated shares do not stack duplicate tools, and raw text never enters
navigation arguments. Closing a permission cluster returns to its app; closing the app returns to
the review list. Those transient identities remain in the destination ViewModel, not saved state.

The owner authorized this change after final references were approved. ADR-0011 was amended before
implementation. This is a Phase 9 presentation refinement; it does not start Phase 10 or change the
stored health-domain scheme. Wide windows currently retain labeled navigation; a device-validated
rail remains a future adaptation rather than an automatic new navigation dependency.

## 5. Home, Device and Content

Home retains explicit health refresh and real loading/error state. It now groups coverage and the
refresh path, then shows the three quick content tools and clear category/guidance entries. The
large garnet URL promotion is replaced by the same compact action family used elsewhere.

Device remains a tools category: opening it does not inspect packages or refresh health. Content
presents the URL, QR and message tools as equally clear choices rather than promoting one feature
and hiding the others below. The app graph still owns cross-feature callbacks; features do not
depend on each other.

The Home body itself no longer duplicates a Settings shortcut; the shared root utility owns it.
Counts, timestamps and observations come from actual state, never the synthetic values in images.
The Home lead uses the brief mode of the shared health component, keeps local-save scope before
refresh, and places detailed health navigation after quick tools. Full coverage limits and versions
expand on the health pages; unknown/access/scope limits and observation time remain visible.

## 6. App review and individual permissions

`PermissionInspectorViewModel.kt` adds transient query, review-only filter, selected package and
focused permission cluster. `reviewApps()` is a presentation projection: observed granted clusters,
reported enabled special access, or declared special capability can make an app worth reviewing.
It does not decide that the app is malicious or that a permission is unnecessary. The All filter
keeps the complete visible scope available. Search matches package name or OS display label.

`PermissionInspectorScreen.kt` presents aggregate metrics and a lazy list keyed by stable package
identity. Empty, partial, busy, failed and no-match states remain visible. A failed inspection retains
the older report and labels it as older; it does not turn it into a fresh result. Repeated refresh
taps remain guarded. If a successful refresh no longer sees the selected package/cluster, stale
detail navigation clears instead of claiming the missing observation was a disabled permission.

`InspectorAppRow.kt` now shows a compact grant/special-access summary. Installer metadata, first
install timestamp, newly-visible explanation and exact special-access distinctions are in the
expandable app detail. Positive enabled observations remain different from declarations. Absence
is still unassessed, and an installer name is still not a trust verdict.

`InspectorPermissionDetail.kt` explains a possible use for each of the eight clusters: Camera,
Microphone, Location, Contacts, Calendar, Messages, Phone and Media. It shows short guided steps:
open Permissions, choose the cluster, choose an available access option. It warns that changing
access may affect features and provides a Settings action plus explicit recheck.

`InspectedApp.displayName` is optional transient metadata. `AndroidAppInspector` reads the bounded
OS label alongside existing metadata on its existing IO dispatcher, with package-name fallback.
The label never enters health storage, navigation arguments or logs. The 200-package cap, partial
launcher visibility and existing cancellation/privacy boundaries remain in force.

App inspection/recheck updates the transient report only. The global health snapshot retains its
last saved aggregates until an explicit health refresh; app review does not resolve recorded health
findings or create timeline changes. This prevents a presentation flow from becoming a second store.

### Why the button opens app Settings

The portable public action targets the selected package using
`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`. The UI gives the remaining Permissions steps rather
than promising a universal direct permission-panel intent. See the
[Android Settings API](https://developer.android.com/reference/android/provider/Settings#ACTION_APPLICATION_DETAILS_SETTINGS).
OEM behavior still needs device testing. No privileged intent, accessibility automation, device-admin
permission or hidden API is added to revoke another app access. Returning from Settings never proves
that a grant changed; the user chooses recheck.

## 7. URL, QR and SMS

`UrlDestinationView.kt` makes the canonical destination host prominent and LTR. Full submitted and
analytical URLs are available through an associated disclosure. This preserves full evidence without
putting long query strings ahead of the destination. `RiskVerdictView.kt` keeps the conclusion,
coverage and safe next-step guidance visible; reasons start collapsed, with technical versions
secondary. Critical guidance is never placed inside a disclosure.

The URL result offers separate Edit and Check another actions. Edit preserves the current text;
another check clears it. Inputs have Clear/Paste and explicit LTR text direction. Busy URL/SMS checks
can return to the input using existing cancellation behavior without persisting or losing the text.
Those controls do not cancel or reinterpret completed security results.

QR uses the existing CameraX preview/decoder and frame-buffer guards. The change draws gold corner
guides over the live preview and puts instructions on an opaque panel. `UrlScannerUiState.Decoded`
contains the parsed canonical host after a valid QR read, but no verdict. The user must press Analyze.
Unsupported QR content remains an explicit error; it does not open commands, websites or Settings.
Camera permission, denial, retry, lifecycle recheck and camera release retain the existing pipeline.

SMS initially presents its verdict rather than the full submitted message. The message can expand.
Extracted-link results reuse the host and verdict components, with per-link reasons expandable.
Omitted links, failed checks and detector/coverage limits stay explicit. This phase does not read
the SMS inbox, normalize away URL punctuation or evaluate/train a model.

## 8. Health, Network and Actions

`HealthSummaryCard.kt` replaces the old sentence containing many numbers with assessed coverage and
three labeled metrics: without a finding, review, unassessed. It retains observation time, coverage
limits and current/recorded policy distinctions. A missing summary remains Not assessed; no overall
score or grade is invented. Full observations are expandable; retained findings remain visible.

`NetworkFacts.kt` presents existing typed OS observations as responsive fact cards. Values reuse
`checkStatus`, so unknown/unsupported/error facts keep their original meaning. Historical findings
and their detail actions remain visible outside the observations disclosure. Network is still a
passive default-network snapshot: no traffic scan, router identification or VPN protection promise.

`ActionCenterScreen.kt` retains its projection of existing findings and filters. It adds a direct
Settings button for each finding, wired in `SecureXNavHost.kt` using the existing typed `HealthAction`.
An unavailable Settings activity yields a visible recoverable message. Details remain separately
reachable. Severity, observation time, reconfirmed/previous state and historical network limits
are preserved. Opening Settings does not resolve a finding or create another truth store.

## 9. Settings, consent, history and guidance

Settings, Language, Appearance, Data Controls, Privacy, History, About and Capabilities inherit the
same fixed-header shell. Existing selection roles, save/busy/retry behavior, AppCompat locale adapter,
consent switch row and separate deletion confirmations remain intact. Privacy date moves into the
body rather than disappearing with the old decorative eyebrow. About uses a neutral card.

The design distinguishes active controls from illustrations. The consent switch remains one labeled
toggle row, not an unlabeled small glyph. Deleting health data remains serialized with health writes
and does not change link-history consent. History and timeline retain their real local storage limits;
no new raw-content persistence, fake timeline entries or dismiss/auto-scan behavior was introduced.

Awareness uses the same note/card family and remains offline. The guide and production copy describe
today’s available capabilities. Native ripple/press feedback and the existing navigation fades provide
feedback without artificial scanning percentages or fabricated delays.

## 10. File map and responsibility

| Area | Main files | Responsibility |
|---|---|---|
| Design system | `Page.kt`, `ReviewComponents.kt`, `QuickActions.kt`, `RootNavigation.kt` | Shared layout, metrics, disclosures, actions and navigation geometry |
| Existing shared widgets | `Masthead.kt`, `BottomBar.kt`, `Cards.kt`, `Buttons.kt`, `TextField.kt` | Brand/localization, surfaces, readable controls and URL text direction |
| Tokens | `Dimens.kt`, `Type.kt` | Common sizing and typography; themes share geometry |
| App shell | `SecureXApp.kt`, `SecureXNavHost.kt`, `MainActivity.kt`, `StartupErrorScreen.kt` | Typed route ownership, adaptive navigation, system bars, platform action wiring and recovery |
| Entry pages | `HomeScreen.kt`, `DeviceScreen.kt`, `AnalyzeScreen.kt`, `WelcomeScreen.kt`, `SetupScreen.kt` | Concise entry points and one shared page family |
| App inspection | `PermissionInspectorViewModel.kt`, `PermissionInspectorScreen.kt`, `InspectorAppRow.kt`, `InspectorPermissionDetail.kt` | Transient list/filter/selection and guided access review |
| Platform metadata | `AppInspection.kt`, `AndroidAppInspector.kt` | Optional transient display label; bounded existing inspection |
| Content | `UrlScannerScreen.kt`, `UrlScannerUiState.kt`, `UrlScannerViewModel.kt`, `QrScannerScreen.kt`, `SmsScannerScreen.kt` | Confirmation, editing/cancel paths and live camera chrome |
| Shared result UI | `RiskVerdictView.kt`, `UrlDestinationView.kt`, `HealthSummaryCard.kt`, `NetworkFacts.kt`, `HealthScaffold.kt` | Prominent answers/coverage and expandable evidence |
| Settings/finding UI | `SettingsScaffold.kt`, `InfoScreens.kt`, `PrivacyScreen.kt`, `ActionCenterScreen.kt`, `WifiAnalyzerScreen.kt` | Consistent nested shells and direct safe actions |
| Localization | Arabic `values/`, English `values-en/`, `redesign_strings.xml` | New UI labels and explanations; no hard-coded product text |

Long feature files remain review prompts. Presentation helpers are separated by responsibility:
permission-cluster teaching, lazy inventory, navigation indicator and passive fact rendering. Existing
navigation route APIs and module dependencies are retained to avoid an unrelated architectural rewrite.

## 11. Verification and evidence limits

The original reference evidence covers 50 synthetic states and browser geometry. It does not become
Android evidence merely because the code uses similar components. New/updated Android tests cover
focused navigation, repeated-share ownership, coded restoration, adaptive menus, physical-left brand,
indicator geometry in both themes/directions, permission filtering/details, cancellation/failure and
decoded-host confirmation. Existing domain/storage/privacy/contrast regression gates are also run.
The URL/QR module now opts into Android-resource unit tests and the same pinned Robolectric/Compose
test dependencies already used by other features. These are test-only; production dependencies and
the module-edge guard remain intact. QR denial and Settings-failure UI can therefore be tested locally.

Final executed results are recorded below. Intermediate attempts revealed old-shell
test assumptions, integration/test-API issues and a native-memory failure. Failed or interrupted runs
are not counted as success. The existing low-memory init script and temporary smaller Gradle heap
are used; no system memory settings are changed.

Reviewing individual module reports found a `PluralsCandidate` warning for the English phrase
“%1$d of %2$d assessed.” The word “assessed” is invariant and no count-dependent noun is present.
The English resource has a narrowly scoped `tools:ignore` with that explanation; displayed copy
and security behavior are unchanged. A follow-up rebuild/lint run checks this final metadata fix.

The host validation uses the configured Android Studio JBR and Gradle cache. These commands use
offline mode, one worker, no parallelism, no configuration cache, a temporary 768 MB Gradle heap
and in-process Kotlin compilation. Adjust installation paths for a different workstation.

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
$uiBuildArgs = @(
  '--offline', '--no-daemon', '--no-configuration-cache', '--max-workers=1', '--no-parallel',
  '-Dorg.gradle.jvmargs=-Xmx768m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8',
  '-Pkotlin.compiler.execution.strategy=in-process'
)
.\gradlew.bat ktlintCheck assembleDebug testDebugUnitTest :core:domain:test :core:model:test :core:testing:test lintDebug -I tools/low-memory-tests.init.gradle.kts @uiBuildArgs
.\gradlew.bat ktlintCheck assembleRelease @uiBuildArgs
python tools/release_privacy_check.py
python tools/test_release_privacy_check.py
python -X utf8 tools/build_ui_redesign_guide.py
```

### Executed results — 15 October 2026

| Gate | Recorded result | Evidence |
|---|---|---|
| Style, debug APK, unit tests and debug lint | Successful, 4m 39s; 182 unit tests, zero failures/errors/skips | `output/ui-redesign-final-validation.log` |
| Release APK and R8 shrinking | Successful, 9m 49s | `output/ui-redesign-release.log` |
| Final resource-metadata follow-up | Debug/release rebuild and affected lint successful, 11m 19s | `output/ui-redesign-lint-followup.log` |
| Individual debug lint reports | 15 reports, zero remaining issues | Module `build/reports/lint-results-debug.xml` files |
| Release privacy invariants | Passed manifest, schema allowlists, backup exclusions, logging scan and R8 mapping | `output/ui-redesign-privacy.log` |
| Privacy-check regression tests | Six passed | `output/ui-redesign-privacy-tests.log` |
| Offline HTML guide | Desktop 1440 × 1000 and narrow 390 × 844 renders reviewed; no narrow page overflow; local links/anchors valid | `output/ui-guide-*.png` and reproducible guide builder |

The [verification record](../testing/phase-9-ui-redesign-verification.json) lists unit suites, report
paths, exact final APK sizes and SHA-256 hashes. Test totals include outputs accepted as up-to-date
by the successful Gradle gate; they are not a coverage or detection metric. Unit tests precede the
final comment and lint-suppression-only edits. Both APKs and affected lint were rebuilt afterward;
displayed text and behavior did not change. The release APK is unsigned; the debug APK is the
installable test artifact. These are host-produced hashes, not evidence of installation on a phone.

No phone was attached and no emulator was configured during this implementation. Do not treat JVM
Compose tests as real-device camera, insets, TalkBack, OEM routing, process-death or novice UX evidence.
The app is not claimed to have a measured 8.5+ rating. The earlier 760 synthetic device-gallery files
are an old baseline, not screenshots of this redesign.

## 12. Owner validation checklist

| Check | What to verify on the new build |
|---|---|
| Arabic/English × light/dark | Same geometry per locale/state; gold X; correct reading order and LTR destinations |
| Narrow/landscape/large fonts | Labels grow/wrap, adaptive selector remains usable, actions/errors reachable |
| TalkBack | Meaningful control names, selected/expanded/busy/disabled state and focus after transitions |
| Real permission inspection | Partial scope, useful display labels, review/all/search, stale failure, detail Back and recheck |
| OEM Settings | Correct selected package/category, unsupported-action fallback; no automatic resolution |
| QR camera | Allow/deny/Settings return, live frame, duplicate suppression, rotate/background/exit, unsupported code |
| Repeated URL/SMS shares | Owning Content route; no duplicate stack or reopen after Back; canonical host every result |
| Locale/rotation/process death | Nonsensitive navigation continuity; transient text/inventory never appears in saved arguments |
| Consent/deletion | Save completes before navigation; retry works; health/link deletion remain distinct and serialized |
| Novice study | Find tools/settings, interpret unknown/coverage/history, choose a safe action without inferring misuse |

Use only prepared synthetic content for shared screenshots/studies. Record participant/device gaps
and comprehension outcomes under the existing study protocol. Complete this checklist before calling
the redesigned UI fully validated. Phase 10 remains outside this implementation request.

## 13. Learning exercises

1. Trace a tap on a Camera permission tile: screen callback → ViewModel focus → new UiState → detail
   composable. Identify where the selected package remains transient and where platform navigation lives.
2. Switch themes and inspect `SecureXNavigationIndicator`: which values change, and why do its bounds
   remain 64 × 32? Read the branding/indicator regression test before changing the component.
3. Find the distinction between declared overlay capability and reported enabled access. Explain why
   a missing enabled observation cannot become a disabled status or a green pass.
4. Trace QR decode → parsed canonical host → `Decoded` → explicit Analyze → domain outcome → verdict.
   Explain why the detector is not called at decode time and why the page does not open the URL.
5. Run a synthetic failed refresh. Show which previous findings remain, which controls permit retry,
   and why visiting Settings cannot clear the finding by itself.

## 14. First launch and optional access

The final 6 December revision restores the Set up access illustration, explanations and actions.
The camera button requests the Android grant. The traffic row opens Usage Access settings and
reads the grant when the user returns. The other rows open the existing Network and App Lock
setup flows. Continue to Home remains the primary action on Welcome and Set up access.

The restored design passed the debug build, 11 onboarding tests, and onboarding lint. Fresh
[Arabic and English captures](../../output/final-polish/first-run.html) cover both themes.
The permission handoffs still need verification on a handset.

### Earlier overview revision

On 6 December, Welcome gained a direct **Continue to Home** action. **Explore optional setup**
opens an overview of four features with one short purpose per row. Completing the introduction
saves one preference and removes the introduction routes from Back history. While the preference
write is pending, both Welcome actions are disabled. A failed write leaves the user on the same
page with a retry action.

The introduction contains no permission launchers. The QR scanner explains camera access and
offers manual link entry. Network Activity owns the Usage Access handoff. App internet blocking
displays its local VPN disclosure before requesting Android approval. App Lock explains
Accessibility access during setup before opening device settings. See
[ADR-0011](../adr/0011-security-navigation-and-action-center.md) and the
[first-run Android captures](../../output/final-polish/first-run.html).

The debug APK, 11 onboarding tests and onboarding lint passed. The onboarding render test
captured Arabic and English in both themes and checks heading geometry across theme changes.
The app-wide render test compilation exceeded the available Java heap. The gallery uses the
onboarding module captures and shows the earlier Home capture for context. Physical-device
permission handoffs and TalkBack remain unverified for this pass.
