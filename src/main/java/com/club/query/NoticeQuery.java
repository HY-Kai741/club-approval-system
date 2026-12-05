package com.club.query;

public record NoticeQuery(String keyword, Integer status) {
    public NoticeQuery {
        keyword = QueryText.normalize(keyword);
    }
}
