package com.club.service;

import com.club.common.AuthUser;

import java.util.Map;

/**
 * 登录、会话和密码修改的业务契约。
 */
public interface AuthService {
    Map<String, Object> login(String username, String password);

    Map<String, Object> session(long userId);

    AuthUser loadAuthUser(long userId);

    void changePassword(long userId, String oldPassword, String newPassword);
}
