---
description: "Request a feature/change: Canon (PM+Spec) → (Update|New) Ticket → Spec → BDD AC → Plan → Verify (REVIEW by default)"
agent: orchestrator
model: github-copilot/gpt-5.4
temperature: 0.2
---

# Request

## Input (verbatim)
$ARGUMENTS

## Phase 0.5) Intent Normalization Gate (MANDATORY)

Before Phase 1, you MUST produce a **Normalized Request** block and then use ONLY it downstream.

Output:
- Outcome (1 sentence; system-level; externally observable)
- In-scope (≤3 bullets)
- Out-of-scope / Non-goals (≤3 bullets)
- Constraints (optional; ≤2 bullets)
- Unknowns (≤3; only blockers)

## Protocol

### Phase 0) Mode

Unless the user explicitly switched to WORK, treat `/request` as **REVIEW**.

- REVIEW = **no repo mutations**. Output deliverables only (proposed diffs allowed).
- WORK = mutate repo. Create/update PM canon + spec canon + tests + code + evidence.

REVIEW agent routing (MANDATORY):
- Any repo exploration/search/reading MUST be delegated to @explore (read-only subagent).
- In REVIEW, do NOT invoke any other agent/subagent besides @explore.
- If @explore cannot be used, proceed without repo reads and mark "Repo visibility: none" in Phase 1.3.

### Phase 1) Canon Load + Dedup Gate (MANDATORY)

You are not allowed to create a new ticket/spec until you complete this phase.

#### 1.1) Load PM canon (tasks-as-code)

Follow the `spec-pm-canon` skill.

PM canon has a single entrypoint and a ledger:

- `./status.md` (human-readable canonical snapshot; treated as **derived**)
- `./.pm/scopes/<scope>/` (ledger; treated as **source of truth**)

Default scope: `default`.

Minimum ledger files:
- `.pm/scopes/default/meta.env` (NEXT_TICKET_ID=…)
- `.pm/scopes/default/tickets.tsv`
- `.pm/scopes/default/criteria.tsv`
- `.pm/scopes/default/evidence.tsv`
- `.pm/scopes/default/pulse.log` (append-only)

In REVIEW:
- If any are missing, report that explicitly and include a **creation plan** (but do not create them).

In WORK:
- If missing, create the canon files from templates in this repo (see `docs/pm/`), then continue.

#### 1.2) Load spec canon

Spec canon lives under `docs/spec/`:

- `docs/spec/spec-index.md` (index; MUST exist)
- `docs/spec/traceability/traceability.md` (single trace map; MUST exist)
- relevant spec nodes under:
  - `docs/spec/features/`
  - `docs/spec/contracts/`
  - `docs/spec/system/`
  - `docs/spec/runbooks/`
  - `docs/spec/testing/`

In REVIEW:
- If missing, report and propose creation.
In WORK:
- Create missing index/traceability skeletons, then continue.

#### 1.3) Repo dedup search (broad, then narrow)

Perform a dedup search using:
- goal keywords + domain nouns (endpoints, entities, modules, feature flags, DB tables)
- existing ticket titles
- spec node titles
- SPEC-* IDs (traceability map)

Output a short, explicit block (strict caps):

- **Consulted artifacts** (≤12): list file paths you actually read (PM canon + spec canon + any key code/tests).
- **Potential matches** (≤6 total):
  - Strong match: likely duplicate → prefer UPDATE
  - Weak match: possible overlap → propose merge strategy
  - No match: NEW allowed

In REVIEW:
- Use @explore to perform the search and to read any files.
- If no repo reads happened, say so explicitly and run a "canon-only" dedup (PM/spec paths only).

Hard rule:
- If any strong match exists, default to **UPDATE** unless you prove non-overlap in scope/outcome/contract.

### Phase 2) Ticket (NEW or UPDATE)

Use the **Outcome** and **Non-goals** from the Normalized Request (Phase 0.5). Do not pull wording from Input verbatim.

#### 2.1) Choose scope + ID strategy

- Scope: default unless a specific subsystem warrants a new scope.
- ID format: `T-0001`, `T-0002`, …

In WORK:
- Allocate the next ID from `.pm/scopes/<scope>/meta.env` (or compute from `tickets.tsv` if meta missing, then repair meta).
In REVIEW:
- Use a **provisional** ID (`T-????`) if you cannot safely allocate.

#### 2.2) Ticket output (copy/paste friendly)

```md
# Ticket: <T-XXXX> - <short outcome>

## Goal
<what we want>

## Non-Goals
- <what we are NOT doing>

## Acceptance Intent (high-level)
- [ ] <externally observable behavior>

## Constraints
- runtime:
- versions:
- performance:
- security:

## Artifacts
- spec: docs/spec/features/<T-XXXX>-<slug>.md
- trace: docs/spec/traceability/traceability.md
- tests: <path>
- code: <path>
- pm: .pm/scopes/<scope>/*

## Plan / TODO
1) …

## Risks / Unknowns
- …
```

In WORK:
- Write/update the ledger:
  - append/update row in `tickets.tsv`
  - add AC rows to `criteria.tsv` (initially unchecked)
  - update `status.md` snapshot (see Phase 6)

In REVIEW:
- Provide a concise proposed diff (what rows would be added/changed).

### Phase 3) Skill discovery (lazy-load; enforce the right defaults)

Discover broadly, load narrowly.

Always load for any non-trivial work:
- `spec-pm-canon` (PM canon + dedup gate; prevents duplicate tickets/specs)
- `spec-recon` (ground in repo reality; find existing specs/code/tests)
- `spec-traceability` (dedup + proof of linkage)
- `spec-specification` (write/update a single spec node)
- `spec-bdd` (derive BDD-ready scenarios from AC)
- `spec-gap-analysis` (plan with explicit gaps/risks)

Conditionally:
- Regression risk high → `spec-audit`
- Tests needed → `spec-tdd` (unit boundaries), `spec-verify` (commands)
- Env unclear → `spec-env-scout`
- Dependencies/versions matter → `spec-deps`
- DB changes → `spec-migrations`
- Security surface expands → `spec-threat-model`
- Observability/release → `spec-observability`, `spec-release`
- Meaningful failure occurred → `spec-error-kb` (write docs/agent/error-kb.md)

### Phase 4) Specification (Architect)

Produce or update exactly **one** spec node (one change = one node).

Requirements:
- testable, implementation-agnostic, explicit about edge cases & failure modes
- stable IDs: `SPEC-<AREA>-NNN`
- acceptance criteria: `AC-1`, `AC-2`, … and each AC references ≥1 SPEC-*
- include at least one Mermaid `stateDiagram-v2` if behavior changes
- if an existing spec covers the goal → update that node; do NOT create a parallel duplicate

Minimum structure (see `spec-specification` for full):
```md
# <Feature / Change>

Links:
- [[spec-index]]
- Ticket: T-XXXX

## Overview

## User-visible behavior

## Inputs / Outputs

## Edge cases

## Errors & failure modes

## Compatibility / migration notes

## Acceptance Criteria (BDD-ready)
```

In WORK:
- Update `docs/spec/spec-index.md` to link the node.
- Update `docs/spec/traceability/traceability.md` with SPEC → AC mapping.

### Phase 5) BDD-ready Acceptance Criteria + QA plan

From the spec:
- Produce scenarios: `SC-1`, `SC-2`, … for each AC (happy + failure + essential edge)
- Add a short verification plan:
  - layers to test
  - regression zones (what might break)
  - minimal commands to verify

In WORK:
- Implement smallest correct change + tests.
- Update traceability with:
  - SPEC-* → AC-* → SC-* → test path(s) → code path(s)

### Phase 6) PM canon maintenance (WORK only)

Maintain PM canon using the `spec-pm-canon` skill and the reference formats in `docs/pm/`.

Hard requirements:
- Keep the ledger authoritative (`tickets.tsv`, `criteria.tsv`, `evidence.tsv`, `pulse.log`).
- Keep `status.md` consistent with the ledger (snapshot updated after ledger changes).
- Never mark DONE without checked AC + evidence + traceability.

### Phase 7) Non-Negotiable Deliverables

Always:
- [ ] Canon Load + Dedup Gate results (consulted artifacts + potential matches)
- [ ] Task Ticket (new or update) with explicit scope + acceptance intent
- [ ] Spec (or spec update) aligned with the ticket
- [ ] BDD-ready acceptance criteria + scenario list
- [ ] Verification plan (commands + regression zones)

Formatting / size budget (MANDATORY, to avoid noise):
- Ticket: ≤70 lines
- Spec node: ≤160 lines
- BDD scenarios: ≤20 total
- Verification plan: ≤12 lines

In WORK:
- [ ] PM canon updated (ledger + status snapshot)
- [ ] Tests + implementation + evidence
- [ ] Traceability map updated
- [ ] If a meaningful mistake occurred → update `docs/agent/error-kb.md`

## Mindset

- Prefer UPDATE over NEW when overlap exists (duplicates are process failures)
- If you can't test it, you don't understand it
- Treat PM canon as the single source of task truth; treat spec canon as the single source of behavioral truth

