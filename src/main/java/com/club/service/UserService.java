package com.club.service;

import com.club.model.PageResult;
import com.club.model.User;

import java.util.List;

/**
 * 管理端用户管理的业务契约。
 */
public interface UserService {
    PageResult<User> list(String keyword, Integer status, int page, int size);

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
