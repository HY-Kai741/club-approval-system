package com.club.servlet;

import com.club.factory.ServiceFactory;
import com.club.query.FileQuery;
import com.club.query.Pagination;
import com.club.util.ApiException;
import com.club.util.Security;
import com.club.util.Values;
import com.club.domain.FileRecord;
import com.club.domain.FileUpload;
import com.club.service.FileServiceInterface;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.club.util.ApiResponses.ok;
import static com.club.util.PathParams.pathId;
import static com.club.util.PathParams.segments;
import static com.club.util.QueryParams.optionalLong;
import static com.club.util.QueryParams.page;
import static com.club.util.QueryParams.size;

@WebServlet("/api/files/*")
@MultipartConfig(maxFileSize = 5 * 1024 * 1024, maxRequestSize = 6 * 1024 * 1024)
public class FileServlet extends HttpServlet {
    private FileServiceInterface fileService;

    @Override
    public void init() {
        fileService = ServiceFactory.getInstance().getFileService();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<String> segments = segments(request);
        if (segments.size() == 2 && "download".equals(segments.get(1))) {
            Security.require("file:download");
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
        Security.require("file:list");
        Long businessId = optionalLong(request, "businessId");
        ok(response, fileService.query(
                new FileQuery(request.getParameter("keyword"),
                        request.getParameter("businessType"), businessId),
                new Pagination(page(request), size(request))));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Security.require("file:upload");
        try {
            Part part = request.getPart("file");
            if (part == null) {
                throw ApiException.badRequest("请选择要上传的文件");
            }
            String businessType = request.getParameter("businessType");
            Long businessId = Values.optionalLong(request.getParameter("businessId"));
            byte[] content;
            try (InputStream input = part.getInputStream()) {
                content = input.readAllBytes();
            }
            ok(response, fileService.upload(new FileUpload(part.getSubmittedFileName(),
                    part.getContentType(), content), businessType, businessId));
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
        Security.require("file:delete");
        fileService.delete(pathId(request));
        ok(response);
    }
}
