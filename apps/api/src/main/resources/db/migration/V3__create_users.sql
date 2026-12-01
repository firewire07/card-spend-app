CREATE TABLE users (
    id            UNIQUEIDENTIFIER   NOT NULL,
    email         VARCHAR (255)      NOT NULL,
    password_hash VARCHAR (100)      NOT NULL,
    created_at    DATETIMEOFFSET (6) CONSTRAINT df_users_created_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);
