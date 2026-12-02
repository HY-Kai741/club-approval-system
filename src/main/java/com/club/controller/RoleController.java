package com.club.controller;

import com.club.common.Values;
import com.club.service.RoleMenuService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/roles/*")
public class RoleController extends BaseServlet {
    private final RoleMenuService roleMenuService = new RoleMenuService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        require("system:role:list");
        if (segments.isEmpty()) {
            ok(response, roleMenuService.roles());
            return;
        }
        if (segments.size() == 2 && "menus".equals(segments.get(1))) {
            ok(response, roleMenuService.roleMenuIds(pathId(request)));
            return;
        }
        response.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("system:role:add");
        Map<String, Object> body = body(request);
        ok(response, roleMenuService.createRole(
                Values.text(body, "roleCode"),
                Values.text(body, "roleName"),
                Values.nullableText(body, "remark"),
                integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        long id = pathId(request);
        if (segments.size() == 2 && "menus".equals(segments.get(1))) {
            require("system:role:assign");
            roleMenuService.assignMenus(id, longList(body(request).get("menuIds")));
            ok(response);
            return;
        }
        require("system:role:edit");
        Map<String, Object> body = body(request);
        ok(response, roleMenuService.updateRole(id,
                Values.text(body, "roleName"),
                Values.nullableText(body, "remark"),
                integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("system:role:delete");
        roleMenuService.deleteRole(pathId(request));
        ok(response);
    }
}
