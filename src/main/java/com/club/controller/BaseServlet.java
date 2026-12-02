package com.club.controller;

import com.club.common.ApiException;
import com.club.common.ApiResponse;
import com.club.common.AppLog;
import com.club.common.Json;
import com.club.common.Security;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public abstract class BaseServlet extends HttpServlet {
    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            super.service(request, response);
        } catch (ApiException exception) {
            Json.write(response, exception.status(),
                    ApiResponse.error(exception.status(), exception.getMessage()));
        } catch (Exception exception) {
            AppLog.get().log(Level.SEVERE, "接口处理异常 " + request.getRequestURI(), exception);
            Json.write(response, 500, ApiResponse.error(500, "系统处理失败，请稍后重试"));
        }
    }

    protected Map<String, Object> body(HttpServletRequest request) throws IOException {
        return Json.readObject(request);
    }

    protected void ok(HttpServletResponse response, Object data) throws IOException {
        Json.write(response, 200, ApiResponse.ok(data));
    }

    protected void ok(HttpServletResponse response) throws IOException {
        Json.write(response, 200, ApiResponse.ok());
    }

    protected int page(HttpServletRequest request) {
        return Math.max(1, intParam(request, "page", 1));
    }

    protected int size(HttpServletRequest request) {
        return Math.min(100, Math.max(1, intParam(request, "size", 10)));
    }

    protected int intParam(HttpServletRequest request, String name, int fallback) {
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

    protected Long optionalLong(HttpServletRequest request, String name) {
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

    protected Integer optionalInt(HttpServletRequest request, String name) {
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

    protected long pathId(HttpServletRequest request) {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            throw ApiException.badRequest("缺少资源编号");
        }
        try {
            return Long.parseLong(segments.get(0));
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("资源编号格式不正确");
        }
    }

    protected long pathLong(HttpServletRequest request, int index) {
        List<String> segments = segments(request);
        if (segments.size() <= index) {
            throw ApiException.badRequest("请求路径不完整");
        }
        try {
            return Long.parseLong(segments.get(index));
        } catch (NumberFormatException exception) {
            throw ApiException.badRequest("资源编号格式不正确");
        }
    }

    protected List<String> segments(HttpServletRequest request) {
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

    protected void require(String permission) {
        Security.require(permission);
    }

    protected void requireAny(String... permissions) {
        for (String permission : permissions) {
            if (Security.has(permission)) {
                return;
            }
        }
        throw ApiException.forbidden("没有执行该操作的权限");
    }

    protected List<Long> longList(Object value) {
        List<Long> result = new ArrayList<>();
        if (value instanceof List<?> items) {
            for (Object item : items) {
                if (item instanceof Number number) {
                    result.add(number.longValue());
                } else if (item != null) {
                    result.add(Long.parseLong(String.valueOf(item)));
                }
            }
        }
        return result;
    }

    protected Integer integer(Object value, int fallback) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return fallback;
        }
        return Integer.parseInt(String.valueOf(value));
    }

    protected long longValue(Object value, long fallback) {
        if (value instanceof Number number) {
            return number.longValue();
        }
        if (value == null || String.valueOf(value).isBlank()) {
            return fallback;
        }
        return Long.parseLong(String.valueOf(value));
    }
}
