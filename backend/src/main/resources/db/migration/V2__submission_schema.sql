CREATE TABLE submissions (
    id VARCHAR(36) PRIMARY KEY,
    contest_id VARCHAR(64) NOT NULL REFERENCES contests (id) ON DELETE CASCADE,
    problem_id VARCHAR(64) NOT NULL REFERENCES problems (id) ON DELETE CASCADE,
    username VARCHAR(64) NOT NULL,
    language VARCHAR(32) NOT NULL,
    source_code TEXT NOT NULL,
    status VARCHAR(32) NOT NULL,
    verdict VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_submission_status CHECK (status IN ('PENDING', 'QUEUED', 'RUNNING', 'COMPLETED', 'FAILED')),
    CONSTRAINT chk_submission_verdict CHECK (
        verdict IN (
            'UNKNOWN',
            'ACCEPTED',
            'WRONG_ANSWER',
            'RUNTIME_ERROR',
            'TIME_LIMIT_EXCEEDED',
            'MEMORY_LIMIT_EXCEEDED',
            'COMPILATION_ERROR'
        )
    )
);

CREATE INDEX ix_submissions_contest ON submissions (contest_id);
CREATE INDEX ix_submissions_problem ON submissions (problem_id);
CREATE INDEX ix_submissions_status ON submissions (status);
