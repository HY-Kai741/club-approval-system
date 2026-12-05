package com.club.domain;

public record UserCredential(
        long id, String username, String passwordHash, String realName, int status
) {
}
