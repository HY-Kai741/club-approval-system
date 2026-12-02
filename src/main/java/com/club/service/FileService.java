package com.club.service;

import com.club.common.ApiException;
import com.club.common.Security;
import com.club.dao.FileDao;
import com.club.model.Models.FileRecord;
import com.club.model.Models.PageResult;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class FileService {
    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg", "zip");
    private static final Set<String> BUSINESS_TYPES = Set.of(
            "application", "activity", "notice", "profile", "other");
    private final FileDao fileDao = new FileDao();

    public PageResult<FileRecord> list(String keyword, String businessType, Long businessId,
                                       int page, int size) {
        return new PageResult<>(fileDao.list(keyword, businessType, businessId, page, size),
                fileDao.count(keyword, businessType, businessId), page, size);
    }

    public FileRecord upload(Part part, String businessType, Long businessId) {
        if (part == null || part.getSize() == 0) {
            throw ApiException.badRequest("请选择要上传的文件");
        }
        if (part.getSize() > MAX_SIZE) {
            throw ApiException.badRequest("文件大小不能超过 5MB");
        }
        String originalName = Path.of(part.getSubmittedFileName() == null
                ? "file" : part.getSubmittedFileName()).getFileName().toString();
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw ApiException.badRequest("仅支持 PDF、Office 文档、图片或 ZIP 文件");
        }
        String normalizedBusinessType = businessType == null || businessType.isBlank()
                ? "other" : businessType.trim().toLowerCase(Locale.ROOT);
        if (!BUSINESS_TYPES.contains(normalizedBusinessType)) {
            throw ApiException.badRequest("业务类型不正确");
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path directory = uploadDirectory();
        Path target = directory.resolve(storedName).normalize();
        if (!target.startsWith(directory)) {
            throw ApiException.badRequest("文件路径不合法");
        }
        try (InputStream input = part.getInputStream()) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new IllegalStateException("保存上传文件失败", exception);
        }
        long id = fileDao.insert(originalName, storedName, target.toString(), part.getSize(),
                part.getContentType(), normalizedBusinessType, businessId, Security.user().id());
        return fileDao.find(id);
    }

    public FileRecord find(long id) {
        FileRecord file = fileDao.find(id);
        if (file == null) {
            throw ApiException.notFound("文件不存在");
        }
        return file;
    }

    public void delete(long id) {
        FileRecord file = find(id);
        if (file.uploaderId() != Security.user().id() && !Security.has("file:delete")) {
            throw ApiException.forbidden("只能删除自己上传的文件");
        }
        fileDao.delete(id);
        try {
            Files.deleteIfExists(Path.of(file.filePath()));
        } catch (IOException ignored) {
            // 元数据已删除，物理文件清理失败不阻断业务。
        }
    }

    public Path safePath(FileRecord file) {
        Path root = uploadDirectory();
        Path path = Path.of(file.filePath()).toAbsolutePath().normalize();
        if (!path.startsWith(root)) {
            throw ApiException.forbidden("文件路径不合法");
        }
        if (!Files.exists(path)) {
            throw ApiException.notFound("文件已不存在");
        }
        return path;
    }

    public List<FileRecord> recent(int limit) {
        return fileDao.list(null, null, null, 1, limit).stream().toList();
    }

    private Path uploadDirectory() {
        String base = System.getProperty("catalina.base", System.getProperty("user.dir"));
        String configured = System.getenv().getOrDefault("APP_UPLOAD_DIR", "");
        Path directory = configured.isBlank()
                ? Path.of(base, "data", "club-approval", "uploads")
                : Path.of(configured);
        try {
            Files.createDirectories(directory);
            return directory.toAbsolutePath().normalize();
        } catch (IOException exception) {
            throw new IllegalStateException("无法创建上传目录", exception);
        }
    }

    private String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        return dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
