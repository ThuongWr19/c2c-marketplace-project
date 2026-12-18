package com.marketplace.auth.dto;

import com.marketplace.auth.domain.UserEntity;

public record LoginResponse(String accessToken, String refreshToken, UserResponse user) {
    public record UserResponse(Long id, String email, String displayName, String slug, String role, String status) {
        public static UserResponse from(UserEntity user) {
            return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getSlug(),
                    user.getRole().name(), user.getStatus().name());
        }
    }
}
