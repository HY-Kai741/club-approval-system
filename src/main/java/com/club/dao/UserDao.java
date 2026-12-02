package com.club.dao;

import com.club.model.User;
import com.club.model.UserCredential;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户与用户角色关系的数据访问契约。
 */
public interface UserDao {
    UserCredential findCredential(String username);

    UserCredential findCredential(long id);

    User findById(long id);

    boolean exists(long id);

    List<User> list(String keyword, Integer status, int page, int size);

    long count(String keyword, Integer status);

    long insert(String username, String passwordHash, String realName, String studentNo,
                String phone, String email, int status);

    long insert(Connection connection, String username, String passwordHash, String realName,
                String studentNo, String phone, String email, int status) throws SQLException;

    int update(long id, String realName, String studentNo, String phone, String email);

    int updateStatus(long id, int status);

    int updatePassword(long id, String hash);

    int delete(long id);

    boolean existsUsername(String username);

    List<Long> roleIds(long userId);

    void replaceRoles(long userId, List<Long> roleIds);

    void replaceRoles(Connection connection, long userId, List<Long> roleIds) throws SQLException;

    List<User> options(String roleCode, String keyword);
}
