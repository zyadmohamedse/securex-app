# Signing and test-track runbook

Status: prepared, not published. Final application ID, developer identity, support contact, public
privacy URL and upload-key ownership require the owner. Never commit keys, passwords or completed
participant records. Debug and benchmark keys are test identities, not a chosen production identity.

## Signing

1. Confirm `com.securex.app` is the intended permanent Play application ID before first upload.
2. In Android Studio's Generate Signed Bundle/APK flow, create or select the owner-controlled upload
   key outside the checkout. Securely back it up and record ownership/recovery privately. Use strong
   passwords; never send them in chat or place them in command arguments/source/CI logs.
3. Provide `SECUREX_KEYSTORE_PATH`, `SECUREX_KEYSTORE_PASSWORD`, `SECUREX_KEY_ALIAS` and
   `SECUREX_KEY_PASSWORD` in the local process environment or a protected CI secret environment.
   Run `./gradlew :app:bundleRelease -Psecurex.signRelease=true --no-configuration-cache`. Signed builds
   reject configuration caching to avoid persisting signing credentials there. Do not use build scans or verbose
   signing dumps when secrets are configured. Missing values/file fail rather than emit an unsigned
   artifact for a requested signed build.
4. Verify the selected certificate privately and inspect the exact AAB/APK. Keep R8 mapping and build
   provenance with the version. Ordinary `assembleRelease` remains unsigned for engineering checks.
5. Enroll in Play App Signing only through the owner-controlled Console. The upload key authenticates
   uploads; Play's app signing key signs delivered APKs. Decide key/recovery arrangements deliberately.

The benchmark variant is release-like and signed with the existing debug key solely for local device
testing. It is shell-profileable. Never upload or distribute it as the production release.

## Contact and policy hosting recommendation

Use a dedicated monitored support inbox. A project-domain address such as `support@<owned-domain>`
is preferable when the domain is owned and maintained; a dedicated provider inbox is acceptable for
the graduation project. No address is reserved or created by this repository.

Host `privacy-policy.html` as a stable public HTTPS page. GitHub Pages is a practical temporary static
host if the owner is comfortable with its public repository/site arrangements; an owned domain gives
more control over permanence. The page must be readable without authentication and consistent with
the app and store listing. Fill developer identity/contact and review AR/EN copy before hosting.
Keep the hosted page updated with each data/dependency change. Do not expose study records or keys.

## Internal then closed testing

- Finish the blockers in [phase-9-gates.md](phase-9-gates.md); recheck the Console's current requirements
  for the specific account. No fixed tester count/duration is invented here.
- Prepare the signed AAB, accurate availability/detector limitations, public policy, Data Safety
  declaration, content rating, target audience and required listing assets.
- Owner publishes to internal testing first. Verify install, update/migration, AR/EN accessibility,
  permission recovery, deletion, offline operation and release shrinking on delivered builds.
- Then use a closed track with consenting testers and matched synthetic tasks. Keep participant
  identity/raw content out of repository and telemetry. Record failures; resolve safety problems.
- Do not call a successful local build a Play track result. No Console access/upload was performed.

Sources: [Android app signing](https://developer.android.com/studio/publish/app-signing),
[Play user-data policy](https://support.google.com/googleplay/android-developer/answer/10144311),
[GitHub Pages](https://docs.github.com/en/pages/getting-started-with-github-pages/about-github-pages).
