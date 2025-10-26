CREATE TABLE contests (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    start_time TIMESTAMP WITH TIME ZONE NOT NULL,
    end_time TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE problems (
    id VARCHAR(64) PRIMARY KEY,
    contest_id VARCHAR(64) NOT NULL REFERENCES contests (id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    statement TEXT NOT NULL,
    time_limit_ms INTEGER NOT NULL,
    memory_limit_mb INTEGER NOT NULL,
    ordinal INTEGER NOT NULL,
    CONSTRAINT uq_problems_contest_ordinal UNIQUE (contest_id, ordinal)
);

INSERT INTO contests (id, title, description, start_time, end_time)
VALUES (
    'shodha-2025-sprint',
    'Shodh-a-Code 2025 Sprint',
    'Kick-off contest featuring algorithmic challenges for the Shodh platform MVP.',
    '2025-11-01T09:00:00Z',
    '2025-11-01T12:00:00Z'
);

INSERT INTO problems (id, contest_id, title, statement, time_limit_ms, memory_limit_mb, ordinal)
VALUES
    (
        'sum-basics',
        'shodha-2025-sprint',
        'Sum Basics',
        'Given N integers, output their sum. Constraints reflect starter problem complexity.',
        2000,
        256,
        1
    ),
    (
        'graph-paths',
        'shodha-2025-sprint',
        'Graph Paths',
        'Determine reachability between nodes in a directed graph within K steps.',
        3000,
        512,
        2
    ),
    (
        'dynamic-dp',
        'shodha-2025-sprint',
        'Dynamic DP',
        'Compute the number of sequences satisfying given recurrence and bounds.',
        4000,
        512,
        3
    );
