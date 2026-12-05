package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Security;
import com.club.service.MenuServiceInterface;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

import static com.club.util.ApiResponses.ok;

@WebServlet("/api/menus/*")
public class MenuServlet extends HttpServlet {
    private MenuServiceInterface menuService;

    @Override
    public void init() {
        menuService = ServiceFactory.getInstance().getMenuService();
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
