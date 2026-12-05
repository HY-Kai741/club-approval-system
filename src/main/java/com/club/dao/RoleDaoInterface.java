package com.club.dao;

import com.club.domain.Role;

import java.util.List;

/**
 * 角色与角色菜单关系的数据访问契约。
 */
public interface RoleDaoInterface {
    List<Role> list();

    Role find(long id);

    boolean existsCode(String code);

    long insert(String code, String name, String remark, int status);

    int update(long id, String name, String remark, int status);

    int delete(long id);

    List<Long> menuIds(long roleId);

    void replaceMenus(long roleId, List<Long> menuIds);
}