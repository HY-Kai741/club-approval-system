package com.club.domain;

import java.util.List;

public record User(
        long id, String username, String realName, String studentNo, String phone,
        String email, int status, List<String> roleCodes, List<String> roleNames, String createdAt
) {
}
