package com.badwolf.rps.game;

import com.badwolf.rps.model.GameMode;
import com.badwolf.rps.model.Gesture;
import com.badwolf.rps.model.MatchConfig;
import com.badwolf.rps.model.MatchSummary;
import com.badwolf.rps.model.RoundOutcome;
import com.badwolf.rps.model.RoundRecord;

public final class MatchSession {
    private static final int ANIMATION_DELAY_MS = 350;

    public enum Stage {
        AWAITING_PLAYER_ONE,
        AWAITING_PLAYER_TWO,
        REVEAL_PENDING,
        ROUND_RESULT,
        SUMMARY
    }

    private final MatchConfig config;
    private final ComputerStrategy computerStrategy;
    private int currentRound = 1;
    private int sideAWins;
    private int sideBWins;
    private int draws;
    private Stage stage = Stage.AWAITING_PLAYER_ONE;
    private Gesture pendingSideA;
    private Gesture pendingSideB;
    private RoundRecord lastRound;
    private boolean completed;

    public MatchSession(MatchConfig config, ComputerStrategy computerStrategy) {
        this.config = config;
        this.computerStrategy = computerStrategy;
    }

    public MatchConfig config() {
        return config;
    }

    public int currentRound() {
        return currentRound;
    }

    public int sideAWins() {
        return sideAWins;
    }

    public int sideBWins() {
        return sideBWins;
    }

    public int draws() {
        return draws;
    }

    public Stage stage() {
        return stage;
    }

    public RoundRecord lastRound() {
        return lastRound;
    }

    public Gesture pendingSideA() {
        return pendingSideA;
    }

    public Gesture pendingSideB() {
        return pendingSideB;
    }

    public boolean isCompleted() {
        return completed;
    }

    public boolean requiresReveal() {
        return stage == Stage.REVEAL_PENDING;
    }

    public boolean isAbandonConfirmationRequired() {
        return !completed && stage != Stage.SUMMARY;
    }

    public int chooseGesture(Gesture gesture, boolean animationEnabled) {
        if (completed || stage == Stage.SUMMARY) {
            throw new IllegalStateException("match already completed");
        }
        if (gesture == null) {
            throw new IllegalArgumentException("gesture must not be null");
        }

        if (config.mode() == GameMode.PVC) {
            if (stage != Stage.AWAITING_PLAYER_ONE) {
                throw new IllegalStateException("round is not waiting for player one");
            }
            pendingSideA = gesture;
            pendingSideB = computerStrategy.chooseGesture();
            stage = Stage.REVEAL_PENDING;
            return animationEnabled ? ANIMATION_DELAY_MS : 0;
        }

        if (stage == Stage.AWAITING_PLAYER_ONE) {
            pendingSideA = gesture;
            stage = Stage.AWAITING_PLAYER_TWO;
            return -1;
        }
        if (stage == Stage.AWAITING_PLAYER_TWO) {
            pendingSideB = gesture;
            stage = Stage.REVEAL_PENDING;
            return animationEnabled ? ANIMATION_DELAY_MS : 0;
        }
        throw new IllegalStateException("round is not accepting choices");
    }

    public void revealRound() {
        if (stage != Stage.REVEAL_PENDING) {
            throw new IllegalStateException("round is not pending reveal");
        }
        RoundOutcome outcome = pendingSideA.playAgainst(pendingSideB);
        if (outcome == RoundOutcome.SIDE_A_WIN) {
            sideAWins++;
        } else if (outcome == RoundOutcome.SIDE_B_WIN) {
            sideBWins++;
        } else {
            draws++;
        }
        lastRound = new RoundRecord(currentRound, pendingSideA, pendingSideB, outcome);
        if (currentRound == config.totalRounds()) {
            completed = true;
        }
        stage = Stage.ROUND_RESULT;
    }

    public void advance() {
        if (stage != Stage.ROUND_RESULT) {
            throw new IllegalStateException("round result is not visible");
        }
        if (completed) {
            stage = Stage.SUMMARY;
            return;
        }
        currentRound++;
        pendingSideA = null;
        pendingSideB = null;
        stage = Stage.AWAITING_PLAYER_ONE;
    }

    public MatchSummary buildSummary() {
        return new MatchSummary(config, sideAWins, sideBWins, draws, finalOutcomeMessage());
    }

    public String finalOutcomeMessage() {
        if (sideAWins > sideBWins) {
            return "Player 1 wins";
        }
        if (sideBWins > sideAWins) {
            return config.mode() == GameMode.PVC ? "Computer wins" : "Player 2 wins";
        }
        return "Match draw";
    }

    public String roundOutcomeMessage() {
        if (lastRound == null) {
            return "";
        }
        return switch (lastRound.outcome()) {
            case SIDE_A_WIN -> "Player 1 wins the round";
            case SIDE_B_WIN -> config.mode() == GameMode.PVC ? "Computer wins the round" : "Player 2 wins the round";
            case DRAW -> "Round draw";
        };
    }
}
