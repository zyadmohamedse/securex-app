# ADR-0020 — On-demand speed and egress measurements

26 November clarification. The Public IP screen can show local interface addresses
from Android's LinkProperties without contacting the measurement host. The UI
labels local addresses and internet egress separately. Retain local addresses in
screen memory and clear them on a default-network change.

26 November 2026. The owner requested the gallery's speed and public-IP tools. The Android app permits these requests only to a fixed owner-controlled HTTPS host supplied at build time. The deployable service uses the existing versioned protocol. Builds without an approved origin report the service as unavailable.

Show the host and the exchange before each run. The operator receives the request's public IP and connection metadata. Speed uses generated test bytes with 24 MiB download and 8 MiB upload limits. Public IP returns the address seen for the request with optional ASN, ASN organization, and country. That organization describes the egress network. The country is IP-based and approximate. Neither value requires Android location permission.

Use the validated default network and its connection factory. Exclude VPN routes. Discard results if the selected network changes or the user leaves. Keep measurements in memory. The tools do not affect the stored health assessment.

A deployer supplies the fixed origin and owns hosting quotas, abuse limits and logging configuration. Verify the deployed service and the Android flow before enabling it in a distribution build.
