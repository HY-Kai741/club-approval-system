package com.club.dao.jdbc;

import com.club.common.Db;
import com.club.dao.ActivityTypeDao;
import com.club.model.ActivityType;

import java.util.List;

public class JdbcActivityTypeDao implements ActivityTypeDao {
    private static final Db.RowMapper<ActivityType> MAPPER = (rs, row) -> new ActivityType(
            rs.getLong("id"), rs.getString("type_name"), rs.getString("description"));

    @Override
    public List<ActivityType> listEnabled() {
        return Db.query("SELECT id, type_name, description FROM activity_type "
                + "WHERE status = 1 ORDER BY id", MAPPER);
    }

    @Override
    public boolean exists(long id) {
        return Db.count("SELECT COUNT(*) FROM activity_type WHERE id = ? AND status = 1", id) > 0;
    }
}
