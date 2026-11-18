# ADR-0017 — Explicit resolver diagnostics

Accepted for implementation under the owner's Network suite request, subject to device acceptance before release. The existing Network endpoint is the only hostname queried. A user confirms each test and the system resolver looks up connectivitycheck.gstatic.com on the current default network. No custom resolver, raw DNS socket, redirects, or address comparison. Default VPN routes are unsupported for this diagnostic until validated. API 26–28 retain passive facts.

Keep lookup outcome and answer count in memory. Never store or display raw resolver addresses. No changes to health scores or history. Captive portal and Private DNS indicators describe Android's current default network. The user can open Wi-Fi settings or the Private DNS guide. DNS success says nothing about the safety of the connection.
