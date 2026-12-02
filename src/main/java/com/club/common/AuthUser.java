package com.club.common;

import java.util.Set;

public record AuthUser(
        long id,
        String username,
        String realName,
        Set<String> roles,
        Set<String> permissions
) {
    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }
}
