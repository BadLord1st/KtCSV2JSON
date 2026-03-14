package com.badwolf.rps.model;

import java.util.Set;

public record MatchConfig(GameMode mode, int totalRounds) {
    private static final Set<Integer> ALLOWED_ROUND_COUNTS = Set.of(1, 3, 5, 7, 9);

    public MatchConfig {
        if (mode == null) {
            throw new IllegalArgumentException("mode must not be null");
        }
        if (!ALLOWED_ROUND_COUNTS.contains(totalRounds)) {
            throw new IllegalArgumentException("round count must be one of 1, 3, 5, 7, 9");
        }
    }
}
