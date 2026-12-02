package com.club.model;

import java.math.BigDecimal;
import java.util.List;

public final class Models {
    private Models() {
    }

    public record User(
            long id, String username, String realName, String studentNo, String phone,
            String email, int status, List<String> roleCodes, List<String> roleNames, String createdAt
    ) {
    }

    public record Role(
            long id, String roleCode, String roleName, String remark, int status, long userCount, String createdAt
    ) {
    }

    public record Menu(
            long id, Long parentId, String menuName, String path, String permission,
            String menuType, int sortNo, List<Menu> children
    ) {
    }

    public record Club(
            long id, String clubCode, String name, String category, String description,
            long leaderId, String leaderName, long advisorId, String advisorName,
            int status, long memberCount, String createdAt
    ) {
    }

    public record ClubMember(
            long id, long clubId, long userId, String username, String realName,
            String studentNo, int status, String joinedAt
    ) {
    }

    public record ActivityType(long id, String typeName, String description) {
    }

    public record Application(
            long id, String applicationNo, String title, long clubId, String clubName,
            long typeId, String typeName, long applicantId, String applicantName,
            String location, String startTime, String endTime, int expectedPeople,
            BigDecimal budget, String content, String status, String submittedAt,
            String createdAt, String updatedAt
    ) {
    }

    public record ApprovalRecord(
            long id, long applicationId, long approverId, String approverName,
            String stage, String decision, String comment, String createdAt
    ) {
    }

    public record ActivityRecord(
            long id, long applicationId, String applicationNo, String clubName,
            String activityName, String actualStartTime, String actualEndTime,
            String summary, long createdBy, String createdByName, String createdAt
    ) {
    }

    public record Notice(
            long id, String title, String content, long publisherId, String publisherName,
            int status, String publishTime, String createdAt, String updatedAt
    ) {
    }

    public record FileRecord(
            long id, String originalName, String storedName, String filePath, long fileSize,
            String fileType, String businessType, Long businessId, long uploaderId,
            String uploaderName, String createdAt
    ) {
    }

    public record PageResult<T>(List<T> list, long total, int page, int size) {
    }
}
