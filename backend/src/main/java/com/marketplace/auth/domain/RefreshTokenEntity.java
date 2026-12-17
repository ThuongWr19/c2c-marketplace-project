package com.marketplace.auth.domain;

import java.time.Clock;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

/**
 * Stores only the SHA-256 hash of a refresh token.
 *
 * The raw refresh token is never persisted.
 */
@Entity
@Table(name = "refresh_tokens")
public class RefreshTokenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Transient
    private transient Clock clock = Clock.systemUTC();

    protected RefreshTokenEntity() {
    }

    private RefreshTokenEntity(UserEntity user, String tokenHash, LocalDateTime expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public static RefreshTokenEntity create(UserEntity user, String tokenHash, LocalDateTime expiresAt) {
        if (user == null)
            throw new IllegalArgumentException("user must not be null");

        if (tokenHash == null || tokenHash.isBlank())
            throw new IllegalArgumentException("tokenHash must not be blank");

        if (expiresAt == null)
            throw new IllegalArgumentException("expiresAt must not be null");

        return new RefreshTokenEntity(user, tokenHash, expiresAt);
    }

    public void useClock(Clock clock) {
        this.clock = clock;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now(clock);
        return expiresAt.isBefore(now);
    }

    public boolean isActive() {
        return !isRevoked() && !isExpired();
    }

    public void revoke() {
        if (revokedAt == null) {
            revokedAt = LocalDateTime.now(clock);
        }
    }

    public Long getId() {
        return id;
    }

    public UserEntity getUser() {
        return user;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
