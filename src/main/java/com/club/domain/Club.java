package com.club.domain;

public record Club(
        long id, String clubCode, String name, String category, String description,
        long leaderId, String leaderName, long advisorId, String advisorName,
        int status, long memberCount, String createdAt
) {
}
