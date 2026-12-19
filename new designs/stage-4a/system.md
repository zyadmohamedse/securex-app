# 4A.2 · Component and typography decisions

[Task map](tasks.md) · [Bilingual copy](copy.md) · [State variants](states.md) · [Design rules](../DESIGN-RULES.md)

**Design candidate for review.** Reuse the current identity. Make the observed condition readable first, place a useful action next to it and put secondary evidence below. The system should still work when the result is uncertain, a check cannot be saved or a person declines access.

## Reading order

1. Subject icon with dated context. Keep the physical-left SecureX wordmark, gold X and physical-right root title. Use a single localized Back control on focused pages.
2. Outcome as the heading. One supported consequence when it changes the decision. One prominent next action. The first line must still make sense without color, animation or an illustration.
3. Show remaining priority count and named decision gaps, plus the time of an unresolved previous concern. Keep earlier evidence visually independent of this attempt. Show All results before shortcuts. No score, safety percentage or passed-by-default state.
4. Details carry per-check reasons, counts and prior policy. Settings and Help own general processing and retention explanations. Do not move consequences or permissions away from their action.

## Type and spacing trials

| Role | Stage 4 shared scale | Preferred candidate | Why |
|---|---|---|---|
| Result | Generic title 20sp, condition often 13–15sp | 23sp, English semibold, Arabic bold | Audit example becomes a statement, not a label. Test 22sp and 24sp at the same width before setting a token. |
| Root / focus / section | 20 / 20 / 17sp | Retain | Preserve familiar hierarchy and navigation alignment. |
| Essential reason | Often 13sp | 15sp regular, test 16sp for time-critical warning | Separate consequence from metadata. |
| Row and action | 15sp | 15sp semibold or Arabic bold | Grow the control for two lines. Never reduce text to fit. |
| Time and evidence | 13sp | 13sp regular | Never use eyebrow text for a limitation. Keep navigation 12sp. |
| Destination host | 24sp headline available | Preserve full isolated host. Allow reflow into additional lines | Never truncate the registrable domain, replace exact input or break copy semantics. |

Use Almarai regular and bold in Arabic, IBM Plex Sans Arabic regular and semibold for English. The specimen tests 1.52 and 1.62 line height for Arabic heading and body, 1.32 and 1.50 for English. Align an icon with the top text block in multiline rows. Align adjacent values by baseline in the same script. Center compact controls optically. Check vowel marks, mixed Latin digits, punctuation and the longest joined forms on Android. No per-theme offsets. Existing Content and Network typography overrides need a role-by-role comparison during porting.

Use existing spacing before adding a new token. Compare 4 and 6dp title-to-reason, 10 and 12dp within groups, 20 and 24dp between tasks. Prefer 4 / 12 / 20dp for the first prototype because all three already exist. Keep 20dp outer page margins where the existing shell allows. Use a single 16–20dp inset. Avoid a second card around rows in the same task. Sheet specimens use 18px inset and 12px between examples. CSS pixels are illustrative, never a conversion of Android dp. Use 17dp card, 11dp control, 64 × 32dp selected indicator with 16dp radius and at least 48 × 48dp interactive areas. Retain App Lock’s existing visual switch within its larger labeled target.

## Component selection and reuse

All choices are native Compose adaptations of project assets and patterns. Examples are linked by baseline ID. [Material foundations](https://m3.material.io/foundations) and [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility) are guidance. Reuse only project components and already integrated AndroidX APIs under their existing terms. No third-party artwork, downloaded components, new dependency or inferred license. The sheet embeds the existing fonts for local review. Retain their license files before any redistribution.

| Component | Reference and choice | Required interaction and accessible behavior |
|---|---|---|
| Result | Network open Wi-Fi, B12. Prefer a clear subject and action to a grade dial. | Read dated outcome then reason. A single error takes priority over previous evidence. |
| Progress | B2 and B10. Replace duplicate spinners and status badges with one real stage. | Indeterminate unless the actual operation supplies progress. Announce stage changes politely once. Cancel only when supported. |
| Finding row | 07 and 08. Existing navigation row with one icon and optional trailing cue. | One named target, supporting status, stable route and focus return. No separate tappable chevron. |
| Before and after | 09. Two aligned labeled observations rather than summary paragraphs. | Include dates on day changes, never infer exact change time. Reflow labels above values. |
| Disclosure | 40 and 42. Keep material text in flow with its action. | The footer cannot cover text. Expanded details expose names and expanded state. Cancel restores focus. |
| Mode selector | 29. Use the existing single-choice group with a check mark, short consequence and editable draft. | State changes read aloud. Wrap whole options instead of compressing individual words. |
| Chart | 31. Paired direct labels for a single period, preserve the actual time series for trends. | Include period and units outside the plot, offer a textual equivalent and distinguish absence from zero. No traffic severity. |
| Confirmation | 48. Name target, irreversible consequence and retained data. | Clear Cancel and explicit destructive verb, no double submit. Scroll under large text, focus title first and report failure inline. |

### Controls and states

Use existing semantic colors from [Color.kt](../../core/designsystem/src/main/kotlin/com/securex/core/designsystem/theme/Color.kt). Use onGold over gold. Pair greenText with mint only for confirmed evidence, amberText with amberSoft for an actionable caution, coralText with coralSoft for a failure, and blueText with sky for a neutral limit. Never communicate with hue alone. Navigation selection uses its inherited indicator, distinct from the main filled action. Preserve the supplied Network composition and existing focused actions. No new brand color.

| State | Visible treatment | Behavior |
|---|---|---|
| Normal | Short verb and object, one dominant action | Accessible button, link or labeled row matching actual behavior |
| Pressed | Bounded state layer on the same bounds | No shift, double navigation or second confirmation |
| Focused | Visible high-contrast outline outside the control | Keyboard, switch access and TalkBack follow reading order. Return to invoking item. |
| Selected | Check plus text, shared indicator for navigation | Expose selected or checked semantics and group name |
| Disabled | Neutral surface, readable label and reason nearby | Non-activatable with disabled semantics. Never rely on opacity alone. |
| Busy | One progress signal and short stage | Guard repeated taps. Keep supported Stop or Cancel accessible. |
| Error | Named reason and available recovery | Announce once. Keep previous data below under its own date. |
| Expanded | Disclosure label, directional cue and revealed content | Keep trigger focused and update state. Preserve access to the last line. |
| Long | Multiline or stacked elements, complete LTR address | Reflow with keyboard, cutouts, system bars and RTL. No ellipsis on evidence. |

Motion uses existing navigation transitions and system settings. Use the shortest meaningful state change, no repeated entrance on recomposition and no fabricated progress or success animation. Under reduced motion, replace movement with immediate state change and preserve announcement and focus. Retain user scroll when feasible. When showing a new result, focus its heading without jumping on every progress step.

## Evidence and remaining tests

The component sheet is an isolated design reference, not an Android screen. The accompanying measurements cover browser text flow and selected color pairs. They cannot prove Android font baselines, touch targets, real insets, TalkBack or user comprehension. Reject the next prototype if the main warning or required disclosure becomes unreachable. Preserve all decision-gap names, even where increased type requires scrolling. Check narrow QR, saved lock plus incomplete Wi-Fi, and long Arabic deletion together before accepting a layout.
