package com.badwolf.contacts;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;
import java.util.function.Supplier;

public final class ContactsConsoleApp {
    private static final Pattern VALID_PHONE_PATTERN = Pattern.compile("[0-9 +\\-()#*]+");

    private final BufferedReader input;
    private final PrintWriter output;
    private final Supplier<ContactRepository> repositoryFactory;

    public ContactsConsoleApp(Reader input, Writer output, Supplier<ContactRepository> repositoryFactory) {
        this.input = new BufferedReader(input);
        this.output = new PrintWriter(output, true);
        this.repositoryFactory = repositoryFactory;
    }

    public int run() {
        try (ContactRepository repository = repositoryFactory.get()) {
            repository.initialize();
            return runMenu(repository);
        } catch (SQLException exception) {
            output.println("Не удалось инициализировать базу данных: " + safeMessage(exception));
            return 1;
        }
    }

    private int runMenu(ContactRepository repository) {
        while (true) {
            printMenu();
            String choice = prompt("Выберите пункт: ");
            if (choice == null) {
                output.println("Программа завершена.");
                return 0;
            }

            try {
                switch (choice.trim()) {
                    case "1" -> {
                        if (handleAdd(repository)) {
                            return 0;
                        }
                    }
                    case "2" -> handleList(repository);
                    case "3" -> {
                        if (handleSearch(repository)) {
                            return 0;
                        }
                    }
                    case "4" -> {
                        if (handleDelete(repository)) {
                            return 0;
                        }
                    }
                    case "5" -> {
                        output.println("Программа завершена.");
                        return 0;
                    }
                    default -> output.println("Некорректный пункт меню. Выберите число от 1 до 5.");
                }
            } catch (SQLException exception) {
                output.println("Ошибка базы данных: " + safeMessage(exception));
            }
        }
    }

    private boolean handleAdd(ContactRepository repository) throws SQLException {
        String name = prompt("Введите имя: ");
        if (name == null) {
            output.println("Программа завершена.");
            return true;
        }
        String normalizedName = name.trim();
        if (normalizedName.isEmpty()) {
            output.println("Имя не может быть пустым.");
            return false;
        }

        String phone = prompt("Введите телефон: ");
        if (phone == null) {
            output.println("Программа завершена.");
            return true;
        }
        String normalizedPhone = phone.trim();
        if (!normalizedPhone.isEmpty() && !VALID_PHONE_PATTERN.matcher(normalizedPhone).matches()) {
            output.println("Некорректный телефон. Допустимы только цифры, пробелы и символы + - ( ) # *.");
            return false;
        }

        repository.addContact(normalizedName, normalizedPhone.isEmpty() ? null : normalizedPhone);
        output.println("Контакт добавлен.");
        return false;
    }

    private void handleList(ContactRepository repository) throws SQLException {
        printContacts(repository.findAll(), "Список контактов пуст.");
    }

    private boolean handleSearch(ContactRepository repository) throws SQLException {
        String query = prompt("Введите имя или часть имени: ");
        if (query == null) {
            output.println("Программа завершена.");
            return true;
        }
        String normalizedQuery = query.trim();
        if (normalizedQuery.isEmpty()) {
            output.println("Строка поиска не может быть пустой.");
            return false;
        }

        List<Contact> contacts = repository.findByName(normalizedQuery);
        if (contacts.isEmpty()) {
            output.println("Контакты не найдены.");
            return false;
        }
        printContacts(contacts, null);
        return false;
    }

    private boolean handleDelete(ContactRepository repository) throws SQLException {
        String rawId = prompt("Введите ID контакта: ");
        if (rawId == null) {
            output.println("Программа завершена.");
            return true;
        }

        long id;
        try {
            id = Long.parseLong(rawId.trim());
        } catch (NumberFormatException exception) {
            output.println("ID должен быть положительным целым числом.");
            return false;
        }

        if (id <= 0) {
            output.println("ID должен быть положительным целым числом.");
            return false;
        }

        if (repository.deleteById(id)) {
            output.println("Контакт удалён.");
        } else {
            output.println("Контакт с ID " + id + " не найден.");
        }
        return false;
    }

    private void printMenu() {
        output.println();
        output.println("Меню:");
        output.println("1. Добавить контакт");
        output.println("2. Показать все контакты");
        output.println("3. Найти по имени");
        output.println("4. Удалить по ID");
        output.println("5. Выход");
    }

    private void printContacts(List<Contact> contacts, String emptyMessage) {
        output.println("ID | Имя | Телефон");
        if (contacts.isEmpty()) {
            if (emptyMessage != null && !emptyMessage.isBlank()) {
                output.println(emptyMessage);
            }
            return;
        }

        for (Contact contact : contacts) {
            output.println(contact.id() + " | " + contact.name() + " | " + contact.phoneOrEmpty());
        }
    }

    private String prompt(String message) {
        output.print(message);
        output.flush();
        try {
            return input.readLine();
        } catch (IOException exception) {
            output.println();
            output.println("Ошибка чтения ввода. Программа завершена.");
            return null;
        }
    }

    private String safeMessage(Exception exception) {
        String message = exception.getMessage();
        if (message == null || message.isBlank()) {
            return "неизвестная ошибка";
        }
        return message;
    }
}
