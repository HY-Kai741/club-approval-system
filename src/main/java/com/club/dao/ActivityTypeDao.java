package com.club.dao;

import com.club.util.Db;
import com.club.domain.ActivityType;

import java.util.List;

public class ActivityTypeDao implements ActivityTypeDaoInterface {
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
