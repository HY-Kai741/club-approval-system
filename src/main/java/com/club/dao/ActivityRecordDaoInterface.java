package com.club.dao;

import com.club.domain.ActivityRecord;
import com.club.query.ActivityQuery;
import com.club.query.Pagination;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动档案的数据访问契约。
 */
public interface ActivityRecordDaoInterface {
    void create(Connection connection, long applicationId, String activityName,
                long createdBy) throws SQLException;

    List<ActivityRecord> findPage(Connection connection, ActivityQuery query, Pagination page)
            throws SQLException;

    long count(Connection connection, ActivityQuery query) throws SQLException;

    ActivityRecord find(long id);

    int update(long id, String actualStartTime, String actualEndTime, String summary);
}
