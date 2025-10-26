package com.shodh.code.contest.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "problems")
public class Problem {

    @Id
    @Column(name = "id", nullable = false, length = 64)
    private String id;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "statement", nullable = false, columnDefinition = "TEXT")
    private String statement;

    @Column(name = "time_limit_ms", nullable = false)
    private int timeLimitMs;

    @Column(name = "memory_limit_mb", nullable = false)
    private int memoryLimitMb;

    @Column(name = "ordinal", nullable = false)
    private int ordinal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contest_id", nullable = false)
    private Contest contest;

    @OneToMany(mappedBy = "problem", fetch = FetchType.LAZY)
    @OrderBy("ordinal ASC")
    private Set<TestCase> testCases = new LinkedHashSet<>();

    protected Problem() {
        // JPA
    }

    public Problem(
            String id,
            String title,
            String statement,
            int timeLimitMs,
            int memoryLimitMb,
            int ordinal,
            Contest contest) {
        this.id = id;
        this.title = title;
        this.statement = statement;
        this.timeLimitMs = timeLimitMs;
        this.memoryLimitMb = memoryLimitMb;
        this.ordinal = ordinal;
        this.contest = contest;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStatement() {
        return statement;
    }

    public int getTimeLimitMs() {
        return timeLimitMs;
    }

    public int getMemoryLimitMb() {
        return memoryLimitMb;
    }

    public int getOrdinal() {
        return ordinal;
    }

    public Contest getContest() {
        return contest;
    }

    public Set<TestCase> getTestCases() {
        return testCases;
    }
}
