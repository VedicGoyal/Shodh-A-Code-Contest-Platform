package com.shodh.code.leaderboard;

import java.util.List;
import java.util.Map;

public record LeaderboardEntryResponse(
        String username,
        int solved,
        long penalty,
        List<String> solvedProblems,
        Map<String, Integer> attemptsPerProblem) {}
