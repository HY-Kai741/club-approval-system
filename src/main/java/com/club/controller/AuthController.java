package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Json;
import com.club.common.Security;
import com.club.common.Values;
import com.club.service.AuthService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.web.ApiResponses.error;
import static com.club.web.ApiResponses.ok;

@WebServlet("/api/auth/*")
public class AuthController extends HttpServlet {
    private AuthService authService;

    @Override
    public void init() {
        authService = AppContainer.from(getServletContext()).authService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if ("/me".equals(request.getPathInfo())) {
            ok(response, authService.session(Security.user().id()));
            return;
        }
        error(response, 404, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getPathInfo();
        if ("/login".equals(path)) {
            Map<String, Object> body = Json.readObject(request);
            ok(response, authService.login(Values.text(body, "username"), Values.text(body, "password")));
            return;
        }
        if ("/logout".equals(path)) {
            ok(response);
            return;
        }
        if ("/password".equals(path)) {
            Security.require("profile:password");
            Map<String, Object> body = Json.readObject(request);
            authService.changePassword(Security.user().id(),
                    Values.text(body, "oldPassword"), Values.text(body, "newPassword"));
            ok(response);
            return;
        }
        error(response, 404, "接口不存在");
    }
}
