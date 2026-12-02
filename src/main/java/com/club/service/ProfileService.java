package com.club.service;

import com.club.common.ApiException;
import com.club.dao.UserDao;
import com.club.model.User;

public class ProfileService {
    private final UserDao userDao;

    public ProfileService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User profile(long userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw ApiException.notFound("用户不存在");
        }
        return user;
    }

    public User updateProfile(long userId, String realName, String phone, String email) {
        User user = profile(userId);
        if (realName == null || realName.isBlank()) {
            throw ApiException.badRequest("姓名不能为空");
        }
        userDao.update(userId, realName.trim(), user.studentNo(), phone, email);
        return userDao.findById(userId);
    }
}
