package com.club.service;

import com.club.util.ApiException;
import com.club.dao.MenuDaoInterface;
import com.club.dao.RoleDaoInterface;
import com.club.domain.Menu;
import com.club.domain.Role;
import com.club.factory.DaoFactory;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoleService implements RoleServiceInterface {
    private final RoleDaoInterface roleDao;
    private final MenuDaoInterface menuDao;

    public RoleService() {
        this(DaoFactory.getInstance().getRoleDao(), DaoFactory.getInstance().getMenuDao());
    }

    RoleService(RoleDaoInterface roleDao, MenuDaoInterface menuDao) {
        this.roleDao = roleDao;
        this.menuDao = menuDao;
    }

    @Override
    public List<Role> roles() {
        return roleDao.list();
    }

    @Override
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

    @Override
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

    @Override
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

    @Override
    public List<Long> roleMenuIds(long roleId) {
        return roleDao.menuIds(roleId);
    }

    @Override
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

}
