CREATE TABLE user_accounts (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_user_accounts_role CHECK (role IN ('CUSTOMER', 'STAFF', 'DRIVER', 'ADMIN'))
);

CREATE INDEX idx_user_accounts_role ON user_accounts(role);
