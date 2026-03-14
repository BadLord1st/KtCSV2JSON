# Java Scanner Basics Workbook

Links:
- [[spec-index]]
- [[traceability]]

## Overview

Ticket: `T-0001`

This project shall be repurposed into a small Java workbook consisting of **7 independent console exercises** that teach basic input handling with `java.util.Scanner`.

The workbook replaces the current Kotlin food-diary application as the repository's user-facing purpose.

## Scope

### In scope

- A Java console project whose visible purpose is the 7 Scanner exercises below.
- One independently runnable console entry point per exercise.
- Input from standard input and output to the console.
- Screenshot artifacts showing successful runs.
- A DOCX report with embedded screenshots.

### Out of scope

- GUI behavior.
- Persistence, networking, files as part of exercise logic.
- A shared launcher/menu unless implementation needs it for tooling; it is **not** the primary contract.
- Retaining old food-diary behavior, terminology, or docs.

## Assumptions

- **ASSUMPTION-A1:** Console prompts and README/report content are in Russian.
- **ASSUMPTION-A2:** Numeric input uses the default Java `Scanner` numeric parsing with a dot (`.`) as the decimal separator where a decimal is required.
- **ASSUMPTION-A3:** For invalid numeric input, a single clear error message is sufficient; repeated re-prompt loops are not required.
- **ASSUMPTION-A4:** Password exercise uses one fixed reference password: `Java123`, case-sensitive.
- **ASSUMPTION-A5:** The repository may keep Gradle as the build/run tool, but the implemented product must present itself as a Java workbook rather than as the previous Kotlin application.

## Project Shape Contract

### SPEC-JSB-001 — Repository purpose
The repository SHALL present itself as a Java Scanner workbook and SHALL no longer present the previous food-diary / csv-json-converter application as the current product.

### SPEC-JSB-002 — Runnable structure
The workbook SHALL expose **exactly 7 independently runnable Java console exercises**, one per task in this spec.

### SPEC-JSB-003 — Student-facing structure
The primary student-facing structure SHALL be **7 separate exercises**, not a mandatory launcher flow. If a launcher exists for convenience, it SHALL be optional and SHALL NOT replace the 7 direct entry points.

### SPEC-JSB-004 — Input/output channel
Each exercise SHALL:
- read user input from standard input;
- write prompts/results to the console;
- use `java.util.Scanner` for user input;
- terminate without leaving the user inside a multi-screen workflow.

### SPEC-JSB-005 — Documentation of run surfaces
The repository documentation SHALL list a repeatable way to run each of the 7 exercises from a local development environment.

## Exercise Contracts

### SPEC-JSB-006 — Exercise 1: greeting by name
Behavior:
- prompt for the user's name;
- read the full line as text;
- print a greeting that includes the entered name unchanged except for surrounding prompt/output formatting.

Required observable rule:
- spaces inside the entered name are preserved as part of the name.

### SPEC-JSB-007 — Exercise 2: sum of two integers
Behavior:
- prompt for the first integer;
- prompt for the second integer;
- output the arithmetic sum of the two entered integers.

Required observable rules:
- both inputs are interpreted as integers;
- the output clearly identifies the computed sum.

### SPEC-JSB-008 — Exercise 3: character count in a string
Behavior:
- prompt for one text line;
- read the full line;
- output the number of characters in that line.

Required observable rules:
- spaces count as characters;
- an empty line is valid input and produces count `0`.

### SPEC-JSB-009 — Exercise 4: mixed-type input
Behavior:
- collect exactly three values from the user:
  - name as text line;
  - age as integer;
  - height in meters as decimal number;
- print a summary that echoes all three values back to the user.

Required observable rules:
- the summary includes all entered values;
- age is treated as an integer;
- height is treated as a decimal number.

### SPEC-JSB-010 — Exercise 5: even/odd check
Behavior:
- prompt for one integer;
- output whether the number is even or odd.

Required observable rule:
- the parity decision is based on the entered integer value only.

### SPEC-JSB-011 — Exercise 6: maximum of a list
Behavior:
- prompt for the number of items in the list (`N`);
- if `N` is valid and greater than zero, read exactly `N` integers;
- output the maximum value among the entered integers.

Required observable rules:
- `N` must be greater than zero;
- negative values in the list are allowed;
- when all entered numbers are equal, that shared value is returned as the maximum.

### SPEC-JSB-012 — Exercise 7: password check
Behavior:
- prompt for one password line;
- compare the entered value with the fixed reference password `Java123`;
- output whether access is granted or denied.

Required observable rules:
- comparison is exact and case-sensitive;
- leading/trailing spaces entered by the user are part of the compared value unless the implementation explicitly documents otherwise; by default they are not trimmed.

## Error Handling and Edge Cases

### SPEC-JSB-013 — Invalid numeric input
For exercises that expect numeric input (Exercises 2, 4, 5, 6):
- invalid numeric input SHALL produce a short human-readable error message;
- the program SHALL terminate cleanly after the error;
- the program SHALL NOT print a raw stack trace in normal invalid-input handling.

### SPEC-JSB-014 — Invalid list size
For Exercise 6:
- if `N <= 0`, the program SHALL print a validation error message and terminate cleanly;
- if `N` itself is not numeric, it is handled under `SPEC-JSB-013`.

### SPEC-JSB-015 — Scanner lifecycle
Each exercise SHALL close its `Scanner` before program termination.

## Artifacts Required for Delivery

### SPEC-JSB-016 — Screenshot set
The repository delivery SHALL include a screenshot set with at least **7 screenshots**, one successful run per exercise.

Required screenshot contract:
- screenshots are stored under a dedicated artifacts location in the repository;
- filenames are ordered and mapped one-to-one to Exercises 1-7;
- each screenshot visibly contains the prompt(s), the user's entered input, and the final output.

Recommended stable filenames:
- `01-greeting.png`
- `02-sum.png`
- `03-char-count.png`
- `04-mixed-types.png`
- `05-even-odd.png`
- `06-max-of-list.png`
- `07-password-check.png`

### SPEC-JSB-017 — DOCX report
The repository delivery SHALL include one DOCX report with embedded screenshots.

Minimum report contents:
- title of the assignment/project;
- short statement that the project contains 7 Java Scanner console exercises;
- for each exercise: objective, brief run description, embedded screenshot, short result note;
- a concluding section summarizing completion.

The report SHALL reference all 7 exercises and SHALL embed, not merely link to, the screenshots.

## Minimal Verification Expectations

### SPEC-JSB-018 — Build and run verification
Before the ticket is considered done, verification evidence SHALL show:
- the project builds successfully as the new Java workbook;
- each of the 7 exercises can be run individually;
- each exercise produces the expected observable behavior for at least one happy-path sample input.

### SPEC-JSB-019 — Negative-path verification
Verification evidence SHALL also cover at least these failure cases:
- non-integer input in Exercise 2;
- non-numeric age or non-numeric height in Exercise 4;
- non-integer input in Exercise 5;
- invalid list size (`0` or negative) in Exercise 6.

## State Model

```mermaid
stateDiagram-v2
    [*] --> AwaitingPrompt
    AwaitingPrompt --> ReadingInput: prompt shown
    ReadingInput --> ValidatingInput: token/line received
    ValidatingInput --> SuccessOutput: input valid
    ValidatingInput --> ErrorOutput: input invalid
    SuccessOutput --> ScannerClosed: result printed
    ErrorOutput --> ScannerClosed: error printed
    ScannerClosed --> [*]
```

## Acceptance Criteria

- **AC-1** (`SPEC-JSB-001`, `SPEC-JSB-005`): Repository-facing docs and project identity describe the Java Scanner workbook rather than the previous Kotlin food-diary / csv-json-converter app.
- **AC-2** (`SPEC-JSB-002`, `SPEC-JSB-003`, `SPEC-JSB-004`): The project exposes exactly 7 independently runnable Java console exercises using `Scanner`, with no mandatory launcher.
- **AC-3** (`SPEC-JSB-006`): Exercise 1 greets the user using the full entered name.
- **AC-4** (`SPEC-JSB-007`, `SPEC-JSB-013`): Exercise 2 sums two integers and handles invalid integer input cleanly.
- **AC-5** (`SPEC-JSB-008`): Exercise 3 counts characters in a full input line, including spaces, and accepts an empty line.
- **AC-6** (`SPEC-JSB-009`, `SPEC-JSB-013`): Exercise 4 reads text/integer/decimal inputs and echoes them in a summary; invalid numeric input is handled cleanly.
- **AC-7** (`SPEC-JSB-010`, `SPEC-JSB-013`): Exercise 5 reports whether an integer is even or odd and handles invalid integer input cleanly.
- **AC-8** (`SPEC-JSB-011`, `SPEC-JSB-013`, `SPEC-JSB-014`): Exercise 6 reads a positive item count, then that many integers, and outputs the maximum; invalid count/input is handled cleanly.
- **AC-9** (`SPEC-JSB-012`): Exercise 7 compares a user-entered password against `Java123` exactly and reports granted/denied access.
- **AC-10** (`SPEC-JSB-015`): Each exercise closes its `Scanner` before termination.
- **AC-11** (`SPEC-JSB-016`, `SPEC-JSB-017`, `SPEC-JSB-018`, `SPEC-JSB-019`): Delivery includes the screenshot set, a DOCX report with embedded screenshots, and verification evidence for happy-path and required negative-path runs.

## Scenarios for Programmer / QA

- **SC-1:** Run Exercise 1 with input `Анна Мария`; observe greeting includes `Анна Мария`.
- **SC-2:** Run Exercise 2 with inputs `7` and `5`; observe reported sum `12`.
- **SC-3:** Run Exercise 2 with input `abc` for one integer; observe a readable error message and clean termination.
- **SC-4:** Run Exercise 3 with input `a b`; observe reported character count `3`.
- **SC-5:** Run Exercise 3 with an empty line; observe reported character count `0`.
- **SC-6:** Run Exercise 4 with `Иван`, `20`, `1.82`; observe summary includes all three values.
- **SC-7:** Run Exercise 5 with `4`; observe even result. Run with `5`; observe odd result.
- **SC-8:** Run Exercise 6 with `N=5` and values `-3 9 9 1 0`; observe maximum `9`.
- **SC-9:** Run Exercise 6 with `N=0`; observe validation error and clean termination.
- **SC-10:** Run Exercise 7 with `Java123`; observe access granted. Run with `java123`; observe access denied.

## Compatibility / Migration Notes

- The previous Kotlin application is intentionally replaced.
- Legacy user-facing documentation that describes the old application SHALL be removed or rewritten.
- No backward compatibility with the previous food-diary behavior is required.
