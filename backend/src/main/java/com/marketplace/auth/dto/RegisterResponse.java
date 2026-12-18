package com.marketplace.auth.dto;

import java.time.LocalDateTime;

import com.marketplace.auth.domain.UserEntity;

/**
 * DTO trả về sau khi đăng ký thành công. KHÔNG trả passwordHash, email đầy đủ
 * hay bất kỳ dữ liệu nhạy cảm nào.
 */
public record RegisterResponse(Long id, String email, String displayName, String slug, String role, String status,
        LocalDateTime createdAt) {
    public static RegisterResponse from(UserEntity user) {
        return new RegisterResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getSlug(),
                user.getRole().name(), user.getStatus().name(), user.getCreatedAt());
    }
}
