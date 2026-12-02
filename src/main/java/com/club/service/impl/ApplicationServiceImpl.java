package com.club.service.impl;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import com.club.common.Security;
import com.club.dao.ActivityTypeDao;
import com.club.dao.ApplicationDao;
import com.club.dao.ApprovalDao;
import com.club.dao.ClubDao;
import com.club.model.Application;
import com.club.model.ApprovalRecord;
import com.club.model.PageResult;
import com.club.service.ApplicationAccessPolicy;
import com.club.service.ApplicationNumberGenerator;
import com.club.service.ApplicationService;
import com.club.service.ApplicationValidator;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationServiceImpl implements ApplicationService {
    private final ApplicationDao applicationDao;
    private final ApprovalDao approvalDao;
    private final ClubDao clubDao;
    private final ActivityTypeDao activityTypeDao;
    private final ApplicationAccessPolicy accessPolicy;
    private final ApplicationValidator validator;
    private final ApplicationNumberGenerator numberGenerator;

    public ApplicationServiceImpl(ApplicationDao applicationDao, ApprovalDao approvalDao, ClubDao clubDao,
                                  ActivityTypeDao activityTypeDao, ApplicationAccessPolicy accessPolicy,
                                  ApplicationValidator validator, ApplicationNumberGenerator numberGenerator) {
        this.applicationDao = applicationDao;
        this.approvalDao = approvalDao;
        this.clubDao = clubDao;
        this.activityTypeDao = activityTypeDao;
        this.accessPolicy = accessPolicy;
        this.validator = validator;
        this.numberGenerator = numberGenerator;
    }

    @Override
    public PageResult<Application> list(String keyword, String status, Long clubId, int page, int size) {
        AuthUser user = Security.user();
        boolean all = user.hasPermission("system:user:list");
        return new PageResult<>(
                applicationDao.list(user.id(), all, keyword, status, clubId, page, size),
                applicationDao.count(user.id(), all, keyword, status, clubId), page, size);
    }

    @Override
    public Map<String, Object> detail(long id) {
        Application application = find(id);
        accessPolicy.requireVisible(application, Security.user());
        List<ApprovalRecord> records = approvalDao.listByApplication(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("application", application);
        result.put("approvals", records);
        return result;
    }

    @Override
    public Application create(String title, long clubId, long typeId, String location,
                              String startTime, String endTime, int expectedPeople,
                              BigDecimal budget, String content, boolean submit) {
        validator.validate(title, location, startTime, endTime, expectedPeople, budget, content);
        validateReferences(clubId, typeId);
        long id = applicationDao.insert(numberGenerator.next(), title.trim(), clubId, typeId,
                Security.user().id(), location.trim(), startTime, endTime, expectedPeople,
                budget, content.trim(), "DRAFT");
        if (submit) {
            applicationDao.updateStatus(id, "PENDING_LEADER", true);
        }
        return applicationDao.find(id);
    }

    @Override
    public Application update(long id, String title, long clubId, long typeId, String location,
                              String startTime, String endTime, int expectedPeople,
                              BigDecimal budget, String content) {
        Application application = mustOwn(id);
        if (!"DRAFT".equals(application.status())) {
            throw ApiException.badRequest("只有草稿状态可以编辑");
        }
        validator.validate(title, location, startTime, endTime, expectedPeople, budget, content);
        validateReferences(clubId, typeId);
        applicationDao.update(id, title.trim(), clubId, typeId, location.trim(), startTime,
                endTime, expectedPeople, budget, content.trim());
        return applicationDao.find(id);
    }

    @Override
    public void submit(long id) {
        Application application = mustOwn(id);
        if (!"DRAFT".equals(application.status())) {
            throw ApiException.badRequest("只有草稿可以提交");
        }
        applicationDao.updateStatus(id, "PENDING_LEADER", true);
    }

    @Override
    public void cancel(long id) {
        Application application = mustOwn(id);
        if (!"PENDING_LEADER".equals(application.status())) {
            throw ApiException.badRequest("负责人开始审批后不能撤回");
        }
        applicationDao.updateStatus(id, "CANCELLED", false);
    }

    @Override
    public void delete(long id) {
        Application application = mustOwn(id);
        if (!List.of("DRAFT", "CANCELLED", "REJECTED").contains(application.status())) {
            throw ApiException.badRequest("审批中的申请不能删除，可先撤回");
        }
        applicationDao.delete(id);
    }

    private Application find(long id) {
        Application application = applicationDao.find(id);
        if (application == null) {
            throw ApiException.notFound("活动申请不存在");
        }
        return application;
    }

    private Application mustOwn(long id) {
        Application application = find(id);
        accessPolicy.requireOwner(application, Security.user().id());
        return application;
    }

    private void validateReferences(long clubId, long typeId) {
        if (clubDao.find(clubId) == null) {
            throw ApiException.badRequest("社团不存在");
        }
        if (!activityTypeDao.exists(typeId)) {
            throw ApiException.badRequest("活动类型不存在");
        }
    }
}
