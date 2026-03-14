---
name: pencil-typography-spacing-tokens-applier
description: "Normalize typography and spacing to a ramp/tokens: remove magic values, align with a style guide, and update `.pen` variables when available."
metadata:
  signature: "pencil-typography-spacing-tokens-applier :: (PenDoc, StyleGuide) -> TokenizationReport"
---

# When to use

- Inconsistent font sizes/weights/line heights.
- Random spacing values across the screen/components.
- You want a stable contract for developers (tokens).

## Inputs

- `.pen` document with variables/themes (optional).
- Style guide rules or target token names.

## Outputs

- Tokenization report: token map + changed nodes + rules for developers.

## Protocol

1) Read variables/themes: `pencil_get_variables` and style guide: `pencil_get_style_guide`.
2) Inventory unique typography/spacing values (optional): `pencil_search_all_unique_properties`.
3) Propose a token mapping (e.g., text-sm/md/lg, space-2/4/8).
4) Apply updates using `pencil_set_variables` and/or `pencil_replace_all_matching_properties`.
5) Capture screenshots for VAC evidence if changes are visible.

## Deliverables

- [ ] Token mapping and rules
- [ ] List of updated properties / nodes

## Anti-patterns

- Introducing new tokens for one-off exceptions without justification.
