package com.club.dao.jdbc;

import com.club.common.Db;
import com.club.dao.MenuDao;
import com.club.model.Menu;

import java.util.List;

public class JdbcMenuDao implements MenuDao {
    private static final Db.RowMapper<Menu> MAPPER = (rs, row) -> new Menu(
            rs.getLong("id"),
            (Long) rs.getObject("parent_id"),
            rs.getString("menu_name"),
            rs.getString("path"),
            rs.getString("permission"),
            rs.getString("menu_type"),
            rs.getInt("sort_no"),
            List.of()
    );

    @Override
    public List<Menu> listAll() {
        return Db.query("SELECT id, parent_id, menu_name, path, permission, menu_type, sort_no "
                + "FROM sys_menu ORDER BY sort_no, id", MAPPER);
    }

    @Override
    public List<Menu> menusForUser(long userId) {
        return Db.query("SELECT DISTINCT m.id, m.parent_id, m.menu_name, m.path, m.permission, "
                        + "m.menu_type, m.sort_no FROM sys_menu m "
                        + "JOIN sys_role_menu rm ON rm.menu_id = m.id "
                        + "JOIN sys_user_role ur ON ur.role_id = rm.role_id "
                        + "WHERE ur.user_id = ? AND m.menu_type = 'M' ORDER BY m.sort_no, m.id",
                MAPPER, userId);
    }

    @Override
    public List<String> permissionsForUser(long userId) {
        return Db.query("SELECT DISTINCT m.permission FROM sys_menu m "
                        + "JOIN sys_role_menu rm ON rm.menu_id = m.id "
                        + "JOIN sys_user_role ur ON ur.role_id = rm.role_id "
                        + "WHERE ur.user_id = ? AND m.permission IS NOT NULL ORDER BY m.permission",
                (rs, row) -> rs.getString(1), userId);
    }

    @Override
    public List<String> roleCodesForUser(long userId) {
        return Db.query("SELECT DISTINCT r.role_code FROM sys_role r "
                        + "JOIN sys_user_role ur ON ur.role_id = r.id "
                        + "WHERE ur.user_id = ? AND r.status = 1 ORDER BY r.role_code",
                (rs, row) -> rs.getString(1), userId);
    }
}
