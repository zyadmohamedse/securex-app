# Pending device validation — 2026-10-08

ADB daemon started successfully; `adb devices` returned no devices. `emulator -list-avds`
returned no installed virtual devices. Owner explicitly chose: continue and record device checks
as pending. No emulator images were downloaded; no device results or participant results invented.

Phases 5–6 retain their previously recorded 119 passing JVM tests and successful debug/release/lint
gates. The subsequent Phase 7 regression totals are 144 tests across 43 suites with no failures,
errors or skips; debug assembly, release R8/library verification and root lint passed. Lint has
zero errors and seven dependency-update notices. These local gates do not complete the device or
participant checks below. Full evidence is in `docs/adr/0010-scoped-application-inspection.md`.

| Check | Status and reason |
|---|---|
| Arabic/English, light/dark, narrow/landscape and large text | Pending device; JVM layout/semantics tests provide partial evidence only |
| TalkBack labels, focus order, announcements | Pending device and human observation |
| Real camera permission denial/retry and QR buffer integration | Pending camera device |
| Repeated shares, rotation, background return and process death | Pending Android runtime |
| Open/WEP/WPA3/OWE, VPN, captive portal and private DNS | Pending controllable real networks/API 31+ device |
| Refresh vs confirmed deletion and URL-consent preservation | Automated regressions retained; real-device persistence check pending |
| Phase 7 filtering, profiles, grants vs special access, installer and Settings intents | Pending API/OEM device matrix |
| Counterbalanced A/B comprehension pilot | Pending consenting participants; protocol exists, no winner established |

Run with synthetic inputs/test apps. Record API/OEM/build, locale/theme/font scale, scenario,
expected/actual outcome and redacted evidence. Do not record personal URLs, messages, identifiers
or installed-app inventories. Follow `health-usability-study.md` and `ab-study.md` for study design.
