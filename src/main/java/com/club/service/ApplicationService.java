package com.club.service;

import com.club.util.ApiException;
import com.club.util.AuthUser;
import com.club.util.Security;
import com.club.dao.ActivityTypeDaoInterface;
import com.club.dao.ApplicationDaoInterface;
import com.club.dao.ApprovalDaoInterface;
import com.club.dao.ClubDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.domain.Application;
import com.club.domain.ApprovalRecord;
import com.club.factory.DaoFactory;
import com.club.query.ApplicationQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationService implements ApplicationServiceInterface {
    private final ApplicationDaoInterface applicationDao;
    private final ApprovalDaoInterface approvalDao;
    private final ClubDaoInterface clubDao;
    private final ActivityTypeDaoInterface activityTypeDao;
    private final TransactionManagerInterface transactions;
    private final ApplicationAccessPolicy accessPolicy;
    private final ApplicationValidator validator;
    private final ApplicationNumberGenerator numberGenerator;

    public ApplicationService() {
        this(DaoFactory.getInstance().getApplicationDao(),
                DaoFactory.getInstance().getApprovalDao(),
                DaoFactory.getInstance().getClubDao(),
                DaoFactory.getInstance().getActivityTypeDao(),
                DaoFactory.getInstance().getTransactionManager());
    }

    ApplicationService(ApplicationDaoInterface applicationDao, ApprovalDaoInterface approvalDao,
                       ClubDaoInterface clubDao, ActivityTypeDaoInterface activityTypeDao,
                       TransactionManagerInterface transactions) {
        this.applicationDao = applicationDao;
        this.approvalDao = approvalDao;
        this.clubDao = clubDao;
        this.activityTypeDao = activityTypeDao;
        this.transactions = transactions;
        this.accessPolicy = new ApplicationAccessPolicy(clubDao);
        this.validator = new ApplicationValidator();
        this.numberGenerator = new ApplicationNumberGenerator(applicationDao);
    }

    @Override
    public PageResult<Application> query(ApplicationQuery query, Pagination page) {
        AuthUser user = Security.user();
        boolean all = user.hasPermission("system:user:list");
        return transactions.execute(connection -> PageResult.of(
                applicationDao.findPage(connection, user.id(), all, query, page),
                applicationDao.count(connection, user.id(), all, query), page));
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
