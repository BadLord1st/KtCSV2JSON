---
name: pencil-user-flow-state-matrix
description: "Produce a user flow outline and a component state matrix so implementation covers loading/empty/error/permission and edge cases."
metadata:
  signature: "pencil-user-flow-state-matrix :: (UserIntent, ScreensOrFrames) -> (UserFlow, StateMatrix)"
---

# When to use

- Any UI that involves async data, lists, forms, permissions, or multiple states.
- You want to prevent “happy path only” implementations.

## Inputs

- User intent and main tasks.
- Screen list or `.pen` frames (optional).

## Outputs

- User Flow: screens + transitions (short, textual).
- Component State Matrix for each key component.

## Protocol

1) Identify the main user goal and 1–2 secondary goals.
2) Outline the flow: entry → steps → success.
3) Add failure/edge transitions: validation fail, permission denied, offline, timeout.
4) For each key component, fill the State Matrix template.
5) Ensure each screen has explicit loading/empty/error states.

## Deliverables

- [ ] User flow outline (bulleted)
- [ ] State matrices for key components

## Anti-patterns

- Treating “empty” as “error” (or vice versa).
- Hiding failure modes until runtime.

## References

- [State matrix template](references/state_matrix_template.md)
