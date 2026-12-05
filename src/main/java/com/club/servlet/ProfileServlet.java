package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.ProfileServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.util.ApiResponses.ok;

@WebServlet("/api/profile/*")
public class ProfileServlet extends HttpServlet {
    private ProfileServiceInterface profileService;

    @Override
    public void init() {
        profileService = ServiceFactory.getInstance().getProfileService();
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
