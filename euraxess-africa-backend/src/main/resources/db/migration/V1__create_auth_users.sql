CREATE TABLE app_user (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_app_user_role CHECK (role IN ('ADMIN', 'USER'))
);

CREATE UNIQUE INDEX uq_app_user_email_lower
    ON app_user (LOWER(email));

CREATE INDEX idx_app_user_role
    ON app_user (role);

CREATE INDEX idx_app_user_enabled
    ON app_user (enabled);
