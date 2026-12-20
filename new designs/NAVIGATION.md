# Screen architecture and routes

> Planning update, 2026-10-08: [ADR-0011](../docs/adr/0011-security-navigation-and-action-center.md)
> supersedes the historical three-tab shell below. Implemented Phase 8 primary destinations:
> Home / Device / Network / Content / Actions, with Settings accessible on primary screens and Home.
> Device groups existing device/privacy/app-trust pages; Network retains passive scope; Content reuses
> URL/QR/SMS; Actions projects existing findings. Overall scoring remains deferred. Existing PNGs,
> `screens.json` and clickable prototype are unchanged historical proposals, not updated app behavior.
> See [ADR-0011](../docs/adr/0011-security-navigation-and-action-center.md) for the current route/code tour and evidence gaps.
> Device/participant acceptance is pending; no user-tested improvement is claimed.

All 36 screens can be reached from the welcome screen through the hotspot links in the [clickable prototype](prototype/index.html). Every screen has an exit route. The bottom three tabs give persistent top-level movement once setup is complete.

```mermaid
flowchart RL
  W[أهلاً بك] --> S[إعداد البداية] --> H[الرئيسية]
  H --> O[تفاصيل الأمان]
  O --> F[الفحص الشامل] --> FC[ملخص الفحص]
  O --> P[الخصوصية] --> PER[الأذونات] --> PD[تفاصيل الإذن]
  P --> APP[ثقة التطبيقات] --> AD[تفاصيل التطبيق]
  P --> B[مؤشرات السلوك] --> BR[نتائج المؤشرات]
  O --> N[الشبكة] --> NP[إذن الشبكة]
  O --> FE[دليل الأمان] --> ART[مقال]
  H --> A[الفحص]
  A --> URL[فحص رابط] --> UR[نتيجة الرابط]
  A --> QR[مسح QR]
  A --> SMS[فحص رسالة] --> SR[نتيجة الرسالة]
  H --> SET[الإعدادات]
  SET --> LANG[اللغة]
  SET --> DATA[الخصوصية والبيانات]
  SET --> HIST[السجل المحلي]
```

The diagram shows the main routes. Additional cross-links connect an issue to the relevant permission, app detail to timeline, uncertain result to an explanation, and score explanation to the health overview. `screens.json` is the full interaction map.

| Area | Screens | Main path |
| --- | --- | --- |
| Onboarding | `welcome`, `setup` | Welcome → setup → home |
| App shell | `home`, `analyze`, `settings` | Three persistent RTL tabs |
| Overall health | `full_scan`, `scan_complete`, `health_overview`, `security_score`, `issue_detail`, `device_protection`, `timeline` | Home → all domains → scan / details |
| Permissions and privacy | `privacy`, `permissions`, `permission_detail`, `app_trust`, `app_detail`, `behavior_scan`, `behavior_result` | Health → privacy → permission or app indicators |
| Network | `network`, `wifi_permission` | Health → network → permission explanation |
| Link and message analysis | `url_input`, `qr_scan`, `url_result`, `sms_input`, `sms_result`, `uncertain_result` | Analyze → input → result |
| Awareness | `feed`, `article` | Health → guide → article |
| Settings and data | `history`, `data_controls`, `clear_confirm`, `language`, `appearance`, `capabilities`, `about` | Settings → chosen control or explanation |

## Main paths to review

1. `welcome → setup → home → health_overview → full_scan → scan_complete`
2. `home → health_overview → privacy → permissions → permission_detail`
3. `home → health_overview → privacy → behavior_scan → behavior_result`
4. `home → analyze → url_input → url_result → uncertain_result`
5. `home → analyze → sms_input → sms_result`
6. `home → health_overview → feed → article`
7. `home → settings → data_controls → clear_confirm`

All visible back arrows return to the logical parent. The prototype also offers a page index for review; the app should use only the designed in-screen routes and native back behavior.
