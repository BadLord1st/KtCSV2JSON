---
name: pencil-visual-qa-baseline
description: "Create a visual QA baseline: screenshot manifest for key states + VAC binding so regressions can be spotted deterministically."
metadata:
  signature: "pencil-visual-qa-baseline :: (PenDoc, Frames, VAC) -> VisualQABaseline"
---

# When to use

- Before implementation or before release of a UI change.
- When you want deterministic “what to check” for QA.

## Inputs

- `.pen` doc + list of frames/states.
- VAC checklist.

## Outputs

- Screenshot manifest + baseline screenshots (if available) + mapped VAC items.

## Protocol

1) Identify the minimum state set: default/loading/empty/error/disabled.
2) Capture screenshots via `pencil_get_screenshot` for each state.
3) Build a screenshot manifest linking:
   - node ID → state → what must match
4) Attach/quote the relevant VAC items per screenshot.

## Deliverables

- [ ] Screenshot manifest
- [ ] Baseline screenshots (if available)
- [ ] VAC mapping

## Anti-patterns

- Capturing a single “happy path” screenshot only.

## References

- [Screenshot manifest template](references/screenshot_manifest_template.md)
