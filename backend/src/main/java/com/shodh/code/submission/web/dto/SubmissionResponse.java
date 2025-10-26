package com.shodh.code.submission.web.dto;

import com.shodh.code.submission.domain.SubmissionStatus;
import com.shodh.code.submission.domain.SubmissionVerdict;
import java.time.OffsetDateTime;

public record SubmissionResponse(
        String submissionId,
        SubmissionStatus status,
        SubmissionVerdict verdict,
        OffsetDateTime createdAt) {}
