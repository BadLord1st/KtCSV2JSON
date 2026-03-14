# Traceability

## Active product

Текущий активный продукт репозитория: [contacts-console-sqlite](../features/contacts-console-sqlite.md)

| Ticket | Spec | AC | Scenario | Tests | Code |
| --- | --- | --- | --- | --- | --- |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-001`,`SPEC-CON-003` | AC-1, AC-2 | SC-CON-001 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#showsMenuAndEmptyListMessage` | `README.md`, `build.gradle.kts`, `src/main/java/com/badwolf/contacts/ContactsApplication.java`, `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-002` | AC-3 | SC-CON-002, SC-CON-009 | `src/test/java/com/badwolf/contacts/SQLiteContactRepositoryTest.java#createsContactsTableWithRequiredSchema`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#persistsDataAcrossRunsUsingSameSqliteFile` | `src/main/java/com/badwolf/contacts/SQLiteContactRepository.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-004`,`SPEC-CON-005`,`SPEC-CON-010` | AC-4, AC-6, AC-7 | SC-CON-002, SC-CON-003, SC-CON-004 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#addsContactWithEmptyPhoneAndPrintsBlankPhoneColumn`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#showsMenuAndEmptyListMessage` | `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java`, `src/main/java/com/badwolf/contacts/Contact.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-004`,`SPEC-CON-008`,`SPEC-CON-010` | AC-4, AC-5, AC-6 | SC-CON-010, SC-CON-011 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#addsContactWithServicePhoneCharacters`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#addsContactWithFormattedPhone`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#rejectsPhoneWithCyrillicLettersWithoutSaving`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#rejectsPhoneWithMixedAlphaNumericInputWithoutSaving` | `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-006`,`SPEC-CON-010` | AC-4, AC-6, AC-7 | SC-CON-005 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#searchesBySubstringIgnoringCase`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#printsReadableMessageWhenSearchFindsNothing` | `src/main/java/com/badwolf/contacts/SQLiteContactRepository.java`, `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-007`,`SPEC-CON-008`,`SPEC-CON-010` | AC-4, AC-5, AC-6 | SC-CON-006, SC-CON-007 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#deletesExistingContactAndReportsMissingId`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#handlesInvalidInputWithoutCrash` | `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java` |
| T-0004 | [contacts-console-sqlite](../features/contacts-console-sqlite.md) `SPEC-CON-009` | AC-5 | SC-CON-008 | `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#failsGracefullyWhenDatabaseInitializationFails`, `src/test/java/com/badwolf/contacts/ContactsConsoleAppTest.java#printsReadableMessageWhenDatabaseOperationFails` | `src/main/java/com/badwolf/contacts/ContactsConsoleApp.java` |

## Superseded active identities

- `T-0002` graphical RPS product is superseded by `T-0004` and is no longer the active repository identity.
