CREATE TABLE retrieval_tasks
(
    id                    VARCHAR(64) PRIMARY KEY,
    status                VARCHAR(50)              NOT NULL,
    params                JSONB                    NOT NULL,
    total_new_books       BIGINT                   NOT NULL DEFAULT 0,
    total_retrieved_books BIGINT                   NOT NULL DEFAULT 0,
    error_message         TEXT,
    created_at            TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at          TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_retrieval_tasks_status
    ON retrieval_tasks (status);

CREATE INDEX idx_retrieval_tasks_created_at
    ON retrieval_tasks (created_at DESC);