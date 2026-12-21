# ADR-0019 — Local traffic totals

## Display precision · 20 December 2026

The owner requested shorter numbers. This supersedes the earlier display of exact
byte deltas. Keep counter values and rate calculations unchanged. Format only at
display time. Show B, KB, MB and GB in decimal units, with /s for live rates.
Speed tests keep their conventional Mbps unit. Show whole bytes and whole values
from 10 upward, one decimal for smaller scaled values, and up to two below one.
Remove trailing zeros. Show a positive reading under 0.01 as <0.01. Carry a
rounded 1000 into the next byte unit. Unavailable data remains distinct from zero.

26 November refinement. On Android 12 and newer, prefer counters for the current
default interface when it is a direct connection and the counters are available.
Use labeled device-wide counters otherwise. Never subtract samples from different
counter sources or interfaces. Plot rates from monotonic sample times. Activity keeps
the same short in-memory device sample window and shows its latest entries under
History. Android's app totals can arrive later than the live interface measurements.

25 November 2026. The owner requested working traffic indicators in the Network gallery implementation.

The Overview and Activity screens sample Android's global receive and transmit byte counters while visible in the foreground. Compare two samples using elapsed realtime. Show the resulting network-layer rates and keep up to two minutes of samples in memory. The rates cover all interfaces and may include VPN overhead. They describe current traffic volume and do not measure link capacity.

A user requests the app breakdown from Activity. Android Usage Access requires an explicit system grant. Use NetworkStatsManager only to fetch aggregated receive and transmit bytes for visible apps in the current profile. Query Wi-Fi and, on Android 10 and later, mobile traffic without a subscription identifier. The UI labels the requested time window, Android's aggregation and the scope. One group may cover multiple apps that share an Android UID. Clear totals when leaving the Activity flow or going to the background. Keep raw counters and names in memory. Never collect URLs, destinations, packets, content, or usage events. The rule-blocking service and its discard counter keep their existing behavior.

Device rates and usage totals generate no app-owned network requests. Speed and public-IP diagnostics still require the approved HTTPS measurement operator, and per-destination history requires a separately verified forwarding integration. Review the Usage Access disclosure and Play distribution requirements before release.

## Activity periods

5 December refinement. The optional first-use traffic page offers a shortcut to the
same Android Usage Access control used by Network. It checks the grant on return.
The introduction does not query traffic totals. The chart places real window labels
on its timeline and breaks both traces where Android has no data.

Activity queries Android usage summaries for the selected five minutes, hour or local calendar day. The request uses up to six adjacent windows, with the same Usage Access grant and visible-app scope as the app rankings. Android can estimate across its own collection intervals or report data later. The chart leaves absent intervals blank, and the period totals and app rankings come from the returned windows. The Overview still uses the current device rate while visible. Nothing is persisted.

## Small traffic readings — 9 December 2026

Overview and Activity share the foreground sampler. Live rates use B/s, KB/s, MB/s or GB/s and
Activity displays the exact received and sent byte deltas for the latest valid sample. Counter resets,
counter-source changes and unavailable readings require a fresh comparable pair. Android usage
summaries still supply the independent period and per-app totals. Their labels preserve the exact
byte counts that Android returned. Android may report them with a delay and approximate a selected
window. See the [Phase 9 engineering record](../engineering/phase-9-permission-traffic-2026-12-09.md).
