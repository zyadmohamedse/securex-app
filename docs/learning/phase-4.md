# Phase 4: SMS Analyzer - Learning Guide and Code Tour

> Audit update (2026-10-08): URL candidates preserve their queries/fragments and punctuation;
> results show actual destination hosts with expandable evidence. See [audit repairs](audit-repairs.md).

Written 2026-10-05. Read this beside the source. The matching PDF is exported from this Markdown.
This explains the implementation, not a claim that a trained SMS classifier exists.

## 1. What Phase 4 adds

The SMS placeholder is now a working input and result flow. You can type a message, explicitly
paste clipboard text, or share plain text from another app. Sharing prefills the screen; it
does not immediately analyze. SecureX never reads the SMS inbox.

Limited Arabic and English phrase rules produce explainable evidence codes for urgency,
verification-code requests, sensitive-data requests, payment pressure and claimed organization
identity. Extracted links reuse the URL use case from Phase 3. A suspicious link adds a separate
message-level reason, and the result shows each link assessment independently.

The real SMS and URL models are still absent. Production uses explicit unavailable adapters,
not fake predictions. Local evidence can request review with SUSPICIOUS and LOW confidence;
otherwise the result is UNCERTAIN. Rules alone never claim PHISHING or NO_SIGNIFICANT_RISK.

No message, full link, result, sender detail or extracted-link history is persisted by this flow.
Clear removes the current input/result references from the ViewModel. It is not secure erasure
of all RAM, does not clear the system clipboard, and does not control the source app.

Phase 5 is not started. Model integration and real-device validation remain separate work.

## 2. Languages, formats and tools

- **Kotlin (.kt):** the domain use case, normalization, rules, link extraction, data classes,
  ViewModel, Compose UI, share intake, Hilt bindings and automated tests.
- **XML (.xml):** Arabic default strings and English translations. These are resource data,
  not a second programming language. No manifest permission was added in Phase 4.
- **Markdown (.md):** this learning guide, the roadmap update and ADR-0006.
- **Python (.py):** the existing ReportLab PDF exporter was generalized to detect the phase
  number from the source filename. Python is documentation tooling, not Android runtime code.
- **PowerShell:** commands to build, test, lint, inspect outputs and generate the PDF.
- **Kotlin DSL (.gradle.kts):** existing convention plugins supply dependencies and test setup.
  No new module, dependency or version was required for this phase.

Jetpack Compose renders the screen. AndroidX ViewModel and StateFlow hold state. Coroutines
perform cancellable work. Hilt supplies dependencies. Navigation Compose provides the typed
SMS route. Java Normalizer performs NFC normalization; Kotlin Regex implements limited phrase
and link-candidate matching. JUnit, coroutine test utilities and Robolectric verify behavior.

These are different roles: Compose is a UI library, Hilt is a dependency-injection library,
and Kotlin is the language used to call them. There is no SMS ML runtime or model file added.

## 3. Architecture and folder map

```text
app/                    Android share boundary, app state and navigation wiring
feature/smsscanner/     SMS presentation: route, screen, ViewModel, strings and tests
core/model/            Evidence codes, SMS result and link-check vocabulary
core/domain/sms/       Validation, normalization, rules, extraction and orchestration
core/domain/policy/    User-facing decision policy
core/domain/url/       Existing shared URL analysis, unchanged by the SMS flow
core/ml/               Explicit unavailable SMS adapter and detector binding
core/testing/          Test-only configurable SMS detector fixture
core/ui/verdict/       Shared code-to-resource presentation and result component
docs/adr/              Recorded Phase 4 assumptions and limits
docs/learning/         This guide
tools/                 PDF exporter and existing low-memory test configuration
output/pdf/            Matching printable guide
```

The SMS feature depends on domain/model and shared UI. It does not depend on the URL feature,
core:data or core:ml. Sharing is routed by app, not by one feature opening another feature.
The domain depends on the URL use case, not a URL screen or Android Intent.

This separation is why SMS can reuse URL checks without triggering the URL ViewModel's
optional history recording. AnalyzeUrlUseCase itself has no persistence dependency.

## 4. End-to-end flow to memorize

1. Typing calls SmsScannerViewModel.onInputChanged. Paste reads plain clipboard text only
   after a user action. Sharing first enters the exported launcher Activity.
2. SharedAnalysisIntake validates the share envelope and bounds its text. A standalone valid
   web URL is routed to URL analysis; other bounded plain text is routed to SMS analysis.
3. App navigation passes an in-memory SharedSmsInput to SmsScannerRoute. The route consumes
   the event and prefills the ViewModel. Text is never placed in route arguments.
4. Analyze calls SmsScannerViewModel.analyze. The state becomes Loading.
5. AnalyzeSmsUseCase validates size, blank input and unsupported control characters.
6. SmsTextNormalizer creates a trimmed NFC copy for the detector. The production detector
   explicitly reports UNAVAILABLE. A failure is retained as partial-coverage information.
7. SmsUrlExtractor finds bounded link candidates in the original input, not the rule-search
   copy. Up to five distinct candidates call AnalyzeUrlUseCase sequentially.
8. SmsEvidenceRules produces phrase observations. A suspicious/phishing link verdict adds
   SMS_SUSPICIOUS_LINK. Failed, invalid, uncertain or omitted links block a clean conclusion.
9. RiskVerdictPolicy.toSmsVerdict combines signals into a user-facing RiskVerdict.
10. The ViewModel publishes Success. The stateless screen renders original message text,
    shared verdict UI, phrase explanations, link outcomes, coverage notices and controls.

Changing the input cancels old work and clears the old result. Clear also empties the input.
Rotation can retain ViewModel memory; process death intentionally does not restore the message.

## 5. Shared model vocabulary: every new type

File: [Evidence.kt](../../core/model/src/main/kotlin/com/securex/core/model/Evidence.kt).

Six codes were added: SMS_URGENCY, SMS_OTP_REQUEST, SMS_CREDENTIAL_REQUEST,
SMS_PAYMENT_PRESSURE, SMS_IMPERSONATION and SMS_SUSPICIOUS_LINK. Codes are not sentences.
The domain can return the same code regardless of the chosen app language.

Phrase evidence is HEURISTIC: a phrase match is an observation with limitations.
SMS_SUSPICIOUS_LINK has RULE provenance because it summarizes an actual link verdict from
the shared URL flow. It is not evidence that the sender was authenticated.

File: [SmsAnalysisResult.kt](../../core/model/src/main/kotlin/com/securex/core/model/SmsAnalysisResult.kt).

- **SmsAnalysisResult.message:** trimmed original text for display, held in memory only.
- **verdict:** the policy's user-facing result, including severity, confidence, reasons,
  actions, engine and policy version.
- **links:** individual SmsLinkCheck values, preserving a candidate and its assessment state.
- **omittedLinkCount:** distinct extracted candidates beyond the work limit, not a count of
  every possible link hidden or obfuscated in the message.
- **detectorFailed:** an adapter threw a non-cancellation exception; the UI must disclose this.
- **SmsLinkCheck:** url, status and optional UrlAnalysisResult. A null result is not a clean result.
- **SmsLinkStatus:** ASSESSED, INVALID or FAILED. ASSESSED may still carry an UNCERTAIN verdict.

There is no database entity, serializer for message persistence, or sender identity field here.

## 6. Normalization: original text versus search text

File: [SmsTextNormalizer.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsTextNormalizer.kt).

**normalize(text)** trims surrounding whitespace and applies Unicode NFC. NFC composes
canonically equivalent sequences where possible. It is not translation, transliteration,
spell correction, compatibility folding or a guarantee that visually similar text is equal.
Java provides the normalization API. See [Oracle Normalizer documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/text/Normalizer.html).

**ruleText(text)** derives a separate search view: normalize, lowercase with Locale.ROOT,
remove selected Arabic vowel marks and tatweel, then collapse whitespace. This helps a phrase
match survive optional Arabic vocalization and line breaks. This lossy view is only for rules.

**MAX_LENGTH** is 6000 Kotlin String code units (UTF-16), not 6000 visible glyphs. Supplementary
characters can take two units; combining marks also count. The UI caps retained input at 6001
units so an oversize value can produce an explicit error instead of silently being analyzed
as a truncated 6000-unit message.

The detector copy is normalized; the displayed message and URL extraction use original text
apart from display trimming. URLs do not undergo Arabic mark removal or whitespace folding.
The tests confirm that a percent-encoded query survives the detector/rule normalization path.

Do not casually equate alef variants, hamza forms or Arabic/Persian letters. Such changes may
alter meaning, identifiers or links. The current phrase list intentionally misses some dialects
and spellings. Better coverage needs tested rules or the separately delivered model.

## 7. Local evidence rules: where each feature lives

File: [SmsEvidenceRules.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsEvidenceRules.kt).

**evaluate(message)** creates the rule-search view and evaluates five observations. It returns
a list of Evidence, never a verdict, probability or user-facing sentence.

- **Urgency:** a small set of English/Arabic phrases such as urgent, immediately and short
  numeric deadlines. Urgency alone remains UNCERTAIN.
- **OTP request:** request verbs followed within a limited span by a verification-code phrase.
  It does not parse all grammar or determine whether the phrase is quoted or negated.
- **Credential request:** request/entry verbs followed by password, login, card or PIN phrases.
- **Payment pressure:** urgency plus limited payment/transfer/fee language.
- **Impersonation:** selected claimed bank, support or police identities. The observation means
  a claimed identity was mentioned; it does not prove impersonation or authenticate anyone.

**has(text, expression)** wraps the phrase expression with Unicode letter/digit boundaries.
This prevents ordinary longer words from matching certain short keywords as substrings.
Regex is useful for bounded phrase observations, not a general natural-language parser.

Important counterexample: a warning saying 'Never share your verification code' may match a
request phrase. The implementation does not have reliable negation or quote understanding.
The evidence explanations and coverage notice disclose this; LOW confidence is intentional.

Social engineering commonly combines pressure, authority claims, requests for secrets and a
destination to act on. These independent observations support an explainable review request;
they do not establish a calibrated fraud classification. Never present these rules as ML.

## 8. Link extraction and URL reuse

File: [SmsUrlExtractor.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/SmsUrlExtractor.kt).

**extract(message)** identifies http/https and supported dotted-domain candidates, trims common
sentence-ending punctuation, removes exact duplicates, retains the first five distinct candidates,
and counts the remaining extracted candidates. **ExtractedSmsUrls** is its structured output.
**MAX_LINKS** is five, so a long message cannot schedule arbitrary detector work.

Extraction is not URI validation. Each retained candidate is passed to the existing UrlParser
inside AnalyzeUrlUseCase. A malformed port can be extracted but then receives INVALID.
The extractor neither opens links nor resolves redirects. It ignores many obfuscated formats
such as spaced-out domains or hxxp. Trailing punctuation can be ambiguous if it really belongs
to a URL path/query. This is a limited candidate finder, not a full linkification engine.

File: [AnalyzeSmsUseCase.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/sms/AnalyzeSmsUseCase.kt).

**invoke(rawInput)** owns the orchestration. It rejects invalid text before calling any detector,
creates the normalized detector copy, handles detector exceptions, extracts from original text,
and invokes AnalyzeUrlUseCase for each candidate. Success, InvalidInput and AnalysisFailed
from URL analysis become ASSESSED, INVALID and FAILED link statuses respectively.

If a retained link's verdict is SUSPICIOUS or PHISHING, the use case adds SMS_SUSPICIOUS_LINK.
It does not copy all URL evidence into the message's phrase list; individual link results show
their own reasons. A suspicious linked destination can make the message worthy of review even
if no phrase rule matches.

**incomplete** is true when extracted candidates were omitted, a check failed/was invalid, or a
link verdict is UNCERTAIN. A future clean SMS-model signal cannot override this missing coverage.
No supported link extracted also does not mean extraction covered every possible obfuscated link.

**SmsAnalysisOutcome** has Success(result) and InvalidInput(reason). **InvalidSmsReason** is
EMPTY, TOO_LONG or INVALID_TEXT. Domain error codes are mapped to resources only by presentation.

The SMS detector can fail while local evidence and link checks remain useful. detectorFailed
preserves that failure rather than discarding all partial results. CancellationException is
rethrown, so cancelled old work does not masquerade as detector failure.

## 9. Policy: observation is not classification

File: [RiskVerdictPolicy.kt](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt).

**toSmsVerdict(signal, rules, incompleteLinks)** is the new decision entry point. It trusts
model verdicts only for EngineKind.ON_DEVICE_MODEL. An unavailable or development stub cannot
produce clearance or a phishing claim. Existing toUrlVerdict semantics are unchanged.

Decision order:

1. An available model's PHISHING signal produces PHISHING.
2. An OTP request, credential request, payment-pressure or suspicious-link indicator, or an
   available model's SUSPICIOUS signal, produces SUSPICIOUS.
3. An available model's NO_SIGNIFICANT_RISK signal produces that verdict only if there are
   no local rules and no incomplete link coverage.
4. Everything else is UNCERTAIN.

Confidence is taken from an available model only when the final verdict agrees with its signal.
Otherwise it is LOW. Missing models yield LOCAL_RULES with engine version sms-rules-1.
The shared policy version is now 1.1. Existing URL history entries retain their original versions;
new URL results also show 1.1 although the URL decision rules have not changed.

**toVerdict**, **severityFor** and **actionsFor** remain the shared result constructor and mappings.
Severity is the seriousness of a conclusion; confidence describes certainty. They are not the
same scale. Current SUSPICIOUS has MEDIUM severity but can have LOW confidence.

The future model branch is contract logic, not model integration or calibration. It must be
validated with the actual delivered model, representative data and the Phase 0.5 thresholds.

## 10. Detector boundary and test-only fake

File: [UnavailableSmsThreatDetector.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/UnavailableSmsThreatDetector.kt).

**analyze(message)** returns UNCERTAIN, LOW, no model evidence and UNAVAILABLE/not-integrated.
It does not inspect text or simulate inference. Local phrase rules live in domain, not here.

File: [DetectorModule.kt](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt).

**bindSmsThreatDetector** now binds the unavailable adapter instead of FakeSmsThreatDetector.
This remains the single production swap point when the real SMS adapter is delivered. The old
development fake now lives in core:ml's test source set and cannot be called by production SMS code.

File: [FakeSmsThreatDetector.kt](../../core/testing/src/main/kotlin/com/securex/core/testing/FakeSmsThreatDetector.kt).

This new fake is a test fixture in core:testing, not the old production-demo class. Its
**analyze** records inputs, optionally delays or throws, then returns a configured ThreatSignal.
It lets tests verify cancellation and failure without an ML runtime. core:testing is a
testImplementation dependency, so this fixture is not wired into the release application.

## 11. ViewModel and states: every function

File: [SmsScannerViewModel.kt](../../feature/smsscanner/src/main/kotlin/com/securex/feature/smsscanner/SmsScannerViewModel.kt).

**SmsScannerUiState** is Idle, Loading, Success(result) or Error(reason, invalidShare). A sealed
type makes the presentation states explicit. The input has its own StateFlow and is not stored
in SavedStateHandle, rememberSaveable, Room, DataStore or route arguments.

- **onInputChanged(text):** cancels the active job, bounds retained input to MAX_LENGTH + 1
  and resets the result/error to Idle. Old results cannot remain attached to edited text.
- **analyze():** cancels a prior job, captures current input, launches in viewModelScope,
  publishes Loading, calls the use case, and maps its outcome into Success or Error.
- **acceptExternal(text):** clears old state first. Null means a rejected share; otherwise
  prefill through onInputChanged. It deliberately does not call analyze.
- **clear():** calls onInputChanged with an empty string, cancelling work and clearing the
  retained input/result. Android's ViewModel lifetime handles eventual screen removal.

StateFlow is observable state, not persistence. viewModelScope cancels on ViewModel destruction.
Immutable state values make recomposition predictable. The domain owns security decisions;
the ViewModel owns presentation orchestration only.

## 12. Compose screen, navigation and resources

File: [SmsScannerScreen.kt](../../feature/smsscanner/src/main/kotlin/com/securex/feature/smsscanner/SmsScannerScreen.kt).

- **SmsScannerDestination:** serializable route with no message argument.
- **SharedSmsInput:** memory-only event with an id and nullable text; null represents rejection.
- **navigateToSmsScanner:** app-facing navigation extension to this route.
- **smsScannerScreen:** registers the route and passes callback/share data into SmsScannerRoute.
- **SmsScannerRoute:** collects ViewModel flows with lifecycle awareness, consumes shared events,
  performs the explicitly requested clipboard read and connects callbacks. It reads clipboard
  text only, not URI/Intent coercions. A failed/empty clipboard read gives visible feedback.
- **SmsScannerScreen:** stateless UI: masthead, multiline field, paste/analyze/clear commands,
  loading state, original message, result, coverage warnings and per-link assessments.
- **Error.messageRes:** maps domain/share error states into localized string resources.

The result uses the existing shared three-layer structure: conclusion, reasons, next steps.
Edit returns to input while retaining current text; Clear deletes the current text/result.
The whole screen scrolls and uses the shell's existing IME padding. Message text uses content
direction; links explicitly use LTR. Arabic remains the default language.

The screens reuse SecureXMasthead, SecureXTextField, SecureXNavRow, SecureXPrimaryButton,
SecureXNote and SecureXSectionTitle plus theme colors/icons. No hard-coded screen colors or
user-facing text were added. The brand-kit SMS input/result images guided the hierarchy;
existing shared components and honest uncertainty replace the mockup's fixed example verdict.

Files: [Arabic strings](../../feature/smsscanner/src/main/res/values/strings.xml) and
[English strings](../../feature/smsscanner/src/main/res/values-en/strings.xml).
New strings cover controls, errors, privacy, link coverage and model limitations. The old
planned-description resource remains unused; it is no longer displayed as a placeholder.
Omitted-link counts use XML plurals and pluralStringResource: English has one/other forms,
while Arabic supplies zero/one/two/few/many/other. A module-level lint warning caught the
original count sentence; using quantity-aware resources fixed the grammar instead of hiding it.

## 13. Shared verdict presentation changes

File: [VerdictPresentation.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/VerdictPresentation.kt).

**EvidenceType.titleRes** and **bodyRes** gained exhaustive mappings for all six SMS codes.
The domain never creates Arabic/English sentences. The corresponding resources were added to
[Arabic shared strings](../../core/ui/src/main/res/values/strings.xml) and
[English shared strings](../../core/ui/src/main/res/values-en/strings.xml).

File: [RiskVerdictView.kt](../../core/ui/src/main/kotlin/com/securex/core/ui/verdict/RiskVerdictView.kt).

**RiskVerdictView** gained an optional rulesCoverage string. URL callers retain the existing
default URL limitations; the SMS screen supplies its own localized model/phrase limitation
copy. This avoids incorrectly telling SMS users that only a URL model is missing.
The parameter controls presentation only; it cannot alter the verdict or evidence.

Existing VerdictHeadline, confidence presentation, recommended-action labels, TalkBack live
region and engine/policy footer remain shared. Per-link results use the default URL coverage
copy because those assessments really are URL checks.

## 14. App share boundary: where routing and validation live

File: [SharedAnalysisIntake.kt](../../app/src/main/kotlin/com/securex/share/SharedAnalysisIntake.kt).

**SharedAnalysisKind** distinguishes URL and SMS. **SharedAnalysisInput** holds the memory-only
id, kind and text. **read(intent)** accepts ACTION_SEND only, text/plain only, no EXTRA_STREAM,
and at most 6000 code units. It safely catches malformed-extra RuntimeException, rejects blank
or unsupported payloads using a null-text event, and never reads arbitrary streams or HTML.

UrlParser determines whether the whole bounded text is a standalone web link. A valid link
keeps its original URL text after trimming surrounding whitespace. Other text routes to SMS
analysis. The activity creation path and task-history check reject restored shares before reading
text. A message with multiple
links is now intentionally SMS input. Unsupported schemes inside text are not opened.

File: [MainActivity.kt](../../app/src/main/kotlin/com/securex/MainActivity.kt).
**onCreate** and **onNewIntent** now use SharedAnalysisIntake instead of the URL-only entry
point. They enqueue the event and retain the existing intent-sanitization behavior.

File: [MainActivityViewModel.kt](../../app/src/main/kotlin/com/securex/MainActivityViewModel.kt).
The pending-share flow now holds SharedAnalysisInput. **enqueueShare** and **consumeShare**
retain/clear this event in memory; preference loading is unchanged. The latest event replaces
an older pending event. Nothing is persisted if the process dies before it is consumed.

File: [SecureXApp.kt](../../app/src/main/kotlin/com/securex/ui/SecureXApp.kt).
The sharedInput parameter uses the new event. Its share-navigation LaunchedEffect waits for
onboarding to finish, selects the typed URL or SMS destination, and avoids duplicate navigation
when already on the target screen. No text is embedded in a route.

File: [SecureXNavHost.kt](../../app/src/main/kotlin/com/securex/navigation/SecureXNavHost.kt).
The app maps the event to SharedUrlInput or SharedSmsInput and passes it only to its matching
feature, with the consumption callback. Features remain independent. Existing Analyze-tab SMS
navigation remains unchanged and now reaches the implemented screen.

## 15. Privacy, Android policy and limits

Google Play restricts SMS/Call Log permissions; default-handler requirements and defined
exceptions matter. This app avoids those permissions entirely: paste/share text does not
require READ_SMS. This design choice does not by itself certify the whole app for Play.
See the current [official SMS/Call Log permission policy](https://support.google.com/googleplay/android-developer/answer/10208820).

There is no SMS inbox API, background reader, new exported Activity, INTERNET permission,
network request, SMS persistence, raw-text logging or model download added. The existing launcher
receives plain-text shares. Extracted links bypass URL ViewModel history recording deliberately.

Retained text is sensitive even without disk persistence. Clipboard contents and Android's
system UI are outside this flow's storage boundary. Strings are immutable and garbage-collected;
clearing references is not guaranteed cryptographic memory wiping. Existing backups remain
disabled. Screenshot protection, backup-policy device verification and full MASVS review are
later hardening work, not claims of this phase.

The rule list is intentionally small. It can miss dialect, obfuscation, broken links, grammatical
variants and implied threats. It can flag legitimate messages, negated instructions or quoted
warnings. The sender is not authenticated; no URL content/reputation/redirects are fetched.
UNCERTAIN is an honest outcome, not a passing check.

## 16. Tests and verification

File: [SmsAnalysisTest.kt](../../core/domain/src/test/kotlin/com/securex/core/domain/sms/SmsAnalysisTest.kt).
Ten domain tests cover pre-detection validation, missing-model abstention, bilingual evidence,
urgency-only decisions, substring boundaries, Unicode/original-URL preservation, deduplication,
five-link limits, reused URL policy, partial failure, cancellation and future-model coverage gates.

File: [SmsScannerViewModelTest.kt](../../feature/smsscanner/src/test/kotlin/com/securex/feature/smsscanner/SmsScannerViewModelTest.kt).
Four tests use MainDispatcherRule and the shared detector fixture. The ViewModel is created
inside each runTest after the rule is installed. They verify confirmation-before-analysis,
Loading/Success, cancellation on edit, clear, oversized input, rejected shares and partial failure.

File: [SharedAnalysisIntakeTest.kt](../../app/src/test/kotlin/com/securex/SharedAnalysisIntakeTest.kt).
Two Robolectric tests cover separate URL/SMS routing and unsupported, oversized, blank, missing
or stream-backed payload rejection. Existing SharedUrlIntake tests remain valid for the URL-only
helper; multiple-link rejection there is not the app's new overall routing rule.

Final verification on 2026-10-05: assembleDebug and Android/JVM test compilation passed.
All 52 unit tests passed (16 added for Phase 4), with zero failures, errors or skipped tests.
lintDebug passed with zero errors. The SMS module has no lint issues. Across module reports,
four warnings remain: three existing CameraX newer-version notifications in the app report
and one existing URL-camera String.toUri KTX style suggestion. No warning was suppressed.
The test runtime also emitted a JDK native-access warning from Conscrypt; it did not fail tests.
The updated APK is app/build/outputs/apk/debug/app-debug.apk.
The first build exposed a cross-module smart-cast issue; using a local immutable linkResult
fixed it. A subsequent Hilt error exposed the extra constructor generated by a default argument;
removing that default made dependency injection explicit. This is why inspection is not a
substitute for compiling the entire application.

No adb device is connected. Physical paste/share, rotation, process death, TalkBack, RTL,
large text and dark/light screen behavior still need device verification. Automated JVM tests
do not establish model accuracy, extraction completeness or Android layout correctness.

Commands used from PowerShell, with the configured external SDK/cache:

```powershell
$env:JAVA_HOME='E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME='E:/Android/gradle-home'
$flags=@('--no-daemon','--max-workers=1','--console=plain',
  '-Pkotlin.compiler.execution.strategy=in-process')
$buildJvm='-Xmx768m -XX:MaxMetaspaceSize=768m ' +
  '-XX:ActiveProcessorCount=2 -XX:ReservedCodeCacheSize=128m ' +
  '-XX:TieredStopAtLevel=1'
./gradlew.bat assembleDebug compileDebugUnitTestKotlin `
  :core:domain:compileTestKotlin @flags "-Dorg.gradle.jvmargs=$buildJvm"
$testJvm='-Xmx384m -XX:MaxMetaspaceSize=512m ' +
  '-XX:ActiveProcessorCount=2 -XX:ReservedCodeCacheSize=96m ' +
  '-XX:TieredStopAtLevel=1'
./gradlew.bat testDebugUnitTest :core:domain:test :core:model:test `
  :core:testing:test :core:security:test @flags `
  -I tools/low-memory-tests.init.gradle.kts "-Dorg.gradle.jvmargs=$testJvm"
./gradlew.bat lintDebug @flags "-Dorg.gradle.jvmargs=$buildJvm"
```

This machine needs low-memory execution flags for reliable full-repo verification. Builds/lint
use no daemon, one worker, 768 MB heap, limited processors/code cache and in-process Kotlin.
Tests use a smaller Gradle heap and tools/low-memory-tests.init.gradle.kts to limit test-worker
memory. These settings are operational workarounds, not changes to the app architecture.

File: [export_learning_pdf.py](../../tools/export_learning_pdf.py).
**export(source, destination)** now derives the phase-specific PDF title from a phase-N source
filename. Its nested **page_decoration** uses that title in the footer. The final-reference
section detector now accepts any numbered section with the same heading, instead of a
Phase-3-specific literal. Existing **inline** still converts Markdown formatting and source
links; the CLI still accepts the source and destination paths. The Phase 3 PDF is not modified.
The exporter also keeps section headings with an immediately following code block and short
file-label paragraphs with their explanations, avoiding isolated headings at page ends.

## 17. Device checklist and learning exercises

1. Open Analyze > SMS in Arabic. Type a benign message, analyze, and expect UNCERTAIN with
   a visible model limitation. Repeat in English and both themes.
2. Enter an urgent request for a verification code. Expect phrase evidence and a LOW-confidence
   SUSPICIOUS review result, not a calibrated phishing prediction.
3. Analyze a legitimate warning quoting such a request. Explain the current false-positive
   limitation before trusting the output. The app must display the rule limitation.
4. Share a standalone web URL and confirm the URL screen opens. Share prose containing links
   and confirm SMS opens. In both cases, no analysis should start before tapping Analyze.
5. Try seven distinct links and one duplicate. Confirm only five distinct candidates are
   checked and two omissions are disclosed. Failed/invalid links must not be shown as passing.
6. Enable URL history, analyze a message containing a URL, and confirm SMS does not add a
   history record. Analyze that URL separately to confirm ordinary URL history still works.
7. Edit during analysis, then Clear. Confirm stale results never reappear and current input
   disappears. Rotate while editing; then force process death and confirm text is not restored.
8. Test a long mixed Arabic/English message, large system fonts, landscape and TalkBack.
   Links must remain readable and LTR; controls and notices must not overlap.

Study session A: read the new model types and draw the architecture arrows. Explain why a
nullable link result is not equivalent to NO_SIGNIFICANT_RISK. Trace where persistence does
and does not exist.

Study session B: read normalization, rules and extraction. Compare original text, detector
copy and rule-search view. Add a test locally for a dialect phrase the current rules miss;
do not change a rule without reviewing false positives and policy implications.

Study session C: follow AnalyzeSmsUseCase and policy line by line. Predict verdicts for no
indicators, urgency alone, an OTP request, a suspicious link and an uncertain link. Then run
the tests and explain each branch in your own words.

Study session D: follow Intent -> app event -> navigation -> route -> ViewModel -> domain -> UI.
Explain where Android APIs stop and pure Kotlin begins. Explain how cancellation prevents
old results from being attached to newly edited input.

Defense questions with short answers:

- **Why no READ_SMS?** The user chooses text to share/paste; inbox access is unnecessary,
  privacy-invasive and subject to sensitive-permission restrictions.
- **Why not use the old fake?** A fake result could look like real classification. Explicit
  unavailability honestly separates working app flow from unfinished model work.
- **Are regex rules ML?** No. They are deterministic, limited phrase observations with
  visible evidence and known context/negation limitations.
- **Why analyze links separately?** URL validation/policy already exist in domain. Reusing
  them prevents duplicated decisions and preserves per-link coverage and explanations.
- **Why LOW confidence with MEDIUM severity?** A review-worthy issue can be serious even
  when the available evidence does not justify certainty.
- **Why not save state after process death?** Restoring raw SMS would require persisting
  sensitive text; this phase intentionally accepts losing it instead.
- **What changes when the model arrives?** Add its adapter inside core:ml, change DetectorModule,
  then validate normalization, latency, calibration, thresholds and model-quality metrics.

## 18. Remaining work and references

Real model integration/calibration, device checks and your study/teach-back remain pending.
Phase 5 requires your next explicit request; it is not included in this implementation.

- [ADR-0006: SMS analysis without a model](../adr/0006-sms-analysis-without-model.md).
- [Roadmap](../ROADMAP.md) and [Phase 3 guide](phase-3.md) provide the adjacent implementation context.
