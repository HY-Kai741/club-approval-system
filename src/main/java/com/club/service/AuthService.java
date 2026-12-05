package com.club.service;

import com.club.util.ApiException;
import com.club.util.AuthUser;
import com.club.util.JwtUtil;
import com.club.util.PasswordUtil;
import com.club.dao.MenuDaoInterface;
import com.club.dao.UserDaoInterface;
import com.club.domain.User;
import com.club.domain.UserCredential;
import com.club.factory.DaoFactory;
import com.club.service.MenuTreeBuilder;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class AuthService implements AuthServiceInterface {
    private final UserDaoInterface userDao;
    private final MenuDaoInterface menuDao;
    private final MenuTreeBuilder menuTreeBuilder;

    public AuthService() {
        this(DaoFactory.getInstance().getUserDao(), DaoFactory.getInstance().getMenuDao());
    }

    AuthService(UserDaoInterface userDao, MenuDaoInterface menuDao) {
        this.userDao = userDao;
        this.menuDao = menuDao;
        this.menuTreeBuilder = new MenuTreeBuilder();
    }

    @Override
    public Map<String, Object> login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw ApiException.badRequest("请输入用户名和密码");
        }
        UserCredential credential = userDao.findCredential(username.trim());
        if (credential == null || !PasswordUtil.verify(password, credential.passwordHash())) {
            throw ApiException.unauthorized("用户名或密码错误");
        }
        if (credential.status() != 1) {
            throw ApiException.forbidden("账号已停用，请联系管理员");
        }
        User user = userDao.findById(credential.id());
        AuthUser authUser = loadAuthUser(credential.id());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("token", JwtUtil.issue(credential.id(), credential.username()));
        result.put("user", user);
        result.put("roles", authUser.roles());
        result.put("permissions", authUser.permissions());
        result.put("menus", menuTreeBuilder.build(menuDao.menusForUser(credential.id())));
        return result;
    }

    @Override
    public Map<String, Object> session(long userId) {
        User user = userDao.findById(userId);
        if (user == null || user.status() != 1) {
            throw ApiException.unauthorized("账号不存在或已停用");
        }
        AuthUser authUser = loadAuthUser(userId);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("user", user);
        result.put("roles", authUser.roles());
        result.put("permissions", authUser.permissions());
        result.put("menus", menuTreeBuilder.build(menuDao.menusForUser(userId)));
        return result;
    }

    @Override
    public AuthUser loadAuthUser(long userId) {
        UserCredential credential = userDao.findCredential(userId);
        if (credential == null || credential.status() != 1) {
            throw ApiException.unauthorized("账号不存在或已停用");
        }
        Set<String> roles = new LinkedHashSet<>(menuDao.roleCodesForUser(userId));
        Set<String> permissions = new LinkedHashSet<>(menuDao.permissionsForUser(userId));
        return new AuthUser(userId, credential.username(), credential.realName(), roles, permissions);
    }

    @Override
    public void changePassword(long userId, String oldPassword, String newPassword) {
        UserCredential credential = userDao.findCredential(userId);
        if (credential == null || !PasswordUtil.verify(oldPassword, credential.passwordHash())) {
            throw ApiException.badRequest("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw ApiException.badRequest("新密码至少 6 位");
        }
        userDao.updatePassword(userId, PasswordUtil.hash(newPassword));
    }

}
