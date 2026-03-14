package com.badwolf.rps.persistence;

import com.badwolf.rps.model.GestureStyle;
import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.Statistics;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileBackedPreferencesRepositoryTest {
    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsSettingsAndStatistics() throws Exception {
        FileBackedPreferencesRepository repository = new FileBackedPreferencesRepository(tempDir);
        List<Notification> notifications = new ArrayList<>();

        UserSettings settings = new UserSettings(ThemeOption.DARK, GestureStyle.TEXT, false);
        Statistics statistics = new Statistics(2, 6, 1, 1, 1, 0, 0, 1, 0, 1, 0);
        repository.saveSettings(settings, notifications::add);
        repository.saveStatistics(statistics, notifications::add);

        assertEquals(settings, repository.loadSettings(notifications::add));
        assertEquals(statistics, repository.loadStatistics(notifications::add));
        assertTrue(notifications.stream().anyMatch(notification -> notification.type() == NotificationType.SUCCESS));
    }

    @Test
    void fallsBackToSafeDefaultsWhenFilesAreCorrupted() throws Exception {
        FileBackedPreferencesRepository repository = new FileBackedPreferencesRepository(tempDir);
        List<Notification> notifications = new ArrayList<>();

        Files.writeString(tempDir.resolve("settings.properties"), "theme=NOPE\ngestureStyle=BAD\nanimationEnabled=maybe\n");
        Files.writeString(tempDir.resolve("statistics.properties"), "totalMatchesPlayed=abc\n");

        assertEquals(UserSettings.defaults(), repository.loadSettings(notifications::add));
        assertEquals(Statistics.zero(), repository.loadStatistics(notifications::add));
        assertEquals(2, notifications.size());
        assertTrue(notifications.stream().allMatch(notification -> notification.type() == NotificationType.ERROR));
    }

    @Test
    void reportsSaveFailureWithoutCrashing() throws Exception {
        Path filePathBase = tempDir.resolve("settings.properties");
        Files.writeString(filePathBase, "occupied");
        FileBackedPreferencesRepository repository = new FileBackedPreferencesRepository(filePathBase);
        List<Notification> notifications = new ArrayList<>();

        repository.saveSettings(UserSettings.defaults(), notifications::add);

        assertEquals(1, notifications.size());
        assertEquals(NotificationType.ERROR, notifications.getFirst().type());
    }
}
