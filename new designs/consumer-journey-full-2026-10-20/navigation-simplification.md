# Fewer destinations, clearer ownership

Owner-requested refinement, 20 October 2026. Applies to this design proposal, not Android code.

The previous batch treated many facts and preferences as destinations. The revision removes those entries from the image atlas and normalizes their old routes back to the owning page. An accordion, input error or busy state does not add a Back-stack entry by itself.

| Previous destination | Current treatment |
|---|---|
| Actions | Review-actions block within Settings; Home shows a concise next-step disclosure |
| Appearance | Light/dark/system segmented control directly on Settings |
| Language | Native-name select directly on Settings |
| Data controls, history off/history entries, About, timeline | Inline Settings sections; destructive actions retain scoped confirmation dialogs |
| Permission type → app list → app explanation | Type expands in place to app rows; Manage hands off directly; scope/limitations stay inline |
| Individual microphone/location/etc. list pages | Expanded states of one shared access page |
| Special-access list and each capability detail | Inline Device section with per-capability observed/declaration limits |
| Installer facts, newly visible comparison | Inline Device app disclosures; no trust or newly-installed inference |
| Lock/debugging detail, OS version, coverage | Inline Device observations and system actions |
| VPN explanation, unavailable Wi-Fi reason, historical network finding | Inline Network disclosures with observation time and limits |
| URL evidence and extracted message-link detail | Inline result disclosures; canonical host and result remain visible |

Retained contexts are first-launch introduction, the overview and primary areas, access review, selected-content input/results, QR Camera/destination states, a learning exercise, and the explicitly labeled external Android Settings boundary. Some export states share a surface while differing in loading/error/result data. The final image count is therefore not the number of app destinations.

## Dashboard ownership

Home covers device protection, application privacy, default-network observations and selected-content tools. It shows last-observation context and partial coverage, with explicit refresh. No health score, continuous-protection claim or invented monitoring is added. Content checks do not feed into device health. A first-use snapshot does not become an assessed result simply because Home is shown.

## Navigation decision and authority

The owner explicitly requested Home / Device / Network / Content / Settings, with Actions merged into Settings. This supersedes the earlier proposal for a separate Actions tab. The accepted Android baseline remains ADR-0011 until native implementation is authorized and its navigation/design contract is amended. Record this as an owner-approved concept direction, not a silently changed implementation ADR. Source findings, timestamps, coverage, privacy and storage ordering remain authoritative.

## Review evidence

Check `verification.json` for actual layout/interaction results. Tests include the fifth Settings tab, direct theme/language changes without leaving it, in-place permission/Network expansion, consent labels/state, distinct deletion scopes, reduced motion and the four-area dashboard. Android/device, novice-usability and OEM-route validation remain pending. No claim is made that fewer pages automatically proves a usability winner.
