package com.club.service;

import com.club.common.ApiException;
import com.club.model.FileUpload;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class FileStorage {
    private static final long MAX_SIZE = 5L * 1024 * 1024;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg", "zip");

    public record StoredFile(
            String originalName, String storedName, String path, long size, String contentType
    ) {
    }

    public StoredFile store(FileUpload file) {
        if (file == null || file.content().length == 0) {
            throw ApiException.badRequest("请选择要上传的文件");
        }
        long size = file.content().length;
        if (size > MAX_SIZE) {
            throw ApiException.badRequest("文件大小不能超过 5MB");
        }
        String originalName = Path.of(file.originalName() == null
                ? "file" : file.originalName()).getFileName().toString();
        String extension = extensionOf(originalName);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw ApiException.badRequest("仅支持 PDF、Office 文档、图片或 ZIP 文件");
        }
        String storedName = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        Path directory = uploadDirectory();
        Path target = directory.resolve(storedName).normalize();
        if (!target.startsWith(directory)) {
            throw ApiException.badRequest("文件路径不合法");
        }
        try (InputStream input = new ByteArrayInputStream(file.content())) {
            Files.copy(input, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            throw new IllegalStateException("保存上传文件失败", exception);
        }
        return new StoredFile(originalName, storedName, target.toString(), size,
                file.contentType());
    }

    public Path safePath(String filePath) {
        Path root = uploadDirectory();
        Path path = Path.of(filePath).toAbsolutePath().normalize();
        if (!path.startsWith(root)) {
            throw ApiException.forbidden("文件路径不合法");
        }
        if (!Files.exists(path)) {
            throw ApiException.notFound("文件已不存在");
        }
        return path;
    }

    public void delete(String filePath) throws IOException {
        Files.deleteIfExists(Path.of(filePath));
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
