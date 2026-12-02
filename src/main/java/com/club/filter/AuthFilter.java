package com.club.filter;

import com.club.common.ApiException;
import com.club.common.ApiResponse;
import com.club.common.AuthContext;
import com.club.common.AuthUser;
import com.club.common.Json;
import com.club.common.JwtUtil;
import com.club.service.AuthService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebFilter(filterName = "AuthFilter", urlPatterns = "/api/*")
public class AuthFilter implements Filter {
    private final AuthService authService = new AuthService();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        request.setCharacterEncoding("UTF-8");
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(204);
            return;
        }
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if ("/api/auth/login".equals(path)) {
            chain.doFilter(request, response);
            return;
        }
        try {
            String authorization = request.getHeader("Authorization");
            String token = authorization != null && authorization.startsWith("Bearer ")
                    ? authorization.substring(7) : null;
            Map<String, Object> claims = JwtUtil.verify(token);
            long userId = ((Number) claims.get("sub")).longValue();
            AuthUser user = authService.loadAuthUser(userId);
            AuthContext.set(user);
            request.setAttribute("authUsername", user.username());
            chain.doFilter(request, response);
        } catch (ApiException exception) {
            Json.write(response, exception.status(), ApiResponse.error(exception.status(), exception.getMessage()));
        } finally {
            AuthContext.clear();
        }
    }
}
