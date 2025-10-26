package com.shodh.code.judge.worker;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.shodh.code.contest.domain.Contest;
import com.shodh.code.leaderboard.LeaderboardCache;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionRepository;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SubmissionJudgeWorkerTest {

    @Mock
    private SubmissionRepository submissionRepository;

    @Mock
    private JudgeExecutor judgeExecutor;

    @Mock
    private LeaderboardCache leaderboardCache;

    @InjectMocks
    private SubmissionJudgeWorker worker;

    private Submission submission;
    private SubmissionQueuedEvent event;
    private Contest contest;

    @BeforeEach
    void setUp() {
        submission = mock(Submission.class);
        contest = mock(Contest.class);
        lenient().when(contest.getId()).thenReturn("contest-1");
        lenient().when(submission.getContest()).thenReturn(contest);
        event = new SubmissionQueuedEvent("submission-1", "contest-1", "problem-1", "java", "coder");
    }

    @Test
    void handleQueuedSubmissionMarksAsQueuedWhenFound() throws JudgeExecutionException {
        when(submissionRepository.findDetailedById("submission-1")).thenReturn(Optional.of(submission));

        worker.handleQueuedSubmission(event);

        verify(submission).markQueued();
        verify(judgeExecutor).execute(submission, event);
        verify(submissionRepository).save(submission);
        verify(leaderboardCache).invalidate("contest-1");
    }

    @Test
    void handleQueuedSubmissionNoOpWhenMissing() throws JudgeExecutionException {
        when(submissionRepository.findDetailedById("submission-1")).thenReturn(Optional.empty());

        worker.handleQueuedSubmission(event);

        verify(submissionRepository, never()).save(submission);
        verify(judgeExecutor, never()).execute(submission, event);
        verify(leaderboardCache, never()).invalidate("contest-1");
    }

    @Test
    void handleQueuedSubmissionMarksFailureWhenExecutorThrows() throws JudgeExecutionException {
        when(submissionRepository.findDetailedById("submission-1")).thenReturn(Optional.of(submission));
        doThrow(new JudgeExecutionException("boom")).when(judgeExecutor).execute(submission, event);

        worker.handleQueuedSubmission(event);

        verify(submission).markQueued();
        verify(submission).markJudgeFailed("boom");
        verify(submissionRepository).save(submission);
        verify(leaderboardCache).invalidate("contest-1");
    }
}
