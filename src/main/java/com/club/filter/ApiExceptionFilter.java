package com.club.filter;

import com.club.common.ApiException;
import com.club.common.ApiResponse;
import com.club.common.AppLog;
import com.club.common.Json;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Level;

public class ApiExceptionFilter implements Filter {
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        try {
            chain.doFilter(request, response);
        } catch (ApiException exception) {
            writeError(response, exception.status(), exception.getMessage());
        } catch (IOException | ServletException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            AppLog.get().log(Level.SEVERE, "接口处理异常 " + request.getRequestURI(), exception);
            if (response.isCommitted()) {
                throw exception;
            }
            Json.write(response, 500, ApiResponse.error(500, "系统处理失败，请稍后重试"));
        }
    }

    private void writeError(HttpServletResponse response, int status, String message) throws IOException {
        if (!response.isCommitted()) {
            Json.write(response, status, ApiResponse.error(status, message));
        }
    }
}
