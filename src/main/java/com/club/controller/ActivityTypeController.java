package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Security;
import com.club.service.ActivityTypeService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.web.ApiResponses.ok;

@WebServlet("/api/activity-types")
public class ActivityTypeController extends HttpServlet {
    private ActivityTypeService activityTypeService;

    @Override
    public void init() {
        activityTypeService = AppContainer.from(getServletContext()).activityTypeService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.requireAny("application:add", "application:edit", "application:list");
        ok(response, activityTypeService.listEnabled());
    }
}
