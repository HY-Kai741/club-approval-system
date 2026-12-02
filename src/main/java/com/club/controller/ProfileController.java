package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Json;
import com.club.common.Security;
import com.club.common.Values;
import com.club.service.ProfileService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.web.ApiResponses.ok;

@WebServlet("/api/profile/*")
public class ProfileController extends HttpServlet {
    private ProfileService profileService;

    @Override
    public void init() {
        profileService = AppContainer.from(getServletContext()).profileService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("profile:view");
        ok(response, profileService.profile(Security.user().id()));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("profile:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, profileService.updateProfile(Security.user().id(),
                Values.text(body, "realName"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email")));
    }
}
