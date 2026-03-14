---
name: pencil-dev-handoff-packager
description: "Package the design output for developers: node IDs, component contracts, tokens/variables, state coverage, data requirements, and VAC evidence."
metadata:
  signature: "pencil-dev-handoff-packager :: (DesignBrief, VAC, Optional(PenDoc)) -> DevHandoffPack"
---

# When to use

- Always before handing a UI task to a programmer.
- Particularly important for data-viz and stateful UIs.

## Inputs

- Design Brief
- Component contracts and state matrices
- VAC checklist
- Optional `.pen` node IDs and screenshots

## Outputs

- A single Handoff Pack document (developer-facing).

## Protocol

1) Collect `.pen` links and node IDs (frames/components/states).
2) Summarize “what to build” in 5–10 bullets.
3) Attach component contracts + state matrix references.
4) Provide token/variable requirements (no magic values).
5) Provide data requirements and missing/empty/error mapping.
6) Attach VAC checklist + screenshot manifest (if any).

## Deliverables

- [ ] Handoff Pack

## Anti-patterns

- Leaving behavior to be inferred from a screenshot.

## References

- [Handoff pack template](references/handoff_pack_template.md)
