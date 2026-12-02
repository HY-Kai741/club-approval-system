package com.club.controller;

import com.club.dao.ActivityTypeDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/activity-types")
public class ActivityTypeController extends BaseServlet {
    private final ActivityTypeDao activityTypeDao = new ActivityTypeDao();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        requireAny("application:add", "application:edit", "application:list");
        ok(response, activityTypeDao.listEnabled());
    }
}
