# UI reference v3 — consistency and localization repair

12 October 2026. Design/reference work only, within existing Phase 8/9 UI repair planning.
No Android production files, security policy or storage behavior changed.

## Owner feedback and correction

The v2 generated images were useful for layout direction but inconsistent as implementation sources:
dark/light cards differed, selected-tab shapes changed, some subpages used another shell, and the
Home wordmark was centered. The owner requested exact dimensions and bilingual rules in the project's
development instructions.

The corrected source is a shared HTML/vector reference system. Theme changes only color tokens;
geometry and text are the same component tree. Wordmark is physically left in both languages;
the content/header-context direction and Back/forward glyphs adapt independently. The selected tab
uses one 64 × 32dp pill with 16dp radius on all five destinations. Cards/control corners are 17/11dp.

## Explainable choices

- A deterministic renderer replaces separate ImageGen layouts because a source reference must have
  measurable geometry and exact copy. Raster exports are derived from the same source.
- Reuse the approved wordmark vectors, icon family and licensed local fonts; no new identity design.
  Crop logo export padding without changing artwork. Keep its fixed left anchor outside RTL mirroring.
- One root shell and one focused subpage shell prevent QR/URL/SMS/permission/settings pages drifting
  into independent design systems. Inputs, facts, verdicts, disclosures, actions and errors share styles.
- Normal reference frame is 390 × 844 logical units, exported 2×. Real Android dp/sp/system insets
  replace illustrative CSS units and insets. Do not translate raster pixels directly into dp.
- Language resources and direction alter content flow, not colors or arbitrary font reduction.
  Long titles wrap. Narrow/large-text references use vertical tools/facts and labeled navigation menu.
  Wider Android rail remains an implementation validation item.
- Scroll is part of the reference, not missing design content. Lower viewport PNGs accompany overflowing
  screens; interactive reference can scroll and expand. No critical warning is deliberately collapsed.

## Files and rules

The owner-requested persistent rules are [new designs/DESIGN-RULES.md](../../new%20designs/DESIGN-RULES.md),
linked by AGENTS.md. [The reference index](../../new%20designs/redesign-v3-2026-10-12/README.md) links every
paired board. `reference.html` lets the owner switch screen, theme, language, size and compare themes.
The v2 behavioral specification remains useful; v3 replaces its raster geometry/localization examples.
ADR-0011 still needs an explicit navigation/Settings update before production coding.

## Validation scope

Browser rendering checks compare light/dark component rectangles, all navigation-pill bounds/radii,
physical-left wordmark position and horizontal overflow. Normal renders cover all screen/state fixtures
in Arabic/English and light/dark. Stress covers critical screens at 320dp, 200% font, combined narrow/
large and landscape. Exact executed totals and results live in verification.json and review-notes.md.

These are honest browser-reference checks, not Android build/test/lint/device/TalkBack/model evaluation.
No real inventories, messages, camera frames or identifiers were gathered. No ML was implemented,
trained, downloaded or simulated. Production remains unchanged. Original master Phase 0/0.5 PDFs,
complete real-device/OEM matrix and participant study are still evidence gaps.
