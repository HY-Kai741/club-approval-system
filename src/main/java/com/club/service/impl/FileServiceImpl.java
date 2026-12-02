package com.club.service.impl;

import com.club.common.ApiException;
import com.club.common.AppLog;
import com.club.common.Security;
import com.club.dao.FileDao;
import com.club.model.FileRecord;
import com.club.model.FileUpload;
import com.club.model.PageResult;
import com.club.service.FileService;
import com.club.service.FileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;

public class FileServiceImpl implements FileService {
    private static final Set<String> BUSINESS_TYPES = Set.of(
            "application", "activity", "notice", "profile", "other");
    private final FileDao fileDao;
    private final FileStorage storage;

    public FileServiceImpl(FileDao fileDao, FileStorage storage) {
        this.fileDao = fileDao;
        this.storage = storage;
    }

    @Override
    public PageResult<FileRecord> list(String keyword, String businessType, Long businessId,
                                       int page, int size) {
        return new PageResult<>(fileDao.list(keyword, businessType, businessId, page, size),
                fileDao.count(keyword, businessType, businessId), page, size);
    }

    @Override
    public FileRecord upload(FileUpload file, String businessType, Long businessId) {
        String normalizedBusinessType = normalizeBusinessType(businessType);
        FileStorage.StoredFile stored = storage.store(file);
        try {
            long id = fileDao.insert(stored.originalName(), stored.storedName(), stored.path(),
                    stored.size(), stored.contentType(), normalizedBusinessType, businessId,
                    Security.user().id());
            return fileDao.find(id);
        } catch (RuntimeException exception) {
            deleteStoredFile(stored.path());
            throw exception;
        }
    }

    @Override
    public FileRecord find(long id) {
        FileRecord file = fileDao.find(id);
        if (file == null) {
            throw ApiException.notFound("文件不存在");
        }
        return file;
    }

    @Override
    public void delete(long id) {
        FileRecord file = find(id);
        if (file.uploaderId() != Security.user().id() && !Security.has("file:delete")) {
            throw ApiException.forbidden("只能删除自己上传的文件");
        }
        fileDao.delete(id);
        deleteStoredFile(file.filePath());
    }

    @Override
    public Path safePath(FileRecord file) {
        return storage.safePath(file.filePath());
    }

    private String normalizeBusinessType(String businessType) {
        String normalized = businessType == null || businessType.isBlank()
                ? "other" : businessType.trim().toLowerCase(Locale.ROOT);
        if (!BUSINESS_TYPES.contains(normalized)) {
            throw ApiException.badRequest("业务类型不正确");
        }
        return normalized;
    }

    private void deleteStoredFile(String path) {
        try {
            storage.delete(path);
        } catch (IOException exception) {
            AppLog.get().log(Level.WARNING, "物理文件清理失败: " + path, exception);
        }
    }
}
