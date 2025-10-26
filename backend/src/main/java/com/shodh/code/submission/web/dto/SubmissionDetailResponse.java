package com.shodh.code.submission.web.dto;

import com.shodh.code.submission.domain.SubmissionStatus;
import com.shodh.code.submission.domain.SubmissionVerdict;
import java.time.OffsetDateTime;

public record SubmissionDetailResponse(
        String submissionId,
        String contestId,
        String problemId,
        String username,
        String language,
        SubmissionStatus status,
        SubmissionVerdict verdict,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime judgeStartedAt,
        OffsetDateTime judgeCompletedAt,
        Long executionTimeMs,
        Long memoryKb,
        String stdout,
        String stderr) {}
