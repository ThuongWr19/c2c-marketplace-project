package com.marketplace.auth.domain;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Represents an application user.
 *
 * A user can act as buyer or seller depending on context. The persisted role is
 * only USER, MODERATOR or ADMIN.
 */
@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 320)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserStatus status;

    @Column(name = "reputation_score", nullable = false)
    private Integer reputationScore;

    @Column(name = "seller_tier", nullable = false, length = 20)
    private String sellerTier;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected UserEntity() {
    }

    private UserEntity(String email, String passwordHash, String displayName, String slug) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
        this.slug = slug;
        this.role = UserRole.USER;
        this.status = UserStatus.ACTIVE;
        this.reputationScore = 0;
        this.sellerTier = "NEW";
    }

    public static UserEntity create(String email, String passwordHash, String displayName, String slug) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email must not be blank");

        if (passwordHash == null || passwordHash.isBlank())
            throw new IllegalArgumentException("passwordHash must not be blank");

        if (displayName == null || displayName.isBlank())
            throw new IllegalArgumentException("displayName must not be blank");

        if (slug == null || slug.isBlank())
            throw new IllegalArgumentException("slug must not be blank");

        return new UserEntity(email.trim().toLowerCase(), passwordHash, displayName.trim(), slug.trim().toLowerCase());
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSlug() {
        return slug;
    }

    public UserRole getRole() {
        return role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public Integer getReputationScore() {
        return reputationScore;
    }

    public String getSellerTier() {
        return sellerTier;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Only for testing purposes. Allows overriding the default ACTIVE status. Do
     * NOT use in production code.
     */
    public UserEntity withStatus(UserStatus status) {
        this.status = status;
        return this;
    }
}
