package com.club.service.impl;

import com.club.common.ApiException;
import com.club.dao.ActivityRecordDao;
import com.club.model.ActivityRecord;
import com.club.model.PageResult;
import com.club.service.ActivityService;

public class ActivityServiceImpl implements ActivityService {
    private final ActivityRecordDao activityRecordDao;

    public ActivityServiceImpl(ActivityRecordDao activityRecordDao) {
        this.activityRecordDao = activityRecordDao;
    }

    @Override
    public PageResult<ActivityRecord> list(String keyword, int page, int size) {
        return new PageResult<>(activityRecordDao.list(keyword, page, size),
                activityRecordDao.count(keyword), page, size);
    }

    @Override
    public ActivityRecord update(long id, String actualStartTime, String actualEndTime, String summary) {
        if (activityRecordDao.find(id) == null) {
            throw ApiException.notFound("活动档案不存在");
        }
        activityRecordDao.update(id, actualStartTime, actualEndTime, summary);
        return activityRecordDao.find(id);
    }
}
