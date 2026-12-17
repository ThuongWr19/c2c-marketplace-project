package com.marketplace.common.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Generates URL-safe slugs.
 *
 * Example: "Máy ảnh cũ" => "may-anh-cu"
 *
 * For unique user/listing slugs, the service layer must append or check a
 * unique suffix.
 */
public final class SlugUtil {
    private static final Pattern NON_ALPHAANUMERIC = Pattern.compile("[^a-z0-9]+");

    private SlugUtil() {
    }

    public static String slugify(String input) {
        if (input == null || input.isBlank())
            return "";
        String trimmed = input.trim();

        String normalized = Normalizer.normalize(trimmed, Normalizer.Form.NFD);

        String withoutDiacritics = normalized.replaceAll("\\p{M}", "");

        String simplified = withoutDiacritics.replace("đ", "d").replace("Đ", "D");

        String slug = simplified.toLowerCase(Locale.ROOT);

        slug = NON_ALPHAANUMERIC.matcher(slug).replaceAll("-");

        slug = slug.replaceAll("^-+", "");
        slug = slug.replaceAll("-+$", "");

        return slug;
    }

    public static String generate(String input) {
        String base = slugify(input);

        if (base.isEmpty())
            base = "user";

        String suffix = UUID.randomUUID().toString().substring(0, 8);

        return base + "-" + suffix;
    }
}
