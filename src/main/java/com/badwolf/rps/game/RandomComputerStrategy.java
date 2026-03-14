package com.badwolf.rps.game;

import com.badwolf.rps.model.Gesture;

import java.util.Random;

public final class RandomComputerStrategy implements ComputerStrategy {
    private final Random random = new Random();

    @Override
    public Gesture chooseGesture() {
        Gesture[] gestures = Gesture.values();
        return gestures[random.nextInt(gestures.length)];
    }
}
