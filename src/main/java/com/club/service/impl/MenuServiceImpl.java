package com.club.service.impl;

import com.club.dao.MenuDao;
import com.club.model.Menu;
import com.club.service.MenuService;
import com.club.service.MenuTreeBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MenuServiceImpl implements MenuService {
    private final MenuDao menuDao;
    private final MenuTreeBuilder menuTreeBuilder;

    public MenuServiceImpl(MenuDao menuDao, MenuTreeBuilder menuTreeBuilder) {
        this.menuDao = menuDao;
        this.menuTreeBuilder = menuTreeBuilder;
    }

    @Override
    public List<Menu> menuTree() {
        return menuTreeBuilder.build(menuDao.listAll());
    }

    @Override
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
