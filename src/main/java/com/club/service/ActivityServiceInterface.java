package com.club.service;

import com.club.domain.ActivityRecord;
import com.club.query.ActivityQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

/**
 * 活动档案查询和维护的业务契约。
 */
public interface ActivityServiceInterface {
    PageResult<ActivityRecord> query(ActivityQuery query, Pagination page);

    ActivityRecord update(long id, String actualStartTime, String actualEndTime, String summary);
}
