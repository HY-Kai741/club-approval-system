package com.club.util;

import jakarta.servlet.http.HttpServletRequest;

public final class QueryParams {
    private QueryParams() {
    }

    public static int page(HttpServletRequest request) {
        return Math.max(1, intValue(request, "page", 1));
    }

    public static int size(HttpServletRequest request) {
        return Math.min(100, Math.max(1, intValue(request, "size", 10)));
    }

    public static int intValue(HttpServletRequest request, String name, int fallback) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return fallback;
        }
    }

    public static Long optionalLong(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    public static Integer optionalInt(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
