package com.marketplace.auth.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.marketplace.auth.domain.UserEntity;
import com.marketplace.auth.dto.LoginRequest;
import com.marketplace.auth.dto.LoginResponse;
import com.marketplace.auth.repository.UserRepository;
import com.marketplace.auth.service.AuthService;
import com.marketplace.common.exception.BusinessException;
import com.marketplace.common.util.JwtUtil;
import com.marketplace.config.CorsProperties;
import com.marketplace.config.JwtAuthenticationFilter;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("AuthController Integration Tests")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    // ✅ FIX: Mock JwtAuthenticationFilter
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ✅ FIX: Mock JwtUtil (dependency của JwtAuthenticationFilter)
    @MockitoBean
    private JwtUtil jwtUtil;

    // ✅ FIX: Mock UserRepository (dependency của JwtAuthenticationFilter)
    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CorsProperties corsProperties;

    @Test
    @DisplayName("POST /api/v1/auth/login - 200 OK khi credentials đúng")
    void loginShouldReturn200WhenValid() throws Exception {
        UserEntity user = UserEntity.create("user@example.com", "$2a$10$hash", "Test User", "test-user");
        LoginResponse response = new LoginResponse("access-token-xyz", "refresh-token-abc",
                LoginResponse.UserResponse.from(user));

        when(authService.login(any(LoginRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                    "email": "user@example.com",
                    "password": "correctPassword123"
                }
                """)).andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").value("access-token-xyz"))
                .andExpect(jsonPath("$.refreshToken").value("refresh-token-abc"))
                .andExpect(jsonPath("$.user.email").value("user@example.com"))
                .andExpect(jsonPath("$.user.role").value("USER"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - 409 Conflict khi credentials sai")
    void loginShouldReturn409WhenInvalid() throws Exception {
        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new BusinessException("INVALID_CREDENTIALS", "Email hoặc mật khẩu không đúng"));

        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                    "email": "user@example.com",
                    "password": "wrongPassword"
                }
                """)).andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"))
                .andExpect(jsonPath("$.message").value("Email hoặc mật khẩu không đúng"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - 400 Bad Request khi thiếu email")
    void loginShouldReturn400WhenEmailMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                    "password": "password123"
                }
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.fieldErrors[0].field").value("email"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - 400 Bad Request khi email không hợp lệ")
    void loginShouldReturn400WhenEmailInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                    "email": "not-an-email",
                    "password": "password123"
                }
                """)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - 400 Bad Request khi thiếu password")
    void loginShouldReturn400WhenPasswordMissing() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("""
                {
                    "email": "user@example.com"
                }
                """)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors[0].field").value("password"));
    }

    @Test
    @DisplayName("POST /api/v1/auth/login - 400 Bad Request khi JSON malformed")
    void loginShouldReturn400WhenJsonMalformed() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login").contentType(MediaType.APPLICATION_JSON).content("{invalid json"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
    }
}