# Visual Acceptance Criteria (VAC)

Write concrete, checkable statements. Avoid vague wording.

## Screen-level
- [ ] Primary intent is obvious within 3 seconds (what is this screen for?).
- [ ] Visual hierarchy: primary element dominates secondary/supporting content.
- [ ] Spacing and alignment are consistent (grid, edges, baselines).
- [ ] Error states are clearly distinguishable from empty states.
- [ ] No critical meaning is conveyed by color alone.

## Component states
For each key component:
- [ ] Default
- [ ] Loading (skeleton/spinner does not shift layout unexpectedly)
- [ ] Empty (explains what to do next)
- [ ] Error (actionable; includes recovery)
- [ ] Disabled/permission denied (explains why)

## Data-viz (if applicable)
- [ ] Chart title answers “what should I learn here?”
- [ ] Axes/labels readable at target size; units are explicit.
- [ ] Scales are consistent; no misleading baselines.
- [ ] Legend not required for critical reading (labels/annotations used where needed).
- [ ] Tooltip/interaction behavior is consistent and non-surprising.

## Evidence
- Screenshot list (node IDs + states):
