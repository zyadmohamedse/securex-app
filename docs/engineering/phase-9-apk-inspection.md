# Phase 9 APK inspection

Open **Content → Check an APK**. Choose **Signal · website download** to
compare a file with Signal's published current 4096-bit website certificate.
For other apps or channels, choose **Other app or source** to review declarations.
The result may show a signer match, a different package or signer, no reference,
or a signature Android couldn't verify. Missing or unreadable evidence has its own
result. Neither a name nor an icon establishes who signed a file.

## How the app works

- The screen opens Android's picker and gives the selected document URI to a
  ViewModel. The ViewModel handles cancellation, retry and one active result.
- The platform adapter streams a bounded copy into private cache and deletes it
  after the check. Android's archive parser reads permissions and services. On
  API 28 and newer it can also verify current signers for the catalog check.
  On API 26–27, declarations can still be read.
- The domain compares the package and complete current signer set with the
  reference. Signal's website is the source for the bundled fingerprint,
  reviewed 15 November 2026. Other distribution channels and historical keys
  are outside the catalog. Review the reference after a signing-key change.
- Accessibility is reported from the service's binding declaration. SMS read and
  receive requests are separate. These describe capabilities that could be used
  if enabled or granted. Installed access belongs to the Permission Inspector.

The feature uses existing Content navigation and SecureX components, with Arabic
and English strings and the same layout for both themes. A discrete nested route
gives Back to Content and keeps APK results out of health and history.

## Demonstrate and validate

Use Signal's official website release as the expected-match case. Use a harmless
test APK with a mismatched signature or package ID for the warning. A readable APK
with no chosen reference should still show its available declaration evidence.
Corrupt or unsupported input should produce a recoverable error. Use only test
data to demonstrate SMS and accessibility declarations.

Before acceptance, check the real Android picker and signer behavior on a recent
phone and the API 26–27 fallback where supported. Check cancellation and process
death, official-source navigation, repeat selection, Arabic/English, light/dark,
large text, narrow and landscape layouts, and TalkBack. The new navigation test
is a device test. Participant comprehension and real-device acceptance remain
separate from host checks.

## Host verification

- The debug APK built successfully. Six new publisher-policy and ViewModel
  cases passed, including wrong signers, missing verification, picker retry
  and cancellation.
- The broader unit run reported two failures in the existing
  `NativeConsumerGalleryRenderTest`. The Arabic and English Device fixtures
  could not find their expected protection label. Those fixtures use a
  separate navigation graph from the APK check.
- The cached ktlint CLI passed for the new Kotlin files. Gradle's
  `ktlintCheck` could not resolve its CLI dependency in offline mode. A
  separate style check of the edited files reported existing navigation
  formatting issues outside the new APK route.
- The Android navigation test compiled with the project's verification runner.
  Android lint reported no errors in the APK check code. The project lint gate
  failed on two Network files outside this change. Local device discovery has
  an SDK-extension constant error, and network link details lacks a permission
  declaration visible to that library's lint check.
- No Android device or configured emulator was available for the picker,
  signature checks on actual APKs, visual review or instrumentation execution.

See [ADR-0018](../adr/0018-pre-install-apk-inspection.md) for the decision and
[Signal's current reference](https://signal.org/android/apk/) for provenance.
