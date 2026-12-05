package com.club.service;

import com.club.domain.User;
import com.club.query.PageResult;
import com.club.query.Pagination;
import com.club.query.UserQuery;

import java.util.List;

/**
 * 管理端用户管理的业务契约。
 */
public interface UserServiceInterface {
    PageResult<User> query(UserQuery query, Pagination page);

    User create(String username, String password, String realName, String studentNo,
                String phone, String email, int status, List<Long> roleIds);

    User update(long id, String realName, String studentNo, String phone,
                String email, int status);

    void updateStatus(long id, int status, long currentUserId);

    void assignRoles(long id, List<Long> roleIds, long currentUserId);

    void delete(long id, long currentUserId);

    List<User> options(String roleCode, String keyword);

    List<Long> roleIds(long userId);
}
