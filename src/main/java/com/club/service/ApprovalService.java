package com.club.service;

import com.club.model.Application;

import java.util.List;

/**
 * 活动审批的业务契约。
 */
public interface ApprovalService {
    List<Application> pending(String keyword);

    void review(long applicationId, String decision, String comment);
}
