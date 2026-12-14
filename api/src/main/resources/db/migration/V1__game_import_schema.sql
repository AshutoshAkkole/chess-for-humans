-- V1: accounts we import from, the games themselves, and import jobs.
-- Analysis tables (positions, engine evals, Maia predictions, system/plan detection) come in later migrations.

-- A chess.com or Lichess account whose games we import.
CREATE TABLE player_account (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    provider        TEXT        NOT NULL CHECK (provider IN ('LICHESS', 'CHESS_COM')),
    username        TEXT        NOT NULL CHECK (username = lower(username)),  -- stored lowercase
    last_synced_at  TIMESTAMPTZ,                                              -- import cursor: newest game seen
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_player_account UNIQUE (provider, username)
);

-- One row per game, whoever imported it. (provider, provider_game_id) is the idempotency key:
-- importing the same game twice is a no-op (INSERT ... ON CONFLICT DO NOTHING).
CREATE TABLE game (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    provider          TEXT        NOT NULL CHECK (provider IN ('LICHESS', 'CHESS_COM')),
    provider_game_id  TEXT        NOT NULL,
    white_username    TEXT        NOT NULL CHECK (white_username = lower(white_username)),
    black_username    TEXT        NOT NULL CHECK (black_username = lower(black_username)),
    white_rating      INT,
    black_rating      INT,
    result            TEXT        NOT NULL CHECK (result IN ('1-0', '0-1', '1/2-1/2', '*')),
    termination       TEXT,                    -- e.g. resignation, timeout, checkmate
    speed             TEXT,                    -- bullet / blitz / rapid / classical / correspondence
    time_control      TEXT,                    -- e.g. "600+5"
    rated             BOOLEAN,
    eco               TEXT,
    opening_name      TEXT,
    initial_fen       TEXT,                    -- NULL means the standard start position
    pgn               TEXT        NOT NULL,
    played_at         TIMESTAMPTZ NOT NULL,
    imported_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uq_game_provider_id UNIQUE (provider, provider_game_id)
);

-- "My games, newest first" for either colour.
CREATE INDEX ix_game_white ON game (provider, white_username, played_at DESC);
CREATE INDEX ix_game_black ON game (provider, black_username, played_at DESC);

-- An import request, processed asynchronously through Kafka.
CREATE TABLE import_job (
    id              UUID        PRIMARY KEY,
    account_id      BIGINT      NOT NULL REFERENCES player_account (id),
    status          TEXT        NOT NULL DEFAULT 'QUEUED'
                                CHECK (status IN ('QUEUED', 'RUNNING', 'SUCCEEDED', 'FAILED')),
    attempts        INT         NOT NULL DEFAULT 0,
    games_found     INT         NOT NULL DEFAULT 0,
    games_inserted  INT         NOT NULL DEFAULT 0,
    error           TEXT,
    requested_at    TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at      TIMESTAMPTZ,
    finished_at     TIMESTAMPTZ
);

CREATE INDEX ix_import_job_account ON import_job (account_id, requested_at DESC);

-- At most one active import per account.
CREATE UNIQUE INDEX uq_import_job_active ON import_job (account_id) WHERE status IN ('QUEUED', 'RUNNING');
