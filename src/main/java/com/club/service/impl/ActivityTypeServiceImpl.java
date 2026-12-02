package com.club.service.impl;

import com.club.dao.ActivityTypeDao;
import com.club.model.ActivityType;
import com.club.service.ActivityTypeService;

import java.util.List;

public class ActivityTypeServiceImpl implements ActivityTypeService {
    private final ActivityTypeDao activityTypeDao;

    public ActivityTypeServiceImpl(ActivityTypeDao activityTypeDao) {
        this.activityTypeDao = activityTypeDao;
    }

    @Override
    public List<ActivityType> listEnabled() {
        return activityTypeDao.listEnabled();
    }
}
