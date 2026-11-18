# GitHub backup update â€” 18 November 2026

## Objective and scope

Update the existing private SecureX application repository from its 2 October
snapshot to the current local application source, tests, documentation, design
references and bundled runtime assets. This is a development backup, not a
production release or a new model-quality approval.

The snapshot includes Device/Network/Content work, local app locking, firewall
and network tooling, APK inspection, Arabic/English UI work, architecture
records, build/verification tooling and the 17 November local E8 URL integration.
README now distinguishes that local integration from pending live Web Risk,
server-backed URL detection, SMS-model integration and remaining release checks.

## Inclusion and exclusions

Commit the current Git-eligible application files, including necessary
`core/ml/src/main/assets/e8` runtime assets and authored `new designs` / `old designs`
references. The roughly 57 MiB design archive contains authored design assets;
it is below GitHub's 100 MiB single-file limit, but may produce a size advisory.

`output/` is generated local evidence: browser profiles, caches, logs, device
captures and previews. It is now explicitly ignored. Existing source/build
ignore rules protect local properties, signing material, build outputs and
private testing material. No excluded local files were deleted.

`SecureX-ML/` remains a separate local Git repository and is excluded from the
app repository. This app backup does not back up ML/SMS experiment source,
raw datasets, model-training artifacts or external-drive data. The app's bundled
E8 inference assets are included because the application requires them.

## Review and verification

- Confirmed the existing GitHub repository is private and its default branch is
  `main`; checked the remote before committing without force-pushing.
- Reviewed Git-eligible file names/sizes and scanned readable UTF-8 files for
  common private-key, GitHub/API-token, AWS access-ID and embedded-credential
  patterns. Two embedded-credential matches were reserved synthetic URL
  redaction/history test inputs, not real credentials. This bounded scan is not
  a guarantee that no sensitive data exists in any arbitrary binary/image.
- Inspected the design ZIP member names for obvious credential/browser-profile
  files; none were found. Its contents are design/documentation asset types.
- Rechecked the actual staged Git blobs for the same common credential patterns;
  all matches were the two reviewed synthetic test inputs. All four bundled E8
  artifact hashes match their package manifest.
- Staged whitespace checks report pre-existing trailing spaces / terminal blank
  lines in bundled references, font licences and a few existing source/docs files.
  These were preserved for this backup; no claim of a clean repository-wide style
  gate is made.
- Ran the existing release-privacy fixture suite: **10 tests passed**.
- Ran the existing dependency-origin verification fixture suite: **8 tests passed**.
- Did not rerun a full Android build, lint, device tests or release validation:
  E: had only about 436 MiB free. These two Python suites do not establish full
  Android correctness. The latest integration guide records previous app checks;
  known repository-wide style violations remain. GitHub's existing CI runs on push;
  its result must be reported separately from successful backup delivery.

Git fetch started automatic maintenance and failed while writing a temporary
457,048,064-byte pack because the disk filled. The fetch completed its branch
lookup; both tips still matched the original commit. After confirming no Git
process was running, only that exact failed read-only temporary pack was removed.
A separate empty `.git/index.lock`, unchanged since 22 October, also blocked
staging. After checking its age/size and confirming no Git process was running,
that stale lock was removed.

Space returned to approximately 436 MiB. Remaining backup Git commands disable
automatic GC/maintenance for their invocation. No source files or valid pack
files were removed; unrelated old temporary objects were left in place.

## Relevant files and reproduction

- `.gitignore`: excludes generated `output/` material while preserving authored
  project/design files.
- `README.md`: current November app status and this guide.
- `docs/learning/phase-url-e8-integration.md`: app integration status and limitations.
- `core/ml/src/main/assets/e8/`: runtime URL-model package required by the app.
- `.github/workflows/android.yml`: existing build/test/lint/release checks on push.

Inspect the current snapshot from the application root:

```powershell
git log -1 --format="%H %ad %s" --date=iso
git status --short
git ls-remote --heads origin main
git ls-files core/ml/src/main/assets/e8
git check-ignore output/ SecureX-ML/ local.properties
python -m unittest discover -s tools -p test_release_privacy_check.py
python -m unittest discover -s tools -p test_verify_dependency_origins.py
```

A commit protects committed content; ignored/uncommitted files still need their
own backup. Restore by cloning the private remote, installing the documented
Android toolchain and setting local SDK properties, then running the documented
build commands. Reproduction of earlier ML training needs its separate source,
data, manifests and environments.

## Delivery record and limitations

The source/design backup commit is
`a059b796cbbd25ff4462a5eb5f1362c1b1dc0939` (`chore: back up current SecureX app
through November 2026`). It contains 1,824 changed files compared with the
previous app commit. After the interrupted tool session, a live
`git ls-remote --heads origin main` check verified that GitHub stored this exact
commit. The local application working tree was clean.

GitHub Android CI run `44277174681` completed with conclusion `cancelled`;
both its `build` and `emulator-smoke` jobs were cancelled. No reason for the
cancellation was established in this backup check. This is not a passing CI
result, and the run was not automatically retried. The 18 lightweight local
fixture tests and model-asset integrity checks are separately recorded above.

This delivery note is a small follow-up documentation commit. Repository backup
success does not mean the deployment detection target or release acceptance
has passed. See `docs/audits/github-backup-delivery-2026-11-18.json` for the
machine-readable source-snapshot receipt.

## Questions and answers

**Does this also back up all ML work?** No. Only app source and its bundled runtime
assets are included; the separate ML/SMS workspace and datasets need their own backup.

**Why keep generated output local?** Browser databases and device/tool diagnostics
can contain private state and are not required to rebuild the application. Authored
design references and reviewed guides are included.

**Is a successful push a passing app test?** No. It verifies remote storage of the
commit. Test/build/device outcomes remain separately recorded.
