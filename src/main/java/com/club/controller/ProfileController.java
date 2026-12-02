package com.club.controller;

import com.club.common.AuthContext;
import com.club.common.Security;
import com.club.common.Values;
import com.club.service.UserService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/profile/*")
public class ProfileController extends BaseServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("profile:view");
        ok(response, userService.profile(Security.user().id()));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("profile:edit");
        Map<String, Object> body = body(request);
        ok(response, userService.updateProfile(Security.user().id(),
                Values.text(body, "realName"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email")));
    }
}
