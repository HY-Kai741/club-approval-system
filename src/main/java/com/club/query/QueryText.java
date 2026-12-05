package com.club.query;

final class QueryText {
    private QueryText() {
    }

    static String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    static Long positive(Long value) {
        return value == null || value <= 0 ? null : value;
    }
}
