package com.badwolf.rps;

import com.badwolf.rps.game.RandomComputerStrategy;
import com.badwolf.rps.persistence.AppPaths;
import com.badwolf.rps.persistence.FileBackedPreferencesRepository;
import com.badwolf.rps.ui.AppController;
import com.badwolf.rps.ui.RpsFrame;

import java.awt.GraphicsEnvironment;

public final class RpsApplication {
    private RpsApplication() {
    }

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("A graphical environment is required to run the game.");
        }
        AppController controller = new AppController(
                new FileBackedPreferencesRepository(AppPaths.defaultBaseDirectory()),
                RandomComputerStrategy::new
        );
        RpsFrame.open(controller);
    }
}
