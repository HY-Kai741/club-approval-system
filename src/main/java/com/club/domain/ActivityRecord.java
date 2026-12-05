package com.club.domain;

public record ActivityRecord(
        long id, long applicationId, String applicationNo, String clubName,
        String activityName, String actualStartTime, String actualEndTime,
        String summary, long createdBy, String createdByName, String createdAt
) {
}
