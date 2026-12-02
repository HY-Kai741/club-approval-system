package com.club.common;

public final class AuthContext {
    private static final ThreadLocal<AuthUser> USER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(AuthUser user) {
        USER.set(user);
    }

    public static AuthUser user() {
        AuthUser user = USER.get();
        if (user == null) {
            throw ApiException.unauthorized("请先登录");
        }
        return user;
    }

    public static void clear() {
        USER.remove();
    }
}
