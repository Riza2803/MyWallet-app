---
trigger: always_on
description: "Permanent UI/UX Pro Max design intelligence and mobile pre-delivery checklist for this React Native/Expo project."
---

# Permanent Skill: ui-ux-pro-max

Follow `/Users/rizaadtya/.gemini/config/skills/ui-ux-pro-max/SKILL.md` whenever making visual design, layout, typography, color, chart, navigation, motion, or UX decisions in this project. Skip only for pure non-visual backend, SQLite schema, or build-script tasks.

Core rules:
- Check and preserve the project's existing design system (`design.md`, `design_system_ui_spec.md`, `src/theme/tokens.ts`) before proposing visual changes; never overwrite an existing design system without explicit user authorization.
- Query domain and stack guidance on demand via `python3 /Users/rizaadtya/.gemini/config/skills/ui-ux-pro-max/scripts/search.py "<query>" --stack react-native` (or `--domain ux`, `color`, `typography`, `chart`, `icons` with 2 to 5 focused terms).
- Apply mobile UI checks from `/Users/rizaadtya/.gemini/config/skills/ui-ux-pro-max/references/pro-rules.md` before delivering UI:
  - Keep touch targets >=44x44pt (iOS) / >=48x48dp (Android), expanding hit areas when visual icons are smaller.
  - Respect safe areas, maintain a 4/8dp spacing rhythm, and keep scroll content clear of fixed headers or bars.
  - Use vector icons only (`@expo/vector-icons` or SVG) with consistent family, size tokens, and accessibility semantics; never use emojis as structural icons.
  - Provide clear pressed feedback within 80-150ms without layout-shifting jitter, support reduced motion, and preserve legibility with Dynamic Type / font scaling.
  - Maintain >=4.5:1 normal text contrast and >=3:1 non-text or large-text contrast across themes and modal scrims.
- Review the Pre-Delivery Checklist in `references/pro-rules.md` (and `references/quick-reference.md` for critical/high rules) before concluding UI work.
