package com.shodh.code.judge.worker;

import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;

public interface JudgeExecutor {

    void execute(Submission submission, SubmissionQueuedEvent event) throws JudgeExecutionException;
}
