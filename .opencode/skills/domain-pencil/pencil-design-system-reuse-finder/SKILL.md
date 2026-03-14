---
name: pencil-design-system-reuse-finder
description: "Find and reuse existing components/patterns in a `.pen` document (or library) before creating new ones; document deltas and overrides."
metadata:
  signature: "pencil-design-system-reuse-finder :: (PenDoc, Query) -> ReusePlan"
---

# When to use

- You suspect the design system already has what you need.
- You want to prevent component proliferation.

## Inputs

- `.pen` document and/or shared library frames (if available).
- Query: component/pattern names and required behavior.

## Outputs

- Reuse plan: what to reuse, where it lives, what overrides are allowed.

## Protocol

1) Search for candidates: `pencil_batch_get` by IDs/patterns/names.
2) Compare candidate behavior/states to requirements.
3) Prefer reuse; if a gap exists, propose variant instead of new component.
4) Document allowed overrides (tokens, spacing, content).

## Deliverables

- [ ] Reuse plan with node IDs and override rules

## Anti-patterns

- Creating a new component for a minor variation.
