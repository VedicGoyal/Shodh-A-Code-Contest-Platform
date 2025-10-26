package com.shodh.code.contest.web.dto;

public record ProblemResponse(
        String id,
        String title,
        String statement,
        int timeLimitMs,
        int memoryLimitMb,
        int ordinal) {}
