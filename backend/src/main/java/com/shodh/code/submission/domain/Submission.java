package com.shodh.code.submission.domain;

import com.shodh.code.contest.domain.Contest;
import com.shodh.code.contest.domain.Problem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @Column(name = "id", nullable = false, length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "contest_id")
    private Contest contest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "problem_id")
    private Problem problem;

    @Column(name = "username", nullable = false, length = 64)
    private String username;

    @Column(name = "language", nullable = false, length = 32)
    private String language;

    @Column(name = "source_code", nullable = false, columnDefinition = "TEXT")
    private String sourceCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private SubmissionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "verdict", nullable = false, length = 32)
    private SubmissionVerdict verdict;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Column(name = "memory_kb")
    private Long memoryKb;

    @Column(name = "stdout", columnDefinition = "TEXT")
    private String stdout;

    @Column(name = "stderr", columnDefinition = "TEXT")
    private String stderr;

    @Column(name = "judge_started_at")
    private OffsetDateTime judgeStartedAt;

    @Column(name = "judge_completed_at")
    private OffsetDateTime judgeCompletedAt;

    protected Submission() {
        // JPA
    }

    public Submission(
            String id,
            Contest contest,
            Problem problem,
            String username,
            String language,
            String sourceCode,
            SubmissionStatus status,
            SubmissionVerdict verdict) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.contest = Objects.requireNonNull(contest, "contest must not be null");
        this.problem = Objects.requireNonNull(problem, "problem must not be null");
        this.username = Objects.requireNonNull(username, "username must not be null");
        this.language = Objects.requireNonNull(language, "language must not be null");
        this.sourceCode = Objects.requireNonNull(sourceCode, "sourceCode must not be null");
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.verdict = Objects.requireNonNull(verdict, "verdict must not be null");
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markQueued() {
        this.status = SubmissionStatus.QUEUED;
    }

    public void markJudgeStarted() {
        this.status = SubmissionStatus.RUNNING;
        this.judgeStartedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markJudgeCompleted(
            SubmissionVerdict verdict, Long executionTimeMs, Long memoryKb, String stdout, String stderr) {
        this.status = SubmissionStatus.COMPLETED;
        this.verdict = verdict;
        this.executionTimeMs = executionTimeMs;
        this.memoryKb = memoryKb;
        this.stdout = stdout;
        this.stderr = stderr;
        this.judgeCompletedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markCompilationError(String stderr) {
        this.status = SubmissionStatus.COMPLETED;
        this.verdict = SubmissionVerdict.COMPILATION_ERROR;
        this.stderr = stderr;
        this.judgeCompletedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public void markJudgeFailed(String stderr) {
        this.status = SubmissionStatus.FAILED;
        this.verdict = SubmissionVerdict.RUNTIME_ERROR;
        this.stderr = stderr;
        this.judgeCompletedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }

    public String getId() {
        return id;
    }

    public Contest getContest() {
        return contest;
    }

    public Problem getProblem() {
        return problem;
    }

    public String getUsername() {
        return username;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public SubmissionVerdict getVerdict() {
        return verdict;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public Long getMemoryKb() {
        return memoryKb;
    }

    public String getStdout() {
        return stdout;
    }

    public String getStderr() {
        return stderr;
    }

    public OffsetDateTime getJudgeStartedAt() {
        return judgeStartedAt;
    }

    public OffsetDateTime getJudgeCompletedAt() {
        return judgeCompletedAt;
    }
}

