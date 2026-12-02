package com.club.dao.jdbc;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.dao.RoleDao;
import com.club.model.Role;

import java.util.List;

public class JdbcRoleDao implements RoleDao {
    private static final Db.RowMapper<Role> MAPPER = (rs, row) -> new Role(
            rs.getLong("id"),
            rs.getString("role_code"),
            rs.getString("role_name"),
            rs.getString("remark"),
            rs.getInt("status"),
            rs.getLong("user_count"),
            Dates.second(rs.getTimestamp("created_at"))
    );

    @Override
    public List<Role> list() {
        return Db.query("SELECT r.id, r.role_code, r.role_name, r.remark, r.status, r.created_at, "
                + "COUNT(DISTINCT ur.user_id) AS user_count FROM sys_role r "
                + "LEFT JOIN sys_user_role ur ON ur.role_id = r.id "
                + "GROUP BY r.id, r.role_code, r.role_name, r.remark, r.status, r.created_at "
                + "ORDER BY r.id", MAPPER);
    }

    @Override
    public Role find(long id) {
        return Db.queryOne("SELECT r.id, r.role_code, r.role_name, r.remark, r.status, r.created_at, "
                + "COUNT(DISTINCT ur.user_id) AS user_count FROM sys_role r "
                + "LEFT JOIN sys_user_role ur ON ur.role_id = r.id WHERE r.id = ? "
                + "GROUP BY r.id, r.role_code, r.role_name, r.remark, r.status, r.created_at", MAPPER, id);
    }

    @Override
    public boolean existsCode(String code) {
        return Db.count("SELECT COUNT(*) FROM sys_role WHERE role_code = ?", code) > 0;
    }

    @Override
    public long insert(String code, String name, String remark, int status) {
        return Db.insert("INSERT INTO sys_role (role_code, role_name, remark, status) VALUES (?, ?, ?, ?)",
                code, name, remark, status);
    }

    @Override
    public int update(long id, String name, String remark, int status) {
        return Db.update("UPDATE sys_role SET role_name = ?, remark = ?, status = ? WHERE id = ?",
                name, remark, status, id);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM sys_role WHERE id = ?", id);
    }

    @Override
    public List<Long> menuIds(long roleId) {
        return Db.query("SELECT menu_id FROM sys_role_menu WHERE role_id = ? ORDER BY menu_id",
                (rs, row) -> rs.getLong(1), roleId);
    }

    @Override
    public void replaceMenus(long roleId, List<Long> menuIds) {
        Db.transaction(connection -> {
            Db.update(connection, "DELETE FROM sys_role_menu WHERE role_id = ?", roleId);
            for (Long menuId : menuIds) {
                Db.update(connection, "INSERT INTO sys_role_menu (role_id, menu_id) VALUES (?, ?)",
                        roleId, menuId);
            }
            return null;
        });
    }
}
