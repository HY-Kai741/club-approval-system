package com.club.controller;

import com.club.common.Values;
import com.club.service.ActivityService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/api/activities/*")
public class ActivityController extends BaseServlet {
    private final ActivityService activityService = new ActivityService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("activity:list");
        ok(response, activityService.list(request.getParameter("keyword"), page(request), size(request)));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("activity:edit");
        Map<String, Object> body = body(request);
        ok(response, activityService.update(pathId(request),
                Values.nullableText(body, "actualStartTime"),
                Values.nullableText(body, "actualEndTime"),
                Values.nullableText(body, "summary")
        ));
    }
}
