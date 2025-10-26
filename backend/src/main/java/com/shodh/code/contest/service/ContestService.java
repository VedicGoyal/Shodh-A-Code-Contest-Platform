package com.shodh.code.contest.service;

import com.shodh.code.contest.domain.Contest;
import com.shodh.code.contest.domain.ContestRepository;
import com.shodh.code.contest.web.dto.ContestResponse;
import com.shodh.code.contest.web.dto.ProblemResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContestService {

    private final ContestRepository contestRepository;

    public ContestService(ContestRepository contestRepository) {
        this.contestRepository = contestRepository;
    }

    @Transactional(readOnly = true)
    public ContestResponse getContest(String contestId) {
        Contest contest = contestRepository
                .findWithProblemsById(contestId)
                .orElseThrow(() -> new ContestNotFoundException(contestId));

        List<ProblemResponse> problems = contest.getProblems().stream()
                .sorted((left, right) -> Integer.compare(left.getOrdinal(), right.getOrdinal()))
                .map(problem -> new ProblemResponse(
                        problem.getId(),
                        problem.getTitle(),
                        problem.getStatement(),
                        problem.getTimeLimitMs(),
                        problem.getMemoryLimitMb(),
                        problem.getOrdinal()))
                .toList();

        return new ContestResponse(
                contest.getId(),
                contest.getTitle(),
                contest.getDescription(),
                contest.getStartTime(),
                contest.getEndTime(),
                problems);
    }
}
