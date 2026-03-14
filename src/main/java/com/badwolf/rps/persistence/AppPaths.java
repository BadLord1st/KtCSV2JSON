package com.badwolf.rps.persistence;

import java.nio.file.Path;

public final class AppPaths {
    private AppPaths() {
    }

    public static Path defaultBaseDirectory() {
        return Path.of(System.getProperty("user.home"), ".graphical-rps-game");
    }
}
