---
name: pencil-viz-spec-nested
description: "Create a visualization spec using a task/data→abstraction→encoding→implementation structure (nested model style)."
metadata:
  signature: "pencil-viz-spec-nested :: (UserIntent, DataSchema) -> VizSpec"
---

# When to use

- The UI includes charts, dashboards, or any infographic.
- You need a defensible rationale for chart choice and encoding.

## Inputs

- What decision the user is making.
- Data schema: fields, types, ranges, granularity, missing values.

## Outputs

- Viz Spec: purpose, task type, recommended chart, encoding/interaction rules, VAC checks.

## Protocol

1) Write the domain problem in one sentence (what decision?).
2) Abstract the task (compare / trend / distribution / relationship / composition).
3) Choose encoding that matches the task and maximizes readability.
4) Specify axis/label/baseline rules; define missing data behavior.
5) Define interaction rules (if any) and VAC checks.
6) If `.pen` exists, map spec to components (axes labels, legends, tooltips).

## Deliverables

- [ ] Viz spec document (template)
- [ ] Explicit VAC checks for the chart

## Anti-patterns

- Choosing a chart for aesthetics over the task.
- Encoding comparisons as angles/areas when precise reading is required.

## References

- [Viz spec template](references/viz_spec_template.md)
