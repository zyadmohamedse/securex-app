# Learn the engineering repairs after cycle 3

16–18 October 2026. Follow-up to the [assessment](../audits/2026-10-16-engineering-audit-cycle-3.md)
and [ordered repair plan](engineering-audit-cycle-3.md). The owner authorized all findings, not
only the first three priorities. Work remains in existing phases; Phase 10 and model integration do not start.

The owner requested host verification and explicitly left device checks pending for this repair cycle.
Ratings will be reassessed against actual results, not raised solely to reach a requested number.

## Scope and assumptions

- Preserve the existing layers, allowed module edges, stored codes/schema, consent and valid verdict policies.
- Keep Actions a projection and app inventories transient; no new scan, permission or background work.
- A shared state holder is presentation code with feature-owned lifetime, not a new repository or singleton.
- Stored enum strings are frozen by compatibility tests; no migration or historical-row rewrite is needed.
- Format the handwritten source separately from logic repairs; do not expand baseline exemptions.
- Pin existing CI action versions to official resolved commits; review dependency checksums independently.
- Build/test/lint/release/privacy are host gates. CI configuration is not evidence that remote CI ran.

## C3-01: One state machine with independent operation errors

Home, health breakdown and Network now use `core:ui`'s `HealthStateController`. Each thin ViewModel
supplies its own scope, repository snapshot Flow, refresh function and summary function. The helper
has no dependency on domain or data implementations; the module graph is unchanged.

`HealthUiState` has separate `readFailed` and `writeFailed` values. Its computed `failed` property
keeps existing screen behavior. An observer emission cannot clear a failed save; a successful save
cannot clear an independently failed observer. Explicit retry reconnects. Repeated refresh taps remain
guarded, cancellation propagates, and scope cancellation ends both observer and refresh work.
Retry now dispatches to the failed operation: a failed explicit assessment is assessed/saved again,
while a read failure only reconnects the observer. A successful read alone cannot clear a failed-save
retry. A focused regression verifies that retry actually invokes the assessment a second time.

The three feature regression suites remain. `HealthStateControllerTest` adds direct race, deletion,
repeated-tap and cancellation cases for the shared behavior. Debug fixtures and Action Center's read
error construction use the explicit read field; timeline's independent state is unchanged.

## C3-02: Explicit observations at construction

`HealthCheck` no longer silently defaults its observation to UNKNOWN. New construction must state
what was observed. The domain's internal `policyHealthCheck` helper checks that a newly produced policy
fact is already consistent with the shared evidence contract. The existing device/network/app policies
use it; no risk threshold, OS-support rule or private-DNS/VPN trust claim changes.

The raw model constructor stays tolerant for storage decoding and adversarial fixtures. Stored known
contradictions are still conservatively normalized on read; unknown codes still fail visibly without
resetting the database. A broad constructor `require` would have damaged that recovery boundary.

`HealthConstructionTest` rejects assessed outcomes with missing/unreadable/informational evidence and
preserves legitimate unassessed/informational facts. Existing policy-preservation tests remain relevant.

## C3-03: Freeze the storage vocabulary before it changes

`StoredCodeCompatibilityTest` contains explicit literal identifiers for persisted check IDs,
observations, outcomes, actions, timeline changes, statuses, severities and URL-history verdict/engine
codes. A source rename or new code now demands a deliberate compatibility review. The test is a fixed
fixture, not generated from today's enum at test runtime.

Current `.name`/`valueOf` encoding is intentionally retained. No renamed value or schema transition is
needed now; introducing a migration solely to rename code would add risk. Future aliases/codecs must
retain the recorded strings or ship a tested migration. Existing Room invalid-code and rollback tests
continue to protect recovery. Nothing maps an unknown stored code to PASS or destroys consent.

## C3-04: Bounded workload and cancellation checks

`HealthRefreshBudgetTest` verifies a cooperative slow provider becomes unassessed while an independent
provider still contributes its observation. Parent cancellation commits nothing and releases the mutex
so confirmed health deletion can proceed. Refresh and deletion remain serialized; providers were not
speculatively parallelized.

The permission-screen regression exercises synthetic 50/200-app reports, scrolling to the last keyed
item, selection identity and filtering. Existing empty-report coverage remains. This is an interaction
contract test, not a device latency, frame or memory measurement. The SMS detector now documents main
safety and cooperative cancellation just as the URL detector documents main safety.

Physical scale measurements remain pending by owner instruction. The coroutine timeout is cooperative;
it does not forcibly interrupt an Android Binder call. Continue to use the workload/measurement protocol
in the assessment before claiming smoothness or a runtime scalability score above the evidence.

## C3-05: Architecture failures now identify the actual configuration

The guard captures the configuration name before entering its nested dependency callback. A forbidden
`debugImplementation` edge reports `debugImplementation`, instead of the dependency's name `data`.
The rejection policy is unchanged.

An SDK-independent `securex.architecture` convention plugin applies the same guard for Gradle TestKit.
Seven cases cover allowed domain/UI/test-fixture edges and forbidden feature, adapter-variant,
production-fixture and benchmark edges. Negative tests assert owner, destination and configuration;
an unrelated build failure cannot masquerade as a successful guard test. CI runs this suite explicitly.

## C3-06: Remove the historical style exemptions

The unbaselined assessment found 2,557 entries in 110 files; the historical baseline contained 6,134
entries. Formatting was performed on workspace staging copies because Windows temporarily held a
mapped source file open. Reviewed copies were applied by atomic replacement. No external lock was
disabled and no unrelated source tree or user cache was deleted.
Later, two obsolete audit-owned test-temp directories were cleared and recreated empty to reclaim
space during the full run. Their source snapshots, init scripts, logs and reports were preserved;
the active verification temp directory and unrelated caches were untouched.

Manual cleanup replaced wildcard imports, shortened overlong test names, wrapped literal lists and
long control flow, and preserved literal strings and security decisions. The formatter's final staged
report has zero entries. The baseline is now empty; the normal gate must confirm the actual source.
SQL/data storage behavior and Arabic/English copy are unchanged. Final counts are recorded with the gates below.

## C3-07: Immutable CI actions and reviewed dependency integrity

Existing action major versions were resolved directly against their official Git repositories and
pinned to commit SHAs. The Gradle JVM setup now agrees with the existing Java 25 daemon criteria;
application bytecode remains Java 17. The wrapper's existing distribution checksum is preserved.

Stable compile/runtime classpaths, ktlint and coverage-tool configurations use strict dependency locks.
The included convention build has its own locks. Transient AGP configurations are not indiscriminately
locked. Gradle verification metadata covers resolved artifacts, including the included build.

`verify_dependency_origins.py` compares checksum candidates with public HTTPS Maven origins. Where
there is no SHA-256 sidecar, it streams the actual artifact and hashes it without saving another copy.
Unavailable origins remain unverified; a mismatch is a failure, not permission to try until something
matches. Eight synthetic negative/positive tests protect these behaviors. This establishes repository
consistency, not publisher identity, absence of vulnerabilities or a certification.

Candidate generation is not the final integrity gate. The final record must identify reviewed coverage,
origin failures and strict-build/negative-probe results. Dependency updates must repeat this process;
never add wildcard trusted-artifact exemptions to silence a mismatch.

## C3-08: Automated assurance without invented device evidence

The domain has a JaCoCo XML/HTML branch report using Java-25-compatible test tooling. It describes the
pure domain suite only, not whole-app, UI or device coverage. The report exposes uncovered decisions;
it does not manufacture a universal coverage threshold or prove absence of bugs.

A pinned API 30 emulator CI job runs the existing startup, installed-permission, navigation/share and
isolated storage suites. It excludes bulk screenshot-capture work. This job's configuration and APK
build can be reviewed locally; a remote successful run is not claimed until it happens.
Its disposable Ubuntu runner enables KVM as documented by the
[pinned emulator action](https://raw.githubusercontent.com/ReactiveCircus/android-emulator-runner/a421e43855164a8197daf9d8d40fe71c6996bb0d/README.md).

Real OEM/permission/Settings routing, network transitions, TalkBack, bilingual/theme/font/window
acceptance, performance and signed/delivered validation remain separate gates. The owner explicitly
chose to defer device work. No score or checkbox substitutes for those observations.

## C3-09: Repeatable local verification and portable evidence

`tools/verify.ps1` provides Focused, Architecture, LockState, Host, Release and DeviceBuild gates. It uses bounded
workers/heaps, the existing low-memory test helper, and an invocation-only test-temp init script.
TEMP/TMP are restored in `finally`; no persistent system environment, pagefile or user memory setting
is changed. It records the actual exit status and timestamps, including failures.

The evidence directory is constrained to the workspace. Separate Host/Release invocations and a
single-use Gradle daemon avoid carrying a large build process into the next gate. Explicit bootstrap
switches distinguish lock/checksum generation from a normal strict validation run.

`collect_verification.py` collects portable test/lint totals, domain coverage counters and APK hashes
without raw tool diagnostics or app content. Raw audit/temp snapshots are excluded by reviewed ignore
rules. Concise results belong under `docs/testing`; historical ledgers should link to dated newer evidence.
The collector preserves warning details and fails on failed tests or lint errors, matching the existing
Android lint gate. Freshness advisories are reported, not suppressed or misclassified as code defects.

```powershell
$env:JAVA_HOME = 'E:/Android/Android Studio/jbr'
$env:GRADLE_USER_HOME = 'E:/Android/gradle-home'
./tools/verify.ps1 -Gate Host -Offline
./tools/verify.ps1 -Gate LockState -Offline
./tools/verify.ps1 -Gate Release -Offline
./tools/verify.ps1 -Gate DeviceBuild -Offline
python -m unittest discover -s tools -p 'test_release_privacy_check.py'
python -m unittest discover -s tools -p 'test_verify_dependency_origins.py'
python tools/release_privacy_check.py
python tools/collect_verification.py --output docs/testing/engineering-repairs-host.json
```

For deliberate dependency updates, use `-WriteLocks -BootstrapVerification` on the required gates,
then `-Gate LockState -WriteLocks` to resolve all selected classpaths even when compilation is up to date.
Review official origins and the lock/metadata diff, then rerun normally with no bootstrap switches.
Do not use bootstrap mode in ordinary CI or treat an online generation run as a strict verification pass.

## Verification and ratings

The normal strict Host and LockState gates passed without generating locks or verification metadata.
The final normal strict release build also passed, including R8 shrinking; its APK is unsigned.
Normal strict instrumented-test and benchmark APK assembly passed too. This is build evidence,
not execution of instrumented tests or performance measurements on Android.
The host reports contain **238 tests in 66 suites**, with no failures, errors or skips. The 15 debug
lint reports contain **zero errors and nine version-freshness warnings**; these are disclosed rather
than suppressed or treated as authorization for untested dependency upgrades. Root style passes with
an empty baseline. Domain coverage is 510/588 branches (86.7%) and 663/677 lines (97.9%); this is not
whole-app coverage or model evaluation.

Eight dependency-origin helper tests and six release-privacy helper tests passed. The actual static
release privacy gate passed. All **1,280 artifact entries** matched official repository sources;
the metadata fingerprint still matches the reviewed file. A deliberately wrong JUnit checksum in an
isolated fixture was rejected by strict Gradle verification. Production metadata and cache bytes were
not modified for that negative probe. Twenty-three generated lock files cover the selected graphs.

See the [repair review](../audits/2026-10-17-engineering-repair-review.md) for the unchanged rubric,
each finding's disposition and the revised **8.4/10 overall** judgment. Architecture, hygiene,
maintainability, reliability, testability, privacy, build integrity and documentation exceed 8.
**Scalability stays 7.5/10** until current-build device timing, memory and frame measurements exist.
The owner deferred that work; no numerical target substitutes for evidence.

The [coordinated validation record](../testing/2026-10-17-engineering-repairs-validation.json)
records final gates and artifact hashes, with [portable host reports](../testing/engineering-repairs-host.json)
and a [shared-tree source manifest](../testing/engineering-repairs-source-manifest.json).
The original assessment remains a dated pre-repair judgment. Remote CI, emulator/device execution,
TalkBack/OEM/lifecycle acceptance and signed/delivered release checks remain pending for this build.

The first focused attempt passed the seven guard, three controller, two construction and two budget
cases. It also caught obsolete debug-fixture field names and an incomplete legacy engine-code fixture;
those were corrected. Failed attempts remain in local logs. Test, formatting and bootstrap attempts
must be distinguished from the final validated source and normal strict dependency verification.

## Teach it back

1. Why does the shared controller receive functions instead of depending on data/domain adapters?
2. Why does successful save not establish a live observer, and vice versa?
3. Why is the raw storage model tolerant while new policy construction is checked?
4. Why must the persisted-code fixture contain literals instead of asking the enum for expected names?
5. What distinguishes a version lock, an artifact checksum and publisher identity?
6. Why is a synthetic 200-app interaction test not a runtime performance benchmark?
7. What changes between bootstrap and strict validation, and why does that distinction matter?
8. Which ratings still need evidence that host tests cannot provide?

## Execution journal and reproducibility lessons

- The full bootstrap build ran debug assembly, tests, lint, style and domain coverage. It failed one
  native SQLite fixture-open operation before the Room migration began. Generated temp file paths
  reached 274 characters. The runner now uses a short workspace temp root, `output/tmp/vt`, rather
  than nesting native test files under a long evidence-directory name. The migration is rerun with
  native SQLite; it is not skipped or switched to a weaker backend.
- The first strict preflight then rejected missing dependency lock state. A failed bootstrap did not
  leave an acceptable successful lock set; the next run must explicitly write locks and pass before
  an ordinary strict run can validate them. Missing locks are not ignored to make the build green.
- Windows checksum generation observed the Windows AAPT2 classifier. The Linux CI classifier was
  separately streamed from official Google Maven and SHA-256 hashed before adding its exact entry.
  The provenance is [recorded separately](../testing/engineering-repairs-linux-aapt.json).
- Official action tags were checked for annotated tags as well as lightweight tags. Gradle Actions
  and emulator-runner use the peeled commit, not the tag-object hash. See the
  [action-pin provenance](../testing/engineering-repairs-action-pins.json).
- The bootstrap report recorded 510 covered / 78 missed branches and 658 covered / 14 missed
  lines. The final host report records 510 / 78 branches and 663 / 14 lines. These counters cover
  the pure domain only; no whole-app percentage is implied.
- Test/benchmark APK construction initially failed while storing a cache entry because the disk was
  full. A later retry with available space passed; no application code or cache policy was weakened.
- A normal strict run exposed missing lock state for an up-to-date model test classpath. Build tasks
  alone do not necessarily resolve every selected configuration. The explicit LockState gate now
  resolves and checks all selected graphs, including the included convention build, regardless of
  task freshness. CI checks this too. No lock file is hand-edited to conceal the missing graph.
