package com.shodh.code.judge.worker;

import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class SubmissionEventListener {

    private final SubmissionJudgeWorker submissionJudgeWorker;

    public SubmissionEventListener(SubmissionJudgeWorker submissionJudgeWorker) {
        this.submissionJudgeWorker = submissionJudgeWorker;
    }

    @EventListener
    public void onSubmissionQueued(SubmissionQueuedEvent event) {
        submissionJudgeWorker.handleQueuedSubmission(event);
    }
}
