package com.club.query;

public record FileQuery(String keyword, String businessType, Long businessId) {
    public FileQuery {
        keyword = QueryText.normalize(keyword);
        businessType = QueryText.normalize(businessType);
        businessId = QueryText.positive(businessId);
    }
}
