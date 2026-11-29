CREATE TABLE card_transactions (
    id              UNIQUEIDENTIFIER   NOT NULL,
    merchant_id     UNIQUEIDENTIFIER   NOT NULL,
    idempotency_key VARCHAR (100)      NOT NULL,
    card_last4      CHAR (4)           NOT NULL,
    amount          DECIMAL (19, 2)    NOT NULL,
    currency        CHAR (3)           NOT NULL,
    status          VARCHAR (20)       NOT NULL,
    transacted_at   DATETIMEOFFSET (6) NOT NULL,
    version         BIGINT             CONSTRAINT df_card_transactions_version DEFAULT 0 NOT NULL,
    created_at      DATETIMEOFFSET (6) CONSTRAINT df_card_transactions_created_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    updated_at      DATETIMEOFFSET (6) CONSTRAINT df_card_transactions_updated_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    CONSTRAINT pk_card_transactions PRIMARY KEY (id),
    CONSTRAINT fk_card_transactions_merchant FOREIGN KEY (merchant_id) REFERENCES merchants (id),
    CONSTRAINT uq_card_transactions_idempotency_key UNIQUE (idempotency_key),
    CONSTRAINT ck_card_transactions_card_last4 CHECK (card_last4 LIKE '[0-9][0-9][0-9][0-9]'),
    CONSTRAINT ck_card_transactions_amount CHECK (amount > 0),
    CONSTRAINT ck_card_transactions_status CHECK (status IN ('AUTHORISED', 'REVERSED'))
);

CREATE INDEX ix_card_transactions_transacted_at
    ON card_transactions(transacted_at DESC);

CREATE INDEX ix_card_transactions_merchant
    ON card_transactions(merchant_id, transacted_at DESC);

CREATE INDEX ix_card_transactions_card_last4
    ON card_transactions(card_last4, transacted_at DESC);