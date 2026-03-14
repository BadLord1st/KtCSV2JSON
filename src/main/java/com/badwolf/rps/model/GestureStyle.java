package com.badwolf.rps.model;

public enum GestureStyle {
    EMOJI("Emoji"),
    TEXT("Text");

    private final String label;

    GestureStyle(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
