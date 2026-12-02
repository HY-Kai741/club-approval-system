package com.club.model;

public record UserCredential(
        long id, String username, String passwordHash, String realName, int status
) {
}
