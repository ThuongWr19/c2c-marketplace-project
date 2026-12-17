package com.marketplace.auth.domain;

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

import org.hibernate.annotations.CreationTimestamp;

import java.time.Clock;
import java.time.LocalDateTime;

/**
 * One-time email verification token.
 *
 * Only SHA-256 hash is stored.
 */
@Entity
@Table(name = "email_verification_tokens")
public class EmailVerificationTokenEntity {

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

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Transient
    private transient Clock clock = Clock.systemUTC();

    protected EmailVerificationTokenEntity() {
    }

    private EmailVerificationTokenEntity(UserEntity user, String tokenHash, LocalDateTime expiresAt) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
    }

    public static EmailVerificationTokenEntity create(UserEntity user, String tokenHash, LocalDateTime expiresAt) {
        if (user == null) {
            throw new IllegalArgumentException("user must not be null");
        }

        if (tokenHash == null || tokenHash.isBlank()) {
            throw new IllegalArgumentException("tokenHash must not be blank");
        }

        if (expiresAt == null) {
            throw new IllegalArgumentException("expiresAt must not be null");
        }

        return new EmailVerificationTokenEntity(user, tokenHash, expiresAt);
    }

    public void useClock(Clock clock) {
        this.clock = clock;
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isExpired() {
        LocalDateTime now = LocalDateTime.now(clock);
        return expiresAt.isBefore(now);
    }

    public boolean isActive() {
        return !isUsed() && !isExpired();
    }

    public void markUsed() {
        if (usedAt == null) {
            usedAt = LocalDateTime.now(clock);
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

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}