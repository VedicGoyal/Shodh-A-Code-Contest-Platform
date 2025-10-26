package com.shodh.code.submission.queue;

public record SubmissionQueuedEvent(
        String submissionId,
        String contestId,
        String problemId,
        String language,
        String username) {}
