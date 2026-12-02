package com.club.dao;

import com.club.model.FileRecord;

import java.util.List;

/**
 * 文件元数据的数据访问契约。
 */
public interface FileDao {
    List<FileRecord> list(String keyword, String businessType, Long businessId, int page, int size);

    long count(String keyword, String businessType, Long businessId);

    FileRecord find(long id);

    long insert(String originalName, String storedName, String filePath, long size,
                String type, String businessType, Long businessId, long uploaderId);

    int delete(long id);
}
