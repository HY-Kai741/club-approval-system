package com.club.query;

import java.util.List;

/**
 * 分页结果。字段名保持与前端约定一致：list、total、page、size。
 */
public record PageResult<T>(List<T> list, long total, int page, int size) {
    public static <T> PageResult<T> of(List<T> list, long total, Pagination pagination) {
        return new PageResult<>(list, total, pagination.pageNo(), pagination.pageSize());
    }
}
