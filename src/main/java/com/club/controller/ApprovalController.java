package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Json;
import com.club.common.Security;
import com.club.common.Values;
import com.club.service.ApplicationService;
import com.club.service.ApprovalService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static com.club.web.ApiResponses.error;
import static com.club.web.ApiResponses.ok;
import static com.club.web.PathParams.pathId;
import static com.club.web.PathParams.segments;

@WebServlet("/api/approvals/*")
public class ApprovalController extends HttpServlet {
    private ApprovalService approvalService;
    private ApplicationService applicationService;

    @Override
    public void init() {
        AppContainer container = AppContainer.from(getServletContext());
        approvalService = container.approvalService();
        applicationService = container.applicationService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        Security.require("approval:list");
        if (!segments.isEmpty() && "pending".equals(segments.get(0))) {
            ok(response, approvalService.pending(request.getParameter("keyword")));
            return;
        }
        if (!segments.isEmpty()) {
            ok(response, applicationService.detail(pathId(request)));
            return;
        }
        error(response, 404, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        Security.require("approval:review");
        if (segments.size() == 2 && "review".equals(segments.get(1))) {
            Map<String, Object> body = Json.readObject(request);
            approvalService.review(pathId(request),
                    Values.text(body, "decision"), Values.nullableText(body, "comment"));
            ok(response);
            return;
        }
        error(response, 404, "接口不存在");
    }
}
