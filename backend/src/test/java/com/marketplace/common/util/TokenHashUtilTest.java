package com.marketplace.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class TokenHashUtilTest {

    @Test
    void sha256HexShouldReturn64Characters() {
        String hash = TokenHashUtil.sha256Hex("raw-token");

        assertEquals(64, hash.length());
    }

    @Test
    void sha256HexShouldBeDeterministic() {
        String first = TokenHashUtil.sha256Hex("same-token");
        String second = TokenHashUtil.sha256Hex("same-token");

        assertEquals(first, second);
    }

    @Test
    void sha256HexShouldDifferForDifferentTokens() {
        String first = TokenHashUtil.sha256Hex("token-1");
        String second = TokenHashUtil.sha256Hex("token-2");

        assertNotEquals(first, second);
    }

    @Test
    void sha256HexShouldRejectBlankToken() {
        assertThrows(IllegalArgumentException.class, () -> TokenHashUtil.sha256Hex(" "));
    }
}
