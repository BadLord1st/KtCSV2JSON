---
name: pencil-honest-charts-check
description: "Check for common sources of misleading charts (baselines, dual axes, inconsistent scales, truncated ranges) and propose safer alternatives."
metadata:
  signature: "pencil-honest-charts-check :: (VizSpecOrDraft) -> HonestyReport"
---

# When to use

- Bar/column charts, dashboards, KPI charts, before shipping screenshots.
- Whenever the visualization could influence decisions.

## Inputs

- Chart draft (description, screenshot, or `.pen` nodes).
- Intended message (what the viewer should learn).

## Outputs

- Honesty report: issues + fixes + notes for developer implementation.

## Protocol

1) Baseline: for bars/columns, require a justified baseline rule (default: zero).
2) Scale consistency: ensure comparable charts share scale or clearly explain differences.
3) Avoid dual-axis by default; if necessary, add strong labeling and consider alternatives.
4) Ensure labels/units are explicit.
5) Document the chosen rule in VAC (“no misleading scale/baseline”).

## Deliverables

- [ ] Honesty report with fixes
- [ ] VAC items for axes/baselines

## Anti-patterns

- “It looks better” as a reason to truncate without stating intent.
