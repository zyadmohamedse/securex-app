# Reference and research evidence

Date: 2026-11-14. Scope: documentation planning; no production implementation, dependency installation, endpoint deployment or device test is claimed.

## Model handoff provenance

- The owner requested GPT-6 Astra at high effort for the specification.
- `network_spec_astra` was explicitly spawned with `model=gpt-6-astra`, `reasoning_effort=high`, fresh context, to inspect the repository and write the engineering/feature/delivery contracts.
- After a turn interruption, `finish_network_spec_astra` resumed the saved work with the same requested Astra High configuration. It wrote the feature, delivery and handoff files. The Astra agent reached its usage limit during final review, and the parent finished reconciliation and verification.
- `network_sol_readiness` was explicitly spawned with `model=gpt-6.1-sol`, `reasoning_effort=medium`, fresh context, for forwarding/provider research and implementation-readiness review.
- `finish_sol_review` resumes the interrupted review with the same requested Sol Medium configuration; findings and review scope are recorded in IMPLEMENTER-REVIEW.md.
- The parent wrote the permission/Settings and UI companion contracts and reconciles review findings. Do not describe every line as authored by one model.
- Delegation does not change the selected model of the user's current chat. The next implementation and UI passes are separate tasks with explicit handoffs, not completed work.

## Accepted image inventory

Repository-relative paths and SHA-256:

| Path | SHA-256 |
|---|---|
| `output/network-premium-concepts-2026-11-14/01-overview-scan-results.png` | `A4EC5B54C9F8958C553077CED6F54586EB7C2AAAD255F63F799CA535F2BCD022` |
| `output/network-premium-concepts-2026-11-14/02-app-control-traffic.png` | `C18501F20344C9A7E0399C0F59C5B65A65B72E20BEA1CF6A6DE718253502C571` |
| `output/network-premium-concepts-2026-11-14/03-tools-devices-options.png` | `9AC644612697FE614D19B59BB10AEAB040A838A581A698212141C312753B8EC4` |
| `output/network-premium-concepts-2026-11-14/04-speed-ip-dns.png` | `77F0F1662F3DA8F86DB53361DF329FBFA785909EC8CFAEA5DF923AB2BC11A0B9` |

Images were generated with the built-in image-generation tool; prompts are preserved at `output/network-premium-concepts-2026-11-14/PROMPTS.md`. They show illustrative data, not detection or performance evidence. Header changes in UI-REFERENCE-CONTRACT.md supersede the gear and repeated title in these images.

## Repository research

- Inspected current network health provider/policy, active gateway/HTTPS probes, discard VPN service/controller/rule store, app list/view model, Network route and UI, onboarding and Settings navigators.
- Read applicable architecture, consent, passive network, explicit probe, firewall and navigation ADRs.
- Confirmed minSdk 26, compileSdk 37 and targetSdk 36 from `build-logic/convention/src/main/kotlin/com/securex/buildlogic/SecureXBuildConfig.kt`.
- The working tree contained substantial pre-existing changes. Do not reset, stash, delete or claim ownership of those changes.
- This task's new documentation is confined to `docs/specifications/network-suite-2026-11-14/`.

## Platform verification

Used public Android documentation and candidate-library/provider primary sources; links and research caveats appear in the relevant contract files.

Locally inspected public SDK signatures using JDK `javap` with `E:/Android/Sdk/platforms/android-37.0/android.jar`:
- Settings includes application details, notification/channel, Wi-Fi, wireless, VPN and location Settings actions.
- It does not include a public `ACTION_PRIVATE_DNS_SETTINGS` constant.
- ConnectivityManager includes `getConnectionOwnerUid` but not public `startCaptivePortalApp`.
- VpnService includes `prepare` and supported `protect` overloads.

This confirms API surface only. It does not prove Settings routing on a particular OEM, successful VPN enforcement, performance, accurate app attribution, discovery completeness or provider behavior.

## Verification scope

Documentation review checks internal links, exact file targets, reference existence/hashes, cross-document policy consistency and implementer readiness. Android build/test/lint/release checks are not required to validate prose and are not represented as run by this task. They remain mandatory for each later code slice in DELIVERY-ACCEPTANCE.md.

There is no “deployment ready” claim. Remaining evidence includes endpoint deployment/retention, dependency and release-artifact verification, Android device tests, forwarding failure recovery, routing/UID/privacy checks, native visual fidelity and accessibility.

