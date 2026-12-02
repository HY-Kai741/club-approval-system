package com.club.common;

public final class Security {
    private Security() {
    }

    public static AuthUser user() {
        return AuthContext.user();
    }

    public static void require(String permission) {
        if (!user().hasPermission(permission)) {
            throw ApiException.forbidden("没有执行该操作的权限");
        }
    }

    public static void requireAny(String... permissions) {
        for (String permission : permissions) {
            if (user().hasPermission(permission)) {
                return;
            }
        }
        throw ApiException.forbidden("没有执行该操作的权限");
    }

    public static boolean has(String permission) {
        return user().hasPermission(permission);
    }
}
