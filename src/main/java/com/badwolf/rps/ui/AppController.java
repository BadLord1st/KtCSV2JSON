package com.badwolf.rps.ui;

import com.badwolf.rps.game.ComputerStrategy;
import com.badwolf.rps.game.MatchSession;
import com.badwolf.rps.model.GameMode;
import com.badwolf.rps.model.Gesture;
import com.badwolf.rps.model.MatchConfig;
import com.badwolf.rps.model.MatchSummary;
import com.badwolf.rps.model.Notification;
import com.badwolf.rps.model.NotificationType;
import com.badwolf.rps.model.Statistics;
import com.badwolf.rps.model.UserSettings;
import com.badwolf.rps.persistence.FileBackedPreferencesRepository;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class AppController {
    public enum Screen {
        MAIN_MENU,
        SETUP,
        MATCH,
        STATISTICS,
        SETTINGS
    }

    private static final MatchConfig DEFAULT_MATCH_CONFIG = new MatchConfig(GameMode.PVC, 3);

    private final FileBackedPreferencesRepository repository;
    private final Supplier<ComputerStrategy> computerStrategySupplier;
    private Screen currentScreen = Screen.MAIN_MENU;
    private MatchConfig pendingConfig = DEFAULT_MATCH_CONFIG;
    private UserSettings settings;
    private Statistics statistics;
    private MatchSession currentMatch;
    private Notification latestNotification;
    private boolean completedMatchRecorded;

    public AppController(FileBackedPreferencesRepository repository, Supplier<ComputerStrategy> computerStrategySupplier) {
        this.repository = Objects.requireNonNull(repository);
        this.computerStrategySupplier = Objects.requireNonNull(computerStrategySupplier);
        this.settings = repository.loadSettings(this::publishNotification);
        this.statistics = repository.loadStatistics(this::publishNotification);
    }

    public Screen currentScreen() {
        return currentScreen;
    }

    public MatchConfig pendingConfig() {
        return pendingConfig;
    }

    public UserSettings settings() {
        return settings;
    }

    public Statistics statistics() {
        return statistics;
    }

    public Optional<Notification> latestNotification() {
        return Optional.ofNullable(latestNotification);
    }

    public void clearNotification() {
        latestNotification = null;
    }

    public void openMainMenu() {
        currentScreen = Screen.MAIN_MENU;
    }

    public void openSetup() {
        currentScreen = Screen.SETUP;
    }

    public void openStatistics() {
        currentScreen = Screen.STATISTICS;
    }

    public void openSettings() {
        currentScreen = Screen.SETTINGS;
    }

    public void updatePendingConfig(GameMode mode, int rounds) {
        pendingConfig = new MatchConfig(mode, rounds);
    }

    public void startMatch() {
        currentMatch = new MatchSession(pendingConfig, computerStrategySupplier.get());
        completedMatchRecorded = false;
        currentScreen = Screen.MATCH;
    }

    public boolean hasMatch() {
        return currentMatch != null;
    }

    public boolean hasUnfinishedMatch() {
        return currentMatch != null && currentMatch.isAbandonConfirmationRequired();
    }

    public void abandonMatch() {
        currentMatch = null;
        completedMatchRecorded = false;
    }

    public int selectGesture(Gesture gesture) {
        if (currentMatch == null) {
            throw new IllegalStateException("no match in progress");
        }
        int delay = currentMatch.chooseGesture(gesture, settings.animationEnabled());
        if (delay == 0 && currentMatch.requiresReveal()) {
            revealRound();
        }
        return delay;
    }

    public void revealRound() {
        if (currentMatch == null || !currentMatch.requiresReveal()) {
            return;
        }
        currentMatch.revealRound();
        if (currentMatch.isCompleted() && !completedMatchRecorded) {
            MatchSummary summary = currentMatch.buildSummary();
            statistics = statistics.recordCompletedMatch(summary);
            repository.saveStatistics(statistics, this::publishNotification);
            completedMatchRecorded = true;
        }
    }

    public void advanceMatch() {
        if (currentMatch == null) {
            return;
        }
        currentMatch.advance();
    }

    public void rematch() {
        if (currentMatch == null) {
            startMatch();
            return;
        }
        pendingConfig = currentMatch.config();
        startMatch();
    }

    public void saveSettings(UserSettings updatedSettings) {
        settings = updatedSettings;
        repository.saveSettings(updatedSettings, this::publishNotification);
    }

    public MatchViewModel matchViewModel() {
        if (currentMatch == null) {
            return new MatchViewModel(
                    pendingConfig.mode(),
                    pendingConfig.totalRounds(),
                    1,
                    0,
                    0,
                    0,
                    "Player 1",
                    pendingConfig.mode() == GameMode.PVC ? "Computer" : "Player 2",
                    "Start a match from setup.",
                    "—",
                    "—",
                    "",
                    false,
                    false,
                    "Next Round",
                    false,
                    "",
                    ""
            );
        }

        String sideAName = "Player 1";
        String sideBName = currentMatch.config().mode() == GameMode.PVC ? "Computer" : "Player 2";
        String prompt = switch (currentMatch.stage()) {
            case AWAITING_PLAYER_ONE -> "Player 1, choose Rock, Paper, or Scissors.";
            case AWAITING_PLAYER_TWO -> "Choice locked. Pass control to Player 2.";
            case REVEAL_PENDING -> "Revealing round result...";
            case ROUND_RESULT -> currentMatch.isCompleted() ? "Last round finished." : "Round complete.";
            case SUMMARY -> "Match summary";
        };

        String sideAChoiceText = "—";
        String sideBChoiceText = "—";
        String resultMessage = "";
        boolean gestureButtonsEnabled = currentMatch.stage() == MatchSession.Stage.AWAITING_PLAYER_ONE
                || currentMatch.stage() == MatchSession.Stage.AWAITING_PLAYER_TWO;

        if (currentMatch.stage() == MatchSession.Stage.AWAITING_PLAYER_TWO) {
            sideAChoiceText = "Choice locked";
        }
        if (currentMatch.lastRound() != null && currentMatch.stage() != MatchSession.Stage.AWAITING_PLAYER_TWO) {
            sideAChoiceText = renderGesture(currentMatch.lastRound().sideAGesture());
            sideBChoiceText = renderGesture(currentMatch.lastRound().sideBGesture());
            resultMessage = currentMatch.roundOutcomeMessage();
        }
        if (currentMatch.requiresReveal()) {
            sideAChoiceText = currentMatch.config().mode() == GameMode.PVP && currentMatch.pendingSideB() == null
                    ? "Choice locked"
                    : renderGesture(currentMatch.pendingSideA());
            sideBChoiceText = currentMatch.pendingSideB() == null ? "Waiting..." : renderGesture(currentMatch.pendingSideB());
            if (currentMatch.config().mode() == GameMode.PVP && currentMatch.pendingSideB() != null) {
                sideAChoiceText = renderGesture(currentMatch.pendingSideA());
            }
        }

        boolean advanceVisible = currentMatch.stage() == MatchSession.Stage.ROUND_RESULT;
        String advanceLabel = currentMatch.isCompleted() ? "View Summary" : "Next Round";
        boolean summaryVisible = currentMatch.stage() == MatchSession.Stage.SUMMARY;
        MatchSummary summary = currentMatch.buildSummary();
        String summaryDetails = "Rounds: " + summary.config().totalRounds()
                + " | Player 1 wins: " + summary.sideAWins()
                + " | " + sideBName + " wins: " + summary.sideBWins()
                + " | Draws: " + summary.draws();

        return new MatchViewModel(
                currentMatch.config().mode(),
                currentMatch.config().totalRounds(),
                currentMatch.currentRound(),
                currentMatch.sideAWins(),
                currentMatch.sideBWins(),
                currentMatch.draws(),
                sideAName,
                sideBName,
                prompt,
                sideAChoiceText,
                sideBChoiceText,
                resultMessage,
                gestureButtonsEnabled,
                advanceVisible,
                advanceLabel,
                summaryVisible,
                summary.outcomeMessage(),
                summaryDetails
        );
    }

    private String renderGesture(Gesture gesture) {
        return gesture.render(settings.gestureStyle());
    }

    private void publishNotification(Notification notification) {
        if (latestNotification != null && latestNotification.type() == NotificationType.ERROR && notification.type() == NotificationType.ERROR) {
            latestNotification = new Notification(NotificationType.ERROR,
                    latestNotification.message() + " " + notification.message());
            return;
        }
        latestNotification = notification;
    }
}
