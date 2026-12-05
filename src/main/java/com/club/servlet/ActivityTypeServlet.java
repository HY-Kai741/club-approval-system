package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Security;
import com.club.service.ActivityTypeServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.util.ApiResponses.ok;

@WebServlet("/api/activity-types")
public class ActivityTypeServlet extends HttpServlet {
    private ActivityTypeServiceInterface activityTypeService;

    @Override
    public void init() {
        activityTypeService = ServiceFactory.getInstance().getActivityTypeService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.requireAny("application:add", "application:edit", "application:list");
        ok(response, activityTypeService.listEnabled());
    }
}
