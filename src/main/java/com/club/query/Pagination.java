package com.club.query;

/**
 * 不可变的请求分页参数：页号从 1 开始，页大小 1—100，构造时统一校验。
 */
public record Pagination(int pageNo, int pageSize) {
    public Pagination {
        if (pageNo < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("页号至少为 1，页大小须为 1—100");
        }
    }

    public long getOffset() {
        return ((long) pageNo - 1) * pageSize;
    }
}
