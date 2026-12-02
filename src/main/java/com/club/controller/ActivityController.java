package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Json;
import com.club.common.Security;
import com.club.common.Values;
import com.club.service.ActivityService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.web.ApiResponses.ok;
import static com.club.web.PathParams.pathId;
import static com.club.web.QueryParams.page;
import static com.club.web.QueryParams.size;

@WebServlet("/api/activities/*")
public class ActivityController extends HttpServlet {
    private ActivityService activityService;

    @Override
    public void init() {
        activityService = AppContainer.from(getServletContext()).activityService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("activity:list");
        ok(response, activityService.list(request.getParameter("keyword"), page(request), size(request)));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("activity:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, activityService.update(pathId(request),
                Values.nullableText(body, "actualStartTime"),
                Values.nullableText(body, "actualEndTime"),
                Values.nullableText(body, "summary")
        ));
    }
}
