package com.club.service;

import com.club.domain.Application;

import java.util.List;

/**
 * 活动审批的业务契约。
 */
public interface ApprovalServiceInterface {
    List<Application> pending(String keyword);

    void review(long applicationId, String decision, String comment);
}