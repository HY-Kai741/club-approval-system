package com.club.web;

import com.club.common.ApiException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;

public final class PathParams {
    private PathParams() {
    }

    public static List<String> segments(HttpServletRequest request) {
        String path = request.getPathInfo();
        if (path == null || path.isBlank() || "/".equals(path)) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String part : path.split("/")) {
            if (!part.isBlank()) {
                result.add(part);
            }
        }
        return result;
    }

    public static long pathId(HttpServletRequest request) {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            throw ApiException.badRequest("缺少资源编号");
        }
        return parseId(segments.get(0));
    }

    public static long pathLong(HttpServletRequest request, int index) {
        List<String> segments = segments(request);
        if (segments.size() <= index) {
            throw ApiException.badRequest("请求路径不完整");
        }
        return parseId(segments.get(index));
    }

    private static long parseId(String value) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("资源编号格式不正确");
        }
    }
}
