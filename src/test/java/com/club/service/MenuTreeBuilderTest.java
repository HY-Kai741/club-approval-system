package com.club.service;

import com.club.domain.Menu;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MenuTreeBuilderTest {
    private final MenuTreeBuilder builder = new MenuTreeBuilder();

    @Test
    void buildsNestedTreeFromFlatMenus() {
        List<Menu> menus = List.of(
                new Menu(1, null, "系统管理", "/system", null, "M", 1, List.of()),
                new Menu(2, 1L, "用户管理", "/system/users", "system:user:list", "M", 1, List.of()),
                new Menu(3, 2L, "新增用户", null, "system:user:add", "B", 1, List.of()),
                new Menu(4, null, "工作台", "/dashboard", "dashboard:view", "M", 2, List.of())
        );

        List<Menu> tree = builder.build(menus);

        assertEquals(2, tree.size());
        assertEquals("系统管理", tree.get(0).menuName());
        assertEquals("用户管理", tree.get(0).children().get(0).menuName());
        assertEquals("新增用户", tree.get(0).children().get(0).children().get(0).menuName());
        assertEquals("工作台", tree.get(1).menuName());
    }

    @Test
    void treatsOrphanMenuAsRoot() {
        List<Menu> menus = List.of(
                new Menu(2, 99L, "孤立菜单", "/orphan", null, "M", 1, List.of())
        );

        List<Menu> tree = builder.build(menus);

        assertEquals(1, tree.size());
        assertEquals(2, tree.get(0).id());
    }
}
