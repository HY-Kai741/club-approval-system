package com.club.query;

public record UserQuery(String keyword, Integer status) {
    public UserQuery {
        keyword = QueryText.normalize(keyword);
    }
}
