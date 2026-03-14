---
name: pencil-accessibility-pass
description: "Run an accessibility pass: contrast, non-color cues, focus/keyboard expectations, and readable data-viz labeling; produce actionable requirements for dev."
metadata:
  signature: "pencil-accessibility-pass :: (ScreenOrComponentSpec) -> AccessibilityReport"
---

# When to use

- Any interactive UI, forms, dashboards, data-viz.
- Before handoff to developers.

## Inputs

- Design brief + component contracts.
- Optional `.pen` screenshots.

## Outputs

- Accessibility report: requirements + risks + fixes.

## Protocol

1) Non-color cues: ensure critical states are not color-only.
2) Contrast: flag likely low-contrast text/icons/controls.
3) Focus/keyboard: define focus order and interaction for key controls.
4) Data-viz: ensure labels/units readable and not legend-dependent.
5) Add explicit requirements to handoff pack.

## Deliverables

- [ ] Accessibility report with concrete requirements

## Anti-patterns

- “We’ll fix accessibility later.”
