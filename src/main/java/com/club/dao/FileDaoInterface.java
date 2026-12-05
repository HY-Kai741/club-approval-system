package com.club.dao;

import com.club.domain.FileRecord;
import com.club.query.FileQuery;
import com.club.query.Pagination;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 文件元数据的数据访问契约。
 */
public interface FileDaoInterface {
    List<FileRecord> findPage(Connection connection, FileQuery query, Pagination page)
            throws SQLException;

    long count(Connection connection, FileQuery query) throws SQLException;

    FileRecord find(long id);

    long insert(String originalName, String storedName, String filePath, long size,
                String type, String businessType, Long businessId, long uploaderId);

    int delete(long id);
}
