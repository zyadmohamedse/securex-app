# SecureX Android hardening follow-up

12 December 2026 · Phase 9 · local working copy based on 51f0afc

The [original review](2026-12-12-android-security.md) records the initial 14/20 assessment and its ten equally weighted objectives. This follow-up concerns the Android client. Provider infrastructure, model accuracy, device compromise and independent penetration testing remain outside the assessment.

## Assessment — 16/20 or 8.0/10

The two repaired objectives each moved from one to two points for implemented behavior with passing host checks. The other eight scores remain unchanged. This score evaluates the working copy's client controls. Public release acceptance still requires device and distribution evidence.

| Objective | Result | Evidence |
|---|---|---|
| Transient shares | 2/2 | The creation path and intake helper reject restoration and task history. Fresh URL and message shares still work. The intake suite passed on simulated APIs 26, 28, 31 and 37. |
| Retry handling | 2/2 | Both methods throttle on failure five. Two consecutive windows, a reopened repository, a correct attempt after one new mistake, countdown boundaries and disabled controls passed. Recovery logic is separate. |
| History, backups and logging, exposed components, local credentials | 8/8 | Original scoped controls retained. Review the original evidence and limits for each objective. |
| Screen and cache privacy | 1/2 | Task preview policy tests passed on four simulated APIs. Cleanup removes only the known APK scratch file and empty folder. Actual OEM snapshots and interruption behavior remain open. |
| Network operations | 1/2 | Restart ordering, stale callbacks, revocation, saved rules, failed replacement and descriptor-close tests passed. Packet enforcement and reboot remain open. |
| Analysis coverage | 1/2 | Rejected contradictory no-match data and invalid quota. A separate temporary client test verified authenticated loopback HTTPS with GET 200, POST 200, POST 429 and GET 200. The fixture provided fixed responses. No live provider validation. |
| Release integrity | 1/2 | Locked packages reviewed, tooling updated and test signatures verified. Signed delivery, upgrade and runtime SDK evidence remain open. |

## Local test record

- 531 repository tests passed with zero skipped, failed or errored. This includes 522 JVM and Robolectric tests plus nine build convention tests. The temporary loopback check is separate.
- The 23 Python tests, three locking modes, capped diagnostics fixture and 155 classpath resolutions passed. The debug, Android test, benchmark test and shrunk release APKs built. Android instrumentation and performance benchmarks did not execute.
- Domain coverage remained at 676 of 767 branches and 932 of 1,048 lines. The URL redaction and verdict matrices are included in the suite total.
- Kotlin style passed. Android debug lint found zero errors, 44 warnings and three hints across 16 reports. Warnings include dependency upgrades, plural candidates and unused resources. A lint pass does not clear this backlog.
- The first run exhausted temporary space. The final run used an isolated copy on D. The API 37 tests required a test-only JDK export and the app test process needed a 640 MB heap. Other low-memory test workers retained 256 MB. No system memory setting changed.

## Dependency decision

OSV returned no matches for 166 locked release runtime coordinates. Expanding the review to 378 unique Maven package versions in the project, test and build lockfiles found three advisories affecting test tooling only.

| Scope | Previous version | Pinned remediation | Reference |
|---|---|---|---|
| Unit tests | Guava 33.6.0-jre | 33.7.2-jre, including required annotation updates | [GHSA-xxph-c9ww-hj94](https://github.com/advisories/GHSA-xxph-c9ww-hj94) |
| Benchmark APK | Wire runtime and JVM 5.2.1 | 6.4.5 with Okio 3.17.0 | [GHSA-7xpr-hc2w-34m9](https://github.com/advisories/GHSA-7xpr-hc2w-34m9) and [GHSA-9rm7-3qhh-h2mc](https://github.com/advisories/GHSA-9rm7-3qhh-h2mc) |

After the updates, the [OSV batch API](https://google.github.io/osv.dev/post-v1-querybatch/) returned zero matches for 381 distinct locked coordinates. Only public Maven package names and versions were submitted. Results depend on the database date and ecosystem coverage. The review excludes unlisted tooling, vendored components and dependencies outside the sampled Gradle locks. The verification file records SHA-256 digests fetched from Maven Central. The release runtime set stayed unchanged. Check future lock regeneration for downgrades.

## Release evidence

The release build completed shrinking and release lint checks. The release privacy gate passed on that build, including manifest restrictions, schema allowlists, backup rules, logging patterns and R8 mapping. The subsequent dependency updates affect tests and the benchmark APK. Both an existing December 4 unsigned engineering APK and the hardened APK were signed with the same disposable test identity. Android's apksigner verified both. The test-signed candidate SHA-256 was `84be422d81863fbeabe57655710c4dc29b1a9668830b519410575feff57ddd1c`.

Both APKs have version code 1. Even a successful replacement would leave a higher-version upgrade untested. No production credentials were used. The local emulator required a 7.2 GB allocation on a drive with about 4.1 GB free after provisioning. It stopped before boot. No device installation, physical-device acceptance, real signed upgrade or hosted CI run is claimed for these edits.

## Remaining release checks

- Use a disposable Android profile. Install the prior approved signed build. Create synthetic settings, opt-in history and a test App Lock selection. Update in place with a higher version code and the matching distribution signer. Verify settings, consent, migration, deletion and relocking without clearing data.
- Check actual task thumbnails after backgrounding, process death and rotation, including Android versions before and after API 33. Confirm fresh shares still enter once.
- Test service loss, biometric cancellation, PIN and pattern retry cycles, Arabic and English TalkBack, and firewall enforcement with controlled traffic and normal reboot on a dedicated test device.
- Run the enrolled reputation pilot with the provider's isolated test account. Verify coverage messaging, consent, quotas and retention. Keep release coverage claims limited to what was actually checked.
