package com.club.service;

import com.club.model.ActivityType;

import java.util.List;

/**
 * 活动类型查询的业务契约。
 */
public interface ActivityTypeService {
    List<ActivityType> listEnabled();
}
