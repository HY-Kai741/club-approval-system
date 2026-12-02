package com.club.dao;

import com.club.common.Db;
import com.club.model.Models.ActivityType;

import java.util.List;

public class ActivityTypeDao {
    private static final Db.RowMapper<ActivityType> MAPPER = (rs, row) -> new ActivityType(
            rs.getLong("id"), rs.getString("type_name"), rs.getString("description"));

    public List<ActivityType> listEnabled() {
        return Db.query("SELECT id, type_name, description FROM activity_type "
                + "WHERE status = 1 ORDER BY id", MAPPER);
    }

    public boolean exists(long id) {
        return Db.count("SELECT COUNT(*) FROM activity_type WHERE id = ? AND status = 1", id) > 0;
    }
}
