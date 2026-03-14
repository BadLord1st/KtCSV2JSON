package com.badwolf.rps.model;

public enum Gesture {
    ROCK("Rock", "✊"),
    PAPER("Paper", "✋"),
    SCISSORS("Scissors", "✌");

    private final String label;
    private final String emoji;

    Gesture(String label, String emoji) {
        this.label = label;
        this.emoji = emoji;
    }

    public String label() {
        return label;
    }

    public String emoji() {
        return emoji;
    }

    public RoundOutcome playAgainst(Gesture other) {
        if (this == other) {
            return RoundOutcome.DRAW;
        }
        return switch (this) {
            case ROCK -> other == SCISSORS ? RoundOutcome.SIDE_A_WIN : RoundOutcome.SIDE_B_WIN;
            case PAPER -> other == ROCK ? RoundOutcome.SIDE_A_WIN : RoundOutcome.SIDE_B_WIN;
            case SCISSORS -> other == PAPER ? RoundOutcome.SIDE_A_WIN : RoundOutcome.SIDE_B_WIN;
        };
    }

    public String render(GestureStyle style) {
        return switch (style) {
            case EMOJI -> emoji + " " + label;
            case TEXT -> "[" + label + "]";
        };
    }
}
