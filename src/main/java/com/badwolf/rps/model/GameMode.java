package com.badwolf.rps.model;

public enum GameMode {
    PVC("PvC"),
    PVP("PvP");

    private final String label;

    GameMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
