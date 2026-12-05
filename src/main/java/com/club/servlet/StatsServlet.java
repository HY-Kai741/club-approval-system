package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Security;
import com.club.service.StatsServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;

import static com.club.util.ApiResponses.error;
import static com.club.util.ApiResponses.ok;
import static com.club.util.QueryParams.intValue;
import static com.club.util.QueryParams.optionalLong;

@WebServlet("/api/stats/*")
public class StatsServlet extends HttpServlet {
    private StatsServiceInterface statsService;

    @Override
    public void init() {
        statsService = ServiceFactory.getInstance().getStatsService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("stats:view");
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
            int year = intValue(request, "year", LocalDate.now().getYear());
            ok(response, statsService.monthly(year));
            return;
        }
        if ("/approval-rate".equals(path)) {
            ok(response, statsService.approvalRate(request.getParameter("from"),
                    request.getParameter("to"), optionalLong(request, "clubId")));
            return;
        }
        error(response, 404, "接口不存在");
    }
}
