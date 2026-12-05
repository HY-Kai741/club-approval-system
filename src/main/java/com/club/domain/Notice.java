package com.club.domain;

public record Notice(
        long id, String title, String content, long publisherId, String publisherName,
        int status, String publishTime, String createdAt, String updatedAt
) {
}
