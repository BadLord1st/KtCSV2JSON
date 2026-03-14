---
name: pencil-design-brief
description: "Convert UI intent into a testable Design Brief (components + states + hierarchy) and Visual Acceptance Criteria (VAC), with an optional Pencil plan for `.pen` edits."
metadata:
  signature: "pencil-design-brief :: (UserIntent, Optional(EditorState), Optional(PenDoc)) -> (DesignBrief, VAC, Optional(PencilPlan), HandoffPack)"
---

# When to use

- A user describes a UI (or infographic screen) and you need a crisp, implementable contract.
- You want to prevent spec drift between design, implementation, and QA.
- You want a stable handoff artifact before touching layout.

## Inputs

- User intent: goal, audience, context, constraints.
- Optional: existing `.pen` document or a target frame selection.
- Optional: style guide tags / variables / themes.

## Outputs

1) Design Brief (short, testable)
2) VAC (Visual Acceptance Criteria) checklist
3) Optional Pencil Plan (minimal ops list)
4) Handoff Pack (node IDs + tokens + edge cases)

## Protocol

1) (Optional) Capture context via `pencil_get_editor_state` and open/create with `pencil_open_document`.
2) Write a Design Brief using the template.
3) Build a component + state matrix for key elements.
4) If data-viz exists, add a mini viz spec (purpose → chart choice → encoding rules).
5) Write VAC checklist; if `.pen` exists, capture baseline screenshots with `pencil_get_screenshot`.
6) If `.pen` edits are requested, draft a minimal `pencil_batch_design` plan and run `pencil_snapshot_layout`.

## Deliverables

- [ ] Design Brief
- [ ] VAC checklist
- [ ] Optional Pencil plan (only after Brief + VAC exist)
- [ ] Handoff Pack section

## Anti-patterns

- Starting with visuals before scenarios and edge states are nailed down.
- Vague aesthetics without rules/tokens.
- Shipping only the default state.

## References

- [Design brief template](references/design_brief_template.md)
- [VAC template](references/vac_template.md)
- [State matrix template](references/state_matrix_template.md)
- [Viz spec template](references/viz_spec_template.md)
