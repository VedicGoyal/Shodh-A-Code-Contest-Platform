package com.shodh.code.submission.service;

import com.shodh.code.contest.domain.Contest;
import com.shodh.code.contest.domain.ContestRepository;
import com.shodh.code.contest.domain.Problem;
import com.shodh.code.contest.domain.ProblemRepository;
import com.shodh.code.contest.service.ContestNotFoundException;
import com.shodh.code.submission.domain.Submission;
import com.shodh.code.submission.domain.SubmissionRepository;
import com.shodh.code.submission.domain.SubmissionStatus;
import com.shodh.code.submission.domain.SubmissionVerdict;
import com.shodh.code.submission.queue.SubmissionQueue;
import com.shodh.code.submission.queue.SubmissionQueuedEvent;
import com.shodh.code.submission.web.dto.SubmissionDetailResponse;
import com.shodh.code.submission.web.dto.SubmissionRequest;
import com.shodh.code.submission.web.dto.SubmissionResponse;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubmissionService {

    private final ContestRepository contestRepository;
    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final SubmissionQueue submissionQueue;

    public SubmissionService(
            ContestRepository contestRepository,
            ProblemRepository problemRepository,
            SubmissionRepository submissionRepository,
            SubmissionQueue submissionQueue) {
        this.contestRepository = contestRepository;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.submissionQueue = submissionQueue;
    }

    @Transactional
    public SubmissionResponse createSubmission(SubmissionRequest request) {
        Contest contest = contestRepository
                .findById(request.contestId())
                .orElseThrow(() -> new ContestNotFoundException(request.contestId()));

        Problem problem = problemRepository
                .findByIdAndContestId(request.problemId(), contest.getId())
                .orElseThrow(() -> new SubmissionValidationException(
                        "Problem %s does not belong to contest %s".formatted(
                                request.problemId(), request.contestId())));

        Submission submission = new Submission(
                UUID.randomUUID().toString(),
                contest,
                problem,
                request.username().trim(),
                request.language().trim().toLowerCase(),
                request.sourceCode(),
                SubmissionStatus.PENDING,
                SubmissionVerdict.UNKNOWN);

        Submission saved = submissionRepository.save(submission);

        submissionQueue.enqueue(new SubmissionQueuedEvent(
                saved.getId(),
                saved.getContest().getId(),
                saved.getProblem().getId(),
                saved.getLanguage(),
                saved.getUsername()));

        return new SubmissionResponse(
                saved.getId(), saved.getStatus(), saved.getVerdict(), saved.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public SubmissionDetailResponse getSubmission(String submissionId) {
        Submission submission = submissionRepository
                .findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        return new SubmissionDetailResponse(
                submission.getId(),
                submission.getContest().getId(),
                submission.getProblem().getId(),
                submission.getUsername(),
                submission.getLanguage(),
                submission.getStatus(),
                submission.getVerdict(),
                submission.getCreatedAt(),
                submission.getUpdatedAt(),
                submission.getJudgeStartedAt(),
                submission.getJudgeCompletedAt(),
                submission.getExecutionTimeMs(),
                submission.getMemoryKb(),
                submission.getStdout(),
                submission.getStderr());
    }
}
