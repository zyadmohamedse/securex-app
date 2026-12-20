# Phase 9 · Stage 4B · From phone check to action

18 December 2026 · [Navigation decision](../adr/0011-security-navigation-and-action-center.md) · [App evidence limits](../adr/0010-scoped-application-inspection.md)

## Graduation build verification · 19 December

The latest debug APK installed in place on the Galaxy A15. A fresh check saved 14 observations. The Wi-Fi row displayed the recorded type before expansion, the summary indicated a partial result and Back returned to Home. The [scan review](../testing/2026-12-19-scan-output-review.md) includes the build digest and test scope.

The final integration run also passed 11 App Lock screen tests and one packaged URL policy integration test. The restored App Lock regression checks that selecting an app cannot imply active protection when Android access is off. Android test sources compiled. The URL test used the packaged detector and controlled reputation responses. It did not contact a live service.

## Follow a result

1. Start a phone check on Home. The same three providers attempt five device, six connection and three aggregate app observations. Only the six existing decision checks contribute to the result strip. Two priority findings, two connection-help checks and two optional settings keep their separate meanings.
2. Tap a priority finding, network sign-in, connectivity, USB debugging or developer options. Each uses its own saved ID. Previous observations retain their date. Open and WEP have different instructions. A later unreadable Wi-Fi check cannot establish that the earlier network was fixed.
3. Use Settings or the manual path. A device maker may use a different menu name. Return and explicitly recheck. The app compares recorded readings. A failed read cannot produce a successful verification. USB and developer options show the latest observed state, including when intentionally enabled. During USB phone tests leave debugging enabled.
4. Back to results reuses an immediately preceding full report or replaces detail with the full report. The platform Back gesture returns to the opener. Expand the Android version, patch age, proxy or installer rows for context. The new text never implies that the phone has a pending update or that a proxy is malicious.

## Manual settings

Under All results, expand More phone settings to inspect software updates, screen timeout and automatic time. On Android 37 and above the update shortcut tries the public system update action. Earlier versions open Settings with search guidance. Display and date shortcuts try their specific settings first. Each has a general Settings fallback and an inline failure message if both destinations are unavailable. No shortcut changes a setting or clears a finding.

## Review access without storing an inventory

All results and Findings (All or Device) host the same app review. The app module supplies a Compose slot so neither feature imports the other. The inspector reads its existing session flow. Its last completed report may predate or follow the saved check, including when a new read fails. Read the session caption before comparing counts.

The first two populated permission groups are ordered by number of apps with a reported grant. Ties use the existing category order. Expand for the remaining groups. Tapping a group opens the matching apps. Select an app for purpose, consequences of removing access and Android controls. The special-access row counts each app with a positive enabled observation once. A declaration, unknown grant or missing observation never qualifies. An app may appear in several categories. Review by app also exposes reported installation sources.

The report is limited to visible launcher apps, bounded at 200. A partial read gets its own caption. After process death, Review by app offers explicit inspection. No app names, identities, filters containing user text or full inventories enter route arguments or health storage. Category navigation alone never runs a new inspection. Refreshing the inspector can update the session list. Saving health results still requires an explicit health check.

## Scope decisions

- Keep the existing 14 readings and six decisions. No new score, severity, automatic permission changes, active probes, background scanning, content analysis or model integration.
- Patch age can guide an update check. It cannot prove update availability. Automatic time, encryption status and timeout require separate capability and policy decisions before being graded. A display timeout alone cannot establish a secure lock.
- App Lock and firewall controls remain live tools. A saved health report cannot establish enforcement. The inspector distinguishes newly visible apps from installation history. No persistent inventory comparison.
- No dependency, new permission, schema change or policy migration. The additional typed route selects a view of the existing inspector.

## Host verification

The focused Gradle run (`output/stage-4b/final.log`) exercised Home, permission inspection, saved results, verification, Findings and navigation. 53 tests in eight suites (`output/stage-4b/test-summary.txt`) passed with no skips. The targeted Kotlin style check used the project baseline on 19 files (`output/stage-4b/paths.txt`). The new 28 Arabic and English resource keys match, including placeholders. Both debug APKs have matching signatures (`output/stage-4b/verified.json`). The archive check (`output/stage-4b/archive.txt`) verified the existing APK catalog and all 60 bundled illustrations.

The combined run completed testing and assembly before its constrained lint worker stalled. The separate lint run (`output/stage-4b/lint.log`) passed for the app, Home, security results and permission inspector. The four reports show zero errors, nine warnings and one hint. Issue types and counts match the previous reports. This was a focused debug run, not a rerun of all Stage 4A suites or a release build.

The app review component was rendered with synthetic data in English light (`output/stage-4b/stage4b-en-light.png`) and dark (`output/stage-4b/stage4b-en-dark.png`) at 390 × 844 dp, and in Arabic light (`output/stage-4b/stage4b-ar-light.png`) and dark (`output/stage-4b/stage4b-ar-dark.png`) at 320 × 640 dp and 2× font scale. At large text the count moves below the label. Expansion, collapse and reaching the last action are exercised in each case. These are isolated component renders, not real app inventories or a full handset capture.

## Physical checks · 19 December 2026

[Two separate phone runs](../testing/2026-12-19-stage-4b-phones.md) cover eight methods on the first phone and nine on the second. See the record for the actual journeys and remaining gaps.

## Scan output follow-up · 19 December 2026

The [focused phone review](../testing/2026-12-19-scan-output-review.md) covers the updated Home and Wi-Fi guidance, actual APK selection and live QR decoding. Home projects a single unanswered Wi-Fi strength reading into a router illustration and leads with All results. The secondary action still runs an explicit check. The Wi-Fi hint opens the same report. Expand the row to see what to verify with the network owner. The saved evidence, permissions, scan policy and priority handling are unchanged.

The regression tests exercise the new buttons, evidence disclosure and priority exceptions. For a useful contrast, compare the personal Wi-Fi example with an open network, an unavailable reading and a missing screen lock. An unavailable reading cannot support a claim that encryption was observed.

## Network measurements and result categories

Open All results. Each nonempty group has a number, symbol and label. Three groups share a row at the tested phone width. Text can reflow on narrower screens and at larger font scales. An unanswered reading expands to explain a practical check. Android’s PSK or EAP type is useful evidence even though it cannot determine the exact protection version.

In Network → Tools, discovery shows animated rings only while Android is searching. The result separates this phone from advertised addresses. A quiet search cannot establish the router’s client count. Consult the router app for that list.

The [graduation debug exception](../adr/0020-requested-network-measurements.md) enables the two measurements on validated Wi-Fi after separate confirmations. The public lookup and speed test share no stored state with phone health. An unconfigured release build offers device IPs and Wi-Fi link rate. See the [on-device observations](../testing/2026-12-19-scan-output-review.md).

## When a scan can answer only part of a question

Start with the reading. A phone can report personal Wi-Fi (PSK) without reporting the negotiated WPA version or cipher. All results shows the type on the closed row. When this is the sole gap, the summary says Partial. If Android supplies no type, that label would overstate the evidence. The missing reading stays unanswered. The assessment still has six decision checks and eight informational checks.

Home and basic Network use the same refresh. Android sometimes publishes a default connection before its details. SecureX waits 120 ms and tries each missing object once on the same connection. DNS and proxy use one set of link properties. A changed default network invalidates the snapshot of that network. This adds no network traffic.

Try three cases in the app inspection tests. An empty launcher query can return an empty report. A failed installer lookup can still leave readable permissions. If Android lists apps but none can be read, the inspector fails before publishing a replacement. The refresh records three read errors and the dedicated inspector offers a retry. This prevents apparent zero counts from failed reads. A failed lock read also leaves independent device readings available.

See the [scan reliability review](../testing/2026-12-19-scan-output-review.md#scan-reliability) for measured coverage and device limits.

## Handset and participant checklist

Use the current signed debug pair. Verify Arabic and English, both themes, narrow width, landscape, large text and TalkBack. Check app group to app detail to Back, Android handoff failure, recheck without changes, lost session and the Network filter. Confirm camera, repeated shares, process recreation, offline transitions and real protection flows separately with the owner. Do not weaken the phone to create findings. Record only outcomes with no personal content, identifiers, app lists or screenshots of private settings.
