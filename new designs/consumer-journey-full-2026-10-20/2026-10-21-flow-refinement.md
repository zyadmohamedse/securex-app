# Freestanding scan and one Content workspace

21 October 2026. Owner-requested visual refinement; Android application sources are unchanged.

## Scan action

The scan section no longer has an enclosing white card, border or rectangular charcoal button background. A freestanding asymmetric charcoal/gold device emblem sits alongside the label and Start checking action. The status and local-storage hint remain lightweight text. The complete emblem-and-label region is one labeled button with a visible keyboard focus outline; decorative contours do not imply progress, a percentage or a security verdict. Light/dark themes share geometry.

## Locale-specific header direction

The owner explicitly requested the logo on the physical right in English, with the title on the left and left-aligned. Arabic retains the physical-left logo with the right-aligned title. The wordmark itself is not mirrored and the X stays gold. Skip/Back occupy the opposite end from the logo. This **owner-directed prototype rule supersedes the earlier physical-left-in-both-locales proposal**. The accepted native v3 design contract is not silently changed: it needs the corresponding amendment before Android integration.

## Content flow reduction

Link, QR and Message now share one Content workspace with labeled tabs. Home's quick-tool buttons open the appropriate tab directly. Input, inline validation, visible progress, result and evidence are states of that surface, not stacked subpages. An editable-input disclosure remains with the result. Message results reuse the same destination-first result treatment.

QR's short Camera explanation is inside its tab. The illustrative Android permission request is a modal. Decline keeps a paste-link alternative on the same surface. Camera framing and the decoded destination are in-place states; the destination remains unchecked until the user explicitly requests analysis. No automatic opening or implicit permission grant is introduced. Result/evidence panels retain uncertainty, coverage limits and canonical LTR destination hosts. No content verdict contributes to device health.

Old content routes normalize to the correct workspace mode/state, and redundant content-page entries are removed from the atlas. The package now contains **44 visual states**, not 44 separate destinations. Alternate progress/error/expanded images remain review fixtures. No real detector, Camera stream, clipboard read, Android prompt or persistence is performed by the prototype. The progress timer is demonstration-only, not production progress.

## Implementation and evidence

`src/content-workspace.js` owns shared Content states and direct tool routing; `src/freestanding-scan.css` owns the unboxed scan and English header arrangement. The existing generator and renderer embed/export them alongside the shared components. English text keeps Plex and Arabic keeps bundled Almarai.

Browser run: 176 locale/theme exports, 68 compact boards, 88 theme comparisons, 72 selected stress cases and 32 interaction checks. No recorded base/stress layout failures, theme mismatch, interaction failures, page errors or HTTP requests. Checks cover English header placement, opposite logo/Skip positions, inline input error, Link progress/result staying in Content, tab switching, QR denial recovery and removal of the scan's enclosing card surface. `verification.json` and `file-verification.json` retain the executed results. These are browser-artifact checks; Android, TalkBack, OEM routing, real Camera and measured usability/performance remain unvalidated.
