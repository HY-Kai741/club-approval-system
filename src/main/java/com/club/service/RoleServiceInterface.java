package com.club.service;

import com.club.domain.Role;

import java.util.List;

/**
 * 角色和角色菜单分配的业务契约。
 */
public interface RoleServiceInterface {
    List<Role> roles();

    Role createRole(String code, String name, String remark, int status);

    Role updateRole(long id, String name, String remark, int status);

    void deleteRole(long id);

    List<Long> roleMenuIds(long roleId);

    void assignMenus(long roleId, List<Long> menuIds);
}