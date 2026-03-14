---
name: pencil-visual-hierarchy-enforcer
description: "Enforce clear visual hierarchy: primary/secondary/tertiary, scanning order, grouping, and emphasis rules."
metadata:
  signature: "pencil-visual-hierarchy-enforcer :: (ScreenDraftOrPenFrame) -> HierarchyReport"
---

# When to use

- Any screen with multiple sections.
- Dashboards, settings, forms, analytic views.

## Inputs

- Screen/frame and the declared primary user need.
- Optional: VAC checklist.

## Outputs

- Hierarchy report: what is primary/secondary/tertiary and required changes.

## Protocol

1) Declare primary/secondary/tertiary information.
2) Check scan order and grouping; ensure primary is first.
3) Apply emphasis levers: size, weight, contrast, spacing, placement.
4) Ensure secondary elements don’t compete with primary.
5) Update VAC: hierarchy checks.

## Deliverables

- [ ] Hierarchy report with recommended changes
- [ ] Updated VAC items

## Anti-patterns

- “Everything is important” layouts.
