package com.shodh.code.leaderboard;

import com.shodh.code.contest.domain.Contest;
import com.shodh.code.contest.domain.ContestRepository;
import com.shodh.code.contest.domain.Problem;
import com.shodh.code.contest.service.ContestNotFoundException;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionRepository;
import com.shodh.code.submission.domain.SubmissionStatus;
import com.shodh.code.submission.domain.SubmissionVerdict;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LeaderboardService {

    private final ContestRepository contestRepository;
    private final SubmissionRepository submissionRepository;
    private final LeaderboardCache leaderboardCache;

    public LeaderboardService(
            ContestRepository contestRepository,
            SubmissionRepository submissionRepository,
            LeaderboardCache leaderboardCache) {
        this.contestRepository = contestRepository;
        this.submissionRepository = submissionRepository;
        this.leaderboardCache = leaderboardCache;
    }

    @Transactional(readOnly = true)
    public LeaderboardResponse getLeaderboard(String contestId) {
        return leaderboardCache.get(contestId, () -> computeLeaderboard(contestId));
    }

    private LeaderboardResponse computeLeaderboard(String contestId) {
        Contest contest = contestRepository
                .findById(contestId)
                .orElseThrow(() -> new ContestNotFoundException(contestId));

        List<Submission> submissions = submissionRepository.findByContestIdOrderByCreatedAtAsc(contestId);

        Map<String, ParticipantStats> participants = new HashMap<>();

        for (Submission submission : submissions) {
            if (submission.getStatus() != SubmissionStatus.COMPLETED) {
                continue;
            }
            SubmissionVerdict verdict = submission.getVerdict();
            if (verdict == null || verdict == SubmissionVerdict.UNKNOWN) {
                continue;
            }

            ParticipantStats stats = participants.computeIfAbsent(
                    submission.getUsername(), k -> new ParticipantStats(submission.getUsername()));
            stats.lastSubmission = max(stats.lastSubmission, submission.getJudgeCompletedAt(), submission.getUpdatedAt());

            Problem problem = submission.getProblem();
            ProblemStats problemStats = stats.problemStats.computeIfAbsent(
                    problem.getId(), k -> new ProblemStats(problem.getId()));

            if (problemStats.solved) {
                continue;
            }

            if (verdict == SubmissionVerdict.ACCEPTED) {
                OffsetDateTime finishTime = submission.getJudgeCompletedAt() != null
                        ? submission.getJudgeCompletedAt()
                        : submission.getUpdatedAt();
                long minutesFromStart = calculateMinutes(contest.getStartTime(), finishTime);
                long penalty = minutesFromStart + (long) problemStats.wrongAttempts * 20;
                problemStats.solved = true;
                stats.solved++;
                stats.penalty += penalty;
                stats.solvedProblems.add(problem.getId());
            } else if (isPenaltyVerdict(verdict)) {
                problemStats.wrongAttempts++;
            }
        }

        List<LeaderboardEntryResponse> entries = participants.values().stream()
                .sorted(Comparator
                        .comparingInt(ParticipantStats::getSolved)
                        .reversed()
                        .thenComparingLong(ParticipantStats::getPenalty)
                        .thenComparing(ParticipantStats::getUsername))
                .map(stats -> new LeaderboardEntryResponse(
                        stats.username,
                        stats.solved,
                        stats.penalty,
                        List.copyOf(stats.solvedProblems),
                        buildAttemptsMap(stats)))
                .toList();

        return new LeaderboardResponse(entries, OffsetDateTime.now());
    }

    private boolean isPenaltyVerdict(SubmissionVerdict verdict) {
        return switch (verdict) {
            case WRONG_ANSWER,
                    RUNTIME_ERROR,
                    TIME_LIMIT_EXCEEDED,
                    MEMORY_LIMIT_EXCEEDED,
                    COMPILATION_ERROR -> true;
            default -> false;
        };
    }

    private long calculateMinutes(OffsetDateTime start, OffsetDateTime finish) {
        if (start == null || finish == null) {
            return 0;
        }
        return Math.max(0, Duration.between(start, finish).toMinutes());
    }

    private OffsetDateTime max(OffsetDateTime current, OffsetDateTime a, OffsetDateTime b) {
        OffsetDateTime candidate = current;
        if (a != null && (candidate == null || a.isAfter(candidate))) {
            candidate = a;
        }
        if (b != null && (candidate == null || b.isAfter(candidate))) {
            candidate = b;
        }
        return candidate;
    }

    private Map<String, Integer> buildAttemptsMap(ParticipantStats stats) {
        Map<String, Integer> result = new LinkedHashMap<>();
        stats.problemStats.forEach((problemId, problemStats) -> {
            result.put(problemId, problemStats.wrongAttempts);
        });
        return result;
    }

    private static final class ParticipantStats {
        private final String username;
        private final Map<String, ProblemStats> problemStats = new HashMap<>();
        private final Set<String> solvedProblems = new LinkedHashSet<>();
        private int solved;
        private long penalty;
        private OffsetDateTime lastSubmission;

        private ParticipantStats(String username) {
            this.username = username;
        }

        public String getUsername() {
            return username;
        }

        public int getSolved() {
            return solved;
        }

        public long getPenalty() {
            return penalty;
        }
    }

    private static final class ProblemStats {
        private final String problemId;
        private boolean solved;
        private int wrongAttempts;

        private ProblemStats(String problemId) {
            this.problemId = problemId;
        }
    }
}
