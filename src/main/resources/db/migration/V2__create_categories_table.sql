CREATE TABLE categories
(
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id    BIGINT                    NOT NULL,
    name       VARCHAR(60)               NOT NULL,
    color      VARCHAR(7),
    created_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,
    updated_at TIMESTAMPTZ DEFAULT NOW() NOT NULL,

    CONSTRAINT categories_color_fmt_ck
        CHECK (color ~ '^#[0-9A-Fa-f]{6}$'),

    CONSTRAINT categories_user_id_name_uk
        UNIQUE (user_id, name),

    CONSTRAINT categories_user_id_fk
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
);




