---
name: pencil-chart-type-selector
description: "Recommend a primary and fallback chart type based on the user task and context, with a short rationale."
metadata:
  signature: "pencil-chart-type-selector :: (Task, Context, DataShape) -> (PrimaryChart, FallbackChart, Rationale)"
---

# When to use

- You need to pick a chart quickly but want a defensible rationale.
- The request is ambiguous (“need a chart here”).

## Inputs

- Task: compare / trend / distribution / relationship / composition.
- Context: dashboard vs report, audience sophistication, time pressure.
- Data shape: categorical/temporal/continuous, number of series, missingness.

## Outputs

- Primary chart recommendation
- Fallback recommendation
- Rationale + “what goes wrong if you choose wrong”

## Protocol

1) Clarify the task type and the exact comparison the user must make.
2) Recommend a baseline chart (bar/line/scatter unless strong reason otherwise).
3) Provide a fallback if constraints prevent the primary choice.
4) List 1–2 failure modes of common wrong choices (pie for precise compare, etc.).

## Deliverables

- [ ] Primary + fallback chart type
- [ ] Short rationale

## Anti-patterns

- Recommending exotic charts without clear necessity.
