package com.club.filter;

import com.club.common.AppLog;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Locale;
import java.util.logging.Level;

@WebFilter(filterName = "HttpLogFilter", urlPatterns = "/*")
public class HttpLogFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        long start = System.nanoTime();
        String path = request.getRequestURI().substring(request.getContextPath().length());
        boolean api = path.startsWith("/api/");
        boolean multipart = request.getContentType() != null
                && request.getContentType().toLowerCase(Locale.ROOT).startsWith("multipart/");
        CachedBodyRequest cached = api && !multipart ? new CachedBodyRequest(request) : null;
        Throwable failure = null;
        try {
            chain.doFilter(cached == null ? request : cached, response);
        } catch (IOException | ServletException | RuntimeException | Error throwable) {
            failure = throwable;
            throw throwable;
        } finally {
            if (api) {
                long cost = (System.nanoTime() - start) / 1_000_000;
                String username = String.valueOf(request.getAttribute("authUsername"));
                String query = request.getQueryString() == null ? "" : "?" + request.getQueryString();
                String body = cached == null ? "[multipart]" : sanitize(cached.body());
                String message = "HTTP " + request.getMethod() + " " + path + query
                        + " status=" + response.getStatus()
                        + " user=" + username
                        + " ip=" + request.getRemoteAddr()
                        + " cost=" + cost + "ms"
                        + " body=" + body;
                if (failure == null && response.getStatus() < 400) {
                    AppLog.get().info(message);
                } else {
                    AppLog.get().log(Level.WARNING, message, failure);
                }
            }
        }
    }

    private String sanitize(String body) {
        if (body == null) {
            return "";
        }
        String sanitized = body.replaceAll(
                "(?i)(\"(?:password|oldPassword|newPassword|passwordHash)\"\\s*:\\s*)\"[^\"]*\"",
                "$1\"***\"");
        return sanitized.length() > 1200 ? sanitized.substring(0, 1200) + "...[truncated]" : sanitized;
    }
}
