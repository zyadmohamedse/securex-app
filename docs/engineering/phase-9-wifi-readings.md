# Phase 9 · Reading Wi-Fi evidence

Home and Network both call the passive network provider. Previously the provider
retried a missing capabilities object but accepted one with incomplete Wi-Fi details.
A same-default retry now gives Android one more chance to publish the type. A VPN
can be the default even while a Wi-Fi icon is visible. In that case the app cannot
attribute the underlying radio to the assessed route.

Personal (PSK) and Enterprise (EAP) are useful observations. Neither identifies the
exact cipher. The result now names the family without giving it a green check.
Sign-in status is connection information. The separate live dBm value indicates
radio signal only. For example, −50 dBm is stronger than −80 dBm. Neither value
implies better encryption. No signal value enters storage.

## Verification

Focused tests cover delayed security, denied access, VPN scope, invalid signal
values, and the visible difference between current and saved readings.
On Android 13 the emulator reported an open 2.4 GHz link at −50 dBm.
Home and Network both warned about the open network without a permission
prompt. I reviewed English light and Arabic dark layouts. See the
[field walkthrough](phase-9-field-repair.md) for the result and setup flows.

Still check the Galaxy on protected Wi-Fi, during handover, on cellular and
behind a VPN. Check large text, landscape, TalkBack, rotation and process
recreation. A missing radio reading must never reuse the previous signal.
