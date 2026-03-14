package com.badwolf.rps.model;

public record UserSettings(ThemeOption theme, GestureStyle gestureStyle, boolean animationEnabled) {
    public UserSettings {
        if (theme == null) {
            throw new IllegalArgumentException("theme must not be null");
        }
        if (gestureStyle == null) {
            throw new IllegalArgumentException("gestureStyle must not be null");
        }
    }

    public static UserSettings defaults() {
        return new UserSettings(ThemeOption.LIGHT, GestureStyle.EMOJI, true);
    }
}
