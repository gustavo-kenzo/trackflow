CREATE TABLE users
(
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255)              NOT NULL,
    name          VARCHAR(60)               NOT NULL,
    password_hash VARCHAR(255)              NOT NULL,
    created_at    TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at    TIMESTAMPTZ               NOT NULL,

    CONSTRAINT users_email_uk UNIQUE (email)
);
