# Usability redesign concepts

12 October 2026. Proposal only; production UI is unchanged.

Read the [research and implementation plan](../../docs/engineering/ui-ux-redesign-plan-2026-10-12.md)
for source findings, platform limits, all-screen specifications, phase order and validation gates.

| Board | Screens | Main change |
|---|---|---|
| [01](01-home-settings.png) | Home / Settings | Compact identity, immediate quick checks, grouped settings and bottom utility entry |
| [02](02-permissions.png) | App review / App detail | Filtered review signals, concise cards, honest guided per-app Settings action |
| [03](03-network-actions.png) | Network / Actions | Observed/unknown fact tiles, historical limits and next actions |
| [04](04-content-result.png) | Content / URL result | Concrete task choices, verdict/host/limits/advice together |

Images are generated design concepts, with synthetic facts, counts and app identities. They are not
device screenshots, detector evaluation or usability results. Exact strings, icon/logo fidelity,
contrast, touch sizes, large-font reflow and supported Settings routes require implementation checks.
The production wordmark must use the approved assets, rather than extracting a generated imitation.

The proposed Settings placement changes ADR-0011's toolbar requirement; the implementation must
explicitly update that decision. Five primary destinations remain. Detail pages omit tabs in these
concepts; ownership/back/share behavior needs validation. The 155 and 12 app counts illustrate a
filtered list, not findings on the owner's phone and not a malware count.

The permissions board correctly offers App Settings and tells the user to choose Permissions.
It does not depict direct permission revocation. Declared capability is not enabled access.
Network facts and content verdicts retain their existing limits; no overall health score is proposed.

Visual review: all four boards must remain readable at native image size. Arabic generated text and
condensed illustrations are illustrative, not approved resource copy. The step illustration on board
02 abbreviates the named microphone selection; implementation follows the complete sequence in the
plan. Board 03's illustrative connectivity wording is not a promise of connectivity or trust; real copy
must say what Android reported. These boards cover eight screens, while the plan covers other families.
