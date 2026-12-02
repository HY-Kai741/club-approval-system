package com.club.dao;

import com.club.model.ActivityRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动档案的数据访问契约。
 */
public interface ActivityRecordDao {
    void create(Connection connection, long applicationId, String activityName,
                long createdBy) throws SQLException;

    List<ActivityRecord> list(String keyword, int page, int size);

    long count(String keyword);

    ActivityRecord find(long id);

    int update(long id, String actualStartTime, String actualEndTime, String summary);
}
