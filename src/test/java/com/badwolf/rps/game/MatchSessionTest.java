package com.badwolf.rps.game;

import com.badwolf.rps.model.GameMode;
import com.badwolf.rps.model.Gesture;
import com.badwolf.rps.model.MatchConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchSessionTest {
    @Test
    void pvcMatchPlaysExactlyConfiguredNumberOfRounds() {
        Gesture[] computerChoices = {Gesture.SCISSORS, Gesture.ROCK, Gesture.SCISSORS};
        int[] index = {0};
        MatchSession session = new MatchSession(new MatchConfig(GameMode.PVC, 3), () -> computerChoices[index[0]++]);

        assertEquals(0, session.chooseGesture(Gesture.ROCK, false));
        assertTrue(session.lastRound() == null);
        session.revealRound();
        assertEquals("Player 1 wins the round", session.roundOutcomeMessage());
        assertFalse(session.isCompleted());
        session.advance();

        session.chooseGesture(Gesture.PAPER, false);
        session.revealRound();
        session.advance();

        session.chooseGesture(Gesture.SCISSORS, false);
        session.revealRound();

        assertTrue(session.isCompleted());
        assertEquals(3, session.currentRound());
        assertEquals(2, session.sideAWins());
        assertEquals(1, session.draws());
        assertEquals("Player 1 wins", session.finalOutcomeMessage());
    }

    @Test
    void pvpKeepsPlayerOneGestureHiddenUntilPlayerTwoLocksChoice() {
        MatchSession session = new MatchSession(new MatchConfig(GameMode.PVP, 1), () -> Gesture.ROCK);

        assertEquals(-1, session.chooseGesture(Gesture.SCISSORS, true));
        assertEquals(MatchSession.Stage.AWAITING_PLAYER_TWO, session.stage());
        assertEquals(Gesture.SCISSORS, session.pendingSideA());
        assertEquals(null, session.lastRound());

        assertEquals(350, session.chooseGesture(Gesture.ROCK, true));
        assertTrue(session.requiresReveal());
        session.revealRound();

        assertEquals("Player 2 wins the round", session.roundOutcomeMessage());
        assertTrue(session.isCompleted());
    }
}
