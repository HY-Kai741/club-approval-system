package com.club.controller;

import com.club.service.StatsService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/api/stats/*")
public class StatsController extends BaseServlet {
    private final StatsService statsService = new StatsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("stats:view");
        String path = request.getPathInfo();
        if ("/overview".equals(path)) {
            ok(response, statsService.overview());
            return;
        }
        if ("/by-club".equals(path)) {
            ok(response, statsService.byClub());
            return;
        }
        if ("/monthly".equals(path)) {
            int year = intParam(request, "year", LocalDate.now().getYear());
            ok(response, statsService.monthly(year));
            return;
        }
        if ("/approval-rate".equals(path)) {
            ok(response, statsService.approvalRate(request.getParameter("from"),
                    request.getParameter("to"), optionalLong(request, "clubId")));
            return;
        }
        response.sendError(404);
    }
}
