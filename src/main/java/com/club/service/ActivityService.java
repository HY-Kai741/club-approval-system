package com.club.service;

import com.club.model.ActivityRecord;
import com.club.model.PageResult;

/**
 * 活动档案查询和维护的业务契约。
 */
public interface ActivityService {
    PageResult<ActivityRecord> list(String keyword, int page, int size);

    ActivityRecord update(long id, String actualStartTime, String actualEndTime, String summary);
}
