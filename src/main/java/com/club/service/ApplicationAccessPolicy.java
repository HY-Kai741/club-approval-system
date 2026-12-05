package com.club.service;

import com.club.util.ApiException;
import com.club.util.AuthUser;
import com.club.dao.ClubDaoInterface;
import com.club.domain.Application;

public final class ApplicationAccessPolicy {
    private final ClubDaoInterface clubDao;

    public ApplicationAccessPolicy(ClubDaoInterface clubDao) {
        this.clubDao = clubDao;
    }

    public void requireOwner(Application application, long userId) {
        if (application.applicantId() != userId) {
            throw ApiException.forbidden("只能操作自己提交的活动申请");
        }
    }

    public void requireVisible(Application application, AuthUser user) {
        boolean owns = application.applicantId() == user.id();
        boolean seesAll = user.hasPermission("system:user:list");
        boolean leader = user.roles().contains("CLUB_LEADER")
                && clubDao.isLeader(application.clubId(), user.id());
        boolean advisor = user.roles().contains("ADVISOR")
                && clubDao.isAdvisor(application.clubId(), user.id());
        if (!owns && !seesAll && !leader && !advisor) {
            throw ApiException.forbidden("无权查看该活动申请");
        }
    }
}
