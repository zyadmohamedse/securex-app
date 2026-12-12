# SecureX Android security assessment

12 December 2026 · Phase 9 · [main at 51f0afc](https://github.com/zyadmohamedse/securex-app/commit/51f0afc975547dc90e0f40bd2ad40b09b805d0c8)

This is the original assessment before repairs. See the [hardening follow-up](2026-12-12-hardening-results.md) for the current working copy.

**Original decision — hold public release.** Resolve the two differences from the prior handset build and test the same candidate that users will receive. A green build alone cannot show that a restored screen respects privacy or that a selected app is being protected.

## What this review covers

The review follows the Android client from incoming content and user permissions through storage, authentication, networking and release packaging. It considers accidental disclosure on a shared phone, misleading protection states, interrupted sessions, unavailable services and accidental build changes. It assumes a normally functioning Android OS and app sandbox. It excludes a compromised OS, the backend infrastructure, live third-party behavior, model accuracy and independent penetration testing.

The [OWASP MASVS control groups](https://mas.owasp.org/MASVS/) organize this review. The score below is a local judgment of the evidence for ten scoped objectives. It conveys neither OWASP certification nor a probability of compromise. Each objective gets 2 for a demonstrated control with relevant passing checks, 1 for a partial control or significant missing evidence, and 0 for no demonstrated control. Equal weights make the calculation reproducible. A release blocker takes priority over the average.

| Objective | Points / 2 | Evidence and remaining limit |
|---|---:|---|
| Minimize URL history | 2 | Explicit opt-in checked at write time, host-only destination plus verdict metadata, 100-row cap and independent deletion. Room test exercises the lifecycle. |
| Limit backups and logging | 2 | Release manifest opts out, five domains excluded across three backup paths. Static checks cover selected Kotlin logging calls. OEM and SDK behavior remain outside this check. |
| Restrict Android components | 2 | Merged release manifest limits exposed components to the launcher/share activity and two Android permission-protected services. Lock activity and boot receiver are private. |
| Protect local credentials | 2 | Keystore keys, authenticated file encryption, salted verifier and migration tests. Hardware backing on the eventual deployment device remains unverified. |
| Enforce the intended retry experience | 1 | Throttling persists, but the next window and immediate feedback differ from the handset version. |
| Keep shared content transient | 1 | Input is bounded and the local intent is replaced. Restored shares still need the lifecycle fix. |
| Communicate incomplete analysis | 1 | Local verdict policy distinguishes incomplete coverage. Online reputation remains a configured debug pilot with no verified release service. |
| Protect network operations | 1 | HTTPS and bounded measurements, local VPN with system consent. Physical routing, interruption and reboot evidence is incomplete. |
| Limit sensitive screen and temporary data exposure | 1 | Lock window protected. Other previews and cleanup after interrupted APK inspection need device evidence. |
| Verify release integrity | 1 | Pinned CI actions, lockfiles, strict verification and shrinking passed. Signed distribution, dependency advisory review and final SDK behavior remain open. |

**14/20 = 7.0/10.** The score applies to this source revision. The Galaxy A16 previously received a different build. Do not carry its results forward to a release candidate without matching the revision and artifact.

## How the controls work

### App Lock

The service is opt-in. Its XML requests window-state changes, disables retrieval of window content and disables gestures. Android binding permissions protect both this service and the VPN. The lock activity requests FLAG_SECURE and disables Recents screenshots on API 33 and later. Protection applies to the SecureX lock window. The selected app owns its own notifications and previews.

[EncryptedLockFile](../../core/data/src/main/kotlin/com/securex/core/data/applock/EncryptedLockFile.kt) uses AES-GCM and an atomic file in no-backup storage. [Version 2](../../core/data/src/main/kotlin/com/securex/core/data/applock/BoundLockCredential.kt) verifies credentials using a separate Keystore HMAC-SHA256 key, a random 32-byte salt and a purpose label. The legacy PBKDF2 verifier uses 600,000 iterations until successful migration. Android [documents the distinction between Keystore and hardware-backed keys](https://developer.android.com/privacy-and-security/keystore). The service needs the configuration while the UI is locked. This design adds a UI gate and does not encrypt the selected apps. Android service availability is essential.

### Data and display

[History writes](../../core/data/src/main/kotlin/com/securex/core/data/history/RoomUrlHistoryRepository.kt) serialize opt-in changes and recording, then insert and trim within a transaction. Turning off history stops future writes. Existing records remain until deleted. A host alone can reveal a sensitive service. The health schema contains coded findings and assessment metadata. Room databases and [firewall selections](../../core/data/src/main/kotlin/com/securex/core/data/network/FirewallRuleStore.kt) rely on private app storage without the additional App Lock file encryption. Decide whether those records need stronger protection based on sensitivity and recovery requirements.

[APK inspection](../../core/data/src/main/kotlin/com/securex/core/data/apk/AndroidApkInspector.kt) accepts content URIs, copies a bounded stream to private cache, hashes the same bytes and attempts cleanup in a finally block. Interrupted execution can leave a file until a later inspection. A signer or fingerprint check only covers its stated reference. Verify cleanup after interruption and consider removing stale inspection files during startup. Review Recents previews for messages, URLs and histories with synthetic content. Apply a targeted screen policy where justified after checking sharing and accessibility needs.

### Network and result trust

[The lookup adapter](../../core/data/src/main/kotlin/com/securex/core/data/network/LocalPilotUrlReputationLookup.kt) requires a debuggable build and configured pilot material. It uses HTTPS, disables redirects and sets timeouts. The hosted request can contain the full URL. Preserve explicit user disclosure and measure consent, service retention and quota handling against an approved fixture before enabling it in production. For the earlier QR result, decoding the destination and checking its reputation are separate operations. An unavailable lookup gives no evidence that the site is malicious.

[Verdict policy](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt) keeps missing coverage distinct from a favorable verdict. The policy tests use fixed inputs. They cannot measure detection accuracy. The network diagnostics client validates its HTTPS origin and bounds test duration and transfers. The local firewall routes selected traffic to a discard interface and explicitly declines always-on support. [Blocked attempts](../adr/0021-foreground-blocked-attempts.md) have limited attribution and a foreground-only scope. Record actual enforcement separately from a saved rule.

### Release engineering

[Android CI](../../.github/workflows/android.yml) has read-only repository contents permission, commit-pinned actions and strict dependency verification. The release build enables shrinking, and signing requires explicit credentials. A checksum establishes identity against a recorded artifact. Advisory review must separately establish whether the version is appropriate. The static privacy gate checks a selected set of manifest, schema, backup, service and logging properties. It cannot observe third-party SDK traffic or a device backup.

## Priorities for improving the score

1. **Release blocker — prevent old content from returning.** [MainActivity at the audited revision](https://github.com/zyadmohamedse/securex-app/blob/51f0afc975547dc90e0f40bd2ad40b09b805d0c8/app/src/main/kotlin/com/securex/MainActivity.kt#L45) reads the launch intent on creation and then replaces it locally. [SharedAnalysisIntake at the audited revision](https://github.com/zyadmohamedse/securex-app/blob/51f0afc975547dc90e0f40bd2ad40b09b805d0c8/app/src/main/kotlin/com/securex/SharedAnalysisIntake.kt#L13) lacks the earlier restoration guard. Bring forward the reviewed handset change while retaining subsequent navigation work. Prove that new shares arrive once and both URL and message text remain absent after process recreation and a return through Recents. This concerns unexpected redisplay. There is no evidence from this test of transmission or database retention.
2. **Release blocker — restore the five-attempt contract.** [AndroidAppLockRepository](../../core/data/src/main/kotlin/com/securex/core/data/applock/AndroidAppLockRepository.kt#L167) writes a deadline but still returns REJECTED on failure five. The stored counter is carried into the next group. The current [test](../../core/data/src/test/kotlin/com/securex/core/data/applock/AppLockRepositoryTest.kt#L72) expects five rejections and an immediate throttle after reload. Port the handset implementation and tests together. Require immediate feedback, a live countdown, disabled input during the wait and five fresh attempts after expiry. Preserve the separate recovery policy. Confirm two full cycles on PIN and pattern. The effect is needless lockout and confusing feedback, with no demonstrated unauthorized unlock.
3. **Require one identifiable release candidate.** Track source revision and APK digest together. Verify signed installation and upgrade, storage and backup behavior, biometric cancellation, VPN consent loss and restart on representative devices. Review direct and transitive advisories and record decisions. Keep diagnostic outputs free of user data.
4. **Make external coverage explicit.** If online reputation remains unavailable for distribution, explain what ran locally and why the remote step was skipped. Keep general advice separate from evidence about the scanned destination. Verify live consent, quota and failure behavior before claiming production coverage.

Under this rubric, demonstrating both lifecycle fixes on the same candidate would raise the two corresponding objectives by one point apiece, reaching 16/20. This is a conditional target. Signed-release and device checks still matter even if a numerical threshold is reached.

## Verification record

The [exact GitHub run](https://github.com/zyadmohamedse/securex-app/actions/runs/48331595002) passed the build and API 30 emulator jobs. This includes debug and shrunk release builds, Android lint, Kotlin style, tests, release privacy checks, architecture contracts, dependency locks and emulator smoke. It predates the additional test-only edits in this assessment.

Local execution used a temporary snapshot of the tracked Android project on C because E had little space. The original checkout supplied the test changes. Gradle fetched missing test dependencies under strict verification. Independently checked the newly merged release manifest, Accessibility configuration and selected production logging patterns. R8 evidence comes from the hosted build. No physical phone was visible through ADB.

| Local check | Result | Interpretation |
|---|---|---|
| JVM and Robolectric | 501 passed, 0 failures, 0 errors, 0 skipped | 17 modules with JUnit results. Includes the new decision and redaction tests. |
| Synthetic URL redaction | 2,400 combinations passed | Host-only output, including Unicode and mixed-case hosts. One parameter loop inside the 501 tests. |
| Verdict policy | 64 combinations passed | Four engine kinds, four verdicts and four reputation states. Also included in the 501. |
| JaCoCo domain coverage | 932/1,048 lines, 676/767 branches | 88.9% line and 88.1% branch coverage in core:domain only. Of 91 missed branches, 34 were in URL logic and 30 in health logic. |
| Python privacy and origin checks | 23 passed | Includes four new tests with 26 independent negative cases. |
| Dependency locking | 3 modes passed | Strict command line plus both IDE modes. |
| Local diagnostics fixture | 1 passed | Checked the capped protocol locally. No live service claim. |

The initial Kotlin style run reported one long expression in the new policy test. After wrapping it, the full style check, domain and security tasks and coverage report passed.

### Four separate acceptance checks failed

These were temporary Robolectric tests in an isolated source copy, run separately from the 501 passing tests. No owner data or real credentials were used.

| Requirement | Cases | Observed result on main |
|---|---|---|
| Ignore a plain-text share when the launch comes from task history | Synthetic URL and synthetic message | Both returned text to the caller. The check exercises intake, without showing that a particular OEM displayed the screen. |
| Start a fresh attempt window after cooldown | PIN and pattern using a controlled test clock | Both blocked the correct credential during the first cooldown as expected. After 30,001 ms and one new mistake, the next correct credential returned THROTTLED instead of ACCEPTED. |

The [reproduction guide](../learning/phase-9-security-assessment-2026-12-12.md) explains the data matrices and manual evidence still required.
