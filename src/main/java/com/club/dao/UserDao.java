package com.club.dao;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.model.Models.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDao {
    public record Credential(long id, String username, String passwordHash, String realName, int status) {
    }

    private static final Db.RowMapper<Credential> CREDENTIAL_MAPPER = (rs, row) -> new Credential(
            rs.getLong("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("real_name"),
            rs.getInt("status")
    );

    public Credential findCredential(String username) {
        return Db.queryOne(
                "SELECT id, username, password_hash, real_name, status FROM sys_user WHERE username = ?",
                CREDENTIAL_MAPPER, username);
    }

    public Credential findCredential(long id) {
        return Db.queryOne(
                "SELECT id, username, password_hash, real_name, status FROM sys_user WHERE id = ?",
                CREDENTIAL_MAPPER, id);
    }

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

    public List<User> list(String keyword, Integer status, int page, int size) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, username, real_name, student_no, phone, email, status, created_at "
                        + "FROM sys_user WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ? OR student_no LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        sql.append(" ORDER BY id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);
        List<User> users = Db.query(sql.toString(), this::mapBase, params.toArray());
        users.replaceAll(this::withRoles);
        return users;
    }

    public long count(String keyword, Integer status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM sys_user WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (username LIKE ? OR real_name LIKE ? OR student_no LIKE ?)");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status);
        }
        return Db.count(sql.toString(), params.toArray());
    }

    public long insert(String username, String passwordHash, String realName, String studentNo,
                       String phone, String email, int status) {
        return Db.insert("INSERT INTO sys_user "
                        + "(username, password_hash, real_name, student_no, phone, email, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                username, passwordHash, realName, emptyToNull(studentNo), emptyToNull(phone),
                emptyToNull(email), status);
    }

    public int update(long id, String realName, String studentNo, String phone, String email) {
        return Db.update("UPDATE sys_user SET real_name = ?, student_no = ?, phone = ?, email = ?, "
                        + "updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                realName, emptyToNull(studentNo), emptyToNull(phone), emptyToNull(email), id);
    }

    public int updateStatus(long id, int status) {
        return Db.update("UPDATE sys_user SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                status, id);
    }

    public int updatePassword(long id, String hash) {
        return Db.update("UPDATE sys_user SET password_hash = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                hash, id);
    }

    public int delete(long id) {
        return Db.update("DELETE FROM sys_user WHERE id = ?", id);
    }

    public boolean existsUsername(String username) {
        return Db.count("SELECT COUNT(*) FROM sys_user WHERE username = ?", username) > 0;
    }

    public List<String> roleCodes(long userId) {
        return Db.query("SELECT r.role_code FROM sys_user_role ur "
                        + "JOIN sys_role r ON r.id = ur.role_id WHERE ur.user_id = ? ORDER BY r.id",
                (rs, row) -> rs.getString(1), userId);
    }

    public List<String> roleNames(long userId) {
        return Db.query("SELECT r.role_name FROM sys_user_role ur "
                        + "JOIN sys_role r ON r.id = ur.role_id WHERE ur.user_id = ? ORDER BY r.id",
                (rs, row) -> rs.getString(1), userId);
    }

    public List<Long> roleIds(long userId) {
        return Db.query("SELECT role_id FROM sys_user_role WHERE user_id = ? ORDER BY role_id",
                (rs, row) -> rs.getLong(1), userId);
    }

    public void replaceRoles(long userId, List<Long> roleIds) {
        Db.transaction(connection -> {
            Db.update(connection, "DELETE FROM sys_user_role WHERE user_id = ?", userId);
            for (Long roleId : roleIds) {
                Db.update(connection, "INSERT INTO sys_user_role (user_id, role_id) VALUES (?, ?)",
                        userId, roleId);
            }
            return null;
        });
    }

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
