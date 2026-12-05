package com.club.service;

import com.club.util.ApiException;
import com.club.util.AppLog;
import com.club.util.Security;
import com.club.dao.FileDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.domain.FileRecord;
import com.club.domain.FileUpload;
import com.club.factory.DaoFactory;
import com.club.query.FileQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;
import com.club.service.FileStorage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Level;

public class FileService implements FileServiceInterface {
    private static final Set<String> BUSINESS_TYPES = Set.of(
            "application", "activity", "notice", "profile", "other");
    private final FileDaoInterface fileDao;
    private final FileStorage storage;
    private final TransactionManagerInterface transactions;

    public FileService() {
        this(DaoFactory.getInstance().getFileDao(), new FileStorage(),
                DaoFactory.getInstance().getTransactionManager());
    }

    FileService(FileDaoInterface fileDao, FileStorage storage, TransactionManagerInterface transactions) {
        this.fileDao = fileDao;
        this.storage = storage;
        this.transactions = transactions;
    }

    @Override
    public PageResult<FileRecord> query(FileQuery query, Pagination page) {
        return transactions.execute(connection -> PageResult.of(
                fileDao.findPage(connection, query, page),
                fileDao.count(connection, query), page));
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
