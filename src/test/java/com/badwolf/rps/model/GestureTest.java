package com.badwolf.rps.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GestureTest {
    @Test
    void resolvesEveryGesturePairCorrectly() {
        assertEquals(RoundOutcome.DRAW, Gesture.ROCK.playAgainst(Gesture.ROCK));
        assertEquals(RoundOutcome.SIDE_A_WIN, Gesture.ROCK.playAgainst(Gesture.SCISSORS));
        assertEquals(RoundOutcome.SIDE_B_WIN, Gesture.ROCK.playAgainst(Gesture.PAPER));

        assertEquals(RoundOutcome.SIDE_A_WIN, Gesture.PAPER.playAgainst(Gesture.ROCK));
        assertEquals(RoundOutcome.SIDE_B_WIN, Gesture.PAPER.playAgainst(Gesture.SCISSORS));

        assertEquals(RoundOutcome.SIDE_A_WIN, Gesture.SCISSORS.playAgainst(Gesture.PAPER));
        assertEquals(RoundOutcome.SIDE_B_WIN, Gesture.SCISSORS.playAgainst(Gesture.ROCK));
    }
}
