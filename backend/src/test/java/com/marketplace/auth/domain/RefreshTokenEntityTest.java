package com.marketplace.auth.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class RefreshTokenEntityTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC);

    private UserEntity createUser() {
        return UserEntity.create("user@example.com", "password-hash", "User", "user-abc");
    }

    private LocalDateTime now() {
        return LocalDateTime.now(FIXED_CLOCK);
    }

    @Test
    void newTokenShouldBeActive() {
        RefreshTokenEntity token = RefreshTokenEntity.create(createUser(), "token-hash", now().plusDays(7));

        token.useClock(FIXED_CLOCK);

        assertFalse(token.isExpired());
        assertFalse(token.isRevoked());
        assertTrue(token.isActive());
    }

    @Test
    void expiredTokenShouldNotBeActive() {
        RefreshTokenEntity token = RefreshTokenEntity.create(createUser(), "token-hash", now().minusMinutes(1));

        token.useClock(FIXED_CLOCK);

        assertTrue(token.isExpired());
        assertFalse(token.isActive());
    }

    @Test
    void revokeShouldSetRevokedAt() {
        RefreshTokenEntity token = RefreshTokenEntity.create(createUser(), "token-hash", now().plusDays(7));

        token.useClock(FIXED_CLOCK);
        token.revoke();

        assertNotNull(token.getRevokedAt());
        assertTrue(token.isRevoked());
        assertFalse(token.isActive());
    }
}
