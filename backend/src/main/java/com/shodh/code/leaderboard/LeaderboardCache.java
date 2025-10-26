package com.shodh.code.leaderboard;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;

@Component
public class LeaderboardCache {

    private static final long TTL_MILLIS = 15_000;

    private final Map<String, CachedLeaderboard> cache = new ConcurrentHashMap<>();

    public LeaderboardResponse get(String contestId, Supplier<LeaderboardResponse> loader) {
        Instant now = Instant.now();
        CachedLeaderboard cached = cache.get(contestId);
        if (cached != null && cached.expiresAt.isAfter(now)) {
            return cached.response();
        }
        LeaderboardResponse response = loader.get();
        cache.put(contestId, new CachedLeaderboard(response, now.plusMillis(TTL_MILLIS)));
        return response;
    }

    public void invalidate(String contestId) {
        cache.remove(contestId);
    }

    private record CachedLeaderboard(LeaderboardResponse response, Instant expiresAt) {}
}
