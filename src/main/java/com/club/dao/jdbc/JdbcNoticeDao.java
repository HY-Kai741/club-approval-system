package com.club.dao.jdbc;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.dao.NoticeDao;
import com.club.model.Notice;

import java.util.ArrayList;
import java.util.List;

public class JdbcNoticeDao implements NoticeDao {
    private static final String SELECT = "SELECT n.id, n.title, n.content, n.publisher_id, "
            + "u.real_name AS publisher_name, n.status, n.publish_time, n.created_at, n.updated_at "
            + "FROM notice n JOIN sys_user u ON u.id = n.publisher_id ";

    private static final Db.RowMapper<Notice> MAPPER = (rs, row) -> new Notice(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getString("content"),
            rs.getLong("publisher_id"),
            rs.getString("publisher_name"),
            rs.getInt("status"),
            Dates.display(rs.getTimestamp("publish_time")),
            Dates.second(rs.getTimestamp("created_at")),
            Dates.second(rs.getTimestamp("updated_at"))
    );

    @Override
    public List<Notice> list(String keyword, Integer status, boolean publishedOnly, int page, int size) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (publishedOnly) {
            sql.append("AND n.status = 1 ");
        } else if (status != null) {
            sql.append("AND n.status = ? ");
            params.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (n.title LIKE ? OR n.content LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY CASE WHEN n.status = 1 THEN 0 ELSE 1 END, "
                + "COALESCE(n.publish_time, n.created_at) DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);
        return Db.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(String keyword, Integer status, boolean publishedOnly) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM notice n WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (publishedOnly) {
            sql.append("AND n.status = 1 ");
        } else if (status != null) {
            sql.append("AND n.status = ? ");
            params.add(status);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (n.title LIKE ? OR n.content LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
        }
        return Db.count(sql.toString(), params.toArray());
    }

    @Override
    public Notice find(long id) {
        return Db.queryOne(SELECT + "WHERE n.id = ?", MAPPER, id);
    }

    @Override
    public long insert(String title, String content, long publisherId, int status) {
        if (status == 1) {
            return Db.insert("INSERT INTO notice (title, content, publisher_id, status, publish_time) "
                    + "VALUES (?, ?, ?, 1, CURRENT_TIMESTAMP)", title, content, publisherId);
        }
        return Db.insert("INSERT INTO notice (title, content, publisher_id, status) VALUES (?, ?, ?, 0)",
                title, content, publisherId);
    }

    @Override
    public int update(long id, String title, String content) {
        return Db.update("UPDATE notice SET title = ?, content = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE id = ?", title, content, id);
    }

    @Override
    public int publish(long id) {
        return Db.update("UPDATE notice SET status = 1, publish_time = CURRENT_TIMESTAMP, "
                + "updated_at = CURRENT_TIMESTAMP WHERE id = ?", id);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM notice WHERE id = ?", id);
    }
}
