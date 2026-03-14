package com.badwolf.contacts;

import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public final class ContactsApplication {
    private ContactsApplication() {
    }

    public static void main(String[] args) {
        run(args);
    }

    static int run(String[] args) {
        String dbUrl = "jdbc:sqlite:" + resolveDatabasePath(args).toAbsolutePath();
        ContactsConsoleApp app = new ContactsConsoleApp(
                new InputStreamReader(System.in, StandardCharsets.UTF_8),
                new OutputStreamWriter(System.out, StandardCharsets.UTF_8),
                () -> new SQLiteContactRepository(dbUrl)
        );
        return app.run();
    }

    private static Path resolveDatabasePath(String[] args) {
        if (args.length == 0 || args[0].isBlank()) {
            return Path.of("contacts.db");
        }
        return Path.of(args[0]);
    }
}
