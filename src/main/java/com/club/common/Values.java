package com.club.common;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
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
        return longValue(data.get(key), 0L);
    }

    public static long longValue(Object value, long fallback) {
        if (value == null || String.valueOf(value).isBlank()) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("数字参数格式不正确");
        }
    }

    public static int intValue(Map<String, Object> data, String key) {
        return (int) longValue(data, key);
    }

    public static int integer(Object value, int fallback) {
        return (int) longValue(value, fallback);
    }

    public static Long optionalLong(Object value) {
        if (value == null || String.valueOf(value).isBlank()) {
            return null;
        }
        return longValue(value, 0L);
    }

    public static BigDecimal decimalValue(Map<String, Object> data, String key) {
        String value = text(data, key);
        if (value.isBlank()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("金额格式不正确");
        }
    }

    public static List<Long> longList(Object value) {
        List<Long> result = new ArrayList<>();
        if (value instanceof List<?> items) {
            for (Object item : items) {
                if (item != null) {
                    result.add(longValue(item, 0L));
                }
            }
        }
        return result;
    }
}
