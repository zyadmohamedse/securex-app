# Network action repair — 29 October 2026

This candidate is not installed or tested on a phone. The owner explicitly deferred phone
testing because the phone is unavailable. Earlier 28 October screenshots/service checks
belong to the previous APK and cannot validate the new active capabilities.

Final host and Release gates completed successfully. Host reports contain 381 passing tests
in 98 suites, 0 failures/errors/skips; lint has 0 errors, 12 warnings and 2 hints. The Python
privacy-gate negative suite passed 8 cases. Static release invariants passed. These results
apply to source/build behavior, not live gateway or malicious-network detection efficacy.

## Host evidence

- Full build/unit/lint/style gate: `output/network-action/final-host/Host.json`.
- Follow-up gate after cancellation-generation and progress-source repairs:
  `output/network-action/verified-host/Host.json`.
- Release/R8: `output/network-action/release/Release.json`.
- Static manifest/schema/backup/logging gate: `output/network-action/release-privacy.txt`.
- Counts, hashes and exact gate paths: `output/network-action/summary.json`.
- AR/EN, light/dark, AR narrow/large and EN landscape host Compose renders:
  `output/network-action/index.html`. All network facts in these images are synthetic.

Only successful, finished gate reports establish execution; an unfinished/missing report
does not. Adapter doubles do not contact routers/Google and are not attack evaluation.

## Required phone follow-up

| Scenario | Evidence to record | Current result |
|---|---|---|
| Clean install/update without data loss | Correct APK hash, existing preferences/App Lock retained | Pending |
| Router consent declined | No gateway requests, local refresh usable | Pending |
| Authorized owned-network scan | Real sequential service stages and coded results, no credential attempts | Pending |
| Network changed after authorization | No probes on the new gateway; renewed confirmation | Pending |
| HTTPS disabled/enabled | No request without consent; one scoped request after consent | Pending |
| Cancel, repeated taps, page exit, background | Work closes and cannot overwrite the next session | Pending |
| Captive portal, VPN, cellular, IPv6-only/restricted gateway | Appropriate unknown/unavailable states, no invented security passes | Pending |
| Date/trust failure and expected/unexpected HTTPS response | Correct limited guidance without an attack assertion | Pending |
| Actions and return from Wi-Fi Settings | Public controls/fallback work; return never clears a finding | Pending |
| AR/EN, themes, narrow/landscape, 200% font | Controls, disclosures and consent remain reachable | Pending |
| TalkBack, rotation/process death | Labels/state, fresh off-by-default consent and no background restart | Pending |
| Participant comprehension | Understand counts vs safety score and take the appropriate action | Pending |

Do not copy raw banners, network identifiers, inventories, credentials or personal notification
contents into evidence. Collect only bounded coded observations and relevant app-only frames.
