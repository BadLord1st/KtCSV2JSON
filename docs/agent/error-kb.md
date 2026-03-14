# Error Knowledge Base

## [PROC-001] Code/tests passed but delivery artifacts for AC-11 were missing

**Category**: test
**Severity**: medium
**First Seen**: 2026-03-14
**Last Seen**: 2026-03-14
**Occurrences**: 1

### Symptoms
- Initial implementation pass satisfied code and unit tests, but QA blocked `AC-11` because these required delivery artifacts did not exist:
  - `artifacts/screenshots/01-greeting.png` … `07-password-check.png`
  - `artifacts/report/java-scanner-basics-workbook.docx`
- Repro/verification refs:
  - `./gradlew clean build`
  - `uv run python scripts/generate_java_scanner_artifacts.py`
  - `file artifacts/screenshots/*.png`
  - `file artifacts/report/java-scanner-basics-workbook.docx`
  - `.opencode/handoff/20260314-java-scanner-basics/30-qa.md`

### Root Cause
The first pass treated "done" as code + tests and missed non-code delivery artifacts explicitly required by `SPEC-JSB-016` to `SPEC-JSB-019` / `AC-11`. There was no pre-handoff checklist forcing an acceptance-criteria sweep for required repository artifacts.

### Solution
1. Generate the missing artifacts with `uv run python scripts/generate_java_scanner_artifacts.py`.
2. Check in all 7 PNG screenshots and the DOCX report.
3. Update `docs/report.md` and `docs/spec/traceability/traceability.md` to point to the delivered evidence.
4. Re-run QA verification, including artifact existence/type checks.

### Prevention
- Before handoff, review every AC, including non-code deliverables.
- If a spec requires generated artifacts, include the generation command and output paths in the programmer handoff.
- Treat artifact existence/type checks as part of "done", not post-hoc polish.
- Keep traceability for artifact ACs linked to both generation commands and delivered files.

### Related
- Spec: `/Users/badwolf/projects/stdy/docs/spec/features/java-scanner-basics-workbook.md` (`SPEC-JSB-016`-`SPEC-JSB-019`, `AC-11`)
- Traceability: `/Users/badwolf/projects/stdy/docs/spec/traceability/traceability.md`
- QA evidence: `/Users/badwolf/projects/stdy/.opencode/handoff/20260314-java-scanner-basics/30-qa.md`
- Regression reference: `uv run python scripts/generate_java_scanner_artifacts.py` + artifact checks in QA (`file artifacts/screenshots/*.png`, `file artifacts/report/java-scanner-basics-workbook.docx`)
