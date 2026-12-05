package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.query.ClubQuery;
import com.club.query.Pagination;
import com.club.util.Json;
import com.club.util.Security;
import com.club.util.Values;
import com.club.service.ClubServiceInterface;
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
import static com.club.util.PathParams.pathLong;
import static com.club.util.PathParams.segments;
import static com.club.util.QueryParams.optionalInt;
import static com.club.util.QueryParams.page;
import static com.club.util.QueryParams.size;

@WebServlet("/api/clubs/*")
public class ClubServlet extends HttpServlet {
    private ClubServiceInterface clubService;

    @Override
    public void init() {
        clubService = ServiceFactory.getInstance().getClubService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            Security.require("club:list");
            ok(response, clubService.query(
                    new ClubQuery(request.getParameter("keyword"), optionalInt(request, "status")),
                    new Pagination(page(request), size(request))));
            return;
        }
        if ("options".equals(segments.get(0))) {
            Security.requireAny("club:list", "application:add", "application:edit");
            ok(response, clubService.options());
            return;
        }
        if (segments.size() == 2 && "members".equals(segments.get(1))) {
            Security.require("club:member");
            ok(response, clubService.members(pathId(request)));
            return;
        }
        error(response, 404, "接口不存在");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 2 && "members".equals(segments.get(1))) {
            Security.require("club:member");
            long clubId = pathId(request);
            Map<String, Object> body = Json.readObject(request);
            clubService.addMember(clubId, Values.longValue(body.get("userId"), 0));
            ok(response);
            return;
        }
        Security.require("club:add");
        Map<String, Object> body = Json.readObject(request);
        ok(response, clubService.create(
                Values.text(body, "clubCode"),
                Values.text(body, "name"),
                Values.text(body, "category"),
                Values.nullableText(body, "description"),
                Values.longValue(body.get("leaderId"), 0),
                Values.longValue(body.get("advisorId"), 0),
                Values.integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("club:edit");
        Map<String, Object> body = Json.readObject(request);
        ok(response, clubService.update(pathId(request),
                Values.text(body, "clubCode"),
                Values.text(body, "name"),
                Values.text(body, "category"),
                Values.nullableText(body, "description"),
                Values.longValue(body.get("leaderId"), 0),
                Values.longValue(body.get("advisorId"), 0),
                Values.integer(body.get("status"), 1)
        ));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 3 && "members".equals(segments.get(1))) {
            Security.require("club:member");
            clubService.removeMember(pathLong(request, 0), pathLong(request, 2));
            ok(response);
            return;
        }
        Security.require("club:delete");
        clubService.delete(pathId(request));
        ok(response);
    }
}
