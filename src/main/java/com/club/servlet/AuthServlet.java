package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.AuthServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.util.ApiResponses.error;
import static com.club.util.ApiResponses.ok;

@WebServlet("/api/auth/*")
public class AuthServlet extends HttpServlet {
    private AuthServiceInterface authService;

    @Override
    public void init() {
        authService = ServiceFactory.getInstance().getAuthService();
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
