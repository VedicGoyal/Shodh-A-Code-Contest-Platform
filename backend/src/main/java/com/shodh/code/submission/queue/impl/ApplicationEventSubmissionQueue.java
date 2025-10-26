package com.shodh.code.submission.queue.impl;

import com.shodh.code.submission.queue.SubmissionQueue;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class ApplicationEventSubmissionQueue implements SubmissionQueue {

    private static final Logger log = LoggerFactory.getLogger(ApplicationEventSubmissionQueue.class);

    private final ApplicationEventPublisher publisher;

    public ApplicationEventSubmissionQueue(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void enqueue(SubmissionQueuedEvent event) {
        log.debug("Publishing submission event: {}", event);
        publisher.publishEvent(event);
    }
}
