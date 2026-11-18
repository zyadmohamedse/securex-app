# SecureX project design skills

Installed on 2 November 2026 with the Codex skill-installer, scoped to this project.

- `impeccable`: visual critique, hierarchy, copy and polish. Source: https://github.com/pbakaus/impeccable ; `.agents/skills/impeccable` on `main`. Skill version 4.8.0; engine 0.1.18 (CLI reports 4.8.0). Upstream license included.
- `material-design-3`: native Android Material/Compose implementation and review. Source: https://github.com/gdlbo/material-skill ; repository root on `main`. Upstream has no root LICENSE file at installation time.

These skills are complementary. Other overlapping UI/UX skills were not installed.

## SecureX use

Read repository AGENTS.md, applicable ADRs and `new designs/DESIGN-RULES.md` before UI work. Preserve approved branding, localized resources, Arabic/English behavior, physical-left logo, shared theme geometry and domain/privacy requirements. Reuse existing design-system components. These skills do not authorize a redesign or security behavior changes. Browser checks do not establish native Android accessibility or device validation.

Example: `$impeccable critique the Network screen; follow SecureX project rules and propose changes before editing.`

Example: `Use $material-design-3 to review the proposed Compose implementation against existing SecureX components.`

The Windows engine is installed beside the launcher and verified against its bundled SHA-256 manifest. Engine/cache files are excluded from Git; a fresh checkout can download the pinned engine through the upstream launcher. No global installation or hooks were added. Android app code was not changed; Gradle build/test/lint are not applicable to this tooling-only installation.
