package com.project.homefinder.core.util;

import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Tiện ích chuẩn hóa tiếng Việt không dấu giúp tìm kiếm địa điểm, đường phố,
 * quận huyện và phòng trọ chính xác cả khi người dùng gõ có dấu hoặc không dấu
 * (ví dụ: "cau giay" khớp với "Quận Cầu Giấy", "xuan thuy" khớp với "Xuân Thủy").
 */
public final class VietnameseTextUtils {

    private static final Pattern COMBINING_DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");

    private VietnameseTextUtils() {}

    public static String normalize(String input) {
        if (input == null) return "";
        String trimmed = input.trim();
        if (trimmed.isEmpty()) return "";
        String lower = trimmed.toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .replace('Đ', 'd');
        String decomposed = Normalizer.normalize(lower, Normalizer.Form.NFD);
        String stripped = COMBINING_DIACRITICS.matcher(decomposed).replaceAll("");
        return MULTI_SPACE.matcher(stripped).replaceAll(" ").trim();
    }

    public static boolean containsIgnoreAccent(String haystack, String needle) {
        String normNeedle = normalize(needle);
        if (normNeedle.isEmpty()) return true;
        String normHaystack = normalize(haystack);
        return !normHaystack.isEmpty() && normHaystack.contains(normNeedle);
    }
}
