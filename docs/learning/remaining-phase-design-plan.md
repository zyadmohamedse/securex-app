# Learning guide — navigation and Action Center planning

Date: 2026-10-08. Historical planning document. Phase 8 implementation followed on 2026-10-10;
see [the implementation guide](phase-8.md). Device/participant validation remains pending.
Read [ADR-0011](../adr/0011-security-navigation-and-action-center.md),
[the roadmap](../ROADMAP.md) and [the validation plan](../testing/navigation-action-center-study.md).

## What changes and why

The UI will organize tools around Device, Network and Content. Home remains the summary/start point;
Actions gathers work worth reviewing. Settings remains reachable from primary screens. This gives
tools a predictable place while preserving shortcuts for frequent URL/QR/SMS tasks.

Information architecture answers "where should the user look?" Software architecture answers
"which part owns this responsibility?" Changing the first does not require rewriting the second.
Device can contain three existing internal health domains without merging their stored identities.
Content remains an individual analysis workflow, outside the health coverage denominator.

## Trace the intended flow

1. An explicit assessment calls existing domain ports and platform adapters.
2. The existing policy produces coded checks/findings and persists the bounded health snapshot.
3. A presentation mapping groups those existing facts under Device or Network.
4. Actions projects the same findings, reasons and times; it does not create another truth store.
5. The app shell opens the approved detail/settings destination through a callback.
6. Returning from Settings changes no finding status. A confirming explicit assessment is needed.

A URL/SMS result follows its existing detector/evidence/verdict flow. Its safe advice stays on the
result and may be shown separately in Actions only while the source is available in memory. Nothing
about a pasted malicious example proves a device-health problem. QR is an input path to URL analysis.

## Concepts to defend

- A projection is a read-only view of existing facts. Copying findings into a second mutable database
  invites disagreement about timestamps, deletion and resolution.
- Unknown is an evidence gap. A failed refresh cannot erase an earlier finding or establish a pass.
- Opening system settings is an attempted action, not proof of completion.
- Saving navigation position does not justify saving raw messages, URLs or app inventories. After
  process death, asking for content again can be the correct privacy-preserving behavior.
- A timeline describes differences between recorded assessments, not continuous monitoring or the
  exact moment a device setting changed. Its bounded storage must share health deletion/transactions.
- Research supports a design hypothesis. Automated tests establish specific behavior; participant
  tasks establish comprehension/findability evidence. Neither creates a validated numeric score.

## Phase work and exercises

Phase 8 builds mapping/navigation, then Actions, then bounded timeline/optional awareness. Phase 9
checks device behavior, safety, accessibility, performance and participant understanding. Phase 10
explains the decisions and reports actual evidence and gaps. Overall scoring stays deferred.
Each implementation phase still needs its own code-tour learning guide and recorded build/test/lint
results; this planning guide is not a replacement or a declaration of completion.

Before implementation, practice:

1. Map each existing health domain to a UI category and explain why Content adds no health checks.
2. Sketch a retained finding after a failed refresh. Show old time and current uncertainty together.
3. Explain why a successful Settings intent must not change OPEN to RESOLVED.
4. Sketch an empty Actions page with five unassessed checks. Avoid a whole-device safety claim.
5. Trace a shared URL through onboarding, tab ownership, back navigation and process recreation.
6. Explain how confirmed health deletion also clears health timeline events while preserving URL consent.
7. Write an Arabic/English task prompt that tests the Content label without mentioning the label itself.

## Honest limitations

Five destinations consume more label space; Content can be vague; moving Settings may hurt discovery.
The protocol explicitly tests these risks. No user study, physical-device test, score validity,
detection improvement or new quality rating is claimed by this planning update.
