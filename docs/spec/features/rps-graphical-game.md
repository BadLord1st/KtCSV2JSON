# Graphical Rock-Paper-Scissors Game

Links:
- [[spec-index]]
- [[traceability]]

## Overview

Ticket: `T-0002`

This repository shall be repurposed into a desktop graphical Rock-Paper-Scissors game.
The new product replaces the current Java Scanner workbook as the repository's active identity.

## Scope

### In scope

- A local desktop GUI game with one main application window.
- Match modes: Player vs Computer (`PvC`) and local hot-seat Player vs Player (`PvP`).
- Pre-match selection of round count.
- Per-round gesture reveal, round result, running score, and final match summary.
- Persistent local statistics view available inside the application.
- Visual polish limited to color themes, gesture visuals, notifications, and lightweight animation.
- User settings for look and feel.

### Out of scope

- Network multiplayer.
- Account systems, cloud sync, or shared multi-user statistics.
- Complex asset pipelines, 3D graphics, or audio.
- Tournament brackets, AI difficulty levels, or custom gestures beyond rock/paper/scissors.
- Backward compatibility with the workbook product.

## Assumptions

- **ASSUMPTION-A1:** The minimal practical graphical stack for this repository is Java Swing on Java 21 because it works with the existing Gradle/Java setup and does not require extra runtime modules such as JavaFX.
- **ASSUMPTION-A2:** `PvP` means two human players on the same machine in sequential hot-seat turns; simultaneous hidden input devices are not required.
- **ASSUMPTION-A3:** Round count is selected from a fixed odd-number list `1`, `3`, `5`, `7`, `9` to keep setup simple and avoid invalid free-form input.
- **ASSUMPTION-A4:** Statistics are local to the current machine/user profile and only completed matches affect persisted totals.
- **ASSUMPTION-A5:** Gesture visuals may be implemented with Unicode emoji/icons or bundled local images; external image downloads are not required.

## Non-negotiable scope clarification

The phrase "graphical complicated version" is narrowed in this ticket to the smallest acceptable desktop GUI that still feels meaningfully richer than a console app.
It SHALL therefore include all of the following:

- a persistent application window;
- clickable interactive navigation;
- separate views for main menu, setup, match, statistics, and settings;
- color-based visual styling;
- gesture visualization for rock, paper, and scissors;
- user-visible notifications;
- running scoreboard and final summary;
- a lightweight round reveal animation that can be turned off.

Console-only output, ANSI colors in terminal, or ASCII-only launcher flows do **not** satisfy this spec.

## Product and Stack Contract

### SPEC-RPS-001 — Repository product identity
The repository SHALL present itself as a graphical Rock-Paper-Scissors game and SHALL no longer present the workbook as the active user-facing product.

### SPEC-RPS-002 — Required graphical stack
The required implementation class of product SHALL be a local Java desktop GUI application using Swing-compatible windowed controls.

Observable implications:
- the primary user interaction happens inside a desktop window rather than a console prompt loop;
- buttons, labels, panels, and dialogs/banners are acceptable UI primitives;
- JavaFX is not required by this contract.

### SPEC-RPS-003 — Single-window application shape
The product SHALL open into one main window containing switchable views/screens rather than multiple detached primary workflows.

## Navigation and Screen Contract

### SPEC-RPS-004 — Main menu
On launch, the user SHALL land on a main menu that visibly presents exactly these primary actions:
- `New Match`
- `Statistics`
- `Settings`
- `Exit`

The main menu SHALL be clickable with clear focus/hover/selection feedback.

### SPEC-RPS-005 — Secondary navigation
The `Statistics` and `Settings` views SHALL expose a visible `Back` action returning to the main menu.

Leaving an in-progress match via `Back`, `Main Menu`, or window close SHALL require confirmation because match progress is otherwise discarded.

### SPEC-RPS-006 — Match setup defaults and round count
Selecting `New Match` SHALL open a setup view with these controls:
- mode selector: `PvC` or `PvP`;
- round-count selector with allowed values `1`, `3`, `5`, `7`, `9`;
- `Start Match`;
- `Back`.

Default setup values SHALL be:
- mode = `PvC`;
- rounds = `3`.

## Gameplay Contract

### SPEC-RPS-007 — Supported modes
The game SHALL support exactly two match modes:
- `PvC`: one local human player versus one computer opponent;
- `PvP`: two local human players on the same machine in hot-seat flow.

### SPEC-RPS-008 — Valid gestures and round resolution
Each round SHALL allow exactly three gestures: `Rock`, `Paper`, `Scissors`.

Round winner rules:
- Rock beats Scissors;
- Scissors beats Paper;
- Paper beats Rock;
- identical gestures produce a draw.

### SPEC-RPS-009 — PvC round flow
In `PvC` mode, each round SHALL behave as follows:
1. The match view shows the current round number, current score, and three gesture buttons/cards.
2. The human player selects one gesture.
3. The UI temporarily locks further gesture input for that round.
4. The computer choice is resolved.
5. Both choices are revealed together.
6. The round result label is shown.
7. The user proceeds to the next round or summary via an explicit `Next Round` / `View Summary` action.

### SPEC-RPS-010 — PvP hot-seat round flow
In `PvP` mode, each round SHALL behave as follows:
1. The UI prompts `Player 1` to choose a gesture.
2. After `Player 1` locks a choice, the actual gesture is hidden and replaced with a neutral `Choice locked` state.
3. The UI shows a handover prompt instructing users to pass control to `Player 2`.
4. `Player 2` chooses a gesture.
5. Only after both choices are locked does the UI reveal both gestures and the round result.

The UI SHALL NOT reveal `Player 1`'s actual gesture to `Player 2` before both choices are locked.

### SPEC-RPS-011 — Per-round reveal and result presentation
After both round choices are available, the round result area SHALL display:
- each side's gesture visual;
- each side's gesture text label;
- a round outcome message: `Player 1 wins the round`, `Computer wins the round`, `Player 2 wins the round`, or `Round draw`.

### SPEC-RPS-012 — Running scoreboard
During a match, the match view SHALL always show a running scoreboard with:
- selected mode;
- configured total rounds;
- current round index;
- round wins for side A;
- round wins for side B;
- draw count.

### SPEC-RPS-013 — Match completion rule
The match SHALL end after exactly the configured number of rounds has been completed.
The match SHALL NOT end early when one side becomes mathematically unreachable.

### SPEC-RPS-014 — Final match summary
After the last round, the application SHALL show a summary view containing:
- mode;
- configured round count;
- wins for each side;
- draw count;
- final match outcome: `Player 1 wins`, `Computer wins`, `Player 2 wins`, or `Match draw`;
- actions: `Rematch`, `Main Menu`.

`Rematch` SHALL start a new match using the last selected mode and round count.

## Statistics and Persistence Contract

### SPEC-RPS-015 — Persistent statistics scope
The application SHALL persist cumulative statistics across application restarts for completed matches only.

### SPEC-RPS-016 — Statistics data contract
The persisted statistics model SHALL contain, at minimum, these counters:
- total matches played;
- total rounds played;
- total drawn rounds;
- PvC matches played;
- PvC matches won by human player;
- PvC matches won by computer;
- PvC match draws;
- PvP matches played;
- PvP matches won by Player 1;
- PvP matches won by Player 2;
- PvP match draws.

### SPEC-RPS-017 — Statistics view
The `Statistics` view SHALL display the latest persisted values for all counters from `SPEC-RPS-016`.

The view SHALL also show one of these states:
- normal statistics content when data exists;
- a zeroed-empty state when no completed match has yet been saved.

### SPEC-RPS-018 — Persistence medium behavior
Persistence SHALL be local file-based storage under an application-controlled path on the local machine.

Minimum persistence guarantees:
- the app creates the storage file on first successful save if it does not already exist;
- restarting the app reloads the last successfully saved statistics and settings;
- incomplete matches do not alter persisted statistics;
- a corrupted or unreadable persistence file does not crash the application during startup.

Implementation format is intentionally unspecified here; JSON, properties, or another simple local text format are acceptable if the observable behavior remains the same.

## Visual and Look-and-Feel Contract

### SPEC-RPS-019 — Required visual scope
The UI SHALL visibly improve on a plain form by including all of the following:
- a theme with non-default color usage for background, primary actions, and result emphasis;
- gesture visuals for Rock, Paper, and Scissors;
- visually distinct result states for win / loss / draw;
- notifications for save/error/status events.

### SPEC-RPS-020 — Gesture visual contract
Each gesture SHALL have a consistent visual token used everywhere the gesture appears.
Allowed implementations include:
- emoji/unicode icon + text label;
- bundled local image + text label;
- stylized ASCII/text badge + color.

The same application SHALL use one consistent gesture style at a time.

### SPEC-RPS-021 — Notifications
The UI SHALL surface user-visible notifications for at least these events:
- settings saved;
- statistics saved after a completed match;
- persistence load/save failure.

Success notifications may be inline banners or transient status messages.
Persistence failure notifications SHALL be non-silent and human-readable.

### SPEC-RPS-022 — Lightweight animation
The application SHALL support a lightweight, short-duration visual transition between choice lock and round reveal.

Acceptable minimum behavior:
- a reveal delay, highlight pulse, or card flip substitute lasting no more than `500 ms` before the result is shown.

The game SHALL remain fully playable when animations are disabled.

### SPEC-RPS-023 — Settings view
The `Settings` view SHALL allow the user to change at least these look-and-feel settings:
- theme: `Light` or `Dark`;
- gesture style: `Emoji` or `Text`;
- animation: `On` or `Off`.

The settings view SHALL provide explicit `Save` and `Back` actions.

### SPEC-RPS-024 — Settings persistence and application
Saved settings SHALL persist across application restarts.

Behavior rules:
- theme changes apply immediately after save or on next shown view without requiring app restart;
- gesture-style changes affect future gesture rendering in setup/match/summary screens;
- animation setting changes affect the next round reveal.

### SPEC-RPS-028 — Readability and contrast baseline
On every supported application theme (`Light`, `Dark`) and supported platform look-and-feel, user-visible text and interactive controls SHALL remain readable.

This requirement applies at minimum to:
- main menu and summary action buttons;
- setup/settings labels and combo-box selected values;
- statistics/body text;
- match scoreboard, prompts, result text, and gesture labels;
- success/error/status notifications.

Minimum contrast rules:
- normal text SHALL meet at least `4.5:1` contrast against the rendered surface behind it;
- large text (`>= 18 pt` regular or `>= 14 pt` bold) and control-state indicators needed for recognition SHALL meet at least `3:1` contrast.

### SPEC-RPS-029 — Theme application safety
Applying or loading a supported theme SHALL NOT produce white-on-white, dark-on-dark, or otherwise effectively invisible text on any app-defined surface.

If platform look-and-feel defaults would reduce readability on an app-defined background or control fill, the application SHALL override foreground/background styling as needed to satisfy `SPEC-RPS-028`.

## Edge Cases and Failure Modes

### SPEC-RPS-025 — In-progress match interruption
If the user attempts to leave an in-progress match, the application SHALL show a confirmation prompt explaining that current match progress will be lost.

If the user confirms exit:
- the current match is abandoned;
- no match statistics are saved for that abandoned match;
- the app returns to the requested destination or exits.

If the user cancels exit, the match continues unchanged.

### SPEC-RPS-026 — Persistence failure handling
If statistics or settings cannot be loaded or saved:
- the application SHALL remain usable;
- the failure SHALL be communicated with a readable notification;
- the app SHALL fall back to safe defaults for the current session when load fails.

Safe defaults for the current session are:
- statistics counters treated as zeroed values;
- theme = `Light`;
- gesture style = `Emoji`;
- animation = `On`.

### SPEC-RPS-027 — Window close behavior
Closing the main window SHALL behave the same as selecting `Exit`.
If no match is in progress, the app exits directly.
If a match is in progress, `SPEC-RPS-025` applies.

## State Model

```mermaid
stateDiagram-v2
    [*] --> MainMenu
    MainMenu --> Setup: New Match
    MainMenu --> Statistics: Statistics
    MainMenu --> Settings: Settings
    MainMenu --> ExitApp: Exit
    Statistics --> MainMenu: Back
    Settings --> MainMenu: Back
    Setup --> MainMenu: Back
    Setup --> MatchRound: Start Match
    MatchRound --> MatchRound: Next Round
    MatchRound --> MatchSummary: Last round resolved
    MatchRound --> LeaveConfirm: Back/Main Menu/Window close
    LeaveConfirm --> MatchRound: Cancel
    LeaveConfirm --> MainMenu: Confirm leave to menu
    LeaveConfirm --> ExitApp: Confirm exit app
    MatchSummary --> MatchRound: Rematch
    MatchSummary --> MainMenu: Main Menu
    ExitApp --> [*]
```

## Acceptance Criteria

- **AC-1** (`SPEC-RPS-001`, `SPEC-RPS-002`, `SPEC-RPS-003`): The repository's active product is a windowed graphical Rock-Paper-Scissors app rather than the previous workbook.
- **AC-2** (`SPEC-RPS-004`, `SPEC-RPS-005`, `SPEC-RPS-006`): The app starts in a main menu and supports interactive navigation to setup, statistics, settings, and exit.
- **AC-3** (`SPEC-RPS-007`, `SPEC-RPS-009`, `SPEC-RPS-010`): The app supports both PvC and local hot-seat PvP with the required round flows.
- **AC-4** (`SPEC-RPS-006`, `SPEC-RPS-013`): Before a match starts, the user can choose round count from `1/3/5/7/9`, and the match plays exactly that many rounds.
- **AC-5** (`SPEC-RPS-008`, `SPEC-RPS-011`, `SPEC-RPS-012`): Each round shows both final choices, the round result, and an updated running score.
- **AC-6** (`SPEC-RPS-014`): After the last round, the app shows a final match summary with rematch and main-menu actions.
- **AC-7** (`SPEC-RPS-015`, `SPEC-RPS-016`, `SPEC-RPS-017`, `SPEC-RPS-018`): Completed-match statistics persist across restarts and can be viewed inside the app.
- **AC-8** (`SPEC-RPS-019`, `SPEC-RPS-020`, `SPEC-RPS-021`, `SPEC-RPS-022`, `SPEC-RPS-028`, `SPEC-RPS-029`): The UI includes color styling, gesture visuals, notifications, and a lightweight round reveal animation, and text-bearing controls/content remain readable in supported themes and platform look-and-feel.
- **AC-9** (`SPEC-RPS-023`, `SPEC-RPS-024`): The app provides persistent look-and-feel settings for theme, gesture style, and animation.
- **AC-10** (`SPEC-RPS-025`, `SPEC-RPS-026`, `SPEC-RPS-027`): Match interruption and persistence failures are handled without silent data loss or application crash.

## Scenarios for Programmer / QA

- **SC-1:** Launch app; observe main menu with `New Match`, `Statistics`, `Settings`, `Exit`.
- **SC-2:** Open `New Match`; observe defaults `PvC` and `3` rounds; change rounds to `5`; start match.
- **SC-3:** In `PvC`, choose `Rock`; observe computer choice revealed together with player choice, round outcome, and updated score.
- **SC-4:** In `PvC`, finish a `3`-round match; observe final summary with wins, draws, and `Rematch`/`Main Menu`.
- **SC-5:** In `PvP`, lock `Player 1` choice; observe hidden `Choice locked` state and handover prompt before `Player 2` acts.
- **SC-6:** In `PvP`, complete one round with different choices; observe both gestures revealed only after both choices are locked.
- **SC-7:** Complete at least one match, restart the application, open `Statistics`; observe persisted counters are retained.
- **SC-8:** Open `Settings`; switch theme, gesture style, and animation; save; observe a success notification, visible application of the new look and feel, and readable labels/controls after the change.
- **SC-9:** Disable animation; play a round; observe immediate reveal without transitional delay.
- **SC-10:** Enable animation; play a round; observe a short reveal transition not exceeding `500 ms`.
- **SC-11:** Attempt to leave an in-progress match; observe confirmation; cancel; match state remains unchanged.
- **SC-12:** Attempt to leave an in-progress match again; confirm exit; observe return to menu or app exit with no saved partial-match statistics.
- **SC-13:** Start app with no existing persistence file; observe zeroed statistics and usable default settings.
- **SC-14:** Start app with corrupted persistence data; observe readable error notification, safe defaults, and continued usability.
- **SC-15:** In `Light` theme, verify main menu button labels, setup/settings labels, statistics text, score/result text, and footer notification text remain readable against their rendered surfaces.
- **SC-16:** Switch to `Dark` theme and repeat `SC-15`; verify no menu button label, combo-box value, body text, or notification text becomes effectively invisible.

## Compatibility / Migration Notes

- The current workbook identity is intentionally superseded by this game.
- Root documentation, Gradle run surfaces, package naming, and user-facing artifacts may be rewritten to match the new product.
- No migration of workbook data or workbook behavior is required.
