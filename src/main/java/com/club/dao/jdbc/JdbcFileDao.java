package com.club.dao.jdbc;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.dao.FileDao;
import com.club.model.FileRecord;

import java.util.ArrayList;
import java.util.List;

public class JdbcFileDao implements FileDao {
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
    public List<FileRecord> list(String keyword, String businessType, Long businessId, int page, int size) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND f.original_name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        if (businessType != null && !businessType.isBlank()) {
            sql.append("AND f.business_type = ? ");
            params.add(businessType);
        }
        if (businessId != null && businessId > 0) {
            sql.append("AND f.business_id = ? ");
            params.add(businessId);
        }
        sql.append("ORDER BY f.id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);
        return Db.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(String keyword, String businessType, Long businessId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_file f WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND f.original_name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        if (businessType != null && !businessType.isBlank()) {
            sql.append("AND f.business_type = ? ");
            params.add(businessType);
        }
        if (businessId != null && businessId > 0) {
            sql.append("AND f.business_id = ? ");
            params.add(businessId);
        }
        return Db.count(sql.toString(), params.toArray());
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
