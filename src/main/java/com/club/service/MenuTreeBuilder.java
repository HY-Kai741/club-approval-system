package com.club.service;

import com.club.domain.Menu;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class MenuTreeBuilder {
    public List<Menu> build(List<Menu> menus) {
        Map<Long, List<Menu>> children = new LinkedHashMap<>();
        Set<Long> ids = new LinkedHashSet<>();
        for (Menu menu : menus) {
            ids.add(menu.id());
            if (menu.parentId() != null) {
                children.computeIfAbsent(menu.parentId(), key -> new ArrayList<>()).add(menu);
            }
        }
        List<Menu> roots = new ArrayList<>();
        for (Menu menu : menus) {
            if (menu.parentId() == null || !ids.contains(menu.parentId())) {
                roots.add(withChildren(menu, children));
            }
        }
        return roots;
    }

    private Menu withChildren(Menu menu, Map<Long, List<Menu>> children) {
        List<Menu> nested = children.getOrDefault(menu.id(), List.of()).stream()
                .map(child -> withChildren(child, children))
                .toList();
        return new Menu(menu.id(), menu.parentId(), menu.menuName(), menu.path(), menu.permission(),
                menu.menuType(), menu.sortNo(), nested);
    }
}
