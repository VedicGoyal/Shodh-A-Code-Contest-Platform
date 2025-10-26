package com.shodh.code.contest.web.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ContestResponse(
        String id,
        String title,
        String description,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        List<ProblemResponse> problems) {}
