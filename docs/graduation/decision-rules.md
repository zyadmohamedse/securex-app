# What earns a warning in SecureX?

**20 December update.** The historical table below describes coverage 5. [ADR-0008](../adr/0008-health-coverage-and-storage.md) now includes storage encryption immediately after screen lock. Only an explicit inactive reading raises a finding. The two connection help items are supporting observations. Coverage 6 therefore has 15 IDs, five security decisions and ten supporting observations. With personal Wi-Fi and every other reading available, the report shows four assessed, ten informational and one unanswered. [ADR-0011](../adr/0011-security-navigation-and-action-center.md) places the full timestamped report behind All results and groups history in Settings.

Phase 9 implementation contract · 14 December 2026 · [Delivery checklist](README.md)

The December 14 amendments to ADRs 0008–0011 adopt this target. [Stage 2](../engineering/phase-9-graduation-stage-2.md) implements the shared v5 assessment. [Stage 3](../engineering/phase-9-graduation-stage-3.md) implements the guided recheck. [Stage 4](../engineering/phase-9-graduation-stage-4.md) applies these distinctions across the five tabs. The [handset review](../testing/2026-12-19-scan-output-review.md) records tested paths and remaining gaps. Evidence comes from the [product audit](../audits/2026-12-14-product-assessment.md), [11 policy examples](../audits/2026-12-14-health-exercise.md) and source at 72ba007f. See [Stage 1 tests](../engineering/phase-9-graduation-stage-1.md) for the pre-change baseline.

## Give three different questions three different answers

1. **What did the last check find?** Show one dated action, how many other actions remain, and any unanswered questions. Show a scoped result even when there is no action. No global score, per-tab grade, percentage ring, streak, or green shield for missing evidence.
2. **Is my chosen protection working?** Show the control's actual state and recovery in its workspace. Configuration, running service and observed effect are different facts. A feature the user never enabled is neutral.
3. **What should I do with this item?** Give one decision for this link, message, QR payload or APK, its strongest supported reason, next step and limitations. It never changes the phone assessment.

## Decision table for all 14 stable IDs

“Latest” means observed at the last committed scan. Always show its date and time. A saved observation is never live. Preserve existing normalized evidence, severity and device/network thresholds. Rank is presentation order only.

| Check | When observed | Placement and next action | Proof allowed |
|---|---|---|---|
| SECURE_LOCK | Off | 1 · Set up screen lock in Android | Same check newly enabled |
| WIFI_SECURITY | Open or WEP | 2 · Name the exposure at scan time. Recommend switching to a trusted connection before sensitive work | Report the next default connection reading only |
| USB_DEBUGGING | On | Device review · Ask if still needed. Open developer settings | Same check newly off |
| DEVELOPER_OPTIONS | On | Device review · Explain intentional use. Group with USB under one route, show both values | Verify each independently |
| CAPTIVE_PORTAL | Present | Network help · Explain possible sign-in. Open network settings | Sign-in indication absent at next check |
| VALIDATED_CONNECTIVITY | Validation absent | Network help · Check access. Combine with portal advice when both apply | Android reports validation at next check |
| ANDROID_VERSION | Known | Device information · Show reported version and update guidance | No support inference |
| PATCH_AGE | Valid | Device information · Show recorded age as of check | No invented deadline |
| VPN_STATE | On or off | Network facts · Explain default transport scope | No every-app claim |
| PRIVATE_DNS | Known | Network facts · Offer existing guide | No provider trust claim |
| NETWORK_PROXY | Known | Network facts · Show configuration only | No interception inference |
| APP_PERMISSION_GRANTS | Any count including zero | Device access · Browse grants by app or group | No use, intent or safety inference |
| APP_SPECIAL_CAPABILITIES | Any aggregate | Device access · Label as combined declarations or reported access. Show enabled-only list on explicit app inspection | Missing observation never proves disabled |
| APP_INSTALL_SOURCE | Any count | App details · Report available source information | No publisher trust inference |

**Access example.** A camera-enabled scanner produces zero actions. In the session list show “Camera allowed” and ask “Do you use this app to take pictures?” Offer Android app permissions and explicit reload. A declared listener is metadata. Positively reported enabled notification access merits an optional explanation of readable notifications and a Settings route. Never promote either to malware or require revocation. Keep the December enabled-only filter. A disappeared app means “No longer visible”. Do not persist a per-app decision or infer an app's purpose.

## One projection and one count vocabulary

Extend [ProjectHealthActions](../../core/domain/src/main/kotlin/com/securex/core/domain/health/ProjectHealthActions.kt) with immutable coded sections for All, Device (protection, privacy, application trust) and Network. Input is one committed snapshot plus display scope. No second store. Normalize, validate by ID, deduplicate, filter scope, partition, order, then derive lead, count, rows and Next from that same list. Resolve duplicate issues by latest observation, then higher existing severity, then stable ID. Conflicting duplicate readings are unavailable. Never rely on provider or enum iteration order.

- **Action** counts only the first two rows with a matching latest supported finding. Order lock before Wi-Fi. One action opens detail directly, several open the first with a visible route to all. Device and Network leads can differ from All because their scopes differ. A Network-only action is linked from the combined result and Home, never counted on Device.
- **Review** and **Connection help** have separate named groups. USB before developer options, portal before validation. Count a group once in its own list, retain individual check outcomes. Show both groups on results even beside an action. Without actions, promote a retained actionable concern for recheck first, then missing decision evidence, then connection help or optional review. Never call these additional urgent actions.
- **Previously observed** lists unresolved non-reconfirmed issues with original times and the latest attempt reason. Keep the matching gap in coverage. One row links to the gap, never add them together as two problems. A retained lock concern remains visible beside a fresh Wi-Fi action. Stale help or review stays in its own dated section. Historical only never says “still on”.
- **Coverage** preserves CalculateSecurityHealth totals, including all 14 IDs. Partition each ID once into assessed (pass or warning or failure), context with usable observation but no policy outcome, or unanswered. Context IDs are the last eight rows. Missing, unsupported, failed, no connection and inconsistent observations go to unanswered. PERSONAL and ENTERPRISE show their known type with strength unanswered, even with validated internet. A missing context fact is shown in details without a security alarm. Explicitly list unknown decision checks above the fold. Wi-Fi on mobile data can be described as outside the observed scope only when supported. Never infer the underlying network through VPN.
- Example with all six decision checks assessed and eight context facts available gives **6 assessed · 8 informational · 0 unanswered**. With PERSONAL it becomes **5 · 8 · 1**. A retained Wi-Fi concern adds no assessed outcome. The technical breakdown exposes passed, raw review outcomes and unassessed (context + unanswered). Never label raw review as actions. No observation means no score or pass. If no decision has an outcome, say “No checks could be assessed”. If only context is missing, qualify the result and link the missing details.
- **Attempt state** is independent. Initial load → saved or never checked or read failure with Retry. Preserve an older result visibly dated during refresh. One shared in-flight operation with real progress through save. A failed save shows “Couldn’t save · showing previous check” and Retry, with no new success or changes. On cancellation propagate, release busy and redisplay committed state. A read retry does not scan. After deletion discard all targets and cached health projections. Do not surface an old success on a later launch.

## Compatibility and proof of change

[ADR-0010](../adr/0010-scoped-application-inspection.md) now specifies **health-coverage-5** with Room schema v2 unchanged. Keep all 14 codes, domains and the combined special count. New grant and capability counts always produce LIMITED / OBSERVED_COUNT / NOT_ASSESSED when readable. Missing counts stay unknown. Do not split legacy numbers or turn zero into PASS.

1. Opening a v1–v4 policy record does no writes. Keep its recorded policy, timestamp and original outcome totals in a labeled historical breakdown. Use the new eligibility filter immediately, including on old app warnings. Explain “App access is now informational” when relevant. Never relabel an earlier combined count as enabled. Missing IDs stay unanswered. Show the interpretation version separately.
2. On the next explicit refresh, retain old open app issues under the existing non-PASS rule as dated legacy evidence in details only. Exclude them from actions, review badges, Next and improvement counts, regardless of reconfirmation. Keep retention bounded by check ID. Never emit a clearance or improvement from reclassification. Keep old coded events visible with their original policy and neutral wording. No database rewrite, destructive fallback or synthetic baseline.
3. Keep snapshot and bounded timeline atomic. Unknown, read error, absent and failed checks cannot clear an earlier issue. A supported PASS can end the old coded issue. For network events translate clearance as “At the next check…” with observed facts, never “Router fixed”. Do this also for legacy events. No network identity, precise change time or causal claim.
4. Verify from detail with a transient check ID, originating scope and prior observation. Explain that verification rechecks Device, visible app aggregates and the default connection. Returning from Android only reveals **Check again**. Match the requested run's committed snapshot and same ID, never a timestamp comparison alone. If another scan is busy, show its progress and require a new tap after it ends. Invalidate a target on deletion, lost context or changed baseline. Preserve nonsensitive route on rotation. After process death show the saved detail, never synthesize a success.
5. After the requested save, name the new observation, its time, any remaining limitation and the next scoped action. Recompute Next excluding the current item. If none, return to scoped results with a link to other categories. Never loop back to the same unresolved issue.

| Example | English | العربية |
|---|---|---|
| Lead | Screen lock was off at the last check | لم يكن قفل الشاشة مفعّلًا عند آخر فحص |
| Handoff | Open security settings | فتح إعدادات الأمان |
| Return | Check again to confirm | أعد الفحص للتأكد |
| Confirmed | Screen lock is now enabled | تأكّدنا من تفعيل قفل الشاشة |
| Unchanged | Screen lock is still off | لا يزال قفل الشاشة غير مفعّل |
| Unknown | Couldn’t verify. Last seen off at 10:30 | تعذّر التحقق. كان القفل غير مفعّل عند 10:30 |
| Scope | Wi-Fi security could not be determined | تعذّر تحديد مستوى أمان شبكة Wi-Fi |
| Permission | Camera allowed. This does not show recent use. | الوصول إلى الكاميرا مسموح. لا يعني ذلك استخدامها مؤخرًا. |
| Neutral | No action needed for the checks completed | لا يلزم إجراء بناءً على الفحوصات المكتملة |

Use localized resources, plurals and isolated Latin times/hosts in Android. These examples are copy targets for review.
