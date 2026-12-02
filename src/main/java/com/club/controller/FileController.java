package com.club.controller;

import com.club.common.ApiException;
import com.club.common.Db;
import com.club.model.Models.FileRecord;
import com.club.service.FileService;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@WebServlet("/api/files/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class FileController extends BaseServlet {
    private final FileService fileService = new FileService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 2 && "download".equals(segments.get(1))) {
            require("file:download");
            FileRecord file = fileService.find(pathId(request));
            Path path = fileService.safePath(file);
            String encoded = URLEncoder.encode(file.originalName(), StandardCharsets.UTF_8)
                    .replace("+", "%20");
            response.setContentType(file.fileType() == null
                    ? "application/octet-stream" : file.fileType());
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
            response.setContentLengthLong(file.fileSize());
            Files.copy(path, response.getOutputStream());
            return;
        }
        require("file:list");
        Long businessId = optionalLong(request, "businessId");
        ok(response, fileService.list(request.getParameter("keyword"),
                request.getParameter("businessType"), businessId, page(request), size(request)));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("file:upload");
        try {
            Part part = request.getPart("file");
            String businessType = request.getParameter("businessType");
            String businessIdText = request.getParameter("businessId");
            Long businessId = businessIdText == null || businessIdText.isBlank()
                    ? null : Long.parseLong(businessIdText);
            ok(response, fileService.upload(part, businessType, businessId));
        } catch (IllegalStateException exception) {
            throw ApiException.badRequest("文件大小超过限制");
        } catch (Exception exception) {
            if (exception instanceof ApiException apiException) {
                throw apiException;
            }
            throw new IOException("上传文件失败", exception);
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        require("file:delete");
        fileService.delete(pathId(request));
        ok(response);
    }
}
