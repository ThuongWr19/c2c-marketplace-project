package com.marketplace.common.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class SlugUtilTest {
    @Test
    void slugifyShouldConvertBasicText() {
        assertEquals("hello-world", SlugUtil.slugify("Hello World"));
    }

    @Test
    void slugifyShouldRemoveVietnameseDiacritics() {
        assertEquals("may-anh-cu", SlugUtil.slugify("Máy ảnh cũ"));
    }

    @Test
    void slugifyShouldHandleVietnameseDWithStroke() {
        assertEquals("da-cu", SlugUtil.slugify("đã cũ"));
        assertEquals("da-nang", SlugUtil.slugify("Đà Nẵng"));
        assertEquals("dien-thoai", SlugUtil.slugify("điện thoại"));
    }

    @Test
    void slugifyShouldRemoveSpecialCharacters() {
        assertEquals("iphone-13-pro", SlugUtil.slugify("  iPhone 13 Pro!!! "));
    }

    @Test
    void slugifyShouldReturnEmptyForBlankInput() {
        assertEquals("", SlugUtil.slugify("   "));
    }

    @Test
    void generateShouldContainSuffix() {
        String slug = SlugUtil.generate("Nguyen Van A");

        assertTrue(slug.startsWith("nguyen-van-a-"));
        assertTrue(slug.length() > "nguyen-van-a-".length());
    }
}
