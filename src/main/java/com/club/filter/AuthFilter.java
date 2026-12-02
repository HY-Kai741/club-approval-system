package com.club.filter;

import com.club.app.AppContainer;
import com.club.common.AuthContext;
import com.club.common.AuthUser;
import com.club.common.JwtUtil;
import com.club.service.AuthService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

public class AuthFilter implements Filter {
    private AuthService authService;

    @Override
    public void init(FilterConfig config) {
        authService = AppContainer.from(config.getServletContext()).authService();
    }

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
        } finally {
            AuthContext.clear();
        }
    }
}
