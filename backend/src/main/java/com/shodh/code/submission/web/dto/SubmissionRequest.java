package com.shodh.code.submission.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotBlank(message = "contestId is required") String contestId,
        @NotBlank(message = "problemId is required") String problemId,
        @NotBlank(message = "username is required") @Size(max = 64) String username,
        @NotBlank(message = "language is required") @Size(max = 32) String language,
        @NotBlank(message = "sourceCode is required") @Size(max = 65535) String sourceCode) {}
