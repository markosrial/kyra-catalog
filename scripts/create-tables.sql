-- Table: retrieval_tasks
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

-- Table: trackers
CREATE TABLE trackers
(
    id               INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    book_id          VARCHAR(50)  NOT NULL,
    book_title       VARCHAR(200) NOT NULL,
    username         VARCHAR(50)  NOT NULL,
    book_format      VARCHAR(20)  NOT NULL,
    status           VARCHAR(20)  NOT NULL,
    rating           INTEGER,
    love_rating      INTEGER,
    plot_rating      INTEGER,
    ending_rating    INTEGER,
    reaction         VARCHAR(30),
    fav_character    VARCHAR(50),
    ship_character_a VARCHAR(50),
    ship_character_b VARCHAR(50),
    start_date       DATE,
    finish_date      DATE,
    drop_date        DATE,
    created          TIMESTAMP    NOT NULL,
    modified         TIMESTAMP    NOT NULL,

    CONSTRAINT uq_user_book_tracker UNIQUE (username, book_id)
);
CREATE INDEX idx_tracker_username_status ON trackers (username, status);

-- Table: tracker_status_event
CREATE TABLE tracker_status_event
(
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tracker_id INTEGER     NOT NULL,
    status     VARCHAR(20) NOT NULL,
    date       DATE        NOT NULL,
    sequence   INTEGER     NOT NULL,

    FOREIGN KEY (tracker_id)
        REFERENCES trackers (id) ON DELETE CASCADE,

    CONSTRAINT uq_tracker_event_sequence UNIQUE (tracker_id, sequence)
);
CREATE INDEX idx_tracker_event_tracker_sequence
    ON tracker_status_event (tracker_id, sequence DESC);

-- Table: trackers fav_chapters
CREATE TABLE fav_chapters
(
    tracker_id INTEGER      NOT NULL,
    chapter    VARCHAR(100) NOT NULL,

    FOREIGN KEY (tracker_id)
        REFERENCES trackers (id) ON DELETE CASCADE
);