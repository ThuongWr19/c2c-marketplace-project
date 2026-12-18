package com.marketplace.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.marketplace.auth.domain.RefreshTokenEntity;
import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.dto.RefreshTokenResponse;
import com.marketplace.auth.repository.EmailVerificationTokenRepository;
import com.marketplace.auth.repository.RefreshTokenRepository;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.JwtUtil;
import com.marketplace.common.util.TokenHashUtil;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService.refreshToken()")
class AuthServiceRefreshTokenTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailVerificationTokenRepository emailVerificationTokenRepository;
    @Mock
    private RefreshTokenRepository refreshTokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtUtil jwtUtil;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, emailVerificationTokenRepository, passwordEncoder, jwtUtil, refreshTokenRepository);
    }

    @Test
    @DisplayName("Nên trả về token mới và revoke token cũ (rotation)")
    void shouldRotateTokens() {
        // Arrange
        String rawOldToken = "old-refresh-token-xyz";
        String oldTokenHash = TokenHashUtil.sha256Hex(rawOldToken);

        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hash", "User", "user-slug");

        RefreshTokenEntity oldToken = RefreshTokenEntity.create(user, oldTokenHash, LocalDateTime.now().plusDays(30));

        when(refreshTokenRepository.findByTokenHash(oldTokenHash)).thenReturn(Optional.of(oldToken));
        when(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("new-access-token");
        when(refreshTokenRepository.save(any(RefreshTokenEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        RefreshTokenResponse response = authService.refreshToken(rawOldToken);

        // Assert
        assertThat(response.accessToken()).isEqualTo("new-access-token");
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.refreshToken()).isNotEqualTo(rawOldToken);

        // Token cũ phải bị revoke
        assertThat(oldToken.isRevoked()).isTrue();
        verify(refreshTokenRepository, atLeastOnce()).save(any());
    }

    @Test
    @DisplayName("Ném exception khi refresh token không tồn tại")
    void shouldThrowWhenTokenNotFound() {
        // Arrange
        String rawToken = "invalid-token";
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);

        when(refreshTokenRepository.findByTokenHash(tokenHash)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(rawToken)).isInstanceOf(BusinessException.class)
                .hasMessage("Refresh token không hợp lệ");
    }

    @Test
    @DisplayName("Ném exception khi refresh token đã bị revoke")
    void shouldThrowWhenTokenRevoked() {
        // Arrange
        String rawToken = "revoked-token";
        String tokenHash = TokenHashUtil.sha256Hex(rawToken);

        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hash", "User", "user-slug");
        RefreshTokenEntity token = RefreshTokenEntity.create(user, tokenHash, LocalDateTime.now().plusDays(30));
        token.revoke(); // Revoke ngay

        when(refreshTokenRepository.findByTokenHash(tokenHash)).thenReturn(Optional.of(token));

        // Act & Assert
        assertThatThrownBy(() -> authService.refreshToken(rawToken)).isInstanceOf(BusinessException.class)
                .hasMessage("Refresh token đã hết hạn hoặc bị thu hồi");
    }
}