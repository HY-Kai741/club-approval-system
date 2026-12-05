package com.club.service;

import com.club.domain.ActivityType;

import java.util.List;

/**
 * 活动类型查询的业务契约。
 */
public interface ActivityTypeServiceInterface {
    List<ActivityType> listEnabled();
}