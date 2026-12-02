package com.club.service;

import com.club.model.FileUpload;
import com.club.model.FileRecord;
import com.club.model.PageResult;

import java.nio.file.Path;

/**
 * 文件元数据、上传、下载路径和删除的业务契约。
 */
public interface FileService {
    PageResult<FileRecord> list(String keyword, String businessType, Long businessId,
                                int page, int size);

    FileRecord upload(FileUpload file, String businessType, Long businessId);

    FileRecord find(long id);

    void delete(long id);

    Path safePath(FileRecord file);
}
