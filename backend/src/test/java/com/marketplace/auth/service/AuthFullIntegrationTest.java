package com.marketplace.auth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.marketplace.AbstractIntegrationTest;
import com.marketplace.MarketplaceApplication;
import com.marketplace.auth.dto.LoginRequest;
import com.marketplace.auth.dto.LoginResponse;
import com.marketplace.auth.dto.RegisterRequest;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.common.exception.BusinessException;

@SpringBootTest(classes = MarketplaceApplication.class)
@DisplayName("Auth Integration Tests với MySQL thật")
@EnabledIfEnvironmentVariable(named = "RUN_INTEGRATION_TESTS", matches = "true") // ✅ FIX
class AuthFullIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Flow hoàn chỉnh: Register → Login → Refresh → Logout")
    void fullAuthFlow() {
        RegisterRequest registerRequest = new RegisterRequest("test@example.com", "Password123!", "Test User");
        var registerResponse = authService.register(registerRequest);
        assertThat(registerResponse.email()).isEqualTo("test@example.com");

        LoginRequest loginRequest = new LoginRequest("test@example.com", "Password123!");
        LoginResponse loginResponse = authService.login(loginRequest);
        assertThat(loginResponse.accessToken()).isNotBlank();
        assertThat(loginResponse.refreshToken()).isNotBlank();
        String firstRefreshToken = loginResponse.refreshToken();

        var refreshResponse = authService.refreshToken(firstRefreshToken);
        assertThat(refreshResponse.accessToken()).isNotBlank();
        assertThat(refreshResponse.refreshToken()).isNotBlank();
        assertThat(refreshResponse.refreshToken()).isNotEqualTo(firstRefreshToken);

        authService.logout(refreshResponse.refreshToken());

        assertThatThrownBy(() -> authService.refreshToken(refreshResponse.refreshToken()))
                .isInstanceOf(BusinessException.class).hasMessageContaining("Refresh token");
    }

    @Test
    @DisplayName("Login với email case-insensitive")
    void loginShouldBeCaseInsensitive() {
        authService.register(new RegisterRequest("user@example.com", "Password123!", "User"));
        LoginResponse response = authService.login(new LoginRequest("USER@EXAMPLE.COM", "Password123!"));
        assertThat(response.user().email()).isEqualTo("user@example.com");
    }
}