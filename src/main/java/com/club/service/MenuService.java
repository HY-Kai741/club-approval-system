package com.club.service;

import com.club.dao.MenuDaoInterface;
import com.club.domain.Menu;
import com.club.factory.DaoFactory;
import com.club.service.MenuTreeBuilder;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MenuService implements MenuServiceInterface {
    private final MenuDaoInterface menuDao;
    private final MenuTreeBuilder menuTreeBuilder;

    public MenuService() {
        this(DaoFactory.getInstance().getMenuDao());
    }

    MenuService(MenuDaoInterface menuDao) {
        this.menuDao = menuDao;
        this.menuTreeBuilder = new MenuTreeBuilder();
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
