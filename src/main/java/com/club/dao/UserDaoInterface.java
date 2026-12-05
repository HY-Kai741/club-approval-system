package com.club.dao;

import com.club.domain.User;
import com.club.domain.UserCredential;
import com.club.query.Pagination;
import com.club.query.UserQuery;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 用户与用户角色关系的数据访问契约。
 */
public interface UserDaoInterface {
    UserCredential findCredential(String username);

    UserCredential findCredential(long id);

    User findById(long id);

    boolean exists(long id);

    List<User> findPage(Connection connection, UserQuery query, Pagination page)
            throws SQLException;

    long count(Connection connection, UserQuery query) throws SQLException;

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
