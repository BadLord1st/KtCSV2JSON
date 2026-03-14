package com.badwolf.rps.ui;

import com.badwolf.rps.model.GameMode;
import com.badwolf.rps.model.Gesture;
import com.badwolf.rps.model.GestureStyle;
import com.badwolf.rps.model.MatchConfig;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.ThemeOption;
import com.badwolf.rps.model.UserSettings;
import com.badwolf.rps.persistence.FileBackedPreferencesRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppControllerTest {
    @TempDir
    Path tempDir;

    @Test
    void usesSpecDefaultsAndSupportsMainNavigation() {
        AppController controller = new AppController(new FileBackedPreferencesRepository(tempDir), () -> () -> Gesture.ROCK);

        assertEquals(AppController.Screen.MAIN_MENU, controller.currentScreen());
        assertEquals(new MatchConfig(GameMode.PVC, 3), controller.pendingConfig());

        controller.openSetup();
        assertEquals(AppController.Screen.SETUP, controller.currentScreen());

        controller.openStatistics();
        assertEquals(AppController.Screen.STATISTICS, controller.currentScreen());
    }

    @Test
    void recordsCompletedMatchButNotAbandonedMatch() {
        AppController controller = new AppController(new FileBackedPreferencesRepository(tempDir), () -> () -> Gesture.SCISSORS);
        controller.updatePendingConfig(GameMode.PVC, 1);
        controller.saveSettings(new UserSettings(ThemeOption.LIGHT, GestureStyle.EMOJI, false));
        controller.startMatch();

        controller.selectGesture(Gesture.ROCK);
        assertFalse(controller.hasUnfinishedMatch());
        assertEquals(1, controller.statistics().totalMatchesPlayed());
        assertEquals(NotificationType.SUCCESS, controller.latestNotification().orElseThrow().type());

        controller.updatePendingConfig(GameMode.PVC, 3);
        controller.startMatch();
        controller.abandonMatch();
        assertEquals(1, controller.statistics().totalMatchesPlayed());
    }

    @Test
    void hidesPlayerOneChoiceInPvpUntilRoundReveal() {
        AppController controller = new AppController(new FileBackedPreferencesRepository(tempDir), () -> () -> Gesture.ROCK);
        controller.saveSettings(new UserSettings(ThemeOption.LIGHT, GestureStyle.TEXT, false));
        controller.updatePendingConfig(GameMode.PVP, 1);
        controller.startMatch();

        int delay = controller.selectGesture(Gesture.SCISSORS);

        assertEquals(-1, delay);
        MatchViewModel viewModel = controller.matchViewModel();
        assertEquals("Choice locked", viewModel.sideAChoiceText());
        assertEquals("Choice locked. Pass control to Player 2.", viewModel.promptMessage());

        controller.selectGesture(Gesture.ROCK);
        viewModel = controller.matchViewModel();
        assertEquals("[Scissors]", viewModel.sideAChoiceText());
        assertEquals("[Rock]", viewModel.sideBChoiceText());
        assertEquals("Player 2 wins the round", viewModel.resultMessage());
    }

    @Test
    void savesSettingsAndAppliesThemToRendering() {
        AppController controller = new AppController(new FileBackedPreferencesRepository(tempDir), () -> () -> Gesture.ROCK);

        controller.saveSettings(new UserSettings(ThemeOption.DARK, GestureStyle.TEXT, false));
        controller.updatePendingConfig(GameMode.PVC, 1);
        controller.startMatch();
        controller.selectGesture(Gesture.PAPER);

        MatchViewModel viewModel = controller.matchViewModel();
        assertEquals(ThemeOption.DARK, controller.settings().theme());
        assertEquals("[Paper]", viewModel.sideAChoiceText());
        assertFalse(controller.settings().animationEnabled());
    }
}
