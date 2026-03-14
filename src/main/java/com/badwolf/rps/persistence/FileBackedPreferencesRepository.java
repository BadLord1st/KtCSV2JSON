package com.badwolf.rps.persistence;

import com.badwolf.rps.model.GestureStyle;
import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.Statistics;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.function.Consumer;

public final class FileBackedPreferencesRepository {
    private static final String SETTINGS_FILE = "settings.properties";
    private static final String STATISTICS_FILE = "statistics.properties";

    private final Path baseDirectory;

    public FileBackedPreferencesRepository(Path baseDirectory) {
        this.baseDirectory = baseDirectory;
    }

    public UserSettings loadSettings(Consumer<Notification> notifications) {
        Path file = baseDirectory.resolve(SETTINGS_FILE);
        if (!Files.exists(file)) {
            return UserSettings.defaults();
        }
        try {
            Properties properties = loadProperties(file);
            ThemeOption theme = ThemeOption.valueOf(required(properties, "theme"));
            GestureStyle gestureStyle = GestureStyle.valueOf(required(properties, "gestureStyle"));
            boolean animationEnabled = parseBoolean(required(properties, "animationEnabled"));
            return new UserSettings(theme, gestureStyle, animationEnabled);
        } catch (Exception exception) {
            notifications.accept(error("Could not load settings. Using defaults for this session."));
            return UserSettings.defaults();
        }
    }

    public Statistics loadStatistics(Consumer<Notification> notifications) {
        Path file = baseDirectory.resolve(STATISTICS_FILE);
        if (!Files.exists(file)) {
            return Statistics.zero();
        }
        try {
            Properties properties = loadProperties(file);
            return new Statistics(
                    parseInt(properties, "totalMatchesPlayed"),
                    parseInt(properties, "totalRoundsPlayed"),
                    parseInt(properties, "totalDrawnRounds"),
                    parseInt(properties, "pvcMatchesPlayed"),
                    parseInt(properties, "pvcMatchesWonByPlayer"),
                    parseInt(properties, "pvcMatchesWonByComputer"),
                    parseInt(properties, "pvcMatchDraws"),
                    parseInt(properties, "pvpMatchesPlayed"),
                    parseInt(properties, "pvpMatchesWonByPlayer1"),
                    parseInt(properties, "pvpMatchesWonByPlayer2"),
                    parseInt(properties, "pvpMatchDraws")
            );
        } catch (Exception exception) {
            notifications.accept(error("Could not load statistics. Using zeroed counters for this session."));
            return Statistics.zero();
        }
    }

    public void saveSettings(UserSettings settings, Consumer<Notification> notifications) {
        Properties properties = new Properties();
        properties.setProperty("theme", settings.theme().name());
        properties.setProperty("gestureStyle", settings.gestureStyle().name());
        properties.setProperty("animationEnabled", Boolean.toString(settings.animationEnabled()));
        save(baseDirectory.resolve(SETTINGS_FILE), properties, notifications,
                "Settings saved.",
                "Could not save settings. Current session changes stay in memory only.");
    }

    public void saveStatistics(Statistics statistics, Consumer<Notification> notifications) {
        Properties properties = new Properties();
        properties.setProperty("totalMatchesPlayed", Integer.toString(statistics.totalMatchesPlayed()));
        properties.setProperty("totalRoundsPlayed", Integer.toString(statistics.totalRoundsPlayed()));
        properties.setProperty("totalDrawnRounds", Integer.toString(statistics.totalDrawnRounds()));
        properties.setProperty("pvcMatchesPlayed", Integer.toString(statistics.pvcMatchesPlayed()));
        properties.setProperty("pvcMatchesWonByPlayer", Integer.toString(statistics.pvcMatchesWonByPlayer()));
        properties.setProperty("pvcMatchesWonByComputer", Integer.toString(statistics.pvcMatchesWonByComputer()));
        properties.setProperty("pvcMatchDraws", Integer.toString(statistics.pvcMatchDraws()));
        properties.setProperty("pvpMatchesPlayed", Integer.toString(statistics.pvpMatchesPlayed()));
        properties.setProperty("pvpMatchesWonByPlayer1", Integer.toString(statistics.pvpMatchesWonByPlayer1()));
        properties.setProperty("pvpMatchesWonByPlayer2", Integer.toString(statistics.pvpMatchesWonByPlayer2()));
        properties.setProperty("pvpMatchDraws", Integer.toString(statistics.pvpMatchDraws()));
        save(baseDirectory.resolve(STATISTICS_FILE), properties, notifications,
                "Statistics saved after completed match.",
                "Could not save statistics. The app will keep running with in-memory values.");
    }

    private void save(Path file, Properties properties, Consumer<Notification> notifications, String successMessage, String errorMessage) {
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream outputStream = Files.newOutputStream(file)) {
                properties.store(outputStream, "graphical-rps-game");
            }
            notifications.accept(new Notification(NotificationType.SUCCESS, successMessage));
        } catch (IOException exception) {
            notifications.accept(error(errorMessage));
        }
    }

    private Properties loadProperties(Path file) throws IOException {
        Properties properties = new Properties();
        try (InputStream inputStream = Files.newInputStream(file)) {
            properties.load(inputStream);
        }
        return properties;
    }

    private int parseInt(Properties properties, String key) {
        return Integer.parseInt(required(properties, key));
    }

    private String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("missing key: " + key);
        }
        return value.trim();
    }

    private boolean parseBoolean(String value) {
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        throw new IllegalArgumentException("invalid boolean: " + value);
    }

    private Notification error(String message) {
        return new Notification(NotificationType.ERROR, message);
    }
}
