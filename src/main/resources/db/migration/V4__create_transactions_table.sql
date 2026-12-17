CREATE TABLE transactions
(
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id          BIGINT                    NOT NULL,
    bank_account_id  BIGINT                    NOT NULL,
    category_id      BIGINT,
    type             VARCHAR(10)               NOT NULL,
    amount           NUMERIC(11, 2)            NOT NULL,
    transaction_date DATE                      NOT NULL,
    description      VARCHAR(255),
    created_at       TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at       TIMESTAMPTZ DEFAULT NOW() NOT NULL,

    CONSTRAINT transactions_user_id_fk
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE,

    CONSTRAINT transactions_bank_account_id_fk
        FOREIGN KEY (bank_account_id)
            REFERENCES bank_accounts (id)
            ON DELETE CASCADE,

    CONSTRAINT transactions_category_id_fk
        FOREIGN KEY (category_id)
            REFERENCES categories (id)
            ON DELETE SET NULL,

    CONSTRAINT transactions_type_enum_ck
        CHECK (type in ('EXPENSE', 'INCOME')),

    CONSTRAINT transactions_amount_valid_ck
        CHECK (amount > 0)
);

CREATE INDEX transactions_user_id_transaction_date_idx
    ON transactions (user_id, transaction_date);

CREATE INDEX transactions_bank_account_id_idx
    ON transactions (bank_account_id);

CREATE INDEX transactions_category_id_idx
    ON transactions (category_id);