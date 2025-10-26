CREATE TABLE test_cases (
    id VARCHAR(64) PRIMARY KEY,
    problem_id VARCHAR(64) NOT NULL REFERENCES problems (id) ON DELETE CASCADE,
    input_data TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    ordinal INTEGER NOT NULL,
    is_sample BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_test_cases_problem_ordinal UNIQUE (problem_id, ordinal)
);

INSERT INTO test_cases (id, problem_id, input_data, expected_output, ordinal, is_sample) VALUES
    ('tc-sum-1', 'sum-basics', '3
1 2 3
', '6', 1, TRUE),
    ('tc-sum-2', 'sum-basics', '5
10 20 -5 0 3
', '28', 2, FALSE);
