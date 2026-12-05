package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.query.ApplicationQuery;
import com.club.query.Pagination;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.ApplicationServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static com.club.util.ApiResponses.ok;
import static com.club.util.PathParams.pathId;
import static com.club.util.PathParams.segments;
import static com.club.util.QueryParams.optionalLong;
import static com.club.util.QueryParams.page;
import static com.club.util.QueryParams.size;

@WebServlet("/api/applications/*")
public class ApplicationServlet extends HttpServlet {
    private ApplicationServiceInterface applicationService;

    @Override
    public void init() {
        applicationService = ServiceFactory.getInstance().getApplicationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            Security.require("application:list");
            ok(response, applicationService.query(
                    new ApplicationQuery(request.getParameter("keyword"),
                            request.getParameter("status"), optionalLong(request, "clubId")),
                    new Pagination(page(request), size(request))));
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
                Security.require("application:submit");
                applicationService.submit(id);
                ok(response);
                return;
            }
            if (segments.size() == 2 && "cancel".equals(segments.get(1))) {
                Security.require("application:cancel");
                applicationService.cancel(id);
                ok(response);
                return;
            }
        }
        Security.require("application:add");
        Map<String, Object> body = Json.readObject(request);
        ok(response, applicationService.create(
                Values.text(body, "title"),
                Values.longValue(body.get("clubId"), 0),
                Values.longValue(body.get("typeId"), 0),
                Values.text(body, "location"),
                Values.text(body, "startTime"),
                Values.text(body, "endTime"),
                Values.integer(body.get("expectedPeople"), 0),
                Values.decimalValue(body, "budget"),
                Values.text(body, "content"),
                Boolean.parseBoolean(String.valueOf(body.getOrDefault("submit", false)))
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("application:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, applicationService.update(pathId(request),
                Values.text(body, "title"),
                Values.longValue(body.get("clubId"), 0),
                Values.longValue(body.get("typeId"), 0),
                Values.text(body, "location"),
                Values.text(body, "startTime"),
                Values.text(body, "endTime"),
                Values.integer(body.get("expectedPeople"), 0),
                Values.decimalValue(body, "budget"),
                Values.text(body, "content")
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("application:delete");
        applicationService.delete(pathId(request));
        ok(response);
    }
}
