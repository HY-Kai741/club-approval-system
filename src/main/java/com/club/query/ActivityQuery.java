package com.club.query;

public record ActivityQuery(String keyword) {
    public ActivityQuery {
        keyword = QueryText.normalize(keyword);
    }
}
