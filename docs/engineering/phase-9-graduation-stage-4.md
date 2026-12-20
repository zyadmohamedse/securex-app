# Phase 9 · Graduation Stage 4

15 December 2026 · [Work order](../graduation/README.md) · [Decision rules](../graduation/decision-rules.md) · [Guided recheck](phase-9-graduation-stage-3.md)

## How to demonstrate the five tabs

1. **Home** — On first use, read what Start covers. After a check, point to the saved time, the first action and any unanswered checks. Open the action and compare its subject with the saved finding. The quick Link, QR and Message tools work independently of the assessment.
2. **Device** — Before scanning, browse visible apps and their permissions. A camera permission alone never creates a warning. After scanning, the dated device result takes the place of the first-use illustration above Check again. Open the result for device settings. App Lock reports selection and service connection. Only an actual challenge on the handset demonstrates enforcement.
3. **Network** — Compare the last saved assessment to the live connection. Switch connections and check that the saved time stays unchanged. A saved rule can exist while the VPN is stopped. Edit a rule, try the traffic shortcut, then undo the draft. The saved selection should return. Undo only discards unsaved edits. Stopping protection is a separate operation. Tools labels unavailable measurements when their service is absent.
4. **Content** — Use a synthetic message containing a link. Tap **Review link separately** and inspect the destination and disclosure before deciding whether to submit. Back out without submitting. Opening the checker does not send that link. The existing history choice still applies to a submitted check. QR, link, message and APK results stay outside health.
5. **Settings** — Open access setup without expanding Help. Follow the camera, app access, network and App Lock links. Check that appearance remains usable after a failed save. Review the deletion scope before confirming with disposable data. Clearing health must preserve the link history preference.

## How the code keeps those claims accurate

- Home selects the lead by stable ID from the shared assessment. Device uses normalized readings. Both retain the original save time. Neither screen calculates a new verdict.
- InternetAccessViewModel compares mode and selected apps with saved rules. Unsaved edits block starting from stale rules and conflicting changes from traffic shortcuts. Discard restores both fields. The service reports its own state. Device rate, permission-dependent totals and foreground observations each have different coverage.
- The message screen passes the extracted link through an app callback. The navigation host holds it in memory until the URL screen consumes it. There is no message body in the handoff, raw route argument or saved draft. External shares have priority. A configured quota request can occur without the link.
- Settings sends callbacks through the app to the owning features. The updated screens reuse Arabic and English resources and shared theme components. No new permission, persistence format, backend, service or model work was introduced.

## Host evidence

The focused tests exercise Home priority and coverage, dated Device results, stopped rules alongside a live connection, draft conflicts and undo, unavailable diagnostics, exact link transfer after a tap, access setup callbacks and retry after an appearance write failure. The Home render comparison resets scroll before measuring each theme. Reviewed selected Arabic and English Home captures and the Arabic Settings capture.

### Verification on 15 December

- Debug assembly, ktlint and debug lint completed successfully. The 16 lint reports contain 23 warnings and 3 hints, including plural resources and Compose conventions. No errors.
- 573 host tests passed with zero failures, errors or skips across core (244), features (246), app (74) and build logic (9). Gradle reused unchanged tasks. The domain JaCoCo report task was up to date.
- Gradle ran offline with strict dependency verification, the repository low-memory and temporary-directory scripts and one worker. App tests ran separately with a fresh 240 MB worker per class. The remaining run excluded that completed app test task. The unavailable directory junction described in Stage 2 required an isolated ktlint working directory. SHA-256 matched all 529 selected inputs. No system memory changes.
- The first focused run caught scroll-dependent theme measurements, an ambiguous text match and an outdated rule description. The corrected tests passed. No detector integration, model metrics or production provider evaluation are included.

## Checks still needed on a phone

ADB listed no connected device. Keep the [Stage 3 walkthrough](phase-9-graduation-stage-3.md) open. Record the phone, Android version and result for each task above.

- Check Arabic and English in both themes, large text, narrow and landscape layouts, reduced motion, TalkBack names, states, touch targets and focus after Back. Verify Settings shortcuts return to the expected place.
- Exercise real camera permission denial and revocation, App Lock challenges, VPN conflict, denial, start, stop and interruption. Verify unavailable diagnostics offline. Use dedicated test data only.
- Repeat external shares, rotate during checks and recreate the process. Verify no stale link or message reappears and no automatic submission occurs. Test deletion independently after restart.
- Stage 5 owns release shrinking, candidate identification, upgrade and clean install checks, participant evidence and rehearsal. No release or usability claim follows from these host tests.
