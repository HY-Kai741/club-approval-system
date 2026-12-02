package com.club.service;

import com.club.dao.ActivityTypeDao;
import com.club.model.ActivityType;

import java.util.List;

public class ActivityTypeService {
    private final ActivityTypeDao activityTypeDao;

    public ActivityTypeService(ActivityTypeDao activityTypeDao) {
        this.activityTypeDao = activityTypeDao;
    }

    public List<ActivityType> listEnabled() {
        return activityTypeDao.listEnabled();
    }
}
