# Project Status

Last updated: 2026-03-14T13:40:00Z

## CORE
(derived from `.pm/scopes/default/core.md`)

## Now / In Progress
- (none)

## Blocked
- (none)

## Next
- (none)

## Done
- T-0003 — Prepare professor report with RPS screenshots
  - AC-1: 7 screenshots copied into repo artifacts — ✅
  - AC-2: professor-facing Markdown report created — ✅
  - AC-3: every screenshot captioned and explained — ✅
  - AC-4: visible limitations documented honestly — ✅
  - AC-5: DOCX deliverable generated for professor — ✅
- T-0002 — UI contrast/readability regression fix
  - Explicit contrast-safe styling for buttons, combo boxes, notifications, body text — ✅
  - Regression tests for theme readability added — ✅
  - QA recheck passed — ✅
- T-0001 — Replace project with 7 Java Scanner exercises + screenshots + DOCX
  - AC-1: old food diary app removed/replaced — ✅
  - AC-2: 7 Scanner exercises implemented — ✅
  - AC-3: spec + traceability updated — ✅
  - AC-4: screenshots captured — ✅
  - AC-5: DOCX report created — ✅
  - AC-6: verification evidence recorded — ✅

## Recent pulse (append-only)
- 2026-03-14T13:40:00Z DONE: T-0003 re-closed with DOCX deliverable
- 2026-03-14T13:40:00Z NOTE: T-0003 DOCX report generated and QA-verified for delivery
- 2026-03-14T13:35:00Z STATE: T-0003 reopened -> in_progress for DOCX deliverable
- 2026-03-14T13:30:00Z DONE: T-0003 completed and ready for professor delivery
- 2026-03-14T13:30:00Z NOTE: T-0003 report created with 7 embedded screenshots and explicit limitations section
- 2026-03-14T13:20:00Z STATE: T-0003 -> in_progress
- 2026-03-14T13:20:00Z CREATED: T-0003 Prepare professor report with RPS screenshots
- 2026-03-14T12:55:00Z DONE: T-0002 re-closed after UI contrast/readability fix
- 2026-03-14T12:55:00Z NOTE: T-0002 contrast/readability regression fixed and verified with 14 passing tests
- 2026-03-14T12:50:00Z STATE: T-0002 reopened -> in_progress for UI contrast/readability fix
- 2026-03-14T12:35:00Z DONE: T-0002 completed as graphical Swing Rock Paper Scissors game
- 2026-03-14T12:35:00Z NOTE: T-0002 QA verified 11 tests passed and all spec ACs satisfied
- 2026-03-14T12:20:00Z STATE: T-0002 -> in_progress
- 2026-03-14T12:20:00Z CREATED: T-0002 Replace project with graphical Rock Paper Scissors game
- 2026-03-14T12:09:00Z DONE: T-0001 completed with artifact delivery and PROC-001 KB entry
- 2026-03-14T12:09:00Z NOTE: T-0001 QA verified all ACs, screenshots, DOCX, and test evidence
- 2026-03-14T00:00:00Z CREATED: T-0001 Replace project with 7 Java Scanner exercises + screenshots + DOCX
- 2026-03-14T00:00:00Z STATE: T-0001 -> in_progress
- 2026-02-13T12:00:00Z INIT: Initialized PM canon for scope=default

## Recent evidence
- docs/reports/t-0003-rps-professor-report-2026-03-14.docx — professor-facing DOCX report with embedded screenshots
- pandoc docs/reports/t-0003-rps-professor-report-2026-03-14.md --resource-path=docs/reports -o docs/reports/t-0003-rps-professor-report-2026-03-14.docx — successful DOCX generation
- .opencode/handoff/20260314-rps-professor-report/30-qa.md — QA accepted AC-5 for DOCX validity and embedded content
- docs/reports/t-0003-rps-professor-report-2026-03-14.md — professor-facing Markdown report with 7 screenshots and limitations section
- docs/reports/assets/t-0003-rps-professor-2026-03-14/01-main-menu.png … 07-settings.png — packaged screenshot set for report delivery
- .opencode/handoff/20260314-rps-professor-report/30-qa.md — QA accepted all report artifact criteria
- .opencode/handoff/20260314-rps-professor-report/10-architect.md — professor report outline, screenshot map, and honesty notes
- /Users/badwolf/Desktop/Снимок экрана 2026-03-14 в 13.12.38.png … 13.13.19.png — new screenshot set identified for report packaging
- src/main/java/com/badwolf/rps/ui/UiTheme.java — explicit contrast-safe styling layer
- src/test/java/com/badwolf/rps/ui/UiThemeTest.java — readability regression tests
- ./gradlew test — 14 tests passed after contrast fix
- docs/spec/features/rps-graphical-game.md — approved RPS GUI spec
- build/reports/tests/test/index.html — 11 tests passed for T-0002
- src/main/java/com/badwolf/rps/RpsApplication.java — delivered Swing app entrypoint
- docs/spec/features/java-scanner-basics-workbook.md — approved workbook spec
- docs/spec/traceability/traceability.md — spec/test/code/artifact mapping
- build/test-results/test/TEST-workbook.ExerciseConsoleAppsTest.xml — 16 tests passed
- artifacts/report/java-scanner-basics-workbook.docx — delivered final DOCX report
- artifacts/screenshots/01-greeting.png … 07-password-check.png — delivered screenshot set
