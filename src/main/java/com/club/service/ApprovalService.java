package com.club.service;

import com.club.util.ApiException;
import com.club.util.AuthUser;
import com.club.util.Security;
import com.club.dao.ActivityRecordDaoInterface;
import com.club.dao.ApplicationDaoInterface;
import com.club.dao.ApprovalDaoInterface;
import com.club.dao.ClubDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.domain.Application;
import com.club.domain.ApplicationLock;
import com.club.factory.DaoFactory;
import com.club.service.ApprovalStage;

import java.util.List;

public class ApprovalService implements ApprovalServiceInterface {
    private final ApplicationDaoInterface applicationDao;
    private final ApprovalDaoInterface approvalDao;
    private final ActivityRecordDaoInterface activityRecordDao;
    private final ClubDaoInterface clubDao;
    private final TransactionManagerInterface transactionManager;

    public ApprovalService() {
        this(DaoFactory.getInstance().getApplicationDao(),
                DaoFactory.getInstance().getApprovalDao(),
                DaoFactory.getInstance().getActivityRecordDao(),
                DaoFactory.getInstance().getClubDao(),
                DaoFactory.getInstance().getTransactionManager());
    }

    ApprovalService(ApplicationDaoInterface applicationDao, ApprovalDaoInterface approvalDao,
                    ActivityRecordDaoInterface activityRecordDao, ClubDaoInterface clubDao,
                    TransactionManagerInterface transactionManager) {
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
