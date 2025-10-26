package com.shodh.code.leaderboard;

import java.time.OffsetDateTime;
import java.util.List;

public record LeaderboardResponse(List<LeaderboardEntryResponse> entries, OffsetDateTime generatedAt) {}
