package com.badwolf.rps.model;

public record Statistics(
        int totalMatchesPlayed,
        int totalRoundsPlayed,
        int totalDrawnRounds,
        int pvcMatchesPlayed,
        int pvcMatchesWonByPlayer,
        int pvcMatchesWonByComputer,
        int pvcMatchDraws,
        int pvpMatchesPlayed,
        int pvpMatchesWonByPlayer1,
        int pvpMatchesWonByPlayer2,
        int pvpMatchDraws
) {
    public static Statistics zero() {
        return new Statistics(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
    }

    public Statistics recordCompletedMatch(MatchSummary summary) {
        int matches = totalMatchesPlayed + 1;
        int rounds = totalRoundsPlayed + summary.config().totalRounds();
        int drawnRounds = totalDrawnRounds + summary.draws();

        if (summary.config().mode() == GameMode.PVC) {
            int playerWins = pvcMatchesWonByPlayer + (summary.sideAWins() > summary.sideBWins() ? 1 : 0);
            int computerWins = pvcMatchesWonByComputer + (summary.sideBWins() > summary.sideAWins() ? 1 : 0);
            int drawsByMatch = pvcMatchDraws + (summary.sideAWins() == summary.sideBWins() ? 1 : 0);
            return new Statistics(
                    matches,
                    rounds,
                    drawnRounds,
                    pvcMatchesPlayed + 1,
                    playerWins,
                    computerWins,
                    drawsByMatch,
                    pvpMatchesPlayed,
                    pvpMatchesWonByPlayer1,
                    pvpMatchesWonByPlayer2,
                    pvpMatchDraws
            );
        }

        int player1Wins = pvpMatchesWonByPlayer1 + (summary.sideAWins() > summary.sideBWins() ? 1 : 0);
        int player2Wins = pvpMatchesWonByPlayer2 + (summary.sideBWins() > summary.sideAWins() ? 1 : 0);
        int drawsByMatch = pvpMatchDraws + (summary.sideAWins() == summary.sideBWins() ? 1 : 0);
        return new Statistics(
                matches,
                rounds,
                drawnRounds,
                pvcMatchesPlayed,
                pvcMatchesWonByPlayer,
                pvcMatchesWonByComputer,
                pvcMatchDraws,
                pvpMatchesPlayed + 1,
                player1Wins,
                player2Wins,
                drawsByMatch
        );
    }
}
