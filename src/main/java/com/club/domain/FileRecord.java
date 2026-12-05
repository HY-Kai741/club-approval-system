package com.club.domain;

public record FileRecord(
        long id, String originalName, String storedName, String filePath, long fileSize,
        String fileType, String businessType, Long businessId, long uploaderId,
        String uploaderName, String createdAt
) {
}
