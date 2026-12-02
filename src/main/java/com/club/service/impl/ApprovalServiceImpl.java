package com.club.service.impl;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import com.club.common.Security;
import com.club.dao.ActivityRecordDao;
import com.club.dao.ApplicationDao;
import com.club.dao.ApprovalDao;
import com.club.dao.ClubDao;
import com.club.dao.TransactionManager;
import com.club.model.Application;
import com.club.model.ApplicationLock;
import com.club.service.ApprovalService;
import com.club.service.ApprovalStage;

import java.util.List;

public class ApprovalServiceImpl implements ApprovalService {
    private final ApplicationDao applicationDao;
    private final ApprovalDao approvalDao;
    private final ActivityRecordDao activityRecordDao;
    private final ClubDao clubDao;
    private final TransactionManager transactionManager;

    public ApprovalServiceImpl(ApplicationDao applicationDao, ApprovalDao approvalDao,
                               ActivityRecordDao activityRecordDao, ClubDao clubDao,
                               TransactionManager transactionManager) {
        this.applicationDao = applicationDao;
        this.approvalDao = approvalDao;
        this.activityRecordDao = activityRecordDao;
        this.clubDao = clubDao;
        this.transactionManager = transactionManager;
    }

    @Override
    public List<Application> pending(String keyword) {
        AuthUser user = Security.user();
        ApprovalStage stage = ApprovalStage.current(user);
        return applicationDao.pendingForApprover(user.id(), stage.code(), keyword);
    }

    @Override
    public void review(long applicationId, String decision, String comment) {
        if (!List.of("APPROVED", "REJECTED").contains(decision)) {
            throw ApiException.badRequest("审批结论不正确");
        }
        if ("REJECTED".equals(decision) && (comment == null || comment.isBlank())) {
            throw ApiException.badRequest("退回申请时必须填写审批意见");
        }
        AuthUser user = Security.user();
        ApprovalStage stage = ApprovalStage.current(user);
        transactionManager.execute(connection -> {
            ApplicationLock application = applicationDao.lock(connection, applicationId);
            if (application == null) {
                throw ApiException.notFound("活动申请不存在");
            }
            if (!stage.pendingStatus().equals(application.status())) {
                throw ApiException.badRequest("该申请已不在当前审批环节");
            }
            requireStageOwnership(stage, application.clubId(), user.id());
            approvalDao.insert(connection, applicationId, user.id(), stage.code(), decision, comment);
            if ("REJECTED".equals(decision)) {
                applicationDao.updateStatus(connection, applicationId, "REJECTED");
                return null;
            }
            applicationDao.updateStatus(connection, applicationId, stage.approvedStatus());
            if (stage == ApprovalStage.ADVISOR) {
                Application detail = applicationDao.find(connection, applicationId);
                activityRecordDao.create(connection, applicationId, detail.title(), user.id());
            }
            return null;
        });
    }

    private void requireStageOwnership(ApprovalStage stage, long clubId, long userId) {
        boolean owns = stage == ApprovalStage.LEADER
                ? clubDao.isLeader(clubId, userId)
                : clubDao.isAdvisor(clubId, userId);
        if (!owns) {
            String message = stage == ApprovalStage.LEADER
                    ? "只能初审自己负责的社团活动"
                    : "只能终审自己指导的社团活动";
            throw ApiException.forbidden(message);
        }
    }
}
