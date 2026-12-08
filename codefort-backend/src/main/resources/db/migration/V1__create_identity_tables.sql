
-- =============================================
-- V1: Create identity and authentication tables
-- =============================================

CREATE TABLE users (
    id UUID PRIMARY KEY,

    email VARCHAR(320) NOT NULL UNIQUE,

    password_hash VARCHAR(255),

    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_users_status
        CHECK (status IN ('ACTIVE', 'DISABLED', 'LOCKED'))
);


-- =============================================
-- External authentication providers
-- =============================================

CREATE TABLE user_auth_providers (
    id UUID PRIMARY KEY,

    user_id UUID NOT NULL,

    provider VARCHAR(30) NOT NULL,

    provider_user_id VARCHAR(255) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_auth_provider_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT uq_provider_identity
        UNIQUE (provider, provider_user_id)
);


-- =============================================
-- Indexes
-- =============================================

CREATE INDEX idx_user_auth_providers_user_id
    ON user_auth_providers(user_id);
