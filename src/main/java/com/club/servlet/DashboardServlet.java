package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Security;
import com.club.service.StatsServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.util.ApiResponses.ok;

@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {
    private StatsServiceInterface statsService;

    @Override
    public void init() {
        statsService = ServiceFactory.getInstance().getStatsService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("dashboard:view");
        ok(response, statsService.dashboard());
    }
}
