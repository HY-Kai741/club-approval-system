package com.club.service;

import com.club.common.ApiException;
import com.club.dao.ActivityRecordDao;
import com.club.model.ActivityRecord;
import com.club.model.PageResult;

import java.util.List;

public class ActivityService {
    private final ActivityRecordDao activityRecordDao;

    public ActivityService(ActivityRecordDao activityRecordDao) {
        this.activityRecordDao = activityRecordDao;
    }

    public PageResult<ActivityRecord> list(String keyword, int page, int size) {
        return new PageResult<>(activityRecordDao.list(keyword, page, size),
                activityRecordDao.count(keyword), page, size);
    }

    public List<ActivityRecord> listAll(String keyword, int page, int size) {
        return list(keyword, page, size).list();
    }

    public ActivityRecord update(long id, String actualStartTime, String actualEndTime, String summary) {
        if (activityRecordDao.find(id) == null) {
            throw ApiException.notFound("活动档案不存在");
        }
        activityRecordDao.update(id, actualStartTime, actualEndTime, summary);
        return activityRecordDao.find(id);
    }
}
