package com.club.service;

import com.club.dao.ActivityTypeDaoInterface;
import com.club.domain.ActivityType;
import com.club.factory.DaoFactory;

import java.util.List;

public class ActivityTypeService implements ActivityTypeServiceInterface {
    private final ActivityTypeDaoInterface activityTypeDao;

    public ActivityTypeService() {
        this.activityTypeDao = DaoFactory.getInstance().getActivityTypeDao();
    }

    @Override
    public List<ActivityType> listEnabled() {
        return activityTypeDao.listEnabled();
    }
}
