package com.badwolf.rps.model;

public enum ThemeOption {
    LIGHT("Light"),
    DARK("Dark");

    private final String label;

    ThemeOption(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
