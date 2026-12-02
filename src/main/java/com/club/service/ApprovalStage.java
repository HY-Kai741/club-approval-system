package com.club.service;

import com.club.common.ApiException;
import com.club.common.AuthUser;

public enum ApprovalStage {
    LEADER("LEADER", "PENDING_LEADER", "PENDING_ADVISOR"),
    ADVISOR("ADVISOR", "PENDING_ADVISOR", "APPROVED");

    private final String code;
    private final String pendingStatus;
    private final String approvedStatus;

    ApprovalStage(String code, String pendingStatus, String approvedStatus) {
        this.code = code;
        this.pendingStatus = pendingStatus;
        this.approvedStatus = approvedStatus;
    }

    public String code() {
        return code;
    }

    public String pendingStatus() {
        return pendingStatus;
    }

    public String approvedStatus() {
        return approvedStatus;
    }

    public static ApprovalStage current(AuthUser user) {
        boolean leader = user.roles().contains("CLUB_LEADER");
        boolean advisor = user.roles().contains("ADVISOR");
        if (leader) {
            return LEADER;
        }
        if (advisor) {
            return ADVISOR;
        }
        throw ApiException.forbidden("当前账号不是社团负责人或指导教师");
    }
}
