package com.club.service;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import com.club.common.Dates;
import com.club.common.Security;
import com.club.dao.ApplicationDao;
import com.club.dao.ApprovalDao;
import com.club.dao.ActivityTypeDao;
import com.club.dao.ClubDao;
import com.club.model.Models.Application;
import com.club.model.Models.ApprovalRecord;
import com.club.model.Models.PageResult;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

public class ApplicationService {
    private final ApplicationDao applicationDao = new ApplicationDao();
    private final ApprovalDao approvalDao = new ApprovalDao();
    private final ClubDao clubDao = new ClubDao();
    private final ActivityTypeDao activityTypeDao = new ActivityTypeDao();

    public PageResult<Application> list(String keyword, String status, Long clubId, int page, int size) {
        long userId = Security.user().id();
        boolean all = Security.has("system:user:list");
        return new PageResult<>(
                applicationDao.list(userId, all, keyword, status, clubId, page, size),
                applicationDao.count(userId, all, keyword, status, clubId), page, size);
    }

    public Map<String, Object> detail(long id) {
        Application application = applicationDao.find(id);
        if (application == null) {
            throw ApiException.notFound("活动申请不存在");
        }
        checkView(application);
        List<ApprovalRecord> records = approvalDao.listByApplication(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("application", application);
        result.put("approvals", records);
        return result;
    }

    public Application create(String title, long clubId, long typeId, String location,
                              String startTime, String endTime, int expectedPeople,
                              BigDecimal budget, String content, boolean submit) {
        validate(title, location, startTime, endTime, expectedPeople, budget, content);
        if (clubDao.find(clubId) == null) {
            throw ApiException.badRequest("社团不存在");
        }
        if (!activityTypeDao.exists(typeId)) {
            throw ApiException.badRequest("活动类型不存在");
        }
        String no = generateNo();
        long id = applicationDao.insert(no, title.trim(), clubId, typeId, Security.user().id(),
                location.trim(), startTime, endTime, expectedPeople, budget, content.trim(),
                "DRAFT");
        if (submit) {
            applicationDao.updateStatus(id, "PENDING_LEADER", true);
        }
        return applicationDao.find(id);
    }

    public Application update(long id, String title, long clubId, long typeId, String location,
                              String startTime, String endTime, int expectedPeople,
                              BigDecimal budget, String content) {
        Application application = mustOwn(id);
        if (!"DRAFT".equals(application.status())) {
            throw ApiException.badRequest("只有草稿状态可以编辑");
        }
        validate(title, location, startTime, endTime, expectedPeople, budget, content);
        if (clubDao.find(clubId) == null) {
            throw ApiException.badRequest("社团不存在");
        }
        if (!activityTypeDao.exists(typeId)) {
            throw ApiException.badRequest("活动类型不存在");
        }
        applicationDao.update(id, title.trim(), clubId, typeId, location.trim(), startTime,
                endTime, expectedPeople, budget, content.trim());
        return applicationDao.find(id);
    }

    public void submit(long id) {
        Application application = mustOwn(id);
        if (!"DRAFT".equals(application.status())) {
            throw ApiException.badRequest("只有草稿可以提交");
        }
        applicationDao.updateStatus(id, "PENDING_LEADER", true);
    }

    public void cancel(long id) {
        Application application = mustOwn(id);
        if (!"PENDING_LEADER".equals(application.status())) {
            throw ApiException.badRequest("负责人开始审批后不能撤回");
        }
        applicationDao.updateStatus(id, "CANCELLED", false);
    }

    public void delete(long id) {
        Application application = mustOwn(id);
        if (!List.of("DRAFT", "CANCELLED", "REJECTED").contains(application.status())) {
            throw ApiException.badRequest("审批中的申请不能删除，可先撤回");
        }
        applicationDao.delete(id);
    }

    private Application mustOwn(long id) {
        Application application = applicationDao.find(id);
        if (application == null) {
            throw ApiException.notFound("活动申请不存在");
        }
        if (application.applicantId() != Security.user().id()) {
            throw ApiException.forbidden("只能操作自己提交的活动申请");
        }
        return application;
    }

    private void checkView(Application application) {
        AuthUser user = Security.user();
        boolean owns = application.applicantId() == user.id();
        boolean seesAll = user.hasPermission("system:user:list");
        boolean leader = user.roles().contains("CLUB_LEADER") && clubDao.isLeader(application.clubId(), user.id());
        boolean advisor = user.roles().contains("ADVISOR") && clubDao.isAdvisor(application.clubId(), user.id());
        if (!owns && !seesAll && !leader && !advisor) {
            throw ApiException.forbidden("无权查看该活动申请");
        }
    }

    private void validate(String title, String location, String startTime, String endTime,
                          int expectedPeople, BigDecimal budget, String content) {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("活动名称不能为空");
        }
        if (title.length() > 80) {
            throw ApiException.badRequest("活动名称不能超过 80 个字符");
        }
        if (location == null || location.isBlank()) {
            throw ApiException.badRequest("活动地点不能为空");
        }
        if (location.length() > 100) {
            throw ApiException.badRequest("活动地点不能超过 100 个字符");
        }
        if (startTime == null || endTime == null || Dates.parse(startTime).after(Dates.parse(endTime))) {
            throw ApiException.badRequest("活动结束时间必须晚于开始时间");
        }
        if (expectedPeople <= 0) {
            throw ApiException.badRequest("预计人数必须大于 0");
        }
        if (budget == null || budget.signum() < 0) {
            throw ApiException.badRequest("预算不能为负数");
        }
        if (content == null || content.isBlank()) {
            throw ApiException.badRequest("活动内容不能为空");
        }
        if (content.length() > 1000) {
            throw ApiException.badRequest("活动内容不能超过 1000 个字符");
        }
    }

    private String generateNo() {
        String base = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
        String no = "APP" + base;
        return applicationDao.applicationNoExists(no) ? "APP" + base + "X" : no;
    }
}
