package com.club.controller;

import com.club.service.StatsService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/dashboard")
public class DashboardController extends BaseServlet {
    private final StatsService statsService = new StatsService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("dashboard:view");
        ok(response, statsService.dashboard());
    }
}
