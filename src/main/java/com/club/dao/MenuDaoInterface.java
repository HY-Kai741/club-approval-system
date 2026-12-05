package com.club.dao;

import com.club.domain.Menu;

import java.util.List;

/**
 * 菜单与用户权限的数据访问契约。
 */
public interface MenuDaoInterface {
    List<Menu> listAll();

    List<Menu> menusForUser(long userId);

    List<String> permissionsForUser(long userId);

    List<String> roleCodesForUser(long userId);
}