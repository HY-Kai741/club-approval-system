package com.club.service.impl;

import com.club.common.ApiException;
import com.club.common.PasswordUtil;
import com.club.dao.RoleDao;
import com.club.dao.TransactionManager;
import com.club.dao.UserDao;
import com.club.model.PageResult;
import com.club.model.Role;
import com.club.model.User;
import com.club.service.UserService;

import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserDao userDao;
    private final RoleDao roleDao;
    private final TransactionManager transactionManager;

    public UserServiceImpl(UserDao userDao, RoleDao roleDao, TransactionManager transactionManager) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.transactionManager = transactionManager;
    }

    @Override
    public PageResult<User> list(String keyword, Integer status, int page, int size) {
        List<User> list = userDao.list(keyword, status, page, size);
        return new PageResult<>(list, userDao.count(keyword, status), page, size);
    }

    @Override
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
        validateRoleIds(roleIds);
        long id = transactionManager.execute(connection -> {
            long userId = userDao.insert(connection, username.trim(), PasswordUtil.hash(password),
                    realName.trim(), studentNo, phone, email, status == 0 ? 0 : 1);
            userDao.replaceRoles(connection, userId, roleIds);
            return userId;
        });
        return userDao.findById(id);
    }

    @Override
    public User update(long id, String realName, String studentNo, String phone,
                       String email, int status) {
        if (!userDao.exists(id)) {
            throw ApiException.notFound("用户不存在");
        }
        if (realName == null || realName.isBlank()) {
            throw ApiException.badRequest("姓名不能为空");
        }
        userDao.update(id, realName.trim(), studentNo, phone, email);
        userDao.updateStatus(id, status == 0 ? 0 : 1);
        return userDao.findById(id);
    }

    @Override
    public void updateStatus(long id, int status, long currentUserId) {
        if (id == currentUserId && status == 0) {
            throw ApiException.badRequest("不能停用当前登录账号");
        }
        userDao.updateStatus(id, status == 1 ? 1 : 0);
    }

    @Override
    public void assignRoles(long id, List<Long> roleIds, long currentUserId) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw ApiException.badRequest("请至少选择一个角色");
        }
        validateRoleIds(roleIds);
        if (id == currentUserId && roleIds.stream().noneMatch(this::isAdminRole)) {
            throw ApiException.badRequest("不能移除当前账号的管理员角色");
        }
        userDao.replaceRoles(id, roleIds);
    }

    @Override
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

    @Override
    public List<User> options(String roleCode, String keyword) {
        return userDao.options(roleCode, keyword);
    }

    @Override
    public List<Long> roleIds(long userId) {
        return userDao.roleIds(userId);
    }

    private boolean isAdminRole(long roleId) {
        Role role = roleDao.find(roleId);
        return role != null && "ADMIN".equals(role.roleCode());
    }

    private void validateRoleIds(List<Long> roleIds) {
        for (Long roleId : roleIds) {
            if (roleDao.find(roleId) == null) {
                throw ApiException.badRequest("所选角色不存在");
            }
        }
    }
}
