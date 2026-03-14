package com.badwolf.contacts;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SQLiteContactRepositoryTest {
    @TempDir
    Path tempDir;

    @Test
    void createsContactsTableWithRequiredSchema() throws Exception {
        Path dbPath = tempDir.resolve("contacts.db");
        String dbUrl = "jdbc:sqlite:" + dbPath.toAbsolutePath();

        try (SQLiteContactRepository repository = new SQLiteContactRepository(dbUrl)) {
            repository.initialize();
        }

        try (Connection connection = DriverManager.getConnection(dbUrl);
             Statement statement = connection.createStatement()) {
            ResultSet tables = statement.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='contacts'");
            assertTrue(tables.next());

            ResultSet columns = statement.executeQuery("PRAGMA table_info(contacts)");
            Map<String, String> schema = new LinkedHashMap<>();
            while (columns.next()) {
                schema.put(columns.getString("name"), columns.getString("type"));
            }

            assertEquals(Map.of(
                    "id", "INTEGER",
                    "name", "TEXT",
                    "phone", "TEXT"
            ), schema);
        }
    }
}
