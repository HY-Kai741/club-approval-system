package com.club.domain;

public record ClubMember(
        long id, long clubId, long userId, String username, String realName,
        String studentNo, int status, String joinedAt
) {
}
