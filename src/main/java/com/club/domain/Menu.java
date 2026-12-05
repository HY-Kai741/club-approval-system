package com.club.domain;

import java.util.List;

public record Menu(
        long id, Long parentId, String menuName, String path, String permission,
        String menuType, int sortNo, List<Menu> children
) {
}
