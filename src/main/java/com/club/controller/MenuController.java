package com.club.controller;

import com.club.service.RoleMenuService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/menus/*")
public class MenuController extends BaseServlet {
    private final RoleMenuService roleMenuService = new RoleMenuService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("system:menu:list");
        if ("/flat".equals(request.getPathInfo())) {
            ok(response, roleMenuService.flatMenus());
            return;
        }
        ok(response, roleMenuService.menuTree());
    }
}
