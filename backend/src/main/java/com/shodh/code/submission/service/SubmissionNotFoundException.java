package com.shodh.code.submission.service;

public class SubmissionNotFoundException extends RuntimeException {

    public SubmissionNotFoundException(String submissionId) {
        super("Submission not found: " + submissionId);
    }
}
