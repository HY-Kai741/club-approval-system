package com.club.controller;

import com.club.common.Values;
import com.club.service.NoticeService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/notices/*")
public class NoticeController extends BaseServlet {
    private final NoticeService noticeService = new NoticeService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("notice:list");
        List<String> segments = segments(request);
        if (segments.isEmpty()) {
            ok(response, noticeService.list(request.getParameter("keyword"),
                    optionalInt(request, "status"), page(request), size(request)));
            return;
        }
        ok(response, noticeService.find(pathId(request)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("notice:add");
        Map<String, Object> body = body(request);
        ok(response, noticeService.create(Values.text(body, "title"), Values.text(body, "content"),
                Boolean.parseBoolean(String.valueOf(body.getOrDefault("publish", false)))));
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        long id = pathId(request);
        if (segments.size() == 2 && "publish".equals(segments.get(1))) {
            require("notice:publish");
            noticeService.publish(id);
            ok(response);
            return;
        }
        require("notice:edit");
        Map<String, Object> body = body(request);
        ok(response, noticeService.update(id, Values.text(body, "title"), Values.text(body, "content")));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("notice:delete");
        noticeService.delete(pathId(request));
        ok(response);
    }
}
