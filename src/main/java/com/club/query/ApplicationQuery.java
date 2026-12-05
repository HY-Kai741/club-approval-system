package com.club.query;

public record ApplicationQuery(String keyword, String status, Long clubId) {
    public ApplicationQuery {
        keyword = QueryText.normalize(keyword);
        status = QueryText.normalize(status);
        clubId = QueryText.positive(clubId);
    }
}
