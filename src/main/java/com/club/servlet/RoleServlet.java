package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.RoleServiceInterface;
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

@WebServlet("/api/roles/*")
public class RoleServlet extends HttpServlet {
    private RoleServiceInterface roleService;

    @Override
    public void init() {
        roleService = ServiceFactory.getInstance().getRoleService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        Security.require("system:role:list");
        if (segments.isEmpty()) {
            ok(response, roleService.roles());
            return;
        }
        if (segments.size() == 2 && "menus".equals(segments.get(1))) {
            ok(response, roleService.roleMenuIds(pathId(request)));
            return;
        }
        error(response, 404, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("system:role:add");
        Map<String, Object> body = Json.readObject(request);
        ok(response, roleService.createRole(
                Values.text(body, "roleCode"),
                Values.text(body, "roleName"),
                Values.nullableText(body, "remark"),
                Values.integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        long id = pathId(request);
        if (segments.size() == 2 && "menus".equals(segments.get(1))) {
            Security.require("system:role:assign");
            roleService.assignMenus(id, Values.longList(Json.readObject(request).get("menuIds")));
            ok(response);
            return;
        }
        Security.require("system:role:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, roleService.updateRole(id,
                Values.text(body, "roleName"),
                Values.nullableText(body, "remark"),
                Values.integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("system:role:delete");
        roleService.deleteRole(pathId(request));
        ok(response);
    }
}
