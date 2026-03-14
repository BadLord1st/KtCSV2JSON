package com.badwolf.rps.model;

public record MatchSummary(
        MatchConfig config,
        int sideAWins,
        int sideBWins,
        int draws,
        String outcomeMessage
) {
}
