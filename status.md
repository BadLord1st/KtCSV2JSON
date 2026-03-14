# Project Status

Last updated: 2026-03-14T15:25:00Z

## CORE
(derived from `.pm/scopes/default/core.md`)

## Now / In Progress
- (none)

## Blocked
- (none)

## Next
- (none)

## Done
- T-0005 — Prepare professor report with contacts SQLite screenshots
  - AC-1: new contacts screenshots packaged into one professor report — ✅
  - AC-2: report explains SQLite/JDBC DB workflow — ✅
  - AC-3: validation/error scenarios documented honestly — ✅
  - AC-4: every screenshot captioned and explained — ✅
  - AC-5: DOCX deliverable generated — ✅
- T-0004 — Replace project with SQLite contacts console app
  - AC-1: replace graphical RPS identity with contacts console app — ✅
  - AC-2: 5-point console menu implemented — ✅
  - AC-3: `contacts` SQLite table created/used — ✅
  - AC-4: add/list/search/delete operations work through DB — ✅
  - AC-5: invalid input handled without crash, including phone validation — ✅
  - AC-6: confirmations shown after operations — ✅
  - AC-7: contacts list shown as `ID | Имя | Телефон` — ✅
  - AC-8: spec + traceability + verification updated — ✅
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
- 2026-03-14T15:25:00Z DONE: T-0005 completed and ready for professor delivery
- 2026-03-14T15:25:00Z NOTE: T-0005 DOCX report generated with SQLite workflow explanation, screenshots, and validation/error scenarios
- 2026-03-14T15:20:00Z STATE: T-0005 -> in_progress
- 2026-03-14T15:20:00Z CREATED: T-0005 Prepare professor report with contacts SQLite screenshots
- 2026-03-14T14:20:00Z DONE: T-0004 re-closed after phone validation update
- 2026-03-14T14:20:00Z NOTE: T-0004 phone validation updated to allow # and * while rejecting letters; tests and QA passed
- 2026-03-14T14:15:00Z STATE: T-0004 remains in_progress for phone validation rule update (# and * allowed)
- 2026-03-14T14:10:00Z STATE: T-0004 reopened -> in_progress for Gradle interactive stdin fix
- 2026-03-14T14:05:00Z DONE: T-0004 completed as SQLite contacts console app
- 2026-03-14T14:05:00Z NOTE: T-0004 contacts console app implemented on SQLite and verified with green tests
- 2026-03-14T13:45:00Z STATE: T-0004 -> in_progress
- 2026-03-14T13:45:00Z CREATED: T-0004 Replace project with SQLite contacts console app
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
- docs/reports/t-0005-contacts-professor-report-2026-03-14.docx — delivered DOCX report for contacts SQLite app with embedded screenshots
- docs/reports/t-0005-contacts-professor-report-2026-03-14.md — professor-facing Markdown report with DB explanation and validation scenarios
- docs/reports/assets/t-0005-contacts-professor-2026-03-14/01-main-menu.png … 07-invalid-phone.png — packaged screenshot set for contacts report delivery
- .opencode/handoff/20260314-contacts-professor-report/30-qa.md — QA accepted all T-0005 acceptance criteria
- .opencode/handoff/20260314-contacts-professor-report/00-context.md — screenshot inventory and professor report constraints captured for T-0005
- /Users/badwolf/Desktop/Снимок экрана 2026-03-14 в 15.09.07.png … 15.11.14.png — new screenshot set identified for contacts professor report
- src/main/java/com/badwolf/contacts/ContactsConsoleApp.java — phone validation now allows `#` and `*` and rejects alphabetic garbage
- src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java — validation tests for `*100#`, formatted phones, Cyrillic and mixed invalid input
- ./gradlew test --tests com.badwolf.contacts.ContactsConsoleAppTest — targeted phone validation regression passed
- .opencode/handoff/20260314-contacts-sqlite/30-qa.md — QA accepted phone validation update with zero regressions
- User repro: phone `орпро` was accepted as a stored value, revealing missing phone-format validation
- User repro in normal terminal: `./gradlew run` and `./gradlew runContacts` print menu then immediately `Программа завершена.` without accepting input
- docs/spec/features/contacts-console-sqlite.md — approved SQLite contacts console spec
- src/main/java/com/badwolf/contacts/ContactsApplication.java — delivered console app entrypoint
- build/test-results/test/TEST-com.badwolf.contacts.ContactsConsoleAppTest.xml — 9 console behavior tests passed
- build/test-results/test/TEST-com.badwolf.contacts.SQLiteContactRepositoryTest.xml — schema/repository test passed
- .opencode/handoff/20260314-contacts-sqlite/30-qa.md — QA accepted all T-0004 criteria
- ./gradlew clean build — build successful for contacts console app
- .opencode/handoff/20260314-contacts-sqlite/01-ticket.md — new replacement ticket for contacts SQLite console app
- README.md — current active product still reflects RPS and must be replaced by T-0004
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
