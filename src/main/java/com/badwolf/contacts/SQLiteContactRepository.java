package com.badwolf.contacts;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SQLiteContactRepository implements ContactRepository {
    private static final String CREATE_TABLE_SQL = """
            CREATE TABLE IF NOT EXISTS contacts (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT
            )
            """;

    private final String dbUrl;
    private Connection connection;

    public SQLiteContactRepository(String dbUrl) {
        this.dbUrl = dbUrl;
    }

    @Override
    public void initialize() throws SQLException {
        connection = DriverManager.getConnection(dbUrl);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate(CREATE_TABLE_SQL);
        }
    }

    @Override
    public void addContact(String name, String phone) throws SQLException {
        String sql = "INSERT INTO contacts(name, phone) VALUES (?, ?)";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setString(1, name);
            if (phone == null || phone.isBlank()) {
                statement.setNull(2, java.sql.Types.VARCHAR);
            } else {
                statement.setString(2, phone);
            }
            statement.executeUpdate();
        }
    }

    @Override
    public List<Contact> findAll() throws SQLException {
        String sql = "SELECT id, name, phone FROM contacts ORDER BY id";
        try (PreparedStatement statement = connection().prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return mapContacts(resultSet);
        }
    }

    @Override
    public List<Contact> findByName(String query) throws SQLException {
        String normalizedQuery = query.toLowerCase(Locale.ROOT);
        return findAll().stream()
                .filter(contact -> contact.name().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .toList();
    }

    @Override
    public boolean deleteById(long id) throws SQLException {
        String sql = "DELETE FROM contacts WHERE id = ?";
        try (PreparedStatement statement = connection().prepareStatement(sql)) {
            statement.setLong(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    @Override
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }

    private Connection connection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            throw new SQLException("Соединение с базой данных не инициализировано.");
        }
        return connection;
    }

    private List<Contact> mapContacts(ResultSet resultSet) throws SQLException {
        List<Contact> contacts = new ArrayList<>();
        while (resultSet.next()) {
            contacts.add(new Contact(
                    resultSet.getLong("id"),
                    resultSet.getString("name"),
                    resultSet.getString("phone")
            ));
        }
        return contacts;
    }
}
