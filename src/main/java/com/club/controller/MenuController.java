package com.club.controller;

import com.club.app.AppContainer;
import com.club.common.Security;
import com.club.service.MenuService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.web.ApiResponses.ok;

@WebServlet("/api/menus/*")
public class MenuController extends HttpServlet {
    private MenuService menuService;

    @Override
    public void init() {
        menuService = AppContainer.from(getServletContext()).menuService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("system:menu:list");
        if ("/flat".equals(request.getPathInfo())) {
            ok(response, menuService.flatMenus());
            return;
        }
        ok(response, menuService.menuTree());
    }
}
