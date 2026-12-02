package com.club.dao;

import com.club.model.ActivityType;

import java.util.List;

/**
 * 活动类型的数据访问契约。
 */
public interface ActivityTypeDao {
    List<ActivityType> listEnabled();

    boolean exists(long id);
}
