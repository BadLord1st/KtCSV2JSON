package com.badwolf.contacts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.StringReader;
import java.io.StringWriter;
import java.nio.file.Path;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactsConsoleAppTest {
    @TempDir
    Path tempDir;

    @Test
    void showsMenuAndEmptyListMessage() {
        String output = runApp("2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("1. Добавить контакт"));
        assertTrue(output.contains("2. Показать все контакты"));
        assertTrue(output.contains("3. Найти по имени"));
        assertTrue(output.contains("4. Удалить по ID"));
        assertTrue(output.contains("5. Выход"));
        assertTrue(output.contains("ID | Имя | Телефон"));
        assertTrue(output.contains("Список контактов пуст."));
        assertTrue(output.contains("Программа завершена."));
    }

    @Test
    void addsContactWithEmptyPhoneAndPrintsBlankPhoneColumn() {
        String output = runApp("1\nМария\n\n2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Контакт добавлен."));
        assertTrue(output.contains("ID | Имя | Телефон"));
        assertTrue(output.contains("1 | Мария |"));
    }

    @Test
    void addsContactWithServicePhoneCharacters() {
        String output = runApp("1\nБаланс\n*100#\n2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Контакт добавлен."));
        assertTrue(output.contains("1 | Баланс | *100#"));
    }

    @Test
    void addsContactWithFormattedPhone() {
        String output = runApp("1\nМария\n+7 (999) 123-45-67\n2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Контакт добавлен."));
        assertTrue(output.contains("1 | Мария | +7 (999) 123-45-67"));
    }

    @Test
    void rejectsPhoneWithCyrillicLettersWithoutSaving() {
        String output = runApp("1\nМария\nорпро\n2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Некорректный телефон. Допустимы только цифры, пробелы и символы + - ( ) # *."));
        assertFalse(output.contains("Контакт добавлен."));
        assertTrue(output.contains("Список контактов пуст."));
    }

    @Test
    void rejectsPhoneWithMixedAlphaNumericInputWithoutSaving() {
        String output = runApp("1\nМария\nabc123\n2\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Некорректный телефон. Допустимы только цифры, пробелы и символы + - ( ) # *."));
        assertFalse(output.contains("Контакт добавлен."));
        assertTrue(output.contains("Список контактов пуст."));
    }

    @Test
    void searchesBySubstringIgnoringCase() throws SQLException {
        Path dbPath = tempDir.resolve("contacts.db");
        try (SQLiteContactRepository repository = new SQLiteContactRepository("jdbc:sqlite:" + dbPath.toAbsolutePath())) {
            repository.initialize();
            repository.addContact("ИВАН", "111");
            repository.addContact("Анна", "222");
        }

        String output = runApp("3\nив\n5\n", dbPath);

        assertTrue(output.contains("ID | Имя | Телефон"));
        assertTrue(output.contains("1 | ИВАН | 111"));
        assertFalse(output.contains("Анна"));
    }

    @Test
    void printsReadableMessageWhenSearchFindsNothing() {
        String output = runApp("3\nzzz\n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Контакты не найдены."));
    }

    @Test
    void deletesExistingContactAndReportsMissingId() throws SQLException {
        Path dbPath = tempDir.resolve("contacts.db");
        try (SQLiteContactRepository repository = new SQLiteContactRepository("jdbc:sqlite:" + dbPath.toAbsolutePath())) {
            repository.initialize();
            repository.addContact("Пётр", "333");
        }

        String output = runApp("4\n1\n4\n999\n5\n", dbPath);

        assertTrue(output.contains("Контакт удалён."));
        assertTrue(output.contains("Контакт с ID 999 не найден."));
    }

    @Test
    void handlesInvalidInputWithoutCrash() {
        String output = runApp("9\n4\nabc\n1\n   \n3\n   \n5\n", tempDir.resolve("contacts.db"));

        assertTrue(output.contains("Некорректный пункт меню. Выберите число от 1 до 5."));
        assertTrue(output.contains("ID должен быть положительным целым числом."));
        assertTrue(output.contains("Имя не может быть пустым."));
        assertTrue(output.contains("Строка поиска не может быть пустой."));
        assertTrue(output.contains("Программа завершена."));
    }

    @Test
    void persistsDataAcrossRunsUsingSameSqliteFile() {
        Path dbPath = tempDir.resolve("contacts.db");

        String firstRunOutput = runApp("1\nОльга\n555\n5\n", dbPath);
        String secondRunOutput = runApp("2\n5\n", dbPath);

        assertTrue(firstRunOutput.contains("Контакт добавлен."));
        assertTrue(secondRunOutput.contains("1 | Ольга | 555"));
    }

    @Test
    void failsGracefullyWhenDatabaseInitializationFails() {
        StringWriter output = new StringWriter();
        ContactsConsoleApp app = new ContactsConsoleApp(
                new StringReader(""),
                output,
                () -> new FailingRepository()
        );

        int exitCode = app.run();

        assertEquals(1, exitCode);
        assertTrue(output.toString().contains("Не удалось инициализировать базу данных: тестовая ошибка подключения"));
        assertFalse(output.toString().contains("Exception"));
    }

    @Test
    void printsReadableMessageWhenDatabaseOperationFails() {
        StringWriter output = new StringWriter();
        ContactsConsoleApp app = new ContactsConsoleApp(
                new StringReader("2\n5\n"),
                output,
                () -> new OperationFailingRepository()
        );

        int exitCode = app.run();

        assertEquals(0, exitCode);
        assertTrue(output.toString().contains("Ошибка базы данных: ошибка чтения списка"));
        assertTrue(output.toString().contains("Программа завершена."));
    }

    private String runApp(String input, Path dbPath) {
        StringWriter output = new StringWriter();
        ContactsConsoleApp app = new ContactsConsoleApp(
                new StringReader(input),
                output,
                () -> new SQLiteContactRepository("jdbc:sqlite:" + dbPath.toAbsolutePath())
        );

        assertEquals(0, app.run());
        return output.toString();
    }

    private static final class FailingRepository implements ContactRepository {
        @Override
        public void initialize() throws SQLException {
            throw new SQLException("тестовая ошибка подключения");
        }

        @Override
        public void addContact(String name, String phone) {
        }

        @Override
        public java.util.List<Contact> findAll() {
            return java.util.List.of();
        }

        @Override
        public java.util.List<Contact> findByName(String query) {
            return java.util.List.of();
        }

        @Override
        public boolean deleteById(long id) {
            return false;
        }

        @Override
        public void close() {
        }
    }

    private static final class OperationFailingRepository implements ContactRepository {
        @Override
        public void initialize() {
        }

        @Override
        public void addContact(String name, String phone) {
        }

        @Override
        public java.util.List<Contact> findAll() throws SQLException {
            throw new SQLException("ошибка чтения списка");
        }

        @Override
        public java.util.List<Contact> findByName(String query) {
            return java.util.List.of();
        }

        @Override
        public boolean deleteById(long id) {
            return false;
        }

        @Override
        public void close() {
        }
    }
}
