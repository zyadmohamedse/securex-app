# SecureX product assessment for the graduation discussion

14 December 2026 · Android checkout 72ba007f · Evidence and recommendations for discussion

**Decision requested later.** Retire the assumption that every reviewable fact deserves a warning. Keep the five workspaces for now. Give the user a small set of actions they can finish, evidence of the result and convenient access to the rest. Freeze visual implementation until those decisions are settled.

This assessment supersedes the earlier Device-only recommendation to promote an ordinary camera grant on the landing page. The gallery is a visual experiment. Nothing in this report changes production policy, storage, approved navigation or release status.

## What the current app actually optimizes for

SecureX has three distinct kinds of value. A person can **check a condition** such as a missing screen lock, **control a capability** such as an app’s internet access, or **decide what to do with an item** such as a link. A scan is only one entry point. Diagnostics and education help explain those decisions. Their presence alone does not improve the phone.

The strongest promise for the discussion is “SecureX helps you decide what matters on your phone, take a supported action and see what changed.” It does not require proving that the phone is completely secure. A useful result may be “No action needed for the checks completed” or “We couldn’t confirm this.” A user should never have to revoke a useful permission or enable every optional feature to make the app look satisfied.

**Method.** I traced the app shell, current policy and presentation sources, permissions, result paths, existing Android fixture captures and recorded handset evidence. I ran a temporary JVM exercise using the Kotlin domain sources and Home projections. [Reproduction details and output](2026-12-14-health-exercise.md). I did not run a device session, evaluate detector accuracy, exercise external services or test participants. Prior captures are from separate iterations and synthetic cases. They are useful for hierarchy, not a matched recording of the latest APK.

## Findings that should change the product direction

### 1. A normal permission can become the most important warning

The [original specification, page 9](../../Documentation/SecureX_Phase0.5_Detection_Threat_Specification.pdf) explicitly requires context and combinations, separation of ordinary and special access, domain ownership of the decision, and no double counting (A-02, A-03, A-08, A-16). The [9 December repair](../adr/0010-scoped-application-inspection.md) fixed the per-app list. Its enabled-special-access filter requires a positive report from Android. The [saved policy](../../core/domain/src/main/kotlin/com/securex/core/domain/health/AppInspectionPolicy.kt) still counts any tracked grant as an aggregate warning. It combines declared and reported-enabled special capabilities in another warning. The [existing tests](../../core/domain/src/test/kotlin/com/securex/core/domain/health/AppInspectionPolicyTest.kt) protect that behavior.

A camera grant says the app has permission. It does not establish current use, misuse or malicious intent. Android treats [permission grants](https://developer.android.com/training/permissions/requesting) and [indicators of actual camera or microphone use](https://support.google.com/android/answer/13532937?hl=en) separately. SecureX reads the grant bit. It has no basis for a camera-spying claim here. The saved count cannot identify a particular app, permission or reason for use. My previous camera-specific dashboard example implied detail the stored aggregate cannot provide.

There is a revealing self-check. The [manifest](../../app/src/main/AndroidManifest.xml) declares Camera, a launcher entry and the accessibility service for App Lock. The [inspector](../../core/data/src/main/kotlin/com/securex/core/data/health/AndroidAppInspector.kt) does not explicitly exclude the app itself. If Android returns SecureX in the bounded set, its own service declaration can contribute to the special aggregate and an approved QR camera grant can contribute to the ordinary one. Verify this on the demo handset. It is a source-based possibility, not a handset observation. An exemption for SecureX alone would leave the underlying classification problem intact.

**Recommendation.** Ordinary grants belong in App permissions. A declaration belongs in app detail. An enabled special capability belongs in a labeled review list, with an explanation of what access means and why a user might keep it. Promote only a specific, explainable concern with sufficient evidence and a meaningful action. Until there is a validated rule, do not infer intent from a combination, installation source, traffic volume or app label. Avoid prompting users to disable assistive technology simply because it is enabled.

### 2. The current model can open a finding that its own check cannot clear

[Refresh](../../core/domain/src/main/kotlin/com/securex/core/domain/health/RunSecurityHealthRefresh.kt) retains old findings unless the same check passes. This correctly protects against a failed read erasing evidence. Both app aggregates produce WARNING for positive counts and NOT_ASSESSED for zero. Neither produces PASS. A camera grant followed by zero visible grants left Home in review with an earlier unconfirmed item and no clearance event. The [timeline](../../core/domain/src/main/kotlin/com/securex/core/domain/health/HealthTimelineChanges.kt) followed its contract.

**Do not fix this by counting zero as passing.** Revise ADR-0010 and the versioned health policy before changing classification. Stop originating repair tasks from descriptive counts. Keep prior records identifiable as observations under their old policy, outside the current repair queue. Never rewrite them as resolved, silently discard them or generate artificial improvement events on upgrade. Specify migration, downgrade handling, historical rendering, coverage reconciliation and deletion tests. Keep ephemeral app identities outside the saved record. Separate a policy reclassification from a verified change made by the user.

### 3. Different surfaces can give different instructions for the same evidence

- In a simultaneous camera-grant, USB-debugging and open-Wi-Fi example, [Home](../../feature/home/src/main/kotlin/com/securex/feature/home/HomeAssessment.kt) selected the grant aggregate. The [result](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/DeviceAssessmentGallery.kt) selected USB. The first uses severity, time and stable ID. The second uses severity, time and source order. All three were LOW in the existing policy. A sorting tie should never decide the product’s primary recommendation by accident.
- The [Device root](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/SecurityScoreScreen.kt) can say “No action needed” for three basic switches while the broader Home Device row is in review. In [Findings](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/ActionCenterScreen.kt), the headline counts all categories before filtering the list. A Network-only case can produce a nonzero title above an empty Device list.
- [Home’s network projection](../../core/ui/src/main/kotlin/com/securex/core/ui/health/NetworkCheckupProjection.kt) can say “All good” for a personal Wi-Fi observation with validated connectivity and no portal. The [domain](../../core/domain/src/main/kotlin/com/securex/core/domain/health/NetworkPosturePolicy.kt) leaves that encryption assessment unconfirmed. The [Network screen](../../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPresentation.kt) more accurately describes reported encryption. Android’s [validated connectivity](https://developer.android.com/reference/android/net/NetworkCapabilities#NET_CAPABILITY_VALIDATED) indicates connectivity, not trust.
- [Network Overview](../../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkHubScreen.kt) places saved wording and a timestamp alongside live connection facts. The [Network scan](../../feature/wifianalyzer/src/main/kotlin/com/securex/feature/wifianalyzer/NetworkPostureViewModel.kt) runs the shared health refresh before optional session tests. A Network scan can update Device findings and history. Name the full scope before starting or explicitly approve a different refresh contract. Do not introduce independent partial writes casually.

**Recommendation.** Reuse [ProjectHealthActions](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) with one reviewed domain decision for action eligibility and priority. Filter by scope before counting, selecting, showing gaps and choosing Next. Each surface should produce the same lead for the same scope and evidence. Distinguish current, previous, not checked, unavailable and failed to save. A separate live warning about a user-enabled service stopping needs its own evidence and must not silently alter saved history.

### 4. There is a credible improvement loop already

A missing secure lock produced a high-priority finding. A subsequent saved scan with a secure lock cleared it and created a change event. [Issue detail](../../feature/securityscore/src/main/kotlin/com/securex/feature/securityscore/IssueDetailScreen.kt) has Android handoffs and failure handling. It lacks the local completion step. Opening Settings, returning, or tapping a stored-data retry is insufficient evidence.

Offer an explicit full recheck on return. Bind the confirmation to the originating check and successful save. Show **Confirmed**, **Still needs attention** or **Couldn’t verify**. Preserve prior evidence if the operation fails. Offer the next relevant action or Done. Do not assume that the disappearance of a row, cancellation, deletion or unrelated refresh proves success.

For a network change, the same code can emit a clearance after an open network is followed by a WPA3 reading. The app stores no network identity to prove it was the same connection. Say “The latest connection reported WPA3” rather than claiming the earlier router was repaired. For an aggregate app change, never claim that a specific app lost access without a fresh scoped reading.

## Should every tab have a rating?

**No.** Tabs are navigation. The four stored assessment domains are Device Protection, Privacy, Network and Application Trust. Home is a summary. Content is a one-item decision. Settings manages preferences and data. Counting tab scores would duplicate the same health evidence and give unrelated activities artificial weight.

The [14 registered codes](../../core/model/src/main/kotlin/com/securex/core/model/health/HealthAssessment.kt) are not 14 equivalent tests. Only six can currently pass. Two can only warn or remain unassessed. Six are informational in current policy. The [coverage calculation](../../core/domain/src/main/kotlin/com/securex/core/domain/health/CalculateSecurityHealth.kt) is useful for accounting, but dividing passed checks by all codes cannot represent security. In the exercise, adding a camera grant increased assessed coverage from 6 to 7 while adding a warning. Removing it reduced coverage and left a historical review. Even the clean fixture had a partial Device row. A permanent “incomplete” label can teach users to ignore genuine missing evidence.

| Saved domain | Actual evidence | Useful output for a person |
|---|---|---|
| Device Protection | Screen lock, developer options and USB can pass. OS version and patch age are context | Name the highest-priority setting, explain the consequence and offer a check-specific route |
| Privacy | One aggregate count of visible apps with tracked grants | A neutral access inventory with an optional review. No grade for owning a camera app |
| Application Trust | Special capability count combines different facts. Installer availability is informational | Distinguish declared, enabled and unknown. Do not present a trust grade for installed apps |
| Network | Wi-Fi, portal and validation can have outcomes. VPN, Private DNS and proxy are context | Dated connection facts, warnings where supported, and missing evidence separately |

Use user-facing states **Action needed**, **Review if unexpected**, **No action identified in checked items**, and **Not enough information**. Report unfinished checks independently of concerns. Show “3 settings checked · 1 action” only when the three relevant readings actually completed. Keep descriptive facts, limited visibility and uncompleted reads available separately. Never remove an unassessed record from technical accounting just to improve a number. Show improvements as verified events with dates. Never turn an optional control, a declined permission, a content verdict or a failed diagnostic into a health penalty.

[Phase 0, p. 23](../../Documentation/SecureX_Phase0_Master_Planning_Document.pdf), Phase 0.5 D-13, M-11 and M-14, [ADR-0008](../adr/0008-health-coverage-and-storage.md) and [ADR-0011](../adr/0011-security-navigation-and-action-center.md) support explainability and defer arbitrary weights. A future grade would need a defined use, independent evidence, treatment of correlations and missingness, calibrated thresholds, versioning, testing of contradictory cases and user comprehension. It is unnecessary for the graduation demonstration.

## A common language for every workspace

| Evidence | Appropriate placement | What the user should see |
|---|---|---|
| Confirmed setting with a clear correction | Home lead and owning workspace | “Screen lock is off” → Set screen lock → explicit verification |
| Current exposure with an immediate choice | Network and, when sufficiently current, Home | “Open Wi-Fi at last check” → review connection. Preserve time and limits |
| Context-dependent choice | Device details or permission review | “USB debugging is on” → explain when needed. A legitimate development choice is possible |
| Expected grant or declaration | App details | “Camera allowed” or “Declares accessibility support”. Neither implies recent use |
| Sign-in portal or internet not validated | Connection help | “Sign-in may be required” or “Internet access unconfirmed”. Do not claim compromise |
| User-selected protection stopped or failed | Owning control, with a relevant Home notice if reliable | State the affected control and recovery. An intentionally off feature needs no warning |
| Historical concern or failed read | Dated evidence and coverage | “Last seen … Couldn’t recheck.” Avoid present-tense claims |
| Link, QR, SMS or APK result | Current Content task | Lead with the decision, subject, strongest reason, safe next step and scope |

In a conflict, surface a directly supported high-impact action first. Keep a known coverage gap adjacent. Give current and historical items different wording. Within an approved action class use severity, recency and a deterministic tie-break. Keep confidence and observation quality separate from severity. Validate examples before changing thresholds. Do not create a second mutable findings database.

### How the five tabs should work together

| Tab and question | First useful answer | Keep out of the lead |
|---|---|---|
| **Home** · What matters now? | Latest saved assessment time, one next action, remaining actionable count and a meaningful limitation. Direct entry to the owning detail and quick content tasks | A wall of alerts, historical content, raw inventories or the same finding repeated as three problems |
| **Device** · What should I change on my phone? | Device settings and app access, then App Lock status if authorized. Offer manual review before scanning | Ordinary permissions as threats, unsupported OS judgments and duplicate Network warnings |
| **Network** · What is true of this connection? | Separate live connection, last saved observation and actual firewall state. Keep Activity and Tools secondary | Throughput as a safety indicator, a green check for the entire connection or evidence silently moved from a prior network |
| **Content** · Should I act on this item? | Choose or receive an item, inspect the canonical destination or file, give a scoped judgment and one useful action | A persistent tab score or a reassuring result when coverage is insufficient |
| **Settings** · What have I allowed and saved? | Consent, data retention, named histories, service permissions, language, appearance and help | A grade or pressure to enable permissions. Distinguish deleting records from resolving issues |

Keep **Device / الجهاز** for the next test. Add a concise description such as “Phone settings and app access” on first use. Test “Phone / الهاتف” as a findability alternative with tasks involving permissions and screen lock. “Protection” overlaps with Network and Content. The actual naming test should include whether people understand **Content / المحتوى** includes files and messages. Maintain the five current roots. Use direct links to one shared detail and Back to the caller, not parallel copies.

## Feature value and action audit

| Capability | What can genuinely change | Product decision for the demonstration |
|---|---|---|
| Screen lock | SecureX opens Android Security Settings. Android owns the change. A later observation can confirm a secure lock | Lead example. Say exactly which property was confirmed |
| Developer options and USB | Open relevant Settings, explain intentional use, recheck the affected setting | Separate the two signals. Avoid double-counting or demanding all development tools be disabled |
| OS version, patch age and manual guidance | Shows reported facts and how to look for updates | Secondary. No forecast of support or promise of update availability |
| App permissions and enabled special access | Users can inspect visible apps, open Android controls and re-read access. In-memory inspection and saved overview are separate | Show one grant and one explicit review choice. Explain declarations and limited visibility. A grant does not establish misuse |
| App Lock | SecureX manages selection and authorization. Android controls the accessibility service. Service operation and a successful lock challenge matter | Strong optional live example if rehearsed. Selection, service readiness and enforcement are distinct. It is not device encryption. [ADR-0013](../adr/0013-app-lock-capability-proposal.md) |
| Network basic checks and Private DNS guide | Reports current/default connection evidence. Settings can change the connection or DNS choice | Use a scoped before/after connection observation. Keep provider trust and every-app protection out of the conclusion |
| Per-app internet controls | SecureX can apply explicit blocking rules after Android VPN consent. A saved draft can exist while enforcement is off | Strongest direct control demo if rehearsed. Show rule, active service, observed effect on a test app, undo and restored behavior. Android permits [one active VPN service per profile](https://developer.android.com/develop/connectivity/vpn). Disclose conflict before activation. [ADR-0015](../adr/0015-local-app-internet-firewall.md) |
| Traffic and blocked attempts | Helps explain activity and a rule’s effect. Device rates, Usage Access totals and foreground blocked observations have different scopes | Evidence on demand. A busy app is not necessarily unsafe. Lack of attributed attempts proves nothing. [Traffic](../adr/0019-local-network-traffic-totals.md) and [blocked attempts](../adr/0021-foreground-blocked-attempts.md) |
| DNS, HTTPS, gateway and advertised services | Helps answer a specific connection question within supported conditions | Keep opt-in and session-specific. No whole-network safety claim, complete inventory or assumption every service is available. [Network tests](../adr/0014-explicit-network-security-test.md) and [DNS](../adr/0017-explicit-dns-diagnostics.md) |
| Speed and public IP | Explains performance and egress when an approved endpoint exists | Keep under Tools. Do not depend on the service for the core demo. [ADR-0020](../adr/0020-requested-network-measurements.md) |
| Link and QR | Preview host, decide whether to proceed. QR is an input method. Local URL evidence and configured pilot reputation are distinct | Good second story. Make disclosure, lookup unavailability, canonical host and safe next step visible. Never represent a non-match as a guarantee. [Current pilot](../engineering/phase-url-combined-scan.md) |
| Messages | Local evidence rules and extracted links support a decision. The [binding](../../core/ml/src/main/kotlin/com/securex/core/ml/di/DetectorModule.kt) uses unavailable SMS model support | Demonstrate a synthetic suspicious request and independent verification advice. No claim of trained SMS detection or verified sender. [Verdict policy](../../core/domain/src/main/kotlin/com/securex/core/domain/policy/RiskVerdictPolicy.kt) |
| APK | Checks selected file fingerprints, available signatures and declarations. The current [publisher reference](../../core/domain/src/main/kotlin/com/securex/core/domain/apk/ApkInspector.kt) supports Signal’s website distribution | Useful extension. No catalog match cannot establish safety. A declaration is not a granted permission. [ADR-0018](../adr/0018-pre-install-apk-inspection.md) |
| Settings, history and guide | User controls optional redacted link history, local assessment records and preferences | Demonstrate opt-in boundaries. Separate deletion controls and preserve unrelated consent. Keep help near the task without duplicating a warning |

## Visual direction after the decision rules

The Home (`output/home-gallery/ar-light-usb.png`), Device (`output/device-phase-3/native/ar-light-device-root-finding.png`), Network (`output/network-gallery/native/ar-light-0.png`), Content (`output/content-phase-4/native/ar-light-content.png`) and Settings (`output/settings-gallery/native/ar-light-settings.png`) captures suggest unequal visual emphasis. In these fixtures a review action competes with the much brighter scan treatment, Network combines saved and live information, and Settings uses gold to mark selections. In the latest proposal a large shield also gives routine grants a visual importance they have not earned. Preserve the simple list structure where it works. Revisit the decision each illustration communicates.

- Give every result the same reading order. **What happened → which item and when → what matters → what to do → what changed.** Show the reason in one short sentence. Keep the host, serious limitations and action visible. Expand technical evidence and versions. Use real state names and date labels, not tiny unlabeled badges.
- Let the appropriate screen type determine the composition. Home is a short briefing. Device and Network are workspaces. Content starts with input and ends with a decision. Settings is a quiet list of controls. One visual language does not require five identical dashboards.
- Use the SecureX wordmark on the physical left, one type scale, shared geometry and a consistent primary-action treatment. Gold identifies the brand and action. Reserve red for sufficiently serious supported findings. Use neutral artwork for ordinary permissions and informational states. Avoid threat shields, stars and repeated warning icons on routine data. Preserve text and icons so color is never the only signal.
- Show progress only for real work. A completed read and a favorable result are different. Prefer an inline success statement tied to the actual change. Keep the chronology stable across the progress list and result. No implied protection while loading.
- Keep the Arabic text direct and test it at large sizes. Examples include **قفل الشاشة غير مفعّل** → **فتح إعدادات الأمان** → **إعادة الفحص للتحقق** → **تم تأكيد تفعيل قفل الشاشة**. A neutral grant reads **إذن الكاميرا ممنوح**. Historical evidence reads **آخر رصد … تعذّر التحقق مجددًا**.

## Graduation readiness

**Suitable for a focused engineering walkthrough now. A polished end-to-end recording needs a rehearsal on one identified build.** [December handset evidence](../engineering/phase-9-engineering-cleanup-2026-12-07.md) includes a Galaxy A16, navigation, real permission recovery, app recreation and App Lock tests. That is meaningful prior evidence. The [release ledger](../release/phase-9-gates.md) and [Device guide](../engineering/phase-3-gallery-device.md) still distinguish fixture evidence from current-build acceptance. Signing and store declarations are separate from readiness for this discussion.

**Recommended recording narrative, about three minutes.** Use a dedicated test handset with synthetic data and an already prepared example. Do not weaken protection on a personal device for a recording.

1. **0:00–0:45** · Show Home before and after an explicit assessment. State what was checked and identify the first real action. Show why ordinary camera access is informational once policy is corrected.
2. **0:45–1:35** · Open screen-lock guidance, perform an authorized change out of view, return and explicitly rescan. Today use the existing scan entry. Only demonstrate an inline verification control after it exists. Show the new observation and dated history.
3. **1:35–2:10** · Demonstrate one prevalidated reversible control on a test app. Prefer app internet blocking if the VPN handoff and effect are reliable, otherwise App Lock. Show the actual effect and restore the initial configuration.
4. **2:10–2:45** · Share a synthetic item, show the canonical destination and explain the action. Demonstrate uncertainty honestly if reputation is unavailable. The phone assessment remains unchanged.
5. **2:45–3:00** · Show history consent and the scope of local storage. End with the verified improvement. Keep optional network diagnostics, APK details and the longer feature tour available for questions.

**Recording gates.** Rehearse two complete runs on the same APK and handset. Confirm initial and final state, time, permissions and network prerequisites. Check Back, declined permissions, failed saves, offline behavior, repeated share, text scaling, RTL, dark mode and interruption. Keep personal identifiers, notifications and unlock input out of the recording. Use only authorized fixtures. If a branch fails, demonstrate the limitation honestly or omit that branch. Never substitute a board for a live claim.

**Measure what matters before choosing a visual winner.** With matched Arabic and English tasks ask participants to name the most important issue, what remains unknown, and the next action without coaching. Separately record whether they call an ordinary permission malware, confuse a stored rule with active blocking, or believe opening Settings resolved a problem. Also record unnecessary detours and successful verification. Use anonymous counts, no raw content or inventories. A small pilot informs revisions. It cannot prove an overall security grade.

## Decisions to carry into later planning

1. Agree that actionable concerns, routine app access, historical evidence and incomplete readings have separate roles. Decide the migration treatment of old aggregates before editing domain code.
2. Agree on the exact scope of a scan launched from each surface. Keep the shared atomic assessment for now and disclose its scope. Use one deterministic action order.
3. Select the lead verification story and one optional direct control after a handset rehearsal. Hide no critical limitation to obtain a smoother video.
4. Confirm the common output rules and representative examples in both languages before designing the complete screen set again. Treat any phase sequence, numeric score or navigation amendment as a separate decision.

No numerical usability rating, security rating, detector metric, participant result or release claim is inferred by this assessment.
