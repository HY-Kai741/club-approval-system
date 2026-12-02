package com.club.service;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import com.club.common.Db;
import com.club.common.JwtUtil;
import com.club.common.PasswordUtil;
import com.club.dao.MenuDao;
import com.club.dao.UserDao;
import com.club.model.Models.Menu;
import com.club.model.Models.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AuthService {
    private final UserDao userDao = new UserDao();
    private final MenuDao menuDao = new MenuDao();

    public Map<String, Object> login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw ApiException.badRequest("请输入用户名和密码");
        }
        UserDao.Credential credential = userDao.findCredential(username.trim());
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
        result.put("menus", menuTree(menuDao.menusForUser(credential.id())));
        return result;
    }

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
        result.put("menus", menuTree(menuDao.menusForUser(userId)));
        return result;
    }

    public AuthUser loadAuthUser(long userId) {
        UserDao.Credential credential = userDao.findCredential(userId);
        if (credential == null || credential.status() != 1) {
            throw ApiException.unauthorized("账号不存在或已停用");
        }
        Set<String> roles = new LinkedHashSet<>(menuDao.roleCodesForUser(userId));
        Set<String> permissions = new LinkedHashSet<>(menuDao.permissionsForUser(userId));
        return new AuthUser(userId, credential.username(), credential.realName(), roles, permissions);
    }

    public void changePassword(long userId, String oldPassword, String newPassword) {
        UserDao.Credential credential = userDao.findCredential(userId);
        if (credential == null || !PasswordUtil.verify(oldPassword, credential.passwordHash())) {
            throw ApiException.badRequest("原密码不正确");
        }
        if (newPassword == null || newPassword.length() < 6) {
            throw ApiException.badRequest("新密码至少 6 位");
        }
        userDao.updatePassword(userId, PasswordUtil.hash(newPassword));
    }

    public List<Menu> menuTree(List<Menu> menus) {
        Map<Long, List<Menu>> children = new LinkedHashMap<>();
        for (Menu menu : menus) {
            children.computeIfAbsent(menu.parentId(), key -> new ArrayList<>()).add(menu);
        }
        List<Menu> roots = new ArrayList<>();
        for (Menu menu : menus) {
            if (menu.parentId() == null || menus.stream().noneMatch(item -> item.id() == menu.parentId())) {
                roots.add(withChildren(menu, children));
            }
        }
        return roots;
    }

    private Menu withChildren(Menu menu, Map<Long, List<Menu>> children) {
        List<Menu> nested = children.getOrDefault(menu.id(), List.of()).stream()
                .map(child -> withChildren(child, children))
                .toList();
        return new Menu(menu.id(), menu.parentId(), menu.menuName(), menu.path(), menu.permission(),
                menu.menuType(), menu.sortNo(), nested);
    }
}
