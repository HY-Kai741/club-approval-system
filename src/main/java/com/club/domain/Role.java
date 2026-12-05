package com.club.domain;

public record Role(
        long id, String roleCode, String roleName, String remark, int status, long userCount, String createdAt
) {
}
