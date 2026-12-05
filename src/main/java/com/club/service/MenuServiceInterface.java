package com.club.service;

import com.club.domain.Menu;

import java.util.List;
import java.util.Map;

/**
 * 菜单查询的业务契约。
 */
public interface MenuServiceInterface {
    List<Menu> menuTree();

    List<Map<String, Object>> flatMenus();
}