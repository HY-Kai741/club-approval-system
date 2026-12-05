package com.club.service;

import com.club.domain.User;

/**
 * 当前用户个人资料的业务契约。
 */
public interface ProfileServiceInterface {
    User profile(long userId);

    User updateProfile(long userId, String realName, String phone, String email);
}