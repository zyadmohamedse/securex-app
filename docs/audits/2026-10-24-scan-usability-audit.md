# Phase 9 — scan function, result usability and dashboard audit

24 October 2026. Owner requested a whole-app audit of actual checks, result presentation and
dashboard interaction. Continue existing Phase 9 repairs; no ML implementation, new probes,
permissions, weights, schema, stored inventories or implicit scans. Physical phone checks remain
postponed by the owner. Source/host tests are not participant usability or detector evaluation.

## Method and assumptions

Follow every scan from explicit action through provider/detector, cancellation/failure, result,
next action, storage and return to Home. Preserve ADRs 0008–0011. Confirm source findings with
focused regression tests; make bounded repairs; render actual components in AR/EN light/dark;
build/test/lint/style/release and record remaining hardware/study gaps. No invented quality score.

| Flow | Expected current function | Output and Home contract | Audit scenarios |
|---|---|---|---|
| Home/device assessment | Read configured Android/app/default-network providers; atomically save coded snapshot | Real progress, observation time, coverage, retained findings; Home reflects committed save | First run, pass/review/unknown, failed read/save, retry, deletion, cross-tab navigation/taps |
| Network | Passive default-network facts only | Per-check reading/result, no router/traffic safety claim; global assessment scope disclosed | No connection, VPN, unsupported Wi-Fi, read failure, old finding vs current unknown |
| App inspection | Bounded visible launcher report in process memory | Session report is separate from saved health (ADR-0010); explicit update-overview action may invoke existing full assessment | Partial/empty/failure, cached report, search, grants vs declarations, explicit overview update |
| URL | Parser + local rules; model unavailable | Canonical isolated-LTR host, truthful uncertain/suspicious result, visible next step; independent of phone health | Invalid/long input, rule evidence, no evidence, detector error, edit/cancel/repeated request |
| QR | Camera decode then destination review then explicit URL analysis | Decoding is not a verdict; never auto-open a link | Denial/retry/non-URL, canceled capture, reentry, canonical destination; real camera pending |
| Message | Local language rules + bounded extraction + per-link analysis | Summary and per-link host/verdict/coverage, visible omitted/failed checks; independent of phone health | No links/many links, incomplete analysis, failure, cancellation, replaced input |

## Initial source findings and bounded repair plan

1. **Dashboard mapping:** App privacy currently projects only PRIVACY. APPLICATION_TRUST contains
   special-capability findings but has no tile. Aggregate these existing domains for the app-access
   presentation; do not alter stored domains/policy. Count only open retained issues. Zero assessed
   checks should look unassessed; partial results must say what was checked without green whole-phone claims.
2. **Cross-tab task feedback:** RunSecurityHealthRefresh is a singleton serialized runner, but
   progress callbacks/HealthStateController busy flags are feature-local. A refresh can look idle
   in another tab and accept a redundant queued refresh. Expose transient execution progress from
   the same runner, consume it in existing presentation controllers, and test coalescing/busy/error
   behavior without introducing another stored health truth.
3. **App inspection vs saved overview:** ADR-0010 explicitly says "Its explicit inspection does not
   save health." Preserve that contract. Offer a separately labeled, explicit update-overview action
   using the existing assessment runner and source of truth, with real saving/failure feedback.
   No raw app identities are added to persistence, and inspection itself stays foreground/session-only.
4. **Historical guidance:** Home's retained next-step row lacks the finding observation time while
   its page header shows the latest assessment. Show when the finding was observed; unknown/latest
   reads must not imply a historical network issue belongs to the current connection or is resolved.
5. **Content lifecycle:** Audit stale completions after edit/cancel and repeat input. Add guards
   where required. Keep actual verdict policy and local-rule coverage; do not fabricate a clean result
   or persist a content summary merely to recolor Home. Content remains a separate on-demand tool.
6. **Result readability/semantics:** Check progress/saving vs saved, first-result visibility,
   retained/partial/error explanations, accessible announcements and large-text reflow. Fix confirmed
   presentation defects; do not add simulated scan timers or cosmetic percentages.

## Validation record

25 October host gate: debug application and instrumentation APK builds, all unit/Compose tests,
lint and ktlint passed. 331 tests across 91 suites, zero failures/errors/skips. Release/R8 and static
privacy evidence are recorded separately in the output package once complete. Twenty representative
AR/EN light/dark result/progress/failure renders were generated from actual native components with
synthetic state; selected images were visually inspected. The ordinary-inspection/explicit-update,
cross-tab progress/failure and unknown/retained/fresh-pass integration paths passed.

Two intermediate verification issues are retained in the logs: a UI test still expected the old busy
CTA label, and a lazy-list test tried to find an item before scrolling it into composition. Both test
interactions were corrected. A further in-progress run compiled tests against an older runner binary
while the shared-failure refinement was being added; the fresh final gate on stable sources passed.

The owner's 25 October review exposed a remaining usability issue: an assessed count was read as a
success count. The [authorized visual follow-up](2026-10-25-visual-scan-feedback.md) starts after this
functional evidence is packaged; numerical coverage is not evidence that the presentation is already
easy for a nontechnical user. No human usability rating or comprehension improvement is claimed.

Production model accuracy, active network attack detection, real camera, hardware lifecycle and human
comprehension cannot be certified by synthetic fixtures or JVM tests. Physical checks remain postponed.
