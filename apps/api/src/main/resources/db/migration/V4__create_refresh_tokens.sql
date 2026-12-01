CREATE TABLE refresh_tokens (
    id         UNIQUEIDENTIFIER   NOT NULL,
    user_id    UNIQUEIDENTIFIER   NOT NULL,
    token_hash CHAR (64)          NOT NULL,
    expires_at DATETIMEOFFSET (6) NOT NULL,
    revoked_at DATETIMEOFFSET (6) NULL,
    created_at DATETIMEOFFSET (6) CONSTRAINT df_refresh_tokens_created_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    CONSTRAINT pk_refresh_tokens PRIMARY KEY (id),
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_refresh_tokens_token_hash UNIQUE (token_hash)
);

CREATE INDEX ix_refresh_tokens_user
    ON refresh_tokens(user_id);
