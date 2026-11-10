# Content and state rules

The PNGs show a coherent **example session**: one permission merits review, device protection shows no finding, and the network has not yet been checked. Their content is sample data for evaluating the design. Implementation must replace it with real assessment results and preserve the distinctions below.

| State | Arabic pattern | Visual treatment | Action |
| --- | --- | --- | --- |
| Not assessed | `لم يُفحص بعد` | Quiet neutral/information | Offer scan or explain required access |
| Permission blocked | `نحتاج إذناً لإكمال هذا الجزء` | Blue/neutral note | Explain permission and link to system request/settings |
| No finding in covered checks | `لا توجد ملاحظات فيما فُحص` | Green and coverage text | Show what was checked |
| Needs review | `هناك ما يستحق المراجعة` | Gold priority / amber or coral detail | Show evidence and next step |
| Uncertain | `النتيجة غير حاسمة` | Amber note | Describe missing evidence and safe next step |
| Assessment error | `تعذر إكمال الفحص` | Neutral error card | Retry without changing previous result silently |

Coverage explanations may show only after at least one assessment. Overall health scores/grades remain
deferred under ADR-0011. Before assessment, show the start state and coverage placeholders. Never treat
unknown or denied permission as safe. A scan summary states which domains were checked, skipped or
blocked, and when. The future Action Center retains observation times and unknown state; opening
Settings never proves a finding is resolved. Content verdicts stay separate from device health.

## Feature boundaries

- **Overall scan** groups device protection, visible app permission indicators, app trust signals and network information. It should not claim complete malware detection.
- **Permission review** displays permissions and special access visible through available Android APIs, with the Android version and query coverage in mind. In-app action should guide the user to relevant system controls rather than pretend to revoke a permission directly.
- **Behavior indicators** means facts the app can observe: special access, sensitive permission combinations, install source where available and recent installation/change indicators. It does not mean continuous background surveillance of app usage.
- **URL and QR analysis** are one flow with different input. Results should show reasons and uncertainty. An uncertain result needs a distinct screen.
- **SMS analysis** should use text the user shares or pastes unless a separately justified platform capability exists. Do not imply unrestricted inbox reading.
- **Awareness feed** is bundled offline educational content. It should work with no account or network, and must not visually imply live online updates unless that feature is actually built.
- **History and data controls** describe local data. Clear history needs an explicit destructive confirmation state. Settings must say what remains local and what is removed.

## Copy and localization

Use Modern Standard Arabic with short, action-oriented sentences. Name the signal before the conclusion. When risk is inferred from weak evidence, say `مؤشر` or `يستحق المراجعة`. Include the observed item, why it matters and what the user can do. Keep timestamps, URLs and app names directionally isolated. A later English version should preserve the hierarchy and status semantics, not mechanically mirror Arabic alignment.

## Implementation note

The [prototype](prototype/index.html) tests information architecture, navigation and visual consistency. It has no live scan, QR camera, device API, language change or settings persistence. Those interactions are represented by complete destination screens so product and engineering can review the intended flow before implementation.
