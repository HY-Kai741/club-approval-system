package com.club.query;

public record ClubQuery(String keyword, Integer status) {
    public ClubQuery {
        keyword = QueryText.normalize(keyword);
    }
}
