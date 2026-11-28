CREATE TABLE merchants (
    id              UNIQUEIDENTIFIER   NOT NULL,
    google_place_id VARCHAR (255)      NOT NULL,
    name            NVARCHAR (200)     NOT NULL,
    address         NVARCHAR (500)     NULL,
    latitude        DECIMAL (9, 6)     NOT NULL,
    longitude       DECIMAL (9, 6)     NOT NULL,
    category        VARCHAR (30)       NOT NULL,
    version         BIGINT             CONSTRAINT df_merchants_version DEFAULT 0 NOT NULL,
    created_at      DATETIMEOFFSET (6) CONSTRAINT df_merchants_created_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    updated_at      DATETIMEOFFSET (6) CONSTRAINT df_merchants_updated_at DEFAULT SYSDATETIMEOFFSET() NOT NULL,
    CONSTRAINT pk_merchants PRIMARY KEY (id),
    CONSTRAINT uq_merchants_google_place_id UNIQUE (google_place_id),
    CONSTRAINT ck_merchants_category CHECK (category IN ('FOOD', 'FUEL', 'ATM', 'RETAIL', 'OTHER'))
);

CREATE INDEX ix_merchants_created_at
    ON merchants(created_at DESC);
    