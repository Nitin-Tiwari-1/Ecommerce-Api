CREATE TABLE addresses (
                           id          BIGSERIAL PRIMARY KEY,
                           user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
                           full_name   VARCHAR(150) NOT NULL,
                           phone       VARCHAR(20)  NOT NULL,
                           line1       VARCHAR(200) NOT NULL,
                           line2       VARCHAR(200),
                           city        VARCHAR(100) NOT NULL,
                           state       VARCHAR(100) NOT NULL,
                           postal_code VARCHAR(10)  NOT NULL,
                           country     VARCHAR(2)   NOT NULL DEFAULT 'IN',
                           is_default  BOOLEAN      NOT NULL DEFAULT FALSE,
                           created_at  TIMESTAMPTZ  NOT NULL DEFAULT now(),
                           updated_at  TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_addresses_user ON addresses (user_id);

-- The database itself guarantees at most ONE default address per user
CREATE UNIQUE INDEX uq_addresses_one_default ON addresses (user_id) WHERE is_default;