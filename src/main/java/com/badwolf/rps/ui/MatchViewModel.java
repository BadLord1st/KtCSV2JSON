package com.badwolf.rps.ui;

import com.badwolf.rps.model.GameMode;

public record MatchViewModel(
        GameMode mode,
        int totalRounds,
        int currentRound,
        int sideAWins,
        int sideBWins,
        int draws,
        String sideAName,
        String sideBName,
        String promptMessage,
        String sideAChoiceText,
        String sideBChoiceText,
        String resultMessage,
        boolean gestureButtonsEnabled,
        boolean advanceVisible,
        String advanceLabel,
        boolean summaryVisible,
        String summaryOutcome,
        String summaryDetails
) {
}
