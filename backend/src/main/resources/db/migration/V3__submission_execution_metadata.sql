ALTER TABLE submissions
    ADD COLUMN execution_time_ms BIGINT;

ALTER TABLE submissions
    ADD COLUMN memory_kb BIGINT;

ALTER TABLE submissions
    ADD COLUMN stdout TEXT;

ALTER TABLE submissions
    ADD COLUMN stderr TEXT;

ALTER TABLE submissions
    ADD COLUMN judge_started_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE submissions
    ADD COLUMN judge_completed_at TIMESTAMP WITH TIME ZONE;
