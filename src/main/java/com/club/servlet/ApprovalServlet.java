package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.ApplicationServiceInterface;
import com.club.service.ApprovalServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static com.club.util.ApiResponses.error;
import static com.club.util.ApiResponses.ok;
import static com.club.util.PathParams.pathId;
import static com.club.util.PathParams.segments;

@WebServlet("/api/approvals/*")
public class ApprovalServlet extends HttpServlet {
    private ApprovalServiceInterface approvalService;
    private ApplicationServiceInterface applicationService;

    @Override
    public void init() {
        ServiceFactory container = ServiceFactory.getInstance();
        approvalService = container.getApprovalService();
        applicationService = container.getApplicationService();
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
