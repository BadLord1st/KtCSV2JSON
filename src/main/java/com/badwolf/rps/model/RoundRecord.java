package com.badwolf.rps.model;

public record RoundRecord(int roundNumber, Gesture sideAGesture, Gesture sideBGesture, RoundOutcome outcome) {
}
