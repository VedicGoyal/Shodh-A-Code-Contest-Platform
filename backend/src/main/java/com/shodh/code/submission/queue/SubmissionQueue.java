package com.shodh.code.submission.queue;

public interface SubmissionQueue {

    void enqueue(SubmissionQueuedEvent event);
}
