package com.club.service;

import com.club.common.ApiException;
import com.club.common.Db;
import com.club.common.PasswordUtil;
import com.club.dao.RoleDao;
import com.club.dao.UserDao;
import com.club.model.Models.PageResult;
import com.club.model.Models.User;

import java.util.List;

public class UserService {
    private final UserDao userDao = new UserDao();
    private final RoleDao roleDao = new RoleDao();

    public PageResult<User> list(String keyword, Integer status, int page, int size) {
        List<User> list = userDao.list(keyword, status, page, size);
        return new PageResult<>(list, userDao.count(keyword, status), page, size);
    }

    public User create(String username, String password, String realName, String studentNo,
                       String phone, String email, int status, List<Long> roleIds) {
        if (username == null || !username.matches("[a-zA-Z0-9_]{4,30}")) {
            throw ApiException.badRequest("用户名需为 4-30 位字母、数字或下划线");
        }
        if (userDao.existsUsername(username)) {
            throw ApiException.badRequest("用户名已存在");
        }
        if (password == null || password.length() < 6) {
            throw ApiException.badRequest("初始密码至少 6 位");
        }
        if (realName == null || realName.isBlank()) {
            throw ApiException.badRequest("姓名不能为空");
        }
        if (roleIds == null || roleIds.isEmpty()) {
            throw ApiException.badRequest("请至少选择一个角色");
        }
        long id = userDao.insert(username.trim(), PasswordUtil.hash(password), realName.trim(),
                studentNo, phone, email, status == 0 ? 0 : 1);
        userDao.replaceRoles(id, roleIds);
        return userDao.findById(id);
    }

    public User update(long id, String realName, String studentNo, String phone,
                       String email, int status) {
        if (userDao.findCredential(id) == null) {
            throw ApiException.notFound("用户不存在");
        }
        if (realName == null || realName.isBlank()) {
            throw ApiException.badRequest("姓名不能为空");
        }
        userDao.update(id, realName.trim(), studentNo, phone, email);
        userDao.updateStatus(id, status == 0 ? 0 : 1);
        return userDao.findById(id);
    }

    public void updateStatus(long id, int status, long currentUserId) {
        if (id == currentUserId && status == 0) {
            throw ApiException.badRequest("不能停用当前登录账号");
        }
        userDao.updateStatus(id, status == 1 ? 1 : 0);
    }

    public void assignRoles(long id, List<Long> roleIds, long currentUserId) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw ApiException.badRequest("请至少选择一个角色");
        }
        if (id == currentUserId && roleIds.stream().noneMatch(this::isAdminRole)) {
            throw ApiException.badRequest("不能移除当前账号的管理员角色");
        }
        userDao.replaceRoles(id, roleIds);
    }

    public void delete(long id, long currentUserId) {
        if (id == currentUserId) {
            throw ApiException.badRequest("不能删除当前登录账号");
        }
        try {
            userDao.delete(id);
        } catch (RuntimeException exception) {
            throw ApiException.badRequest("该用户已有业务数据，建议停用账号而不是删除");
        }
    }

    public List<User> options(String roleCode, String keyword) {
        return userDao.options(roleCode, keyword);
    }

    public List<Long> roleIds(long userId) {
        return userDao.roleIds(userId);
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

    private boolean isAdminRole(long roleId) {
        return roleDao.list().stream()
                .anyMatch(role -> role.id() == roleId && "ADMIN".equals(role.roleCode()));
    }
}
