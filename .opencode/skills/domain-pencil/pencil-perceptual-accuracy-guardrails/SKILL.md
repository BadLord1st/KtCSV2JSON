---
name: pencil-perceptual-accuracy-guardrails
description: "Apply perceptual readability guardrails to a chart (position/length preferred over angle/area; avoid cognitive traps)."
metadata:
  signature: "pencil-perceptual-accuracy-guardrails :: (VizSpecOrDraft) -> GuardrailReport"
---

# When to use

- Any time chart choices are being made.
- You suspect “pretty but misleading” encodings.

## Inputs

- Viz spec or a draft chart description (or `.pen` chart nodes).

## Outputs

- Guardrail report: risks + recommended encoding changes.

## Protocol

1) Identify the intended reading task (precise compare vs rough impression).
2) Inspect encoding: position, length, angle, area, color, shape.
3) Flag risky encodings for the task (angle/area for precise compare).
4) Recommend a safer alternative (bar/line/dot plot/small multiples).
5) Add VAC checks: “users can accurately compare X vs Y”.

## Deliverables

- [ ] Guardrail report with actionable recommendations

## Anti-patterns

- Treating all chart types as equally readable for all tasks.
