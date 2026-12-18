package com.marketplace.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.marketplace.auth.domain.RefreshTokenEntity;
import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.domain.UserRole;
import com.marketplace.auth.domain.UserStatus;
import com.marketplace.auth.dto.LoginRequest;
import com.marketplace.auth.dto.LoginResponse;
import com.marketplace.auth.repository.EmailVerificationTokenRepository;
import com.marketplace.auth.repository.RefreshTokenRepository;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.JwtUtil;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService.login()")
class AuthServiceLoginTest {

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
        authService = new AuthService(userRepository, emailVerificationTokenRepository, passwordEncoder, jwtUtil,
                refreshTokenRepository);
    }

    private UserEntity createActiveUser() {
        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hashedPassword", "Test User",
                "test-user-abc123");
        return user;
    }

    @Nested
    @DisplayName("Happy path")
    class HappyPath {

        @Test
        @DisplayName("Nên trả về access token và refresh token khi credentials đúng")
        void shouldReturnTokensWhenCredentialsValid() {
            // Arrange
            UserEntity user = createActiveUser();
            LoginRequest request = new LoginRequest("user@example.com", "correctPassword");

            when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("correctPassword", "$2a$10$hashedPassword")).thenReturn(true);
            when(jwtUtil.generateAccessToken(any(), anyString(), anyString())).thenReturn("mock-access-token");
            when(refreshTokenRepository.save(any(RefreshTokenEntity.class)))
                    .thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            LoginResponse response = authService.login(request);

            // Assert
            assertThat(response).isNotNull();
            assertThat(response.accessToken()).isEqualTo("mock-access-token");
            assertThat(response.refreshToken()).isNotBlank();
            assertThat(response.user().email()).isEqualTo("user@example.com");
            assertThat(response.user().role()).isEqualTo("USER");
            assertThat(response.user().status()).isEqualTo("ACTIVE");

            verify(refreshTokenRepository).save(any(RefreshTokenEntity.class));
        }
    }

    @Nested
    @DisplayName("Error cases")
    class ErrorCases {

        @Test
        @DisplayName("Ném BusinessException khi email không tồn tại")
        void shouldThrowWhenEmailNotFound() {
            // Arrange
            LoginRequest request = new LoginRequest("unknown@example.com", "password");
            when(userRepository.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request)).isInstanceOf(BusinessException.class)
                    .hasMessage("Email hoặc mật khẩu không đúng");
        }

        @Test
        @DisplayName("Ném BusinessException khi mật khẩu sai")
        void shouldThrowWhenPasswordInvalid() {
            // Arrange
            UserEntity user = createActiveUser();
            LoginRequest request = new LoginRequest("user@example.com", "wrongPassword");

            when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("wrongPassword", "$2a$10$hashedPassword")).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request)).isInstanceOf(BusinessException.class)
                    .hasMessage("Email hoặc mật khẩu không đúng");

            // Không tiết lộ email có tồn tại hay không
            verify(jwtUtil, never()).generateAccessToken(any(), anyString(), anyString());
        }

        @Test
        @DisplayName("Ném BusinessException khi tài khoản bị khóa")
        void shouldThrowWhenAccountInactive() {
            // Arrange - Tạo user với status SUSPENDED (dùng withStatus cho test)
            UserEntity user = UserEntity
                    .create("suspended@example.com", "$2a$10$hash", "Suspended User", "suspended-user")
                    .withStatus(UserStatus.SUSPENDED); // ✅ FIX: Set status SUSPENDED

            LoginRequest request = new LoginRequest("suspended@example.com", "password");
            when(userRepository.findByEmailIgnoreCase("suspended@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("password", "$2a$10$hash")).thenReturn(true);

            // Act & Assert
            assertThatThrownBy(() -> authService.login(request)).isInstanceOf(BusinessException.class)
                    .hasMessage("Tài khoản của bạn đã bị khóa hoặc chưa kích hoạt");
        }
    }

    @Nested
    @DisplayName("Security checks")
    class SecurityChecks {

        @Test
        @DisplayName("Không tiết lộ email đã tồn tại qua lỗi")
        void shouldNotRevealEmailExistence() {
            // Email không tồn tại
            LoginRequest request = new LoginRequest("nonexistent@example.com", "password");
            when(userRepository.findByEmailIgnoreCase("nonexistent@example.com")).thenReturn(Optional.empty());

            assertThatThrownBy(() -> authService.login(request)).hasMessage("Email hoặc mật khẩu không đúng");

            // Email tồn tại nhưng sai password
            UserEntity user = createActiveUser();
            LoginRequest request2 = new LoginRequest("user@example.com", "wrong");
            when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("wrong", "$2a$10$hashedPassword")).thenReturn(false);

            assertThatThrownBy(() -> authService.login(request2)).hasMessage("Email hoặc mật khẩu không đúng");

            // Cùng một message → không phân biệt được
        }
    }
}