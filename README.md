# Graphical Rock-Paper-Scissors Game

Single-window Java Swing desktop game with:

- main menu, setup, match, statistics, and settings screens;
- PvC and local hot-seat PvP modes;
- fixed round counts: `1 / 3 / 5 / 7 / 9`;
- per-round gesture reveal, running score, and final summary;
- persistent local statistics and settings with safe fallback on file problems;
- light/dark theming, emoji/text gesture styles, notifications, and optional reveal animation.

## Requirements

- Java 21+
- Gradle wrapper from this repository
- graphical desktop environment for `run` / `runGame`

## Build and test

```bash
./gradlew test
./gradlew clean build
```

## Run the game

```bash
./gradlew runGame
```

Or with the standard application task:

```bash
./gradlew run
```

If launched in a headless environment, the app fails fast with a clear error because the primary UX is graphical.

## Persistence

The app stores local files under:

```text
~/.graphical-rps-game/
```

Files:

- `settings.properties`
- `statistics.properties`

If a file is missing, unreadable, or corrupted, the app stays usable and falls back to safe defaults for the current session.

## Project layout

- `src/main/java/com/badwolf/rps/` — application, UI, game logic, and persistence
- `src/test/java/com/badwolf/rps/` — unit tests for rules, controller flow, persistence fallback, and startup safety
- `docs/spec/features/rps-graphical-game.md` — approved product spec
- `docs/spec/traceability/traceability.md` — spec → tests → code mapping
