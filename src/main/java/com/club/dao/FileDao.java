package com.club.dao;

import com.club.util.Dates;
import com.club.util.Db;
import com.club.domain.FileRecord;
import com.club.query.FileQuery;
import com.club.query.Pagination;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class FileDao implements FileDaoInterface {
    private static final String SELECT = "SELECT f.id, f.original_name, f.stored_name, f.file_path, "
            + "f.file_size, f.file_type, f.business_type, f.business_id, f.uploader_id, "
            + "u.real_name AS uploader_name, f.created_at FROM sys_file f "
            + "JOIN sys_user u ON u.id = f.uploader_id ";

    private static final Db.RowMapper<FileRecord> MAPPER = (rs, row) -> new FileRecord(
            rs.getLong("id"),
            rs.getString("original_name"),
            rs.getString("stored_name"),
            rs.getString("file_path"),
            rs.getLong("file_size"),
            rs.getString("file_type"),
            rs.getString("business_type"),
            (Long) rs.getObject("business_id"),
            rs.getLong("uploader_id"),
            rs.getString("uploader_name"),
            Dates.second(rs.getTimestamp("created_at"))
    );

    @Override
    public List<FileRecord> findPage(Connection connection, FileQuery query, Pagination page)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (query.keyword() != null) {
            sql.append("AND f.original_name LIKE ? ");
            params.add("%" + query.keyword() + "%");
        }
        if (query.businessType() != null) {
            sql.append("AND f.business_type = ? ");
            params.add(query.businessType());
        }
        if (query.businessId() != null) {
            sql.append("AND f.business_id = ? ");
            params.add(query.businessId());
        }
        sql.append("ORDER BY f.id DESC LIMIT ? OFFSET ?");
        params.add(page.pageSize());
        params.add(page.getOffset());
        return Db.query(connection, sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(Connection connection, FileQuery query) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_file f WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (query.keyword() != null) {
            sql.append("AND f.original_name LIKE ? ");
            params.add("%" + query.keyword() + "%");
        }
        if (query.businessType() != null) {
            sql.append("AND f.business_type = ? ");
            params.add(query.businessType());
        }
        if (query.businessId() != null) {
            sql.append("AND f.business_id = ? ");
            params.add(query.businessId());
        }
        Long total = Db.queryOne(connection, sql.toString(),
                (rs, row) -> rs.getLong(1), params.toArray());
        return total == null ? 0L : total;
    }

    @Override
    public FileRecord find(long id) {
        return Db.queryOne(SELECT + "WHERE f.id = ?", MAPPER, id);
    }

    @Override
    public long insert(String originalName, String storedName, String filePath, long size,
                       String type, String businessType, Long businessId, long uploaderId) {
        return Db.insert("INSERT INTO sys_file "
                        + "(original_name, stored_name, file_path, file_size, file_type, "
                        + "business_type, business_id, uploader_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                originalName, storedName, filePath, size, type, businessType, businessId, uploaderId);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM sys_file WHERE id = ?", id);
    }
}
