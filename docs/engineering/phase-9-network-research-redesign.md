# Phase 9 · Network redesign

The UI audit and product-quality study in **Building Better Products with AI**, from the **Clone Hex into E drive** chat, informed this Network-only redesign. The audit showed that a control can look finished while doing the wrong thing. The Network overview therefore gives Scan, Test options, app blocking, and activity independent actions tied to their existing behavior.

The first screen leads with the latest recorded connection result or the invitation to scan. App access has its own heading, protection state, and rule summary. Activity shows the firewall's actual packet count. Additional Security keeps the existing setup guides. Repeated storage and guide notes were removed from the main flow. Firewall activation and optional online checks still explain their effects at consent.

Test options opens the scan panel with router and HTTPS options expanded. Opening it leaves the existing result intact and does not start a scan. Router and HTTPS opt-in remain session-scoped. Existing probes and Android checks supply scan evidence.

## Acceptance

- Open Test options from Network and verify that no scan begins. Enable each optional test and confirm its consent prompt.
- Start a basic scan and verify that its result and corrective actions reflect the actual connection.
- Open app rules, apply a list, and verify on a phone that the displayed rule matches app connectivity. Open Activity and verify the counter describes firewall packet drops.
- Review Arabic and English, light and dark, large text and narrow screens. Confirm phone settings navigation and TalkBack focus on Android hardware.

## Verification

The debug APK and app lint passed, along with all 20 focused interaction tests and two Compose render tests. The render tests cover Arabic at 390 dp and English at 320 dp with 1.6× text, each in light and dark themes. The captures in `output/network-firewall/native/` use synthetic Network data. ADB listed no device, so physical traffic, OS Settings and TalkBack checks remain open.
