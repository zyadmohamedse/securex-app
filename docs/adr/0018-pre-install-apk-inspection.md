# ADR-0018 · Pre-install APK inspection

15 November 2026. Owner-authorized Phase 9 extension for the graduation project.

## Scope

Content → Check an APK opens a focused screen. The Android system picker
supplies one file. The optional publisher check supports Signal's website
distribution and uses a fixed publisher link for the recovery action.

Phase 0.5 A-17/A-18 and ADR-0010 still govern installed-app inspection. This
extension adds an authenticity check and a declaration review for a selected
file. A signer match applies to the recorded package, channel and certificate.
It does not establish where the file was obtained or whether its code is safe.
APK containers such as XAPK and APKM, split sets, installed-app scans and cloud
lookups are outside this scope. The 20 November amendment adds exact
known-malware matching to the selected file.

## Offline known-malware amendment · 20 November 2026

Hash the entire selected file with SHA-256 during the existing bounded copy. Look
up the completed digest in the bundled, versioned ESET catalog. For a match,
display "Known malware match" and "Don't install" before the signer and permission
evidence. Preserve the match if Android cannot read the manifest. A non-match
shows the number of checked references and explains the limits. An unavailable
catalog or incomplete file read cannot produce a non-match. A signer check is
optional and has no effect on the lookup.

This Phase 9 extension assesses only the selected file and leaves device health
separate. Coverage is limited to exact entries. The app ships fingerprints and
their license with application updates. The user's file and its digest stay on
device, with the existing temporary copy and cleanup policy. See the
[catalog and validation guide](../engineering/phase-9-apk-malware.md).

The second catalog snapshot expands the same local lookup. The evaluation
uses separately sourced fingerprints and reports results from the catalog
publisher independently of the other sources. Package only reviewed whole-APK
fingerprints from sources with confirmed redistribution terms in
distributable builds. A private, opt-in debug build may use indicators for
defensive evaluation under the publisher's documented usage. Its asset overlay
is outside the standard source sets, and it uses a separate application ID.

Version 3 packages the reviewed catalog as a bounded binary index of up to
200,000 sorted whole-file SHA-256 records. The source registry records the
publisher, license, report date and provenance links. Runtime validation rejects
invalid indexes before lookup. The catalog continues to ship with app updates.
Research-dataset matches identify the dataset and its published malware label.
Individual review and first-seen dates require separate evidence.

## Checks

- Use the Storage Access Framework. Open the provider URI read-only and copy at
  most 256 MiB to a private temporary APK. The same copy feeds all checks.
- Read manifest declarations with PackageManager. Show package ID and version,
  declared accessibility services, and SMS read/receive requests if found.
  A declared capability is not live or granted access. An empty result covers
  only these checks. No result changes a health finding or assessment.
- On API 28+, request signing certificates from Android's package archive parser
  and compare the verified current signer set and package ID. AOSP's archive
  signing path collects certificates with verification enabled. If the signed
  read fails or provides no signer, report that verification failed. API 26–27
  gets manifest review only. Do not silently trust a historical or partial signer
  match. Catalog records require an independently sourced reference and review
  on key changes. A mismatch describes the selected channel, not malware.
- Delete the temporary file after the read, including failures and cancellation.
  A process kill can leave a private cache file. Startup attempts to remove the
  known temporary file under the inspection mutex. The next inspection must
  remove any leftover copy before proceeding. No persisted URI grant, scan history, inventory, upload,
  APK execution, install request, or additional permission. Copying checks
  cancellation between reads. Android's parser and provider can block within a
  call, so cancellation cannot force them to return immediately.
- Use separate states for picker cancellation, unreadable APK, size limit, missing
  reference, unavailable signature, match and mismatch. Leave APK data out of
  navigation arguments and saved state.

## UI and evidence

Use the SecureX masthead, scrollable page, shared actions and notes in both
themes. Present the signer result and official-source action before declarations.
Keep the selected reference visible before file selection. Use Arabic and English
resources, an accessible single-choice control, and a cancel action while reading.
Use a trusted APK, a harmless differently signed fixture, and an unsupported
reference for the demo. Validate declared capabilities independently of signer
outcomes. Record device, localization and user comprehension gaps.

- [Android file picker](https://developer.android.com/training/data-storage/shared/documents-files)
- [Android archive API](https://developer.android.com/reference/android/content/pm/PackageManager)
- [Android accessibility service declaration](https://developer.android.com/guide/topics/ui/accessibility/service)
- [AOSP archive certificate checks](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-13.0.0_r1/core/java/android/content/pm/PackageManager.java)
- [Signing and key rotation](https://developer.android.com/studio/publish/app-signing)
- [Signal's website reference](https://signal.org/android/apk/)
