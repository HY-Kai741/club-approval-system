package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.query.ActivityQuery;
import com.club.query.Pagination;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.ActivityServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

import static com.club.util.ApiResponses.ok;
import static com.club.util.PathParams.pathId;
import static com.club.util.QueryParams.page;
import static com.club.util.QueryParams.size;

@WebServlet("/api/activities/*")
public class ActivityServlet extends HttpServlet {
    private ActivityServiceInterface activityService;

    @Override
    public void init() {
        activityService = ServiceFactory.getInstance().getActivityService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("activity:list");
        ok(response, activityService.query(
                new ActivityQuery(request.getParameter("keyword")),
                new Pagination(page(request), size(request))));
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
