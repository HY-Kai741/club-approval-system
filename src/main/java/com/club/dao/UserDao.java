package com.club.dao;

import com.club.util.Dates;
import com.club.util.Db;
import com.club.domain.User;
import com.club.domain.UserCredential;
import com.club.query.Pagination;
import com.club.query.UserQuery;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao implements UserDaoInterface {
    private static final Db.RowMapper<UserCredential> CREDENTIAL_MAPPER = (rs, row) -> new UserCredential(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("real_name"),
            rs.getInt("status")
    );

    @Override
    public UserCredential findCredential(String username) {
        return Db.queryOne(
                "SELECT id, username, password_hash, real_name, status FROM sys_user WHERE username = ?",
                CREDENTIAL_MAPPER, username);
    }

    @Override
    public UserCredential findCredential(long id) {
        return Db.queryOne(
                "SELECT id, username, password_hash, real_name, status FROM sys_user WHERE id = ?",
                CREDENTIAL_MAPPER, id);
    }

    @Override
    public User findById(long id) {
        User user = Db.queryOne(
                "SELECT id, username, real_name, student_no, phone, email, status, created_at "
                        + "FROM sys_user WHERE id = ?",
                this::mapBase, id);
        if (user == null) {
            return null;
        }
        return withRoles(user);
    }

    @Override
    public boolean exists(long id) {
        return Db.count("SELECT COUNT(*) FROM sys_user WHERE id = ?", id) > 0;
    }

    @Override
    public List<User> findPage(Connection connection, UserQuery query, Pagination page)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT id, username, real_name, student_no, phone, email, status, created_at "
                        + "FROM sys_user WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (query.keyword() != null) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ? OR student_no LIKE ?)");
            String like = "%" + query.keyword() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (query.status() != null) {
            sql.append(" AND status = ?");
            params.add(query.status());
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(page.pageSize());
        params.add(page.getOffset());
        List<User> users = Db.query(connection, sql.toString(), this::mapBase, params.toArray());
        users.replaceAll(this::withRoles);
        return users;
    }

    @Override
    public long count(Connection connection, UserQuery query) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_user WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (query.keyword() != null) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ? OR student_no LIKE ?)");
            String like = "%" + query.keyword() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (query.status() != null) {
            sql.append(" AND status = ?");
            params.add(query.status());
        }
        Long total = Db.queryOne(connection, sql.toString(),
                (rs, row) -> rs.getLong(1), params.toArray());
        return total == null ? 0L : total;
    }

    @Override
    public long insert(String username, String passwordHash, String realName, String studentNo,
                       String phone, String email, int status) {
        return Db.insert("INSERT INTO sys_user "
                        + "(username, password_hash, real_name, student_no, phone, email, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                username, passwordHash, realName, emptyToNull(studentNo), emptyToNull(phone),
                emptyToNull(email), status);
    }

    @Override
    public long insert(Connection connection, String username, String passwordHash, String realName,
                       String studentNo, String phone, String email, int status) throws SQLException {
        return Db.insert(connection, "INSERT INTO sys_user "
                        + "(username, password_hash, real_name, student_no, phone, email, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                username, passwordHash, realName, emptyToNull(studentNo), emptyToNull(phone),
                emptyToNull(email), status);
    }

    @Override
    public int update(long id, String realName, String studentNo, String phone, String email) {
        return Db.update("UPDATE sys_user SET real_name = ?, student_no = ?, phone = ?, email = ?, "
                        + "updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                realName, emptyToNull(studentNo), emptyToNull(phone), emptyToNull(email), id);
    }

    @Override
    public int updateStatus(long id, int status) {
        return Db.update("UPDATE sys_user SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                status, id);
    }

    @Override
    public int updatePassword(long id, String hash) {
        return Db.update("UPDATE sys_user SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                hash, id);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM sys_user WHERE id = ?", id);
    }

    @Override
    public boolean existsUsername(String username) {
        return Db.count("SELECT COUNT(*) FROM sys_user WHERE username = ?", username) > 0;
    }

    private List<String> roleCodes(long userId) {
        return Db.query("SELECT r.role_code FROM sys_user_role ur "
                        + "JOIN sys_role r ON r.id = ur.role_id WHERE ur.user_id = ? ORDER BY r.id",
                (rs, row) -> rs.getString(1), userId);
    }

    private List<String> roleNames(long userId) {
        return Db.query("SELECT r.role_name FROM sys_user_role ur "
                        + "JOIN sys_role r ON r.id = ur.role_id WHERE ur.user_id = ? ORDER BY r.id",
                (rs, row) -> rs.getString(1), userId);
    }

    @Override
    public List<Long> roleIds(long userId) {
        return Db.query("SELECT role_id FROM sys_user_role WHERE user_id = ? ORDER BY role_id",
                (rs, row) -> rs.getLong(1), userId);
    }

    @Override
    public void replaceRoles(long userId, List<Long> roleIds) {
        Db.transaction(connection -> {
            replaceRoles(connection, userId, roleIds);
            return null;
        });
    }

    @Override
    public void replaceRoles(Connection connection, long userId, List<Long> roleIds) throws SQLException {
        Db.update(connection, "DELETE FROM sys_user_role WHERE user_id = ?", userId);
        for (Long roleId : roleIds) {
            Db.update(connection, "INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                    userId, roleId);
        }
    }

    @Override
    public List<User> options(String roleCode, String keyword) {
        StringBuilder sql = new StringBuilder(
                "SELECT DISTINCT u.id, u.username, u.real_name, u.student_no, u.phone, u.email, "
                        + "u.status, u.created_at FROM sys_user u ");
        List<Object> params = new ArrayList<>();
        if (roleCode != null && !roleCode.isBlank()) {
            sql.append("JOIN sys_user_role ur ON ur.user_id = u.id ")
                    .append("JOIN sys_role r ON r.id = ur.role_id ");
        }
        sql.append("WHERE u.status = 1 ");
        if (roleCode != null && !roleCode.isBlank()) {
            sql.append("AND r.role_code = ? ");
            params.add(roleCode);
        }
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (u.username LIKE ? OR u.real_name LIKE ? OR u.student_no LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY u.real_name LIMIT 100");
        List<User> users = Db.query(sql.toString(), this::mapBase, params.toArray());
        users.replaceAll(this::withRoles);
        return users;
    }

    private User mapBase(ResultSet rs, int row) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("real_name"),
                rs.getString("student_no"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getInt("status"),
                List.of(),
                List.of(),
                Dates.second(rs.getTimestamp("created_at"))
        );
    }

    private User withRoles(User user) {
        return new User(user.id(), user.username(), user.realName(), user.studentNo(), user.phone(),
                user.email(), user.status(), roleCodes(user.id()), roleNames(user.id()), user.createdAt());
    }

    private String emptyToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
