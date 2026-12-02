package com.club.service;

import com.club.common.ApiException;
import com.club.dao.MenuDao;
import com.club.dao.RoleDao;
import com.club.model.Models.Menu;
import com.club.model.Models.Role;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoleMenuService {
    private final RoleDao roleDao = new RoleDao();
    private final MenuDao menuDao = new MenuDao();
    private final AuthService authService = new AuthService();

    public List<Role> roles() {
        return roleDao.list();
    }

    public Role createRole(String code, String name, String remark, int status) {
        if (code == null || !code.matches("[A-Z_]{2,30}")) {
            throw ApiException.badRequest("角色编码需为 2-30 位大写字母或下划线");
        }
        if (roleDao.existsCode(code)) {
            throw ApiException.badRequest("角色编码已存在");
        }
        if (name == null || name.isBlank()) {
            throw ApiException.badRequest("角色名称不能为空");
        }
        long id = roleDao.insert(code, name.trim(), remark, status == 0 ? 0 : 1);
        return roleDao.find(id);
    }

    public Role updateRole(long id, String name, String remark, int status) {
        if (roleDao.find(id) == null) {
            throw ApiException.notFound("角色不存在");
        }
        if (name == null || name.isBlank()) {
            throw ApiException.badRequest("角色名称不能为空");
        }
        roleDao.update(id, name.trim(), remark, status == 0 ? 0 : 1);
        return roleDao.find(id);
    }

    public void deleteRole(long id) {
        Role role = roleDao.find(id);
        if (role == null) {
            throw ApiException.notFound("角色不存在");
        }
        if ("ADMIN".equals(role.roleCode())) {
            throw ApiException.badRequest("系统管理员角色不能删除");
        }
        if (role.userCount() > 0) {
            throw ApiException.badRequest("该角色仍有用户使用，请先调整用户角色");
        }
        roleDao.delete(id);
    }

    public List<Menu> menuTree() {
        return authService.menuTree(menuDao.listAll());
    }

    public List<Long> roleMenuIds(long roleId) {
        return roleDao.menuIds(roleId);
    }

    public void assignMenus(long roleId, List<Long> menuIds) {
        Role role = roleDao.find(roleId);
        if (role == null) {
            throw ApiException.notFound("角色不存在");
        }
        if ("ADMIN".equals(role.roleCode())) {
            throw ApiException.badRequest("系统管理员默认拥有全部权限，无需调整");
        }
        List<Menu> allMenus = menuDao.listAll();
        Map<Long, Long> parentById = new LinkedHashMap<>();
        Set<Long> existingIds = new LinkedHashSet<>();
        for (Menu menu : allMenus) {
            existingIds.add(menu.id());
            parentById.put(menu.id(), menu.parentId());
        }
        Set<Long> expanded = new LinkedHashSet<>();
        for (Long menuId : menuIds == null ? List.<Long>of() : menuIds) {
            if (!existingIds.contains(menuId)) {
                continue;
            }
            Long cursor = menuId;
            while (cursor != null && existingIds.contains(cursor) && expanded.add(cursor)) {
                cursor = parentById.get(cursor);
            }
        }
        roleDao.replaceMenus(roleId, new ArrayList<>(expanded));
    }

    public List<Map<String, Object>> flatMenus() {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Menu menu : menuDao.listAll()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", menu.id());
            item.put("parentId", menu.parentId());
            item.put("menuName", menu.menuName());
            item.put("path", menu.path());
            item.put("permission", menu.permission());
            item.put("menuType", menu.menuType());
            result.add(item);
        }
        return result;
    }
}
