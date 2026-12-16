CREATE TABLE bank_accounts
(
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT                    NOT NULL,
    bank_name   VARCHAR(60)               NOT NULL,
    description VARCHAR(255),
    created_at  TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at  TIMESTAMPTZ               NOT NULL,

    CONSTRAINT bank_accounts_user_id_fk
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
);


CREATE INDEX bank_accounts_user_id_idx
    ON bank_accounts (user_id);

