---
trigger: always_on
description: "Permanent frontend UI engineering standards for production-quality, accessible, responsive React Native/Expo UI."
---

# Permanent Skill: frontend-ui-engineering

Follow `/Users/rizaadtya/.gemini/config/skills/frontend-ui-engineering/SKILL.md` (and `/Users/rizaadtya/.gemini/config/skills/frontend-ui-engineering/references/shared/accessibility-checklist.md` when auditing accessibility) whenever building, editing, or reviewing UI components, screens, layouts, or interactive state in this project.

Core rules:
- Use `src/theme/tokens.ts`, `design.md`, and `design_system_ui_spec.md` as the source of truth for colors, typography, radii, and elevation. Never hardcode ad-hoc hex values, arbitrary spacing, or generic AI defaults (purple gradients, oversized uniform cards, unmotivated shadows).
- Prefer small, focused, composable components (split components past 200 lines where practical) and keep SQLite/data logic separate from presentational UI.
- Pick the simplest state scope (`useState`, lifted state, Context for shared app preferences) and avoid prop drilling deeper than 3 levels.
- Handle loading, empty, error, disabled, and feedback states on every data-driven view. Never ship dead controls or rely on color alone to convey state.
- Ensure accessibility on every interactive element (`accessibilityRole`, `accessibilityLabel`, logical focus order, minimum 4.5:1 normal text contrast and 3:1 large text or non-text contrast).
- Run `npx expo lint` and `npx tsc --noEmit` to verify changes before finishing.
