# SecureX documentation

Use this index to find the plan, implementation decisions, and evidence for each area of the
app. Release status is tracked in the [Phase 9 release gate ledger](release/phase-9-gates.md).

## Graduation review

- [Walk through a phone scan](engineering/phase-9-graduation-stage-4b.md) and follow [the decision rules](graduation/decision-rules.md).
- Review [the current URL detector](engineering/phase-url-e8-integration.md) and [optional network measurements](adr/0020-requested-network-measurements.md).
- Compare [19 December scan verification](testing/2026-12-19-scan-output-review.md), [two-phone tests](testing/2026-12-19-stage-4b-phones.md) and the [8 December App Lock checks](engineering/phase-9-design-handset-2026-12-08.md). Each report identifies the version it covers.
- Read the [graduation plan](graduation/README.md) and [design decisions](graduation/stage-4a.md).

Generated galleries, APKs, raw device captures and private research inputs stay outside Git. Historical references to local outputs describe evidence available during development.

## Project and architecture

| Resource | What it covers |
| --- | --- |
| [Roadmap](ROADMAP.md) | Delivery phases, dependencies, and remaining work |
| [Phase 0 master plan](../Documentation/SecureX_Phase0_Master_Planning_Document.pdf) and [Phase 0.5 detection specification](../Documentation/SecureX_Phase0.5_Detection_Threat_Specification.pdf) | Original project planning and detection requirements |
| [Architecture decisions](adr/) | Recorded decisions and their rationale, starting with [module boundaries](adr/0001-architecture-and-modules.md) |
| [Detector benchmarks](benchmarks/README.md) | URL app replay, device measurements and SMS research results |
| [Engineering records](engineering/) | Phase-level implementation walkthroughs and work records |

## Feature guides

| Area | Where to read |
| --- | --- |
| Home and saved assessments | [Home gallery guide](engineering/phase-2-gallery-home.md) · [Health storage decision](adr/0008-health-coverage-and-storage.md) |
| Device and app permissions | [Scoped application inspection](adr/0010-scoped-application-inspection.md) · [Device gallery guide](engineering/phase-3-gallery-device.md) |
| App Lock | [App Lock decision](adr/0013-app-lock-capability-proposal.md) · [Implementation guide](engineering/phase-9-app-lock-extension.md) |
| Network diagnostics and firewall | [Network gallery guide](engineering/phase-1-gallery-network.md) · [Firewall decision](adr/0015-local-app-internet-firewall.md) · [Network suite specification](specifications/network-suite-2026-11-14/index.md) |
| Link, QR, SMS and APK checks | [Content gallery guide](engineering/phase-4-gallery-content.md) · [URL reputation pilot](engineering/phase-url-combined-scan.md) · [APK catalog and benchmark](engineering/phase-9-apk-malware.md) |
| Settings and data controls | [Settings gallery guide](engineering/phase-5-gallery-settings.md) · [Preferences, language and theme](adr/0004-preferences-language-theme.md) |

## Verification and release

- [Phase 9 engineering and handset record](engineering/phase-9-engineering-cleanup-2026-12-07.md)
  covers the recent regression, build, and handset checks.
- [Test records and protocols](testing/) cover device evidence and participant study plans.
- [Audit and repair records](audits/) cover findings, changes, and follow-up evidence.
- [Android CI workflow](../.github/workflows/android.yml) defines hosted build and test gates.
- [Release gate ledger](release/phase-9-gates.md), [signing and tracks](release/signing-and-tracks.md),
  and the [Data Safety draft](release/data-safety-draft.md) cover release preparation.

## Design and history

- Start design work with the [active references and brand kit](../new%20designs/README.md),
  [design rules](../new%20designs/DESIGN-RULES.md), and
  [gallery implementation plan](engineering/gallery-redesign-plan.md).
- See [older design explorations](../old%20designs/README.md) for earlier concepts.
- The [7 December README snapshot](https://github.com/zyadmohamedse/securex-app/blob/2401ae69df605c6878e5f5bdd4f905619fc0d92f/README.md)
  contains the dated notes from the previous README.
