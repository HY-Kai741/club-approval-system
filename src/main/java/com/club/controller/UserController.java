package com.club.controller;

import com.club.common.Security;
import com.club.common.Values;
import com.club.service.UserService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/users/*")
public class UserController extends BaseServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            require("system:user:list");
            ok(response, userService.list(request.getParameter("keyword"),
                    optionalInt(request, "status"), page(request), size(request)));
            return;
        }
        if ("options".equals(segments.get(0))) {
            requireAny("system:user:list", "club:add", "club:edit", "club:member", "application:add");
            ok(response, userService.options(request.getParameter("role"), request.getParameter("keyword")));
            return;
        }
        if (segments.size() == 2 && "roles".equals(segments.get(1))) {
            require("system:user:assign");
            ok(response, userService.roleIds(pathId(request)));
            return;
        }
        response.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("system:user:add");
        Map<String, Object> body = body(request);
        ok(response, userService.create(
                Values.text(body, "username"),
                Values.text(body, "password"),
                Values.text(body, "realName"),
                Values.nullableText(body, "studentNo"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email"),
                integer(body.get("status"), 1),
                longList(body.get("roleIds"))
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        long id = pathId(request);
        if (segments.size() == 2 && "status".equals(segments.get(1))) {
            require("system:user:status");
            Map<String, Object> body = body(request);
            userService.updateStatus(id, integer(body.get("status"), 1), Security.user().id());
            ok(response);
            return;
        }
        if (segments.size() == 2 && "roles".equals(segments.get(1))) {
            require("system:user:assign");
            userService.assignRoles(id, longList(body(request).get("roleIds")), Security.user().id());
            ok(response);
            return;
        }
        require("system:user:edit");
        Map<String, Object> body = body(request);
        ok(response, userService.update(id,
                Values.text(body, "realName"),
                Values.nullableText(body, "studentNo"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email"),
                integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("system:user:delete");
        userService.delete(pathId(request), Security.user().id());
        ok(response);
    }
}
