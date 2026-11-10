# SecureX brand kit

## Brand idea

**أمان هاتفك، بصورة أوضح.** The app explains one actionable signal at a time. It should feel calm and capable even when a finding needs review. The interrupted X mark suggests inspection and a clear path through uncertainty. The near-black header creates a stable frame, bright gold highlights the current priority, and garnet gives selected feature actions a distinctive lift.

The identity retains the user-approved `review-v2-ar` home composition: a dark upper field, open signal motif, large Arabic headline, floating status card, quiet white domain list, feature action, and three-item RTL navigation bar. Its colors were subsequently approved as **Black Gold**, with a black icon tile, brighter gold mark, and a garnet supporting accent.

## Ready-to-use assets

| Asset | File | Use |
| --- | --- | --- |
| App icon, vector | [app-icon.svg](assets/logo/app-icon.svg) | Source for app and store exports |
| App icon, raster | [app-icon-1024.png](assets/logo/app-icon-1024.png) | 1024 px review and export source |
| Light wordmark | [wordmark-on-light.svg](assets/logo/wordmark-on-light.svg), [PNG](assets/logo/wordmark-on-light.png) | Light surfaces |
| Dark wordmark | [wordmark-on-dark.svg](assets/logo/wordmark-on-dark.svg), [PNG](assets/logo/wordmark-on-dark.png) | Dark surfaces; approved master appearance |
| Standalone marks | `assets/logo/mark-gold.svg`, `mark-black.svg`, `mark-one-color.svg` | Small identity placements |
| Splash concept | [splash-portrait.png](assets/logo/splash-portrait.png) | Visual reference for platform splash implementation |
| SVG icon set | [icons](assets/icons/) | 25 aligned 24 px line icons |
| Color and sizing tokens | [tokens.json](assets/tokens/tokens.json), [tokens.css](assets/tokens/tokens.css) | Implementation reference |
| Arabic font and license | [fonts](assets/fonts/) | IBM Plex Sans Arabic, Regular and SemiBold |
| Brand board | [brand-board.png](assets/brand/brand-board.png) | One-page review |

Use the rounded black app tile at small sizes and the wordmark where there is room. Preserve the X's broken upper-right to lower-left stroke. Keep clear space at least one quarter of the tile's width around the mark. Gold belongs to the identity and current-priority surfaces; garnet belongs to feature actions and selected accents. Security findings retain their own green, amber, coral, and blue meanings with text.

The approved wordmark pairs a compact Bahnschrift SemiBold `Secure` with a custom geometric X. Use the provided PNG for pixel-identical reproduction; the SVG keeps the text editable and requires Bahnschrift for the same letterforms. UI typography remains IBM Plex Sans Arabic. Owner refinement, 14 October 2026: the X is always gold `#FFC629` in both themes. Only the `Secure` foreground changes for the surface; never tint the whole logo. Earlier garnet-X captures are historical references.

## Color roles

| Role | Token | Hex | Applied to |
| --- | --- | --- | --- |
| Header | `deep` | `#17191C` | Main mastheads |
| Logo tile | `icon_bg` | `#080A0D` | Rounded black app icon background |
| Primary action | `brand` | `#2B3034` | Dark buttons and selected text |
| Brand highlight | `gold` | `#FFC629` | X mark, priority cards, key headings |
| Supporting accent | `garnet` | `#A83C58` | Link-check feature and selected accents |
| Confirmed/healthy | `green` | `#2D8D72` | Positive findings only |
| Information | `blue` | `#4C8290` | Network and coverage information |
| Caution | `amber` | `#D69A29` | Incomplete or review-needed context |
| Review signal | `coral` | `#D97569` | Permission concern, risk context |
| App background | `canvas` | `#F5F4F1` | Screen body |
| Surface | `paper` | `#FFFFFF` | Lists and controls |
| Primary text | `ink` | `#262A2E` | On light surfaces |
| Supporting text | `muted` | `#646B70` | Secondary information |
| Dividers | `line` | `#E0E4E2` | Low contrast boundaries |

Meaning is carried by text and icons as well as color. A result can be `review`, `clear`, `unknown`, or `not checked`; these are distinct states. Never style `not checked` as `clear`.

## Typography and layout

- Default language and direction: Arabic, RTL.
- Font: IBM Plex Sans Arabic Regular 400 and SemiBold 600. Files and OFL license are included.
- Type scale in sp: hero 27, page title 22, section 17, body 13, supporting 11, label 10. Android implementation should use scalable text and avoid fixed pixel heights where text can expand.
- Base visual frame: 390 × 844 dp. Exports are 3× PNGs. Safe areas must adapt to actual device insets.
- Horizontal page margin: 22 dp. Card corner radius: 17 dp; controls: 11 dp; large accent card: 24 dp. Use a spacing scale of 4, 8, 12, 16, 22, 28, 36 and 48 dp.
- Minimum interactive target: 48 × 48 dp. Keep icon-to-label order in RTL: icon at the right edge, copy beside it, forward cue at the left.
- Text aligns to the right inside cards; status and numeric/Latin snippets receive bidi isolation in implementation. Arabic text should never be converted to outlined paths in the app UI.
- Keep the short dark masthead, floating lead card, quiet list surface and bottom navigation pattern consistent. Deep content screens can place one supporting color card beneath the header without changing the shell.

## Navigation and motion

The bottom tabs appear in RTL order: `الرئيسية` on the right, `الفحص` in the center, `الإعدادات` on the left. The active tab uses a dark-gold top stroke (`#9B680A`) plus darker text. A forward arrow points left. A back arrow points right. Use a 150 ms pressed response and approximately 240 ms page change with an ease-out curve; remove nonessential motion when reduced motion is requested.

## Component inventory

| Component | Purpose | Examples |
| --- | --- | --- |
| Dark masthead | Identity, page context, short explanation | Home, permissions, behavior review |
| Gold lead card | Current priority or current task | Home, scan, permissions |
| Grouped domain rows | Four security areas with distinct status | Health overview |
| Tinted information note | Coverage, permission or uncertainty limits | Network, behavior, result screens |
| Primary dark button | Next concrete step | Show details, review results |
| Garnet feature card | Targeted URL action; not a risk verdict | Home |
| RTL bottom tabs | Stable app-level navigation | Home, Analyze, Settings |
| Full-width row with chevron | Drill-down to evidence | Permissions, apps, settings |

Use actual UI components to rebuild the app. These PNGs are design references and the prototype is a clickable flow. Exported SVG icons are deliberately simple 24 px strokes, so Android vectors can map to the same geometry.

## Voice and accessibility

Use direct, useful Arabic: explain the evidence, the limit and the next step. Prefer `يحتاج مراجعة` over a definitive malware label when evidence is partial. Never use color alone to convey status. Provide spoken labels for icons and counts, meaningful focus order from right to left, text scaling, a visible focus indicator and adequate contrast. The large display headline is presentation; critical information is repeated as ordinary text in the content card.
