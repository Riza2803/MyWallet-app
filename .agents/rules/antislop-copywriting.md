---
trigger: always_on
description: "Permanent antislop copywriting rules for prose, headlines, CTAs, UI text, and user-facing documents."
---

# Permanent Skill: antislop-copywriting

Apply `/Users/rizaadtya/.gemini/config/skills/antislop-copywriting/SKILL.md` together with `/Users/rizaadtya/.gemini/config/skills/antislop/SKILL.md` whenever generating, editing, or reviewing UI text, headlines, CTAs, labels, or user-facing prose in this project.

Core rules:
- Check antislop usage mode first (`~/.config/antislop/settings.json` or explicit session override) for UI, copy, or comment tasks; skip antislop prompts on pure backend, database, infra, or test-only work.
- Read the full `antislop/SKILL.md` and `antislop-copywriting/SKILL.md` before final copy or UI delivery so R-02, R-15, R-16, R-17, R-18, R-36, R-37, R-38, and the Delivery Gate run cleanly.
- Ban em dashes (`—`) in agent-authored text (R-02), generic CTAs ("Get Started", "Learn More") (R-15), empty buzzwords ("Seamless", "Revolutionary", "Cutting Edge") (R-16), unverified stats or claims (R-17, R-18, R-36, R-38), temporal cliches, colon-reveal headings, teaser reveals, self-answered questions, and line-per-sentence social templates.
- Never over-sterilize: keep a clear, human voice and specific evidenced claims that fit MyWallet.
