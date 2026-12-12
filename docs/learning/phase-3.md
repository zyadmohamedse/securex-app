# Phase 3: URL and QR Analyzer - Learning Guide and Code Tour

> Audit update (2026-10-08): shared destination-host rendering, accessible history consent,
> and tested luminance-plane copying are described in [audit repairs](audit-repairs.md).

Written 2026-10-05. Read this beside the code, one section at a time.
This guide explains the implemented Android work, its limits, and how to trace it yourself.
The companion PDF is generated from this exact Markdown source.

## 1. What this phase adds

The URL flow now performs real offline structural checks. It accepts typed/pasted links,
an explicitly requested clipboard paste, a single link shared from another Android app,
or a QR code decoded by the camera. It does not open links or contact their destinations.

The result shows the destination host, the submitted link, its analytical form when different,
the verdict, evidence, next steps, confidence and engine/policy versions. Selected indicators
produce SUSPICIOUS; missing evidence remains UNCERTAIN. Without a model, a clean-looking URL
does not receive NO_SIGNIFICANT_RISK and rules do not claim PHISHING.

History is optional and off by default. When enabled it keeps the latest 100 host-only
summaries on the device. Settings now has actual history, an opt-in switch, and confirmed
deletion. Full URLs, QR payloads, camera images and SMS text are not stored in that database.

The URL ML model is still absent. This phase does not train, download, simulate or integrate
a model. The existing SMS demo is unchanged and belongs to a later phase.

## 2. Languages, formats and libraries

- **Kotlin (.kt):** handwritten app logic, domain rules, ViewModels, Compose screens, platform
  adapters, Room declarations, dependency injection and tests. Kotlin is the main language.
- **Kotlin DSL (.gradle.kts):** build configuration, dependencies, module registration and
  Room schema export configuration. It is Kotlin used to configure Gradle.
- **SQL:** the SELECT and DELETE queries inside UrlHistoryDao annotations. Room validates
  these at build time and generates the database implementation.
- **XML:** AndroidManifest.xml and Arabic/English strings.xml resources. XML declares app
  components, permissions and translations; it is a markup format rather than app logic.
- **TOML:** gradle/libs.versions.toml, the single catalog for dependency versions and aliases.
- **YAML:** the existing GitHub Actions workflow; its test command now includes core:security.
- **Markdown:** this learning guide, the roadmap, ADR-0005 and core:security/README.md.
- **JSON:** Room's generated schema snapshot in core/data/schemas. KSP generates it; we do
  not hand-code a JSON persistence layer.
- **Python:** tools/export_learning_pdf.py builds the companion PDF with ReportLab. Python
  is documentation tooling only; it is not shipped in the Android app or used for ML here.
- **PowerShell:** local build/test/lint and PDF rendering commands on Windows.

Compose, CameraX, Room, Hilt, coroutines, ZXing, JUnit, Robolectric and ReportLab are libraries
or tools, not separate programming languages. Java URI/IDN APIs are called from Kotlin;
we did not write new Java source files. Room/Hilt may generate Java or Kotlin during the build.
Arabic and English are the app's human interface languages, not programming languages.

## 3. How the folders fit together

Every source path below is relative to E:/Projects/SecureX. Most Kotlin package paths start
with src/main/kotlin/com/securex. Test code lives under src/test/kotlin, not src/main.

```text
app/                    Android entry point and navigation wiring
core/model/             shared data classes and enum codes
core/domain/            parsing, evidence, policy and storage ports
core/ml/                model slot; currently explicitly unavailable
core/security/          host-only redactor and logging boundary
core/data/              Room database and DataStore-backed history opt-in
core/ui/                shared verdict rendering and translations
core/testing/           reusable test doubles and dispatcher rule
feature/urlscanner/     input, QR camera, ViewModel and result presentation
feature/settings/       history and data controls
gradle/                 dependency version catalog
docs/adr/               reasoning behind decisions
docs/learning/          learning material
tools/                  PDF export helper
output/pdf/             companion PDF
```

The domain is pure Kotlin: it cannot import Android framework classes. Features call domain
ports/use cases and cannot import core:data or core:ml. The app includes those adapters so
Hilt can connect interfaces with their implementations. core:data now also depends on
core:security to enforce redaction at the storage boundary. There is no remote backend.

## 4. Complete flow: pressing Analyze

1. UrlScannerScreen reports the tap; it does not classify the URL.
2. UrlScannerRoute calls UrlScannerViewModel.analyze with the input held in memory.
3. The ViewModel cancels an older request, then launches a coroutine in viewModelScope.
4. AnalyzeUrlUseCase calls UrlParser.parse. Invalid input returns a typed error immediately
   and never reaches the detector or history.
5. UrlParser keeps the trimmed original form and constructs the analytical form separately.
6. The use case calls UrlThreatDetector.analyze with the analytical form. Hilt currently
   supplies UnavailableUrlThreatDetector, which reports that no model is integrated.
7. UrlEvidenceRules.evaluate produces typed evidence from the parsed structure.
8. RiskVerdictPolicy.toUrlVerdict combines available detector evidence with the rule evidence.
   The policy owns the user-facing verdict; it does not trust a development stub.
9. The use case returns Success containing UrlAnalysisResult.
10. The ViewModel asks UrlHistoryRepository.record to save a summary. The adapter checks
    opt-in, reparses/redacts the URL, inserts the row and trims old rows in a transaction.
11. The ViewModel emits Success. A storage failure leaves the result available and sets
    historyFailed so the screen can explain that saving failed.
12. The screen renders RiskVerdictView, which maps enum codes to Arabic or English resources.

```text
Screen -> ViewModel -> AnalyzeUrlUseCase -> UrlParser
                                      -> UrlThreatDetector (port)
                                      -> UrlEvidenceRules
                                      -> RiskVerdictPolicy
       <- UiState  <- UrlAnalysisOutcome.Success
                    -> UrlHistoryRepository (port)
                       -> RoomUrlHistoryRepository -> UrlRedactor -> Room
```

## 5. Domain file tour

### UrlParser.kt - URL structure and normalization

Path: [core/domain/src/main/kotlin/com/securex/core/domain/url/UrlParser.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlParser.kt)

- **ParsedUrl** holds original, analytical, ASCII host, Unicode host, scheme, port,
  hasUserInfo and isIpAddress. These are observations, not a security conclusion.
- **UrlParseOutcome.Valid/Invalid** makes success and the typed failure explicit.
- **UrlParser.parse(input)** bounds input to 2048 characters, rejects whitespace/control
  characters and backslashes, accepts HTTP/HTTPS, supplies HTTPS for a schemeless host,
  and parses the structure using java.net.URI.
- **IDN.toASCII** converts an internationalized hostname to a canonical ASCII form.
  **IDN.toUnicode** provides a form for the mixed-script check.
- **invalid(reason)** is a small helper for returning a typed parse failure.
- **MAX_LENGTH** is the shared input cap.

The parser lowercases scheme and hostname, removes one trailing hostname dot and validates
the port range. It accepts IPv4 and bracketed IPv6 without a DNS lookup. It preserves the
raw path, query, fragment and percent encodings because changing these can alter URL meaning.
It intentionally rejects ambiguous/unsupported forms rather than guessing a browser's behavior.

Example: HTTPS://ExAmPle.COM/a%2Fb?token=ABC becomes
https://example.com/a%2Fb?token=ABC for analysis, while the submitted form remains separate.
The token is still in memory for analysis, but never goes into history.

### UrlEvidenceRules.kt - observations, not verdicts

Path: [core/domain/src/main/kotlin/com/securex/core/domain/url/UrlEvidenceRules.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/url/UrlEvidenceRules.kt)

- **evaluate(url)** returns List<Evidence> and has no UI or storage side effects.
- Its local **record(type, source)** helper appends one evidence code with provenance.
- **hasMixedScripts(label)** uses UnicodeScript to identify Latin mixed with Cyrillic or
  Greek within one label. It does not treat legitimate Japanese script combinations as attacks.
- **shorteners** is a small bundled exact-host set. No redirects are followed.
- **brands** maps selected brand words to a limited official-domain list. Domain boundaries
  are respected, so paypal.com.attacker.com is not considered a PayPal domain.

Rules and meanings:

- IP_ADDRESS_HOST: numeric IPv4 or bracketed IPv6 destination; RULE.
- INTERNATIONALIZED_HOST: a punycode label; RULE. Internationalized does not mean malicious.
- MIXED_SCRIPT_HOST: selected mixed-script lookalike indicator; HEURISTIC.
- DEEP_SUBDOMAINS: at least five hostname labels; HEURISTIC, not a public-suffix calculation.
- USER_INFO_TRICK: @ user-info present in the authority; RULE.
- UNUSUAL_PORT: explicit port differs from the scheme's usual 80/443; RULE.
- SHORTENED_URL: exact match to a bundled shortener; HEURISTIC.
- BRAND_OUTSIDE_OFFICIAL_DOMAIN: selected brand token outside its listed domains; HEURISTIC.

Important limit: these lists are incomplete, and legitimate domains can trigger them.
This is not a full Unicode confusables implementation, a reputation database or proof of phishing.

### AnalyzeUrlUseCase.kt - orchestration

Path: [core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/url/AnalyzeUrlUseCase.kt)

- **invoke(rawInput)** parses, calls the detector, evaluates rules and applies policy.
  Kotlin's operator invoke lets callers write analyzeUrl(input).
- Detector exceptions become AnalysisFailed. CancellationException is rethrown so closing
  the screen or replacing input actually stops the request.
- **MAX_URL_LENGTH** aliases the parser cap for compatibility with existing callers/tests.

UrlAnalysisOutcome.kt remains the result contract: Success, InvalidInput(reason), AnalysisFailed.
It does not contain translated sentences.

### RiskVerdictPolicy.kt - the final decision

Path: [core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt)

- **toUrlVerdict(signal, rules)** is the new URL-specific combination policy.
- **toVerdict(signal)** constructs RiskVerdict with severity, actions and the policy version.
- **severityFor(verdict)** maps potential impact, separately from confidence.
- **actionsFor(verdict)** returns action codes for the UI to translate.
- **POLICY_VERSION** is now 1.0.

Without a real model, mixed-script labels, @ user-info and selected brand mismatches request
review. Other indicators, or no indicators, remain UNCERTAIN. Rule confidence is LOW.
The engine is LOCAL_RULES with version url-rules-1. An unavailable model or development stub
cannot turn a URL green or produce a phishing claim. When a real model is later integrated,
its clearance cannot override a review indicator. Threshold calibration/parity remains future work.

## 6. Shared vocabulary and the model slot

Directory: core/model/src/main/kotlin/com/securex/core/model/

- **Evidence.kt:** adds the eight URL evidence codes above. EvidenceSource already distinguishes
  RULE from HEURISTIC and ON_DEVICE_MODEL.
- **EngineInfo.kt:** adds LOCAL_RULES and UNAVAILABLE so absence is represented honestly.
- **UrlAnalysisResult.kt:** adds analyticalUrl and host alongside analyzedUrl and verdict.
  Complete forms are for memory-only presentation, not a persistence schema.
- **UrlHistoryEntry.kt:** new small storage-facing summary vocabulary: id, host, time, verdict,
  confidence, engine kind/version and policy version. It contains no complete URL field.
- Existing **RiskVerdict, Verdict, Confidence, Severity, RecommendedAction** retain their roles.

Path: [core/ml/src/main/kotlin/com/securex/core/ml/UnavailableUrlThreatDetector.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/UnavailableUrlThreatDetector.kt)

- **analyze(url)** returns UNCERTAIN, LOW and EngineKind.UNAVAILABLE. It does not inspect the
  input or pretend to run inference. The domain rules perform the actual current analysis.

Path: [core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt)

- **bindUrlThreatDetector** now binds this explicit unavailable adapter. This is still the
  one place to swap in the real URL adapter later. The old fake URL class stays available
  for existing development tests but is no longer the application's active URL detector.
- **bindSmsThreatDetector** stays as it was for the later SMS phase.

## 7. URL presentation file tour

Directory: feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/

### UrlScannerViewModel.kt

- **uiState** exposes Idle, Loading, Success or Error as a read-only StateFlow.
- **input** holds the typed/pasted link in memory. It is not put into SavedStateHandle.
- **scanning** controls whether the input screen or camera screen is shown.
- **analyze(input)** cancels an older job, runs the use case, asks the history port to save,
  and emits the resulting UiState. Saving errors are separated from analysis errors.
- **onInputChanged(input)** cancels stale work, bounds input and resets the old result/error.
- **startQr / stopQr** enter or leave scanning.
- **initializeMode(qr)** applies the navigation entry mode once, so rotation after accepting
  a QR does not unexpectedly reopen the camera.
- **acceptExternal(input, fromQr)** validates share/QR input, prefills a valid link, and never
  automatically analyzes it. Non-URL QR and invalid shares get distinct error codes.
- **UrlAnalysisOutcome.toUiState** translates domain outcome codes to presentation state.

### UrlScannerUiState.kt

- Success now includes historyFailed. Errors now include NON_URL_QR and INVALID_SHARE.
- These describe what to show. They do not choose a security verdict.

### UrlScannerScreen.kt

- **UrlScannerRoute** collects the ViewModel flows, consumes shared input, and handles the
  explicit clipboard button. It reads text only, never coerces clipboard intents or URIs.
- **UrlScannerScreen** is a stateless renderer receiving input, UiState and callbacks.
- **LinkDetail** shows labels and URL/host text with left-to-right text direction inside
  either an Arabic or English screen.
- **UrlScannerError.messageRes** maps each error to a translated string resource.

The input/result split makes a new link reset the old result. Full URLs are not stored in
rememberSaveable or route arguments; process death deliberately loses unsaved input.
ViewModel state normally survives rotation. No link-opening action is implemented.

### SharedUrlInput.kt and navigation/UrlScannerNavigation.kt

- **SharedUrlInput(id, text)** is an in-memory event. null text represents rejected content;
  the id distinguishes two identical shares without putting text into route arguments.
- **navigateToUrlScanner** navigates to the existing typed destination.
- **navigateToQrScanner** opens the same destination with a non-sensitive scanQr Boolean;
  navigation arguments never contain the link itself.
- **urlScannerScreen** registers the route and supplies the share/consume callbacks.

## 8. QR camera flow

Path: [feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrScannerScreen.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrScannerScreen.kt)

- **QrScannerRoute** owns Android permission interaction. It checks current camera access,
  launches RequestPermission when asked, observes ON_RESUME after returning from settings,
  and makes Back return to link input. Paste remains available if permission is denied.
- **QrScannerScreen** draws permission, camera failure/retry or preview state from parameters.
- **QrCameraPreview** attaches a PreviewView to Compose with AndroidView. CameraX Preview and
  ImageAnalysis are bound to the current lifecycle, so backgrounding stops camera operation.
- The analyzer reads the luminance plane with rowStride/pixelStride. Camera buffers need not
  be packed contiguously, so copying just buffer.remaining() would be unreliable.
- STRATEGY_KEEP_ONLY_LATEST prevents a backlog. A single worker decodes frames, and one decoded
  result is delivered on the main thread. AtomicBoolean suppresses duplicate results.
- **onDispose** clears the analyzer, unbinds the owned use cases and shuts down the worker.
  **finally** closes every ImageProxy, including frames that fail or are skipped.

Path: [feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrFrameDecoder.kt](../../feature/urlscanner/src/main/kotlin/com/securex/feature/urlscanner/qr/QrFrameDecoder.kt)

- **decode(luminance, width, height)** uses ZXing's QRCodeReader, a luminance source and
  HybridBinarizer. It returns the decoded text or null when no readable QR is found.
  A normal undecodable frame is not a camera failure.
- The decoder has no risk policy. A decoded web URL returns to the same confirmation/input
  flow; WIFI, contact, payment or arbitrary text payloads get NON_URL_QR.

CameraX and ZXing are existing engines. We did not implement QR recognition from scratch.
No image file is created. Optical focus, lighting, rotation and vendor behavior still require
real-device testing even when generated-image decoder tests pass.

## 9. Sharing and the Android entry point

Path: [app/src/main/kotlin/com/securex/SharedUrlIntake.kt](../../app/src/main/kotlin/com/securex/SharedUrlIntake.kt)

- **read(intent)** accepts ACTION_SEND, text/plain and EXTRA_TEXT only. It checks the bound
  before converting CharSequence to String, then parses a single supported web URL.
- Malformed extras and unsupported text produce a rejection event; unrelated actions are ignored.
- Prose containing several URLs is not silently searched for a guessed link. Share one link.

Path: [app/src/main/kotlin/com/securex/MainActivity.kt](../../app/src/main/kotlin/com/securex/MainActivity.kt)

- **onCreate** captures the share in memory and removes external extras from the Activity's
  current intent before later state handling.
- **onNewIntent** handles shares received by the existing top Activity.
- The Activity passes the pending event and a consume callback into SecureXApp.

Path: [app/src/main/kotlin/com/securex/ui/SecureXApp.kt](../../app/src/main/kotlin/com/securex/ui/SecureXApp.kt)

- A new **LaunchedEffect** waits until navigation exists and onboarding is finished, then
  opens the URL destination for a pending share. It avoids reopening an already active route.
- After the route accepts the event, the callback clears the pending event.

Path: [app/src/main/kotlin/com/securex/MainActivityViewModel.kt](../../app/src/main/kotlin/com/securex/MainActivityViewModel.kt)

- **sharedInput** holds the pending event in memory across Activity rotation, including
  rotation during onboarding. It is not written to saved state or storage.
- **enqueueShare / consumeShare** set or remove that event. MainActivity validates first,
  then passes it to the ViewModel; a cold process restart loses pending input by design.

Path: [app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt)

- **SecureXNavHost** passes share callbacks into the URL feature. Features still do not
  navigate into each other.
- feature/analyze/src/main/kotlin/com/securex/feature/analyze/AnalyzeScreen.kt now accepts
  **onOpenQrScanner**. Its QR row calls that callback, wired by the app to the URL camera mode.
  The Analyze hub no longer describes QR as a future feature.

Path: [app/src/main/AndroidManifest.xml](../../app/src/main/AndroidManifest.xml)

- Adds CAMERA permission and an optional camera hardware declaration. Devices without cameras
  can still install SecureX and use pasted links.
- Adds SEND/text/plain to the existing launcher activity and singleTop launch behavior.
- No second exported activity, VIEW deep link, READ_SMS or INTERNET permission is added.
- app/src/debug/AndroidManifest.xml overrides the Compose tooling PreviewActivity to be
  non-exported, preserving the single exported Activity rule in the merged debug manifest.

## 10. History and privacy file tour

Path: [core/domain/src/main/kotlin/com/securex/core/domain/history/UrlHistoryRepository.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/history/UrlHistoryRepository.kt)

- **entries / enabled** expose summary and opt-in flows.
- **setEnabled** changes future-recording consent.
- **record(result)** asks for a redacted summary, subject to opt-in.
- **clear** removes all stored summaries.
- The feature knows this interface, not Room, SQL or DataStore.

Path: [core/security/src/main/kotlin/com/securex/core/security/UrlRedactor.kt](../../core/security/src/main/kotlin/com/securex/core/security/UrlRedactor.kt)

- **hostOnly(input)** reparses input and returns only canonical ASCII host or null.
  The storage adapter calls this itself, so it does not trust a prefilled result.host.
- This removes user info, path, query, fragment and port by an allowlist approach.
  A hostname can still contain identifying information; host-only is not anonymous.
- core/security/README.md documents the no-sensitive-logging boundary. Release log stripping
  is defense in depth, not permission to log in debug builds.

Path: [core/data/src/main/kotlin/com/securex/core/data/history/UrlHistoryDatabase.kt](../../core/data/src/main/kotlin/com/securex/core/data/history/UrlHistoryDatabase.kt)

- **UrlHistoryEntity** defines only the permitted columns. id is auto-generated.
- **UrlHistoryDao.observe** returns the latest 100 rows, newest id first, as a Flow.
- **insert** stores one row; **trim** removes rows outside the latest 100; **clear** deletes all.
- **UrlHistoryDatabase.historyDao** supplies the generated DAO. Database version starts at 1.
  Future schema changes require migrations; no destructive migration fallback is enabled.

Path: [core/data/src/main/kotlin/com/securex/core/data/history/RoomUrlHistoryRepository.kt](../../core/data/src/main/kotlin/com/securex/core/data/history/RoomUrlHistoryRepository.kt)

- **enabled** reads url_history_enabled from the existing private Preferences DataStore,
  defaulting to false.
- **entries** maps Room string values back into domain enum codes.
- **setEnabled** writes opt-in under a Mutex.
- **record** takes the same Mutex, checks current opt-in, calls UrlRedactor, and inserts/trims
  within a Room transaction. The UI thread is not blocked by database work.
- **clear** uses the same Mutex so it does not race an in-progress record operation.
- **HISTORY_ENABLED** is the one preference key for this feature.

A Mutex serializes these operations inside this repository instance. A transaction makes
insert+trim atomic in SQLite. They solve different problems. @Singleton means the application
uses one shared repository instance, preserving that serialization.

Path: [core/data/src/main/kotlin/com/securex/core/data/di/DataModule.kt](../../core/data/src/main/kotlin/com/securex/core/data/di/DataModule.kt)

- **bindUrlHistoryRepository** connects the domain port to RoomUrlHistoryRepository.
- **provideUrlHistoryDatabase** creates one private url_history.db instance.
- Existing preferences/language bindings and singleton DataStore remain in use.

Path: [core/data/schemas/com.securex.core.data.history.UrlHistoryDatabase/1.json](../../core/data/schemas/com.securex.core.data.history.UrlHistoryDatabase/1.json)

KSP exports the initial schema for review and future migration tests. The schema has no
raw URL, query, path, credentials or message-content column. Backup remains disabled.

## 11. History and Data Controls screens

Directory: feature/settings/src/main/kotlin/com/securex/feature/settings/

### HistoryViewModel.kt

- **HistoryUiState** includes entries, enabled, loading, busy, failed and confirmClear.
- **retry** combines repository flows and handles read failures visibly.
- **setEnabled** delegates consent changes through the repository port.
- **requestClear / cancelClear / confirmClear** enforce explicit deletion confirmation.
  confirmClear does nothing unless confirmation was requested.
- **mutate** serializes UI operations, exposes busy state, and translates storage failures
  into state without logging sensitive exception text.

### HistoryScreens.kt

- **HistoryRoute / DataControlsRoute** collect state and wire ViewModel callbacks.
- **HistoryScreen** shows the host, verdict, local timestamp and engine/policy versions.
- **DataControlsScreen** presents the opt-in switch, stored-data explanation and clear action.
- **HistoryStatus** draws loading/error/retry feedback.
- **ClearHistoryDialog** asks for confirmation and explains that preferences remain.
- **Verdict.historyLabel** maps history verdicts to localized strings.

Turning history off stops future recording but does not erase old entries. Clearing removes
stored summaries but leaves the opt-in choice, theme, language and onboarding intact.
The old placeholder History/DataControls functions were removed from InfoScreens.kt.
navigation/SettingsNavigation.kt now registers the actual routes.

## 12. Shared UI, resources and build wiring

Path: [core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt)

- **EvidenceType.titleRes / bodyRes** now translate every URL evidence code.
- Existing verdict tone/icon/title/body, confidence and action mappings stay shared.

Path: [core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt)

- **RiskVerdictView** renders the conclusion, reasons and next steps. It adds the local-rules
  coverage notice, an honest empty-evidence explanation and engine/policy labels.
- **VerdictHeadline** now gives its text column flexible width so it fits beside the icon.

Resource files changed in core/ui, feature/urlscanner and feature/settings:

- src/main/res/values/strings.xml contains Arabic default text.
- src/main/res/values-en/strings.xml contains matching English text.
- New input, camera, error, evidence, model-limit, history and confirmation labels are resources.
- Settings copy now describes actual rule checks and optional history rather than future placeholders.
- Status colors and icons use the existing SecureX design system.

Build files:

- **settings.gradle.kts:** registers core:security.
- **core/security/build.gradle.kts:** uses the existing JVM convention plugin.
- **gradle/libs.versions.toml:** adds versioned CameraX, ZXing, Room and local Android test libraries.
- **feature/urlscanner/build.gradle.kts:** includes CameraX/ZXing and Android permission interaction.
- **core/data/build.gradle.kts:** adds Room, KSP compiler, core:security and schema export; local
  Android resources are available to the database tests.
- **app/build.gradle.kts:** enables resource-aware Robolectric share-boundary tests.
- **.github/workflows/android.yml:** includes core:security tests in CI.
- **docs/adr/0005-url-qr-and-history.md:** records choices, alternatives and known limitations.

Path: [tools/export_learning_pdf.py](../../tools/export_learning_pdf.py)

- **inline(text, source_dir)** formats emphasis/code and resolves source-file links.
- **export(source, destination)** reads this Markdown, creates headings/paragraphs/code blocks,
  and builds the PDF with ReportLab. Code blocks stay together across page breaks.
- Its nested **flush** groups Markdown lines into paragraphs, and **page_decoration** draws
  the footer and page number. The command-line entry point accepts source and output paths.
- **tools/low-memory-tests.init.gradle.kts** configures Gradle Test tasks for this machine;
  see Section 14 for its exact purpose and invocation.

## 13. Tests: where each guarantee is checked

- core/domain/src/test/kotlin/com/securex/core/domain/url/UrlParserAndRulesTest.kt:
  normalization preserves encodings; malformed input fails; IP/user-info/port/shortener/deep-host
  evidence works; legitimate IDNs differ from mixed scripts; brand boundaries matter.
- core/domain/src/test/kotlin/com/securex/core/domain/policy/UrlRiskPolicyTest.kt:
  missing models/stubs cannot manufacture clearance or phishing; weak indicators abstain;
  model clearance cannot erase a review indicator.
- Existing AnalyzeUrlUseCaseTest and RiskVerdictPolicyTest retain their integration/basic checks.
- core/security/src/test/kotlin/com/securex/core/security/UrlRedactorTest.kt:
  credentials, private paths, tokens and fragments never enter the host-only representation.
- feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/UrlScannerViewModelTest.kt:
  state transitions, invalid input, detector failure, history failure, cancellation and
  confirmation before QR/share analysis.
- feature/urlscanner/src/test/kotlin/com/securex/feature/urlscanner/QrFrameDecoderTest.kt:
  ZXing decodes generated real QR images for a URL and a Wi-Fi payload; blank frames return null.
- feature/settings/src/test/kotlin/com/securex/feature/settings/HistoryViewModelTest.kt:
  opt-in starts off, clear requires confirmation and storage errors are recoverable.
- core/data/src/test/kotlin/com/securex/core/data/history/RoomUrlHistoryRepositoryTest.kt:
  runs an actual in-memory Room database with a temporary DataStore under Robolectric;
  checks opt-in, redaction, the 100-row cap, ordering, disabling and deletion.
- app/src/test/kotlin/com/securex/SharedUrlIntakeTest.kt:
  Android SEND intake accepts only bounded supported links and rejects HTML, multiple links,
  unsupported schemes and oversized payloads.
- core/testing/src/main/kotlin/com/securex/core/testing/FakeUrlAnalysis.kt:
  FakeUrlThreatDetector/FakeUrlHistoryRepository are reusable test doubles. Their functions
  record calls or deliberately fail. They are included through testImplementation only.

ViewModel tests use MainDispatcherRule and create the ViewModel after the rule starts.
Robolectric runs Android framework behavior on the JVM; it is not a physical-camera test.

## 14. Verification and running the project

The debug assembly passed using the existing Android Studio JDK and Gradle cache. Initial
default-memory attempts exhausted Windows native/pagefile memory. Lowering the heap and
active CPU count allowed the build to finish; no machine settings were changed.
An idle Kotlin compiler daemon was also stopped, and limiting the JIT code cache made the
final build fit the available Windows commit space.

All 36 unit tests passed with zero failures/errors, including actual Room persistence and
Android share intake under Robolectric. Android lint passed with zero errors and three
dependency-version warnings: the three CameraX artifacts are pinned at 1.5.2 while 1.6.2 is
available. New feature Kotlin files have no lint findings. A camera-library upgrade would
need its own device validation; these notifications are not suppressed.
No adb device was connected during this implementation. On-device visual, optical-camera,
permission/settings and share-lifecycle checks remain a manual validation requirement.

Normal commands, in PowerShell from E:/Projects/SecureX:

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
./gradlew.bat assembleDebug
./gradlew.bat testDebugUnitTest :core:domain:test :core:model:test :core:testing:test :core:security:test
./gradlew.bat lintDebug
```

On a memory-constrained session, append these flags to each Gradle command:

```text
--no-daemon --max-workers=1
'-Dorg.gradle.jvmargs=-Xmx768m -XX:MaxMetaspaceSize=768m -XX:ActiveProcessorCount=2 -XX:ReservedCodeCacheSize=128m -XX:TieredStopAtLevel=1'
'-Pkotlin.compiler.execution.strategy=in-process'
```

Keep the quoted -P argument intact in PowerShell. Do not run multiple Gradle builds at once
on this machine. Android Studio can install the debug app onto your connected phone.

If Windows also cannot start the test worker, separate compilation from execution and add
`-I tools/low-memory-tests.init.gradle.kts` to the test command. That helper configures each
Test task with a 32 MB initial heap, 256 MB maximum heap, two active CPUs and Serial GC.
It changes local test-process settings, not application behavior or CI.

The final successful local compilation uses a 768 MB heap, 768 MB metaspace, two active CPUs,
a 128 MB JIT code cache and TieredStopAtLevel=1.
Metaspace holds loaded compiler classes and is separate from the heap. A smaller heap alone
does not fix a metaspace error. For final test execution, the Gradle process can use a smaller
heap because the test classes have already compiled.

## 15. Your device test checklist

1. In Arabic/light mode, analyze example.com. Expect UNCERTAIN and the local-rule coverage notice.
2. Analyze https://google.com@example.com. The destination is example.com, not google.com;
   expect the @ evidence and a review result.
3. Analyze https://paypal.com.attacker.com. Expect the brand mismatch explanation.
4. Analyze https://bit.ly/demo. Expect a shortener indicator and no resolved destination claim.
5. Try a malformed link and javascript: input. Expect a translated validation error.
6. Tap clipboard paste. Verify content is read only then and analysis still requires a tap.
7. Share a single link from a browser into SecureX, both from a cold start and while already
   running. Complete onboarding first if needed. Verify the link is prefilled, not opened.
8. Open QR scanning, deny permission and return to paste. Try permanently denied permission,
   the settings recovery action, grant access, and resume the app.
9. Scan a web QR and a Wi-Fi/text QR. Verify the former is prefilled and the latter is
   explained as unsupported. Rotate/background/return while scanning and try poor lighting.
10. Leave history off and analyze a token-bearing URL. Verify no entry appears. Enable history,
    repeat, and confirm only the host appears. Turn history off and verify no new entry is added.
11. Cancel Clear History once, then confirm it. Existing records disappear; appearance/language
    stay intact. Restart to check that history opt-in persists.
12. Repeat key screens in English, Arabic, dark mode, large font and a narrow display.
    Check URLs, long hosts, translated error text and the confirmation dialog for wrapping/RTL.

Use prepared example inputs, not personal tokens, messages or private services when demonstrating.

## 16. Study plan and Kotlin reading kit

Session 1: read Sections 2-5 and open UrlParser. Trace one valid and one invalid URL.
Understand val, data class, sealed interface, nullable types, when, early return and try/catch.

Session 2: read Sections 6-9 with ViewModel, route, camera and Activity open.
Understand StateFlow, collectAsStateWithLifecycle, callbacks, suspend, launch, Job.cancel,
LaunchedEffect, DisposableEffect, rememberUpdatedState and viewModelScope.

Session 3: read Sections 10-13 and follow a history write. Understand interfaces, @Inject,
@Binds/@Provides, @Singleton, Flow.map/combine, Mutex.withLock, Room annotations and transactions.

Session 4: run the device checklist, then do the teach-back below. Also revisit the deferred
Phase 1/2 exercises in their existing guides. Those earlier tasks are not marked completed here.

Useful concrete examples:

```kotlin
// A port describes a need without choosing the storage technology.
interface UrlHistoryRepository {
    suspend fun record(result: UrlAnalysisResult)
}

// Kotlin's invoke operator makes a use-case instance callable.
val outcome = analyzeUrl(input)

// UI observes state; state changes cause the relevant UI to recompose.
val state by viewModel.uiState.collectAsStateWithLifecycle()
```

The abbreviated interface above is a teaching extract; the real file also has flows and
consent/deletion functions. Do not replace the implementation with this shortened example.

## 17. Exercises and defense questions

Exercises:

1. Explain why https://trusted.example@other.example goes to other.example. Locate the parser
   field, evidence code, policy branch and translated explanation that demonstrate this.
2. Add one prepared shortener case to a test. Explain why a suffix-only host comparison would
   incorrectly match attacker domains.
3. Follow a token-bearing link into history and point to the exact line that removes its path
   and query. Explain why redacting in the screen alone would not enforce the storage boundary.
4. Change one evidence explanation in both language files. Build and inspect both languages.
5. Explain a history-storage failure: why can the analysis succeed while saving fails?
6. Compare a test fake with UnavailableUrlThreatDetector. Which one controls test behavior,
   and which one represents the application's current missing-model state?

Defense questions with answers:

- **Is the app using AI yet?** No URL model is integrated. Current URL evidence comes from
  explicit local rules, with their coverage and uncertainty displayed.
- **Why not wait for the model?** Input handling, domain rules, result presentation and storage
  are required independently. The detector port lets the adapter be integrated later.
- **What does UNCERTAIN mean?** The available evidence cannot support a reliable conclusion.
  It is not a pass and not an analysis failure.
- **Why is confidence separate from severity?** Severity describes potential harm; confidence
  describes how strongly evidence supports a conclusion. A worrying indicator can have low confidence.
- **How is offline behavior enforced?** The merged app manifest has no INTERNET permission;
  checks do not perform DNS, HTTP requests, reputation lookups or redirect resolution.
- **Why is a QR decoder allowed?** ZXing decodes a visual encoding locally; it is not an ML
  threat model. Risk analysis still goes through the same domain use case.
- **What does Clear History delete?** All stored URL summaries, not theme/language/onboarding
  or the history opt-in preference. Disabling history is a separate operation.
- **What will change when the real model arrives?** A core:ml adapter and its Hilt binding,
  parity tests, benchmarks and validated policy integration. No tensors or model filenames
  should become feature/domain API fields.

Teach-back: trace typing, sharing and QR into the same URL analysis flow, then trace a successful
result into optional history. Name the file and function at every boundary, and identify what
remains unassessed. Explain it without reading the diagram first.

## 18. Remaining work and references

Real URL model integration needs the roadmap's complete handoff package, preprocessing parity,
calibrated thresholds and device benchmarks. Detection quality is not validated by UI or rule tests.
SMS, Health, Wi-Fi and Permission Inspector remain their own later phases; this phase does not
start them. Physical device/RTL/accessibility validation is still required before closing Phase 3.

- [Roadmap](../ROADMAP.md)
- [ADR-0003: ML boundary](../adr/0003-ml-integration-boundary.md)
- [ADR-0005: URL, QR and history](../adr/0005-url-qr-and-history.md)
- [CameraX image analysis](https://developer.android.com/media/camera/camerax/analyze)
- [CameraX release notes](https://developer.android.com/jetpack/androidx/releases/camera)
- [ZXing releases](https://github.com/zxing/zxing/releases)
- [Room storage](https://developer.android.com/training/data-storage/room)
- [Android share intake](https://developer.android.com/develop/ui/compose/sharing/receive)
- [Robolectric local Android tests](https://robolectric.org/getting-started/)
