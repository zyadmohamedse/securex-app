# Phase 9 — Source organization

The [codebase guide](../CODEBASE.md) shows how to locate a feature. The [Kotlin index](../KOTLIN-INDEX.md)
is the file-by-file reference for this revision.

- The `app/share` package has one Android share boundary. It reads one bounded text value, parses a
  standalone URL once and preserves the original URL as the feature input. The URL and message
  screens still own their respective workflows. The Android entry-point tests cover intent
  restoration, unsupported input, streams and suffix preservation.
- The `app/privacy` package owns Recents preview protection. Its test mirrors its location.
- The QR camera, bounded image reading, decoder and destination review live in `feature:urlscanner`'s
  `qr` package. The existing URL route calls the QR flow. Three QR test files mirror the new package.
- The app's startup and baseline profiles reference the relocated packages. The Gradle modules,
  Android component names and database schema retain their existing boundaries.

For verification, run `:app:assembleDebug`, `:app:testDebugUnitTest`,
`:feature:urlscanner:testDebugUnitTest`, `lintDebug` and `ktlintCheck`. GitHub Actions also
builds release and device-test APKs. Real camera, TalkBack and OEM Recents checks remain in the
[security acceptance record](../audits/2026-12-12-hardening-results.md).
