package com.marketplace.auth.dto;

public record RefreshTokenResponse(String accessToken, String refreshToken) {
}
