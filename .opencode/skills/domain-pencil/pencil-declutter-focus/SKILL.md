---
name: pencil-declutter-focus
description: "Reduce visual noise and increase focus on the key takeaway for a screen or chart (declutter + emphasis)."
metadata:
  signature: "pencil-declutter-focus :: (ScreenOrChartDraft) -> DeclutterPlan"
---

# When to use

- Dashboards, analytic screens, or any “too much on one screen”.
- When users report “I don't know where to look”.

## Inputs

- Screen description or `.pen` frame(s).
- Primary takeaway and 1–2 secondary goals.

## Outputs

- Declutter plan: remove/merge/de-emphasize; then add focus/annotation.

## Protocol

1) Identify the single primary takeaway (must be visible first).
2) Remove non-essential chrome (excess gridlines, redundant labels, decoration).
3) Group related items; increase whitespace between groups.
4) Add focus: hierarchy levers (size/weight/contrast/placement), annotation.
5) Validate against VAC: “primary intent obvious within 3 seconds”.

## Deliverables

- [ ] Declutter plan with specific changes
- [ ] Updated VAC items for hierarchy

## Anti-patterns

- Solving clutter by making everything smaller.
