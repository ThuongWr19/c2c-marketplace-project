package com.marketplace.common.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Hashes high-entropy tokens before persistence.
 *
 * Suitable for: - refresh tokens - password reset tokens - email verification
 * tokens - device tokens
 *
 * Not suitable for passwords. Passwords must use BCrypt/Argon2.
 */
public final class TokenHashUtil {
    private TokenHashUtil() {
    }

    public static String sha256Hex(String rawToken) {
        if (rawToken == null || rawToken.isBlank())
            throw new IllegalArgumentException("rawToken must not be blank");

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
