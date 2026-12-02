package com.club.service;

import com.club.common.ApiException;
import com.club.common.Dates;

import java.math.BigDecimal;
import java.time.DateTimeException;

public final class ApplicationValidator {
    public void validate(String title, String location, String startTime, String endTime,
                         int expectedPeople, BigDecimal budget, String content) {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("活动名称不能为空");
        }
        if (title.length() > 80) {
            throw ApiException.badRequest("活动名称不能超过 80 个字符");
        }
        if (location == null || location.isBlank()) {
            throw ApiException.badRequest("活动地点不能为空");
        }
        if (location.length() > 100) {
            throw ApiException.badRequest("活动地点不能超过 100 个字符");
        }
        validateTimeRange(startTime, endTime);
        if (expectedPeople <= 0) {
            throw ApiException.badRequest("预计人数必须大于 0");
        }
        if (budget == null || budget.signum() < 0) {
            throw ApiException.badRequest("预算不能为负数");
        }
        if (content == null || content.isBlank()) {
            throw ApiException.badRequest("活动内容不能为空");
        }
        if (content.length() > 1000) {
            throw ApiException.badRequest("活动内容不能超过 1000 个字符");
        }
    }

    private void validateTimeRange(String startTime, String endTime) {
        if (startTime == null || startTime.isBlank() || endTime == null || endTime.isBlank()) {
            throw ApiException.badRequest("活动开始和结束时间不能为空");
        }
        try {
            if (Dates.parse(startTime).after(Dates.parse(endTime))) {
                throw ApiException.badRequest("活动结束时间必须晚于开始时间");
            }
        } catch (DateTimeException | IllegalArgumentException exception) {
            throw ApiException.badRequest("活动时间格式不正确");
        }
    }
}
