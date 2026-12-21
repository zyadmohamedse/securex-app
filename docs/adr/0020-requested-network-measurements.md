# ADR-0020 — On-demand speed and egress measurements

## Display precision · 20 December 2026

The owner requested shorter numbers. This supersedes the earlier display of exact
byte deltas. Keep counter values and rate calculations unchanged. Format only at
display time. Show B, KB, MB and GB in decimal units, with /s for live rates.
Speed tests keep their conventional Mbps unit. Show whole bytes and whole values
from 10 upward, one decimal for smaller scaled values, and up to two below one.
Remove trailing zeros. Show a positive reading under 0.01 as <0.01. Carry a
rounded 1000 into the next byte unit. Unavailable data remains distinct from zero.

## 19 December 2026 · Graduation debug exception

The owner approved Cloudflare for the graduation build and one Wi-Fi acceptance run of each tool. When no owner origin is configured, only debug uses the fixed HTTPS host `speed.cloudflare.com`. Release still requires the owner-operated service below. An explicitly supplied owner host takes priority. No automatic fallback to a third party.

Each request sequence requires confirmation. Use the validated default Wi-Fi network without a default VPN. Cancel on departure, reject changed networks and keep results in memory. The operator sees the public address, normal connection metadata and a generic app user agent. No saved health, identifiers, content drafts or device addresses are included in request bodies.

The IP tool reads only the numeric public IP and optional country from a bounded 4 KiB trace at `/cdn-cgi/trace`. The speed tool uses [Cloudflare’s measurement paths](https://github.com/cloudflare/speedtest) with up to five empty HTTPS timing requests, a 4 MiB GET at `/__down` and a 1 MiB generated POST at `/__up`. This estimates a single transfer to the selected endpoint. Timing includes HTTPS overhead. A completed fixed-length upload and an empty HTTP 200 indicate acceptance. Cloudflare provides no byte receipt. Preserve the original strict receipt check on the owner-operated protocol.

Public API availability and limits may change. Reject redirects, unexpected responses, incomplete downloads and invalid addresses. Show partial or unavailable results without assigning a health verdict. Revisit provider terms, logging and hosting before distribution.

## Owner-operated protocol

26 November clarification. The Public IP screen can show local interface addresses
from Android's LinkProperties without contacting the measurement host. The UI
labels local addresses and internet egress separately. Retain local addresses in
screen memory and clear them on a default-network change.

26 November 2026. The owner requested the gallery's speed and public-IP tools. The Android app permits these requests only to a fixed owner-controlled HTTPS host supplied at build time. The deployable service uses the existing versioned protocol. Builds without an approved origin report the service as unavailable.

Show the host and the exchange before each run. The operator receives the request's public IP and connection metadata. Speed uses generated test bytes with 24 MiB download and 8 MiB upload limits. Public IP returns the address seen for the request with optional ASN, ASN organization, and country. That organization describes the egress network. The country is IP-based and approximate. Neither value requires Android location permission.

Use the validated default network and its connection factory. Exclude VPN routes. Discard results if the selected network changes or the user leaves. Keep measurements in memory. The tools do not affect the stored health assessment.

A deployer supplies the fixed origin and owns hosting quotas, abuse limits and logging configuration. Verify the deployed service and the Android flow before enabling it in a distribution build.
