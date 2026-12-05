package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.query.Pagination;
import com.club.query.UserQuery;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.UserServiceInterface;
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
import static com.club.util.QueryParams.optionalInt;
import static com.club.util.QueryParams.page;
import static com.club.util.QueryParams.size;

@WebServlet("/api/users/*")
public class UserServlet extends HttpServlet {
    private UserServiceInterface userService;

    @Override
    public void init() {
        userService = ServiceFactory.getInstance().getUserService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            Security.require("system:user:list");
            ok(response, userService.query(
                    new UserQuery(request.getParameter("keyword"), optionalInt(request, "status")),
                    new Pagination(page(request), size(request))));
            return;
        }
        if ("options".equals(segments.get(0))) {
            Security.requireAny("system:user:list", "club:add", "club:edit", "club:member", "application:add");
            ok(response, userService.options(request.getParameter("role"), request.getParameter("keyword")));
            return;
        }
        if (segments.size() == 2 && "roles".equals(segments.get(1))) {
            Security.require("system:user:assign");
            ok(response, userService.roleIds(pathId(request)));
            return;
        }
        error(response, 404, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("system:user:add");
        Map<String, Object> body = Json.readObject(request);
        ok(response, userService.create(
                Values.text(body, "username"),
                Values.text(body, "password"),
                Values.text(body, "realName"),
                Values.nullableText(body, "studentNo"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email"),
                Values.integer(body.get("status"), 1),
                Values.longList(body.get("roleIds"))
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        long id = pathId(request);
        if (segments.size() == 2 && "status".equals(segments.get(1))) {
            Security.require("system:user:status");
            Map<String, Object> body = Json.readObject(request);
            userService.updateStatus(id, Values.integer(body.get("status"), 1), Security.user().id());
            ok(response);
            return;
        }
        if (segments.size() == 2 && "roles".equals(segments.get(1))) {
            Security.require("system:user:assign");
            userService.assignRoles(id, Values.longList(Json.readObject(request).get("roleIds")),
                    Security.user().id());
            ok(response);
            return;
        }
        Security.require("system:user:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, userService.update(id,
                Values.text(body, "realName"),
                Values.nullableText(body, "studentNo"),
                Values.nullableText(body, "phone"),
                Values.nullableText(body, "email"),
                Values.integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("system:user:delete");
        userService.delete(pathId(request), Security.user().id());
        ok(response);
    }
}
