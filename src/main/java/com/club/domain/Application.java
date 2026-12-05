package com.club.domain;

import java.math.BigDecimal;

public record Application(
        long id, String applicationNo, String title, long clubId, String clubName,
        long typeId, String typeName, long applicantId, String applicantName,
        String location, String startTime, String endTime, int expectedPeople,
        BigDecimal budget, String content, String status, String submittedAt,
        String createdAt, String updatedAt
) {
}
