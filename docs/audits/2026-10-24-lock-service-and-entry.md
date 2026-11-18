# Phase 9 — service status and automatic lock entry repair

Owner accepted smooth pattern and appropriate error feedback on the installed 23 October APK.
Requested: investigate enabled-but-inactive service after update; remove redundant authentication
Continue/hint; allow biometric retry during partial PIN/pattern entry.

Plan: preserve actual binding vs Android grant distinction; do not classify onInterrupt (feedback
interruption) as service disconnect. Report launch failures separately, recover on successful launch,
and clear connection only on unbind/destroy. Keep repeated binding callbacks idempotent. Validate
same-package APK replacement without toggling the owner's accessibility grant.

Remove visible Continue only from authentication (setup still needs explicit confirmation). Keep
pattern sequential-node accessibility completion as a custom semantic action. No automatic submit
at four dots: valid patterns have variable length. BiometricPrompt cancellation terminates hardware
scanning; retain explicit, whole-icon retry and guard duplicate/stale prompts. No deprecated sensor
listener, prompt loop, reset of owner settings, credential/permission/schema or phase change.

Validate focused regressions then host/build/lint/release and phone gestures/replacement. Only
synthetic screenshots; human physical-fingerprint retry acceptance remains separate.
