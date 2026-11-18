# SecureX — full journey and motion proposal

20 October 2026. A visual review artifact; no Android implementation changes.

## Requested refinements

The full sequence develops the accepted six-screen direction using the consumer research and nine owner-supplied references. Package IDs are removed from the consumer screens. The app row itself offers Manage; it does not require a separate SecureX detail page. One category-level disclosure explains access inline. Optional help and a separately browsable detail reference remain available for review.

The in-app preview uses an explicitly labeled Android boundary illustration in place of an actual Settings launch. A future Android implementation should launch supported app-info Settings directly from Manage, preserve the selected nonsensitive navigation context in memory, and wait for an explicit recheck after return. It must not infer that opening Settings revoked a permission. OEM routes and resolution of the Settings intent require device tests and fallbacks.

## Direct toggles: feasibility

Android's public `DevicePolicyManager.setPermissionGrantState` authority is restricted to device/profile owners or appropriately delegated management apps. Ordinary consumer SecureX has no such authority. An Accessibility UI-automation service is not a permission-grant API: it would introduce broad access, sensitive disclosures, device-specific navigation and failure recovery, plus Play-policy review. A root/ADB-assisted or managed-device edition would be a separately scoped product, not an automatic addition to this privacy-first consumer concept. This batch therefore does not show a functioning cross-app permission switch. The actual switch shown in Data controls refers only to SecureX's own history preference.

- [Android permission-grant authority](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setPermissionGrantState(android.content.ComponentName,%20java.lang.String,%20java.lang.String,%20int))
- [Supported app-info Settings action](https://developer.android.com/reference/android/provider/Settings#ACTION_APPLICATION_DETAILS_SETTINGS)
- [Accessibility API policy](https://support.google.com/googleplay/android-developer/answer/10964491?hl=en)

Checked 20 October 2026. No claim that a public API can jump directly to another app's individual Camera switch on every device.

## Motion behavior

| Surface | Proposed motion | Why | Reduced motion |
|---|---|---|---|
| Page content | 230ms opacity and 12-unit directional translation, easing `.2,0,0,1` | Establish continuity without moving the wordmark/navigation | Instant replacement |
| Onboarding art | Gentle 5-unit illustration float; small separate cards float 9 units | Introduce the feature visually | Static illustration and cards |
| Explicit device/network check | Rotating orbit, subdued spinner, active stage label | Make ongoing work visible without a safety score | Static icon plus readable In progress stage |
| Network facts | Three low-contrast moving connection marks | Distinguish observation flow from a frozen screen | Static marks |
| Check stages | Prior/current/waiting states, with labels as well as icons | Explain the type of work | Same labels; no ornamental motion |
| Preference writes/deletion | Busy label and disabled repeat control | Prevent repeated actions | Same state, no spinner rotation |

The HTML's phase cycle is a timed synthetic demonstration, explicitly labeled outside the phone. **Do not copy its timer into production as check progress.** Android stages must follow real start/completion/failure/cancellation events. Complete only after required persistence succeeds; do not add minimum scan delays or percentages unrelated to real work. Do not automatically resolve findings. Raw input, installed-app inventories and network identifiers must not be retained for animation continuity.

The Motion control pauses all preview animation, including the phase timer. System `prefers-reduced-motion` overrides it. Play journey is opt-in and stops on navigation, interaction or backgrounding. Page transitions cancel on a new page. There are no flashes, zooming navigation indicators or theme-dependent geometry changes. Static PNGs freeze motion; open `index.html` to assess timing. GIFs are optional standalone samples and do not inherit the HTML pause control.

## Visual and implementation boundaries

The SecureX wordmark remains physically left and the X remains gold. Shared components produce Arabic/English and light/dark versions. Broader masthead Settings placement and this proposed shell remain a visual proposal requiring an ADR-0011/design-reference amendment before app integration. No domain policy, INTERNET permission, ML model, new inventory store or security score is introduced.

Network checks remain passive default-network observations. VPN presence, system-reported connectivity and system Private DNS are facts, not provider-trust or whole-traffic protection guarantees. Unavailable Wi-Fi type is reasoned separately. Permissions are observed grants within visible launcher apps, not proof of use/misuse. Installer facts do not establish trust. Newly visible does not mean newly installed. Histories, observations, counts and dates in the images are synthetic.

Original illustration assets and the previous prompt set are reused; motion is authored from native HTML/CSS layers. No new image-generation call was needed for the full batch. The original art was generated with the built-in image tool; see `art-prompts.json`. Brand glyphs are CC0 Simple Icons references; memberships imply no endorsement.
