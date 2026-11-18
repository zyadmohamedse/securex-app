# Final SecureX UI reference review — 14 October 2026

## Decision and scope

The reference is ready to guide a bounded Compose redesign, subject to the ADR-0011 navigation
amendment and device validation. This pass improves details rather than changing security policy.
The only production presentation change is the shared masthead wordmark: an untinted approved image,
112 × 32dp, physically left in Arabic and English, with a gold X in both themes. Existing mastheads
remain dark in both themes, so they correctly use the white-word variant. The black-word variant
is available for light surfaces. The launcher and welcome X already use the identity gold.

An **8.5+/10 UI/UX rating is the owner's acceptance target, not a measured result**. No participant
study was run in this pass. A browser reference cannot justify a numerical score for Android task
success, readability under TalkBack, camera usability, OEM Settings routing or novice comprehension.
The following rubric makes the target reviewable without inventing scores or a usability winner.

## Review rubric

| Aspect | Evidence and judgment | Remaining evidence to justify the target |
|---|---|---|
| Visual consistency | Shared components; identical light/dark geometry; one navigation indicator; fixed wordmark anchor. Strong reference evidence. | Actual Compose geometry and system insets at supported widths. |
| Findability | Five named destinations, Home quick tools, persistent root Settings entry, visible About and short guidance. Clear reference hierarchy. | Novice tree/task testing, especially meaning of Content and Actions. |
| Result comprehension | Coverage, scope, observed time, concise finding and next step precede expandable explanation. No overall safety score. | Users distinguish grant/misuse, unknown/passed and past/current network findings. |
| Action usability | Finding-specific permission and developer guidance; Settings handoff and recheck. | OEM paths, Back ownership and real permission return/recheck. |
| Accessibility/localization | Named 48-unit buttons, labeled inputs, selected states, Arabic/English, large-text/narrow/landscape exports. | Compose semantics, contrast wiring, TalkBack, actual Android font/display scale. |
| Recovery and trust | Cancel/retry, unavailable checks, camera denial, separate deletions and consent boundaries are represented. | Busy/save/cancellation/process-death interaction and accessibility tests in implementation. |

These findings support the design direction. They do not establish a measured 8.5+ rating. Use the
existing [study protocol](../testing/navigation-action-center-study.md) with matched synthetic tasks,
unchanged security decisions and privacy-preserving observations. Predefine interpretation and
navigation metrics; report task denominators and remaining problems instead of converting a small
pilot to a universal score. Apply the same expert rubric to the implemented app after fixing issues.

## Main pages and nested flows

| Family | Final review and refinement | Implementation contract / remaining polish |
|---|---|---|
| Welcome / setup / startup error | One start action, plain explanation, explicit local limits, retry on failed settings read. | Continue only after successful save; preserve off-by-default consent on errors. |
| Home | Device check first, three direct content tools, categorized entries. Added discoverable quick guidance. | Restore assessed state from actual snapshot; no scan merely on launch. Secondary content may scroll. |
| Device / health | Coverage separates assessed, findings and unassessed. Added a developer-specific detail instead of opening screen-lock copy. | Render distinct domain findings, correct Settings action, real observed time; avoid green completion as safety. |
| App review / permission details | Review subset first, aggregate count, search/filter affordances and concise app cards. Document reader now opens camera guidance, separate from microphone guidance. | Classify only supported observed facts. A permission may be useful; explain feature impact. Never infer misuse or granted access from declarations. Search/filter must actually operate in app. |
| Special access | Declaration and enabled observation remain different facts with limits beside guidance. | Missing/denied visibility stays unknown; only supported platform routing. |
| Network / detail / failure | Structured fact cards, default-network scope, VPN limitation, timestamp and retry. Historical finding survives failed refresh. | No active scanning, router trust claim or inferred Wi-Fi behind VPN. |
| Content hub | Three explicit named tools, no inbox-reading promise. | Preserve tool ownership on shares and nested Back. |
| QR permission / camera / decoded / denied / unsupported | One viewfinder, concise instruction, no automatic URL opening, host before analysis, manual-entry fallback. | Live camera preview and insets require real-device work. Illustration is schematic, not a real camera/decodable QR test. Freeze duplicate capture; release camera on exit. |
| URL input / busy / invalid / result | Labeled input, clear/paste, recoverable invalid state, canonical LTR host and uncertainty before details. Fixed paired input IDs/error-label association. | Preserve original URL components. Do not lose raw input on accidental Back; keep it transient, never restore from durable history. |
| SMS input / result / link | Concise message result with extracted links and separate link detail; shared host/verdict component. | Do not hide extraction/coverage limitations or imply every link was checked. No inbox access or raw-text persistence. |
| Actions / finding | Recorded priority, observation time, safe next step; missing coverage separate. Fixed undersized All chip; all filter states now exposed. | Filters must project existing findings, not create new truth or dismiss unknowns. Settings return cannot resolve a finding. |
| Settings / language / appearance | Added visible About. Appearance choice now exposes selected state. Locale preserves reference route/focus; wordmark stays physically left. | Real preference loading/busy/failure/retry; AppCompat locales; System theme remains part of production behavior even though preview compares two explicit themes. |
| Privacy / controls / deletion | Single labeled consent row and separate health/link deletion confirmations. | Actual storage boundaries and serialized writes/deletion; render busy/failure without premature navigation. |
| History / timeline | Clear empty states and bounded local scope; timeline time is observation time. | No new raw history or inferred exact change time; planned capabilities stay labeled until implemented. |
| About / guidance / capabilities | Short plain-language guidance and explicit limits; visible entry points now exist. | Expand teaching only on request; avoid architecture/developer copy in ordinary product screens. |
| Adaptive navigation / system handoff | Reference menu preserves current destination; handoff Back returns to origin. | ADR-0011 update before moving Settings/focusing navigation in app; actual-device insets and back/share tests. |

## Shared finishing rules

- X stays `#FFC629`; never recolor or tint it with status, selection or theme. Keep the original
  letterforms; theme changes the word's foreground only. Logo is exempt from body-text contrast:
  do not use yellow small text on white. Use accessible status/text tokens for ordinary copy.
- Light/dark share geometry. Card/control radii 17/11, selected pill 64 × 32 radius 16; export
  pixels are not Android dp. Text wraps and controls grow; do not shrink translations to fit.
- Primary answer, coverage/scope, destination and relevant next action precede secondary detail.
  Expanded details must remain legible and tested. Do not remove warnings to reduce density.
- All interactive controls need name, role, state and adequate touch targets. Selected filters and
  appearance choices expose their state. Labels/error IDs are unique even in paired comparisons.
- Use meaningful feedback from actual work: no fake percentage, timed scanning animation or automatic
  resolution after visiting Settings. Respect reduced motion; preserve header/footer constraints.
- Direct permission-page routing is platform/OEM-dependent. Prefer a supported targeted route when
  available; explain the fallback steps when only app Settings opens. Do not promise one-tap revocation
  or silently request elevated access. Reference handoffs do not prove platform capabilities.

## Executed reference verification

The final source defines 50 states. The renderer measures all four normal locale/theme combinations;
the interaction suite checks all states' named controls, targets, routes and selected-state attributes,
plus focused navigation, input-label and disclosure regressions. Generated counts and failures are
authoritative in [verification.json](../../new%20designs/redesign-v3-2026-10-12/verification.json) and
[interaction-verification.json](../../new%20designs/redesign-v3-2026-10-12/interaction-verification.json).
Stress checks cover ten critical states in four frames in both languages; they are representative,
not all-state/all-theme stress testing. Manual inspection is representative too, not every pixel.

Sources are reproducible HTML/vector layouts. No AI image generation is needed for exact geometry.
Fixtures do not scan devices, read clipboard, revoke permissions or run detectors. Full Android
redesign remains a separate bounded implementation task. Phase 0/0.5 original-PDF availability and
the ADR-0011/device/participant gaps remain recorded; this pass does not close them.

Final render evidence: **200 normal renders, 100 theme pairs with zero geometry differences,
80 representative stress renders with zero detected horizontal overflow, 30 boards, 27 passing
interaction checks**. All normal logos retain the physical-left anchor and all navigation pills
retain their shared bounds. Inspected Home parity, English camera-permission detail, Arabic dark
QR, English dark URL result and Arabic narrow/large Home directly after export.

Both Android wordmark PNGs are transparent 860 × 225 source images. Pixel inspection found the
same 25,018 fully opaque `#FFC629` pixels in each and zero fully opaque garnet pixels. This tests
the exported artwork, not display hardware color reproduction.

Android `ktlintCheck`, `assembleDebug`, `testDebugUnitTest`, `:core:domain:test`, `:core:model:test`,
`:core:testing:test` and `lintDebug` passed in the combined low-memory run (5m 21s). App and
design-system debug lint reports contain no issues. Commands used offline dependencies, one worker
and the existing low-memory test init script; root style task required `--no-configuration-cache`.
Initial attempts stopped on an unavailable module style task, then style/configuration-cache errors;
only the corrected successful run is counted. Local logs: `output/2026-10-14-wordmark-validation.log`.

New masthead has not been installed/retested on a device in this pass. Prior owner TalkBack evidence
does not validate the newly added logo or its Back placement. No new detector, storage, permission,
navigation destination or full redesign behavior was added to production.

Final action-label review also corrected two preview buttons labeled Open lock settings which
previously opened an explanation first. They now go directly to the Settings handoff. Reason and
details is a separate secondary button; the two paths have focused regression checks. This keeps
fast action available without removing the educational explanation.

`assembleRelease` passed separately in 4m 36s, including `:app:minifyReleaseWithR8`, resource
packaging and release vital lint. Log: `output/2026-10-14-wordmark-release.log`. This confirms host
build/shrinking, not installation, release signing, Play delivery or device usability.
