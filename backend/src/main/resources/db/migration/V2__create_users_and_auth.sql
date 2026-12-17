-- V2__create_users_and_auth.sql
-- Sprint 1 - Task S1-T2
-- Creates users and authentication token tables.
--
-- Tables:
--   users
--   refresh_tokens
--   password_reset_tokens
--   email_verification_tokens
--   device_tokens
--
-- Conventions:
--   - InnoDB
--   - utf8mb4
--   - snake_case
--   - VARCHAR for enum-like columns
--   - CHECK constraints for domain values
--   - No raw passwords or raw tokens

-- ============================================================
-- users
-- ============================================================
CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    slug VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    reputation_score INT NOT NULL DEFAULT 0,
    seller_tier VARCHAR(20) NOT NULL DEFAULT 'NEW',
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_users_email
        UNIQUE (email),

    CONSTRAINT uq_users_slug
        UNIQUE (slug),

    CONSTRAINT chk_users_role
        CHECK (role IN ('USER', 'MODERATOR', 'ADMIN')),

    CONSTRAINT chk_users_status
        CHECK (status IN (
            'ACTIVE',
            'INACTIVE',
            'SUSPENDED',
            'BANNED',
            'DELETED'
        )),

    CONSTRAINT chk_users_reputation_score
        CHECK (reputation_score >= 0)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_users_role_status
    ON users (role, status);

CREATE INDEX idx_users_reputation
    ON users (reputation_score);


-- ============================================================
-- refresh_tokens
-- ============================================================
CREATE TABLE refresh_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    revoked_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_refresh_tokens_token_hash
        UNIQUE (token_hash),

    CONSTRAINT fk_refresh_tokens_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_refresh_tokens_user_revoked
    ON refresh_tokens (user_id, revoked_at);

CREATE INDEX idx_refresh_tokens_expires_at
    ON refresh_tokens (expires_at);


-- ============================================================
-- password_reset_tokens
-- ============================================================
CREATE TABLE password_reset_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_password_reset_tokens_token_hash
        UNIQUE (token_hash),

    CONSTRAINT fk_password_reset_tokens_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_password_reset_tokens_user_used
    ON password_reset_tokens (user_id, used_at);

CREATE INDEX idx_password_reset_tokens_expires_at
    ON password_reset_tokens (expires_at);


-- ============================================================
-- email_verification_tokens
-- ============================================================
CREATE TABLE email_verification_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    used_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_email_verification_tokens_token_hash
        UNIQUE (token_hash),

    CONSTRAINT fk_email_verification_tokens_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_email_verification_tokens_user_used
    ON email_verification_tokens (user_id, used_at);

CREATE INDEX idx_email_verification_tokens_expires_at
    ON email_verification_tokens (expires_at);


-- ============================================================
-- device_tokens
-- ============================================================
CREATE TABLE device_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL,
    platform VARCHAR(20) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),

    PRIMARY KEY (id),

    CONSTRAINT uq_device_tokens_user_platform_token_hash
        UNIQUE (user_id, platform, token_hash),

    CONSTRAINT fk_device_tokens_user
        FOREIGN KEY (user_id)
            REFERENCES users (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_device_tokens_platform
        CHECK (platform IN ('WEB', 'ANDROID', 'IOS'))
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_device_tokens_user_active
    ON device_tokens (user_id, is_active);