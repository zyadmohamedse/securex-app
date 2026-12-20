# Phase 9 · Approved Network design

The Network overview uses a two-column scan summary, a persistent Scan and Options bar, a single firewall control group, and separate Activity and Private DNS entries. The original SecureX color tokens supply both themes. The Options view presents the optional router and HTTPS tests before starting a scan. Existing scan progress, results, consent, and setup guides supply the focused screens.

The Wi-Fi facts come from the default connection's Android transport data. The interface displays Unavailable when a fact is missing or redacted. PSK and EAP are shown as Android reports them. A redacted network name is never guessed, and the most recent scan remains a separate historical result. See ADR-0009.

Manage Apps saves rules and never activates blocking. Saving while off persists the rules with blocking disabled. Saving while on updates the existing firewall. To change modes or clear the final blocked app, first turn blocking off from the overview switch. See ADR-0015.

The revised overview uses a shaded Wi-Fi facts column, a single divided firewall card, and one joined gold action bar. At large text sizes the summary stacks and Options uses a labeled icon to avoid splitting its text. The Arabic and large-text English captures in `output/network-firewall/native/` use sample Wi-Fi data. The debug APK and 29 focused Network tests passed. Seven firewall storage and service tests also passed. Phone verification remains open.
