# Phase 9 — Checking what a passing security test proves

Read the [original assessment](../audits/2026-12-12-android-security.md) and the [repair results](../audits/2026-12-12-hardening-results.md) together. The initial review added tests. The follow-up repaired the client without adding Android permissions.

## Three ways to check a promise

1. **Check what survives.** The URL redaction test generates 2,400 combinations across three hosts, two schemes, two port choices, two credential choices and 100 suffixes. Each output must equal the expected canonical host. This calls a local function and sends no requests. A separate Room test covers consent, trimming and deletion.
2. **Check the decision table.** The policy test combines four engine kinds, four local verdicts and four online statuses with no additional rule evidence. A match must produce a phishing warning. An unavailable or quota-limited check must never yield the lowest-risk verdict. These 64 cases exercise policy logic independently of detector accuracy.
3. **Check the checker.** The Python suite changes one setting at a time in memory. It first accepts the original configuration, then requires rejection after each change. That prevents an always-failing checker from getting credit. It covers VPN binding, service type and always-on metadata, three broader share types, 15 backup exclusions and five Room tables.

## Reproduce locally

Use the project's configured JDK, Android SDK and Gradle home. From the repository root run the following in PowerShell.

```powershell
./gradlew.bat --dependency-verification strict :core:security:test :core:domain:test :core:domain:jacocoTestReport
./gradlew.bat --dependency-verification strict testDebugUnitTest :core:model:test :core:testing:test --no-parallel --max-workers=1
./gradlew.bat --dependency-verification strict ktlintCheck lintDebug assembleRelease
python -m unittest discover -s tools -p 'test_*.py'
python tools/test_dependency_locking.py
python tools/release_privacy_check.py
node --test tools/network-diagnostics-fixture.test.mjs
```

The release privacy script requires a current release manifest and R8 mapping. Check the commit before using old build outputs. Count JUnit results once per suite, exclude skipped tests and keep coverage scoped to the module measured. The two temporary acceptance checks described in the report are separate from the passing suites.

## Reproduce the four original failures on 51f0afc

Use the existing Robolectric fixtures in a disposable checkout. Keep assertions free of user content.

- In SharedAnalysisIntakeTest, construct a plain-text SEND intent using the existing share helper. Add Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY. Assert that the nullable result of SharedAnalysisIntake.read has no text. Repeat for a synthetic message and an example.com URL. A fresh intent should still work.
- In AppLockRepositoryTest, use a fresh in-memory Storage and the fixture clock for each method. Load and configure a synthetic credential, submit five incorrect values, then assert that a correct submission is throttled. Advance wall time by 30,001 ms. Submit one incorrect value and expect rejection. Immediately submit the correct value and expect acceptance. Run independently for a PIN and a pattern. The last assertion failed for both.

## Why the changes work

- The original intent can return with a task. Replacing it locally is only one precaution. The creation path now passes the saved-state signal, and the intake helper rejects task-history launches before reading text. A fresh onNewIntent remains eligible.
- The fifth failure writes the deadline and resets the group counter atomically. Reading an existing deadline first blocks even a correct credential during the wait. After expiry, an old count cannot affect the next group. The countdown recomputes remaining time from the stored deadline, including after rotation. It uses wall time, so system clock changes remain a limitation.
- The APK inspector shares a mutex with the startup cleanup job. An inspection and cleanup cannot operate on the same file at once. The cleanup targets just the known selection and an empty scratch folder. The existing preflight refuses to proceed if cleanup fails.
- A firewall boot restore checks its operation number before and after reading rules. Late callbacks from superseded work must leave the current session alone. Unit tests check controller transitions and descriptor closure. Real forwarding and blocking require separate traffic observations.
- The reputation pilot has deterministic parser tests. A separate temporary integration test ran the client against an authenticated loopback HTTPS fixture with reserved synthetic domains. It verified quota retrieval, a fixture match, the HTTP 429 quota response and a final quota read. No provider account or model was involved in this test.
- The API 37 Robolectric file descriptor interceptor needs access to a JDK package. The test-only JVM export in app/build.gradle.kts leaves Android permissions and release code unchanged.

## What still needs a real device

Use a disposable test profile and synthetic content. Record Android version, artifact digest, outcomes and counts only. Keep credentials, shared content, installed app identities and network destinations out of reports.

- Compare a new share with a restored task after process recreation. Confirm the new share is still accepted once and the restored task contains no old text. Check previews separately.
- Verify a complete PIN and pattern cooldown twice, including rotation and reopening. Confirm a cancelled biometric prompt leaves the app locked. Test disconnected service messaging and TalkBack in both languages.
- Check local firewall routing with a controlled test client. Verify cancellation, revoked consent, restart, and normal boot on a dedicated device. Confirm watching stops on background and the result list clears.
- Check interrupted APK cleanup, backups and deletion against the candidate. Use an enrolled test environment for any online checks. Record unavailable and quota-limited states separately.
