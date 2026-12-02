package com.club.common;

import java.math.BigDecimal;
import java.util.Map;

public final class Values {
    private Values() {
    }

    public static String text(Map<String, Object> data, String key) {
        Object value = data.get(key);
        return value == null ? "" : String.valueOf(value).trim();
    }

    public static String nullableText(Map<String, Object> data, String key) {
        String value = text(data, key);
        return value.isBlank() ? null : value;
    }

    public static long longValue(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value == null || String.valueOf(value).isBlank()) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    public static int intValue(Map<String, Object> data, String key) {
        return (int) longValue(data, key);
    }

    public static BigDecimal decimalValue(Map<String, Object> data, String key) {
        String value = text(data, key);
        return value.isBlank() ? BigDecimal.ZERO : new BigDecimal(value);
    }
}
