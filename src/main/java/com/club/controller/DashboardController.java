package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Security;
import com.club.service.StatsService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.web.ApiResponses.ok;

@WebServlet("/api/dashboard")
public class DashboardController extends HttpServlet {
    private StatsService statsService;

    @Override
    public void init() {
        statsService = AppContainer.from(getServletContext()).statsService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("dashboard:view");
        ok(response, statsService.dashboard());
    }
}
