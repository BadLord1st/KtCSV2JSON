# Contacts Console SQLite

Java console application for managing contacts with persistent storage in SQLite.

Main features:

- add a contact with required name and optional phone number;
- list all contacts with header `ID | Имя | Телефон`;
- search by name substring without case sensitivity;
- delete a contact by positive integer ID;
- safe handling of invalid input and readable Russian messages.

## Requirements

- Java 21+
- Gradle wrapper from this repository
- no graphical environment required

## Build and test

```bash
./gradlew test
./gradlew clean build
```

## Run the application

Run from a normal terminal: both Gradle application tasks now forward stdin to the console app, so the menu stays interactive.

```bash
./gradlew runContacts
```

Or with the standard application task:

```bash
./gradlew run
```

By default the app uses `contacts.db` in the current working directory. You can override the database file path by passing it as the first application argument.

## Persistence

SQLite database file:

```text
./contacts.db
```

On startup the application ensures the table below exists:

```sql
contacts(
  id INTEGER PRIMARY KEY AUTOINCREMENT,
  name TEXT NOT NULL,
  phone TEXT
)
```

## Project layout

- `src/main/java/com/badwolf/contacts/` — console app and SQLite persistence
- `src/test/java/com/badwolf/contacts/` — console and repository tests
- `docs/spec/features/contacts-console-sqlite.md` — approved product spec
- `docs/spec/traceability/traceability.md` — spec → tests → code mapping
