# SecureX v2 concept package

> Superseded for geometry/localization by [v3 measured references](../redesign-v3-2026-10-12/README.md)
> and [DESIGN-RULES.md](../DESIGN-RULES.md). Retain this package as exploratory rationale, not a
> sizing source for Android implementation.

12 October 2026. Design proposal only; no application code changes or release validation claimed.

Read [the rationale, palette and complete interaction specification](../../docs/engineering/ui-ux-design-spec-v2-2026-10-12.md).
It reviews each major v1 element, explains v2 changes and specifies feature journeys, state/recovery,
motion, accessibility and policy limits. The earlier [research plan](../../docs/engineering/ui-ux-redesign-plan-2026-10-12.md)
provides implementation order and regression gates.

| Board | Screens / states |
|---|---|
| [01 — Home and Settings](01-home-settings.png) | Revised compact shell, immediate tools and grouped Settings |
| [02 — Permissions](02-permissions.png) | Filtered app review and complete guided per-app permission path |
| [03 — Network and Actions](03-network-actions.png) | Observed facts, unavailable facts and historical source findings |
| [04 — Content and result](04-content-result.png) | Whole task tiles and verdict/host/limits/safe advice |
| [05 — QR](05-qr-flow.png) | Contextual permission, live preview and decoded-destination review |
| [06 — Link](06-url-flow.png) | Input, actual busy feedback and uncertainty result |
| [07 — Message](07-message-flow.png) | Input, message/link coverage and expanded link reasons |
| [08 — Device / health](08-device-check-flow.png) | Device tools/preparation, shared refresh and coverage result |
| [09 — Network details](09-network-detail-recovery.png) | Shared refresh, observation limits and failed-refresh recovery |
| [10 — Dark / adaptive](10-dark-adaptive.png) | Dark Home/result and large-text navigation concept |
| [11 — Recovery](11-recovery-states.png) | Camera denial, unsupported QR payload and invalid-link input |

All numbers, app identities, messages, timestamps, QR scene and network observations are synthetic.
Boards depict independent example sessions; do not combine their counts into one device assessment.
App review does not prove unnecessary permissions. QR recognition is not security clearance. Busy
indicators have no fabricated scan percentage. Informational observations do not count as PASS.

Generated raster designs cannot guarantee pixel-identical tokens, exact logos, Arabic resource copy,
48dp targets or scalable layout. Use the provided production assets/token names and this specification
when implementing. Some proposed controls need actual ViewModel/callback work, including cancellation
and QR confirmation; they are not descriptions of already implemented features.

The palette is the existing Black Gold + Garnet family with disciplined roles: graphite light-mode
primary, gold dark-mode primary/identity, sparse garnet feature accents, and separate status tones.
[contrast-pairs.json](contrast-pairs.json) records mathematical selected-pair checks only.
[generation-prompts.json](generation-prompts.json) records exact built-in ImageGen prompts; any targeted
image corrections are recorded in [visual-review.md](visual-review.md).

Settings placement, focused tool shells and large-font navigation need the explicit ADR-0011 update
and device review before implementation. No security policy, domain/storage, module edge or ML changes
are authorized by these image artifacts. See the specification's validation gaps and original study plan.
