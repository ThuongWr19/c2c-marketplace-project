package com.marketplace.auth.domain;

/**
 * System roles.
 *
 * BUYER and SELLER are contextual business roles, not persisted roles.
 */
public enum UserRole {
    USER, MODERATOR, ADMIN
}
