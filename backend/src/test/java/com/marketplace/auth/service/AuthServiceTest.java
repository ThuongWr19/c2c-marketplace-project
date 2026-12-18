package com.marketplace.auth.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.dto.LoginRequest;
import com.marketplace.auth.dto.LoginResponse;
import com.marketplace.auth.repository.EmailVerificationTokenRepository;
import com.marketplace.auth.repository.RefreshTokenRepository;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.JwtUtil;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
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
    private Clock fixedClock;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(Instant.parse("2026-12-18T10:00:00Z"), ZoneOffset.UTC);
        authService = new AuthService(userRepository, emailVerificationTokenRepository, passwordEncoder, jwtUtil,
                refreshTokenRepository);
    }

    @Test
    void loginShouldReturnTokensWhenCredentialsValid() {
        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hash", "User", "user-abc");

        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "$2a$10$hash")).thenReturn(true);
        when(jwtUtil.generateAccessToken(any(), any(), any())).thenReturn("access-token");
        when(refreshTokenRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LoginRequest request = new LoginRequest("user@example.com", "password123");
        LoginResponse response = authService.login(request);

        assertNotNull(response.accessToken());
        assertNotNull(response.refreshToken());
        assertEquals("user@example.com", response.user().email());
    }

    @Test
    void loginShouldThrowWhenEmailNotFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());

        LoginRequest request = new LoginRequest("unknown@example.com", "password123");

        assertThrows(BusinessException.class, () -> authService.login(request));
    }

    @Test
    void loginShouldThrowWhenPasswordInvalid() {
        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hash", "User", "user-abc");

        when(userRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "$2a$10$hash")).thenReturn(false);

        LoginRequest request = new LoginRequest("user@example.com", "wrong-password");
        assertThrows(BusinessException.class, () -> authService.login(request));
    }
}
