package com.club.service;

import com.club.model.Menu;

import java.util.List;
import java.util.Map;

/**
 * 菜单查询的业务契约。
 */
public interface MenuService {
    List<Menu> menuTree();

    List<Map<String, Object>> flatMenus();
}
