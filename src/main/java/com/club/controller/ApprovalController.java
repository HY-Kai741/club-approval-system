package com.club.controller;

import com.club.common.Values;
import com.club.service.ApprovalService;
import com.club.service.ApplicationService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/approvals/*")
public class ApprovalController extends BaseServlet {
    private final ApprovalService approvalService = new ApprovalService();
    private final ApplicationService applicationService = new ApplicationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        require("approval:list");
        if (!segments.isEmpty() && "pending".equals(segments.get(0))) {
            ok(response, approvalService.pending(request.getParameter("keyword")));
            return;
        }
        if (!segments.isEmpty()) {
            ok(response, applicationService.detail(pathId(request)));
            return;
        }
        response.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        require("approval:review");
        if (segments.size() == 2 && "review".equals(segments.get(1))) {
            Map<String, Object> body = body(request);
            approvalService.review(pathId(request),
                    Values.text(body, "decision"), Values.nullableText(body, "comment"));
            ok(response);
            return;
        }
        response.sendError(404);
    }
}
