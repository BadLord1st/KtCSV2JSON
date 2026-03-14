---
name: pencil-component-contract-writer
description: "Write a component contract: purpose, usage rules, anatomy, props, states, content constraints, accessibility, and token usage."
metadata:
  signature: "pencil-component-contract-writer :: (ComponentDraftOrPenNode) -> ComponentContract"
---

# When to use

- New component, component variant, or behavior change.
- You want implementation to be deterministic.

## Inputs

- Component intent and screenshots/nodes (optional).
- Target platform (web/mobile) and design system rules (optional).

## Outputs

- Component Contract document.

## Protocol

1) Define purpose and “when/when not”.
2) Specify anatomy and props/inputs.
3) Enumerate states including loading/empty/error/disabled.
4) Add content rules (truncation, number formatting, i18n).
5) Add accessibility requirements (keyboard, focus, roles).
6) Bind styling to tokens/variables (no magic values).

## Deliverables

- [ ] Component contract

## Anti-patterns

- Only documenting visuals without behavior/states.

## References

- [Component contract template](references/component_contract_template.md)
