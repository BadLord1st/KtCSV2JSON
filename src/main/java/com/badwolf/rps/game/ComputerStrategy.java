package com.badwolf.rps.game;

import com.badwolf.rps.model.Gesture;

public interface ComputerStrategy {
    Gesture chooseGesture();
}
