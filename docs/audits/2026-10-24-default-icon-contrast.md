# Phase 9 — shared default icon contrast

Owner postponed phone rotation acceptance and authorized continuing other app repairs. Inspect
shared UI colors/controls, not a new roadmap phase. Found SecureXTheme supplies ColorScheme but
not LocalContentColor. Root screens are often Box/Column(background), not a Material Surface;
un-tinted standalone icons inherit Compose's black default. Existing native dark PIN render visibly
shows a nearly black erase arrow despite valid dark onSurface tokens. Similar consumers include
standalone icon controls, so fix the shared default rather than tinting one screen ad hoc.

Plan: provide LocalContentColor=colors.ink at the theme boundary; let nested Material Surface/button
content colors override it as usual. No palette values, geometry, status/health/verdict policy,
storage or permissions change. Add composition/render regression checking default icons/controls
and nested gold Surface content in both themes, plus actual pair contrast. Re-render representative
screens, build/unit/lint/release. Physical phone evidence remains pending; do not claim device checks.
Finish prior rotation artifact/gates before changing production theme source.
