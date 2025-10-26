package com.shodh.code.judge.worker;

import com.shodh.code.leaderboard.LeaderboardCache;
import com.shodh.code.judge.worker.JudgeExecutionException;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionRepository;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

public class SubmissionJudgeWorker {

    private static final Logger log = LoggerFactory.getLogger(SubmissionJudgeWorker.class);

    private final SubmissionRepository submissionRepository;
    private final JudgeExecutor judgeExecutor;
    private final LeaderboardCache leaderboardCache;

    public SubmissionJudgeWorker(
            SubmissionRepository submissionRepository,
            JudgeExecutor judgeExecutor,
            LeaderboardCache leaderboardCache) {
        this.submissionRepository = submissionRepository;
        this.judgeExecutor = judgeExecutor;
        this.leaderboardCache = leaderboardCache;
    }

    @Transactional
    public void handleQueuedSubmission(SubmissionQueuedEvent event) {
        submissionRepository
                .findDetailedById(event.submissionId())
                .ifPresent(submission -> processSubmission(submission, event));
    }

    private void processSubmission(Submission submission, SubmissionQueuedEvent event) {
        submission.markQueued();
        try {
            judgeExecutor.execute(submission, event);
        } catch (JudgeExecutionException ex) {
            submission.markJudgeFailed(ex.getMessage());
            log.error("Judge execution failed for submission {}", submission.getId(), ex);
        }
        submissionRepository.save(submission);
        leaderboardCache.invalidate(submission.getContest().getId());
    }
}
