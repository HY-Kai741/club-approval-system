package com.club.dao.jdbc;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.dao.ActivityRecordDao;
import com.club.model.ActivityRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcActivityRecordDao implements ActivityRecordDao {
    private static final String SELECT = "SELECT ar.id, ar.application_id, a.application_no, c.name AS club_name, "
            + "ar.activity_name, ar.actual_start_time, ar.actual_end_time, ar.summary, "
            + "ar.created_by, u.real_name AS created_by_name, ar.created_at "
            + "FROM activity_record ar JOIN activity_application a ON a.id = ar.application_id "
            + "JOIN club c ON c.id = a.club_id JOIN sys_user u ON u.id = ar.created_by ";

    private static final Db.RowMapper<ActivityRecord> MAPPER = (rs, row) -> new ActivityRecord(
            rs.getLong("id"),
            rs.getLong("application_id"),
            rs.getString("application_no"),
            rs.getString("club_name"),
            rs.getString("activity_name"),
            Dates.display(rs.getTimestamp("actual_start_time")),
            Dates.display(rs.getTimestamp("actual_end_time")),
            rs.getString("summary"),
            rs.getLong("created_by"),
            rs.getString("created_by_name"),
            Dates.second(rs.getTimestamp("created_at"))
    );

    @Override
    public void create(Connection connection, long applicationId, String activityName,
                       long createdBy) throws SQLException {
        Db.insert(connection, "INSERT INTO activity_record "
                        + "(application_id, activity_name, created_by) VALUES (?, ?, ?)",
                applicationId, activityName, createdBy);
    }

    @Override
    public List<ActivityRecord> list(String keyword, int page, int size) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (ar.activity_name LIKE ? OR c.name LIKE ? OR a.application_no LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY ar.id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);
        return Db.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(String keyword) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM activity_record ar "
                + "JOIN activity_application a ON a.id = ar.application_id "
                + "JOIN club c ON c.id = a.club_id WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (ar.activity_name LIKE ? OR c.name LIKE ? OR a.application_no LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        return Db.count(sql.toString(), params.toArray());
    }

    @Override
    public ActivityRecord find(long id) {
        return Db.queryOne(SELECT + "WHERE ar.id = ?", MAPPER, id);
    }

    @Override
    public int update(long id, String actualStartTime, String actualEndTime, String summary) {
        return Db.update("UPDATE activity_record SET actual_start_time = ?, actual_end_time = ?, summary = ? "
                        + "WHERE id = ?",
                Dates.parse(actualStartTime), Dates.parse(actualEndTime), summary, id);
    }
}
