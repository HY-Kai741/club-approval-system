package com.club.service;

import com.club.domain.FileUpload;
import com.club.domain.FileRecord;
import com.club.query.FileQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

import java.nio.file.Path;

/**
 * 文件元数据、上传、下载路径和删除的业务契约。
 */
public interface FileServiceInterface {
    PageResult<FileRecord> query(FileQuery query, Pagination page);

    FileRecord upload(FileUpload file, String businessType, Long businessId);

    FileRecord find(long id);

    void delete(long id);

    Path safePath(FileRecord file);
}
