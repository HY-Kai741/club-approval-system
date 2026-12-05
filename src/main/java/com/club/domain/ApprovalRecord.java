package com.club.domain;

public record ApprovalRecord(
        long id, long applicationId, long approverId, String approverName,
        String stage, String decision, String comment, String createdAt
) {
}
