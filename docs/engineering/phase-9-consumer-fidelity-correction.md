# Phase 9 — reference fidelity correction

22 October 2026. The owner challenged the first consumer port against the actual
`consumer-journey-full-2026-10-20/index.html`, revision `icon-lock-7`. This is a
correction within Phase 9; it does not start another roadmap phase.

## What the recheck found

The first port shared the palette, illustrations and general navigation, but it
was an approximation. Passing behavioral tests and five content-only host render
families did not establish visual fidelity across the reference. The earlier
delivery should not have implied that every area was already an exact match.

The audit renders the current HTML itself, rather than relying on old generated
boards: **61 states × two languages × two themes = 244 reference captures**.
`tools/audit_consumer_native_fidelity.mjs` records their component rectangles and
screen inventory in `output/consumer-fidelity/reference-audit.json`.

## Corrections and implementation details

| Area | Mismatch found | Correction |
|---|---|---|
| Shared layout | Old 20dp top inset and automatic section-heading padding accumulated gaps | 5dp content top inset, 14dp normal gaps, 76dp header; headings use their enclosing layout |
| Home | Missing utility captions/status symbols; oversized headings and unrelated rows | Captioned tool cards, compact paired heading, observation status row, clock markers, scan orb, coded-storage caption and retained-observation strip |
| Scan controls | Single generic ring and line arrow | Concentric solid/dashed marks, reference chevron, one asymmetric gold surface |
| Device | Refresh hidden inside Protection; generic disclosure symbols; no separate facts group | Refresh outside collapsed sections; Lock/Eye/Apps symbols; facts/coverage inline; real observations remain repository-owned |
| Permissions | Large scan control first; large icon strip and all secondary types at the same level | Category-led layout, three compact app icons in the header, Other access types, refresh below groups; unassessed counters remain dashes |
| Content | Paste/Clear/QR navigation rows and floating field labels | Two sibling utility buttons, explicit field label, accent-selected workspace tabs, scan before compact privacy copy; tool switching remains app-owned |
| QR permission | Generic tinted warning and oversized fallback rows | Reference-style white icon/title/rationale card, ordinary request control, compact Android Settings fallback and secondary paste action |
| Settings | Language stacked full width; review area behind another parent fold | Inline language row, compact Appearance card, direct grouped review projection, history inside Data, separate coded health timeline |
| Network | Three unrelated icon tiles, per-fact cards and a large routine storage paragraph | Two-endpoint scope illustration, divided fact rows in one surface, compact storage caption; coverage and historical-warning semantics remain |
| First launch | Different wording and sequence; progress above the art; action flowed with body | Approved welcome copy and three benefits/access/privacy steps, decorative icon chips, progress and action footer; small/large-text layouts scroll |
| App Lock | Generic method chips; halo before target identity; 288dp grid | Separate selected method cards, target/halo/title order, breathing contour, 200dp pattern, garnet connectors, underlined keypad and visual reset steps |

No new risk policy, permission, detector, storage schema or cross-feature dependency
was needed. UI slots wire independent feature panels together in `app`; they do
not let features depend on one another. The Action Center remains a read-only
projection of retained findings. Critical findings remain visible outside folds.
App access now retains Device's navigation bar/selection, including when entered
from Home. ADR-0011 records that ownership and the coded Device Back parent.

The existing large `AppLockScreen` remains a stateless stage dispatcher: each branch
formats the same state/action contract. Halo, method choices and credential input
are separate components; authentication, throttling and persistence remain outside
the renderer. This is a cohesive size exception to the file/function review prompts,
not permission to add security logic to composables.

## A regression the smaller pattern exposed

`LockSecretInput` previously emitted several sibling layouts. Its caller normally
stacked those siblings, but rendering it alone stacked controls over the pattern:
the smaller first node landed under Clear. The physical-order/click test caught
the missed callback. One explicit Column now owns the input, Clear and hint.
The fix preserves physical LTR pattern coordinates and accessible tap alternatives;
it does not change credential processing, throttle, recovery or persistence.

Anchored introduction buttons are tested directly; the large-text branch is tested
through scrolling. Permission tests scroll the lazy list to the relocated refresh
before checking busy semantics. Tests still check the real callbacks and disabled
state rather than bypassing them to obtain green results.

## How to review the evidence

`output/consumer-fidelity/index.html` pairs the approved HTML with fresh native
renders. The app-level captures include the actual shared navigation shell, with
stateless debug fixtures instead of repository, detector or camera operations.
App Lock captures use its real fullscreen composable. Network's additional host
captures are content-only and explicitly labeled. Earlier content-only images are
preserved under `output/consumer-fidelity/before` for provenance.

An unassessed native fixture will not contain the HTML's illustrative Facebook
inventory, VPN report or two findings. Source preview/simulation buttons must not
become fake working controls in production. Android credential/biometric dialogs
and permission handoffs remain native system UI. The physical-left wordmark in
both locales follows the explicit repository contract despite the HTML's English
logo-right experiment. Real Android insets replace the HTML's illustrative bars.

This evidence supports the corrected shared layouts and the states captured; it
does not prove every one of the 61 reference states is pixel-identical on a phone.
The review lists states without a paired native render instead of implying coverage.

## Verification and remaining acceptance

Final gate, report totals, APK hashes and privacy-check evidence are recorded in
`output/consumer-fidelity/summary.json`. Intermediate cancelled/failed runs are
diagnostics, not successful validation. The earlier port's test totals must not be
substituted for this round's final gate.

The final full gate passed on 22 October: debug and release/R8 builds, host tests,
domain/model/testing/security/architecture checks, Android lint and Kotlin style.
It took 22m 35s (395 tasks executed, five from cache, 1,176 up-to-date). Current XML
reports contain **287 tests in 81 suites, zero failures/errors/skips**, including
up-to-date reports. Static release privacy checks passed. The review packager
verified 64 native captures at 390 × 844, their four locale/theme counterparts,
both packaged font licenses and final APK hashes before writing the comparison.
The distinctly named installable build is
`output/consumer-fidelity/SecureX-design-fidelity-2026-10-22-debug.apk`.

Physical-device acceptance remains required: real status/navigation insets,
Arabic/English, both themes, font scaling, narrow/landscape, IME, TalkBack, rotation,
camera and Settings returns, App Lock interception/biometrics and OEM lifecycle.
Host renders do not establish detection quality, frame rate, Play eligibility or a
usability winner. Do not declare universal exactness while that evidence is missing.
