package com.club.service.impl;

import com.club.common.ApiException;
import com.club.dao.UserDao;
import com.club.model.User;
import com.club.service.ProfileService;

public class ProfileServiceImpl implements ProfileService {
    private final UserDao userDao;

    public ProfileServiceImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    @Override
    public User profile(long userId) {
        User user = userDao.findById(userId);
        if (user == null) {
            throw ApiException.notFound("用户不存在");
        }
        return user;
    }

    @Override
    public User updateProfile(long userId, String realName, String phone, String email) {
        User user = profile(userId);
        if (realName == null || realName.isBlank()) {
            throw ApiException.badRequest("姓名不能为空");
        }
        userDao.update(userId, realName.trim(), user.studentNo(), phone, email);
        return userDao.findById(userId);
    }
}
