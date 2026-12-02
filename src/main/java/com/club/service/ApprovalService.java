package com.club.service;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import com.club.common.Db;
import com.club.common.Security;
import com.club.dao.ActivityRecordDao;
import com.club.dao.ApplicationDao;
import com.club.dao.ApprovalDao;
import com.club.dao.ClubDao;
import com.club.model.Models.Application;

import java.util.List;

public class ApprovalService {
    private final ApplicationDao applicationDao = new ApplicationDao();
    private final ApprovalDao approvalDao = new ApprovalDao();
    private final ActivityRecordDao activityRecordDao = new ActivityRecordDao();
    private final ClubDao clubDao = new ClubDao();

    public List<Application> pending(String keyword) {
        AuthUser user = Security.user();
        String stage = currentStage(user);
        return applicationDao.pendingForApprover(user.id(), stage, keyword);
    }

    public void review(long applicationId, String decision, String comment) {
        if (!List.of("APPROVED", "REJECTED").contains(decision)) {
            throw ApiException.badRequest("审批结论不正确");
        }
        if ("REJECTED".equals(decision) && (comment == null || comment.isBlank())) {
            throw ApiException.badRequest("退回申请时必须填写审批意见");
        }
        AuthUser user = Security.user();
        String stage = currentStage(user);
        Db.transaction(connection -> {
            ApplicationDao.Lock application = applicationDao.lock(connection, applicationId);
            if (application == null) {
                throw ApiException.notFound("活动申请不存在");
            }
            String expectedStatus = "LEADER".equals(stage) ? "PENDING_LEADER" : "PENDING_ADVISOR";
            if (!expectedStatus.equals(application.status())) {
                throw ApiException.badRequest("该申请已不在当前审批环节");
            }
            if ("LEADER".equals(stage) && !clubDao.isLeader(application.clubId(), user.id())) {
                throw ApiException.forbidden("只能初审自己负责的社团活动");
            }
            if ("ADVISOR".equals(stage) && !clubDao.isAdvisor(application.clubId(), user.id())) {
                throw ApiException.forbidden("只能终审自己指导的社团活动");
            }
            approvalDao.insert(connection, applicationId, user.id(), stage, decision, comment);
            if ("REJECTED".equals(decision)) {
                applicationDao.updateStatus(connection, applicationId, "REJECTED");
            } else if ("LEADER".equals(stage)) {
                applicationDao.updateStatus(connection, applicationId, "PENDING_ADVISOR");
            } else {
                applicationDao.updateStatus(connection, applicationId, "APPROVED");
                Application detail = applicationDao.find(applicationId);
                activityRecordDao.create(connection, applicationId, detail.title(), user.id());
            }
            return null;
        });
    }

    private String currentStage(AuthUser user) {
        if (user.roles().contains("CLUB_LEADER") && !user.roles().contains("ADVISOR")) {
            return "LEADER";
        }
        if (user.roles().contains("ADVISOR") && !user.roles().contains("CLUB_LEADER")) {
            return "ADVISOR";
        }
        if (user.roles().contains("CLUB_LEADER")) {
            return "LEADER";
        }
        throw ApiException.forbidden("当前账号不是社团负责人或指导教师");
    }
}
