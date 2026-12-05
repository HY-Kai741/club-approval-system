package com.club.service;

import com.club.util.ApiException;
import com.club.util.PasswordUtil;
import com.club.dao.RoleDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.dao.UserDaoInterface;
import com.club.domain.Role;
import com.club.domain.User;
import com.club.factory.DaoFactory;
import com.club.query.PageResult;
import com.club.query.Pagination;
import com.club.query.UserQuery;

import java.util.List;

public class UserService implements UserServiceInterface {
    private final UserDaoInterface userDao;
    private final RoleDaoInterface roleDao;
    private final TransactionManagerInterface transactionManager;

    public UserService() {
        this(DaoFactory.getInstance().getUserDao(), DaoFactory.getInstance().getRoleDao(),
                DaoFactory.getInstance().getTransactionManager());
    }

    UserService(UserDaoInterface userDao, RoleDaoInterface roleDao, TransactionManagerInterface transactionManager) {
        this.userDao = userDao;
        this.roleDao = roleDao;
        this.transactionManager = transactionManager;
    }

    @Override
    public PageResult<User> query(UserQuery query, Pagination page) {
        return transactionManager.execute(connection -> PageResult.of(
                userDao.findPage(connection, query, page),
                userDao.count(connection, query), page));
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
