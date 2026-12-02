package com.club.controller;

import com.club.common.Values;
import com.club.service.ApplicationService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/applications/*")
public class ApplicationController extends BaseServlet {
    private final ApplicationService applicationService = new ApplicationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            require("application:list");
            ok(response, applicationService.list(request.getParameter("keyword"),
                    request.getParameter("status"), optionalLong(request, "clubId"),
                    page(request), size(request)));
            return;
        }
        ok(response, applicationService.detail(pathId(request)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (!segments.isEmpty()) {
            long id = pathId(request);
            if (segments.size() == 2 && "submit".equals(segments.get(1))) {
                require("application:submit");
                applicationService.submit(id);
                ok(response);
                return;
            }
            if (segments.size() == 2 && "cancel".equals(segments.get(1))) {
                require("application:cancel");
                applicationService.cancel(id);
                ok(response);
                return;
            }
        }
        require("application:add");
        Map<String, Object> body = body(request);
        ok(response, applicationService.create(
                Values.text(body, "title"),
                longValue(body.get("clubId"), 0),
                longValue(body.get("typeId"), 0),
                Values.text(body, "location"),
                Values.text(body, "startTime"),
                Values.text(body, "endTime"),
                integer(body.get("expectedPeople"), 0),
                Values.decimalValue(body, "budget"),
                Values.text(body, "content"),
                Boolean.parseBoolean(String.valueOf(body.getOrDefault("submit", false)))
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("application:edit");
        Map<String, Object> body = body(request);
        ok(response, applicationService.update(pathId(request),
                Values.text(body, "title"),
                longValue(body.get("clubId"), 0),
                longValue(body.get("typeId"), 0),
                Values.text(body, "location"),
                Values.text(body, "startTime"),
                Values.text(body, "endTime"),
                integer(body.get("expectedPeople"), 0),
                Values.decimalValue(body, "budget"),
                Values.text(body, "content")
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("application:delete");
        applicationService.delete(pathId(request));
        ok(response);
    }
}
