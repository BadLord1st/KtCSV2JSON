---
name: pencil-layout-audit-constraint-fixer
description: "Audit layout constraints (overflow, misalignment, inconsistent spacing) and propose minimal `.pen` edits; verify with snapshot + screenshots."
metadata:
  signature: "pencil-layout-audit-constraint-fixer :: (PenDoc, Frame) -> LayoutAuditReport"
---

# When to use

- Screens break at different sizes, content overflows, alignment drifts.
- Before sending design to dev.

## Inputs

- `.pen` frame(s).
- Target sizes/breakpoints (if known).

## Outputs

- Layout audit report: issues + minimal fixes + evidence.

## Protocol

1) Run `pencil_snapshot_layout` on target frames.
2) Categorize issues: alignment, spacing, overflow, constraints, inconsistent sizing.
3) Apply minimal fixes with `pencil_batch_design`.
4) Re-run `pencil_snapshot_layout` to confirm improvements.
5) Capture screenshots for VAC evidence.

## Deliverables

- [ ] Layout issues + fixes
- [ ] Before/after screenshots (if available)

## Anti-patterns

- Large refactors when small constraints fixes would suffice.
