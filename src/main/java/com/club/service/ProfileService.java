package com.club.service;

import com.club.util.ApiException;
import com.club.dao.UserDaoInterface;
import com.club.domain.User;
import com.club.factory.DaoFactory;

public class ProfileService implements ProfileServiceInterface {
    private final UserDaoInterface userDao;

    public ProfileService() {
        this.userDao = DaoFactory.getInstance().getUserDao();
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
