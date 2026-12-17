package com.marketplace.auth.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class UserEntityTest {

    @Test
    void createShouldInitializeDefaultValues() {
        UserEntity user = UserEntity.create("User@Example.com", "$2a$10$hashedpassword", "  Nguyện Văn A  ",
                "nguyen-van-a");

        assertEquals("user@example.com", user.getEmail());
        assertEquals("Nguyện Văn A", user.getDisplayName());
        assertEquals("nguyen-van-a", user.getSlug());
        assertEquals(UserRole.USER, user.getRole());
        assertEquals(UserStatus.ACTIVE, user.getStatus());
        assertEquals(0, user.getReputationScore());
        assertEquals("NEW", user.getSellerTier());
    }

    @Test
    void createShouldRejectBlankEmail() {
        assertThrows(IllegalArgumentException.class, () -> UserEntity.create(" ", "hash", "name", "slug"));
    }

    @Test
    void createShouldRejectBlankPasswordHash() {
        assertThrows(IllegalArgumentException.class, () -> UserEntity.create("user@example.com", " ", "name", "slug"));
    }

    @Test
    void createShouldRejectBlankDisplayName() {
        assertThrows(IllegalArgumentException.class, () -> UserEntity.create("user@example.com", "hash", " ", "slug"));
    }

    @Test
    void createShouldRejectBlankSlug() {
        assertThrows(IllegalArgumentException.class, () -> UserEntity.create("user@example.com", "hash", "name", " "));
    }
}
