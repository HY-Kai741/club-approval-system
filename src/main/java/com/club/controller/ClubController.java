package com.club.controller;

import com.club.common.Values;
import com.club.service.ClubService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/clubs/*")
public class ClubController extends BaseServlet {
    private final ClubService clubService = new ClubService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            require("club:list");
            ok(response, clubService.list(request.getParameter("keyword"),
                    optionalInt(request, "status"), page(request), size(request)));
            return;
        }
        if ("options".equals(segments.get(0))) {
            requireAny("club:list", "application:add", "application:edit");
            ok(response, clubService.options());
            return;
        }
        if (segments.size() == 2 && "members".equals(segments.get(1))) {
            require("club:member");
            ok(response, clubService.members(pathId(request)));
            return;
        }
        response.sendError(404);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 2 && "members".equals(segments.get(1))) {
            require("club:member");
            long clubId = pathId(request);
            Map<String, Object> body = body(request);
            clubService.addMember(clubId, longValue(body.get("userId"), 0));
            ok(response);
            return;
        }
        require("club:add");
        Map<String, Object> body = body(request);
        ok(response, clubService.create(
                Values.text(body, "clubCode"),
                Values.text(body, "name"),
                Values.text(body, "category"),
                Values.nullableText(body, "description"),
                longValue(body.get("leaderId"), 0),
                longValue(body.get("advisorId"), 0),
                integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("club:edit");
        Map<String, Object> body = body(request);
        ok(response, clubService.update(pathId(request),
                Values.text(body, "clubCode"),
                Values.text(body, "name"),
                Values.text(body, "category"),
                Values.nullableText(body, "description"),
                longValue(body.get("leaderId"), 0),
                longValue(body.get("advisorId"), 0),
                integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 3 && "members".equals(segments.get(1))) {
            require("club:member");
            clubService.removeMember(pathLong(request, 0), pathLong(request, 2));
            ok(response);
            return;
        }
        require("club:delete");
        clubService.delete(pathId(request));
        ok(response);
    }
}
