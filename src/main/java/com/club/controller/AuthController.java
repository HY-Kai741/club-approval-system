package com.club.controller;

import com.club.common.Security;
import com.club.common.Values;
import com.club.service.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/auth/*")
public class AuthController extends BaseServlet {
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if ("/me".equals(path)) {
            ok(response, authService.session(Security.user().id()));
            return;
        }
        response.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if ("/login".equals(path)) {
            Map<String, Object> body = body(request);
            ok(response, authService.login(Values.text(body, "username"), Values.text(body, "password")));
            return;
        }
        if ("/logout".equals(path)) {
            ok(response);
            return;
        }
        if ("/password".equals(path)) {
            require("profile:password");
            Map<String, Object> body = body(request);
            authService.changePassword(Security.user().id(),
                    Values.text(body, "oldPassword"), Values.text(body, "newPassword"));
            ok(response);
            return;
        }
        response.sendError(404);
    }
}
