package com.club.domain;

public record FileUpload(
        String originalName, String contentType, byte[] content
) {
    public FileUpload {
        content = content == null ? new byte[0] : content.clone();
    }
}
