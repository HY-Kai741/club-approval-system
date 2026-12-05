package com.club.service;

import com.club.util.ApiException;
import com.club.dao.ClubDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.dao.UserDaoInterface;
import com.club.domain.Club;
import com.club.domain.ClubMember;
import com.club.factory.DaoFactory;
import com.club.query.ClubQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

import java.util.List;

public class ClubService implements ClubServiceInterface {
    private final ClubDaoInterface clubDao;
    private final UserDaoInterface userDao;
    private final TransactionManagerInterface transactions;

    public ClubService() {
        this(DaoFactory.getInstance().getClubDao(), DaoFactory.getInstance().getUserDao(),
                DaoFactory.getInstance().getTransactionManager());
    }

    ClubService(ClubDaoInterface clubDao, UserDaoInterface userDao, TransactionManagerInterface transactions) {
        this.clubDao = clubDao;
        this.userDao = userDao;
        this.transactions = transactions;
    }

    @Override
    public PageResult<Club> query(ClubQuery query, Pagination page) {
        return transactions.execute(connection -> PageResult.of(
                clubDao.findPage(connection, query, page),
                clubDao.count(connection, query), page));
    }

    @Override
    public List<Club> options() {
        return clubDao.options();
    }

    @Override
    public Club create(String code, String name, String category, String description,
                       long leaderId, long advisorId, int status) {
        validate(code, name, category, leaderId, advisorId, 0L);
        long id = clubDao.insert(code, name.trim(), category.trim(), description,
                leaderId, advisorId, status == 0 ? 0 : 1);
        return clubDao.find(id);
    }

    @Override
    public Club update(long id, String code, String name, String category, String description,
                       long leaderId, long advisorId, int status) {
        if (clubDao.find(id) == null) {
            throw ApiException.notFound("社团不存在");
        }
        validate(code, name, category, leaderId, advisorId, id);
        clubDao.update(id, code, name.trim(), category.trim(), description,
                leaderId, advisorId, status == 0 ? 0 : 1);
        return clubDao.find(id);
    }

    @Override
    public void delete(long id) {
        try {
            clubDao.delete(id);
        } catch (RuntimeException exception) {
            throw ApiException.badRequest("该社团已有成员或活动申请，建议停用而不是删除");
        }
    }

    @Override
    public List<ClubMember> members(long clubId) {
        if (clubDao.find(clubId) == null) {
            throw ApiException.notFound("社团不存在");
        }
        return clubDao.members(clubId);
    }

    @Override
    public void addMember(long clubId, long userId) {
        if (clubDao.find(clubId) == null) {
            throw ApiException.notFound("社团不存在");
        }
        if (!userDao.exists(userId)) {
            throw ApiException.badRequest("用户不存在");
        }
        if (clubDao.isMember(clubId, userId)) {
            throw ApiException.badRequest("该用户已经是社团成员");
        }
        clubDao.addMember(clubId, userId);
    }

    @Override
    public void removeMember(long clubId, long userId) {
        if (clubDao.removeMember(clubId, userId) == 0) {
            throw ApiException.notFound("成员关系不存在");
        }
    }

    private void validate(String code, String name, String category, long leaderId,
                          long advisorId, long excludeId) {
        if (code == null || !code.matches("[A-Za-z0-9-]{2,20}")) {
            throw ApiException.badRequest("社团编号需为 2-20 位字母、数字或短横线");
        }
        if (name == null || name.isBlank()) {
            throw ApiException.badRequest("社团名称不能为空");
        }
        if (category == null || category.isBlank()) {
            throw ApiException.badRequest("社团类别不能为空");
        }
        if (!userDao.exists(leaderId)) {
            throw ApiException.badRequest("负责人不存在");
        }
        if (!userDao.exists(advisorId)) {
            throw ApiException.badRequest("指导教师不存在");
        }
        if (clubDao.existsCode(code.trim(), excludeId)) {
            throw ApiException.badRequest("社团编号已存在");
        }
        if (clubDao.existsName(name.trim(), excludeId)) {
            throw ApiException.badRequest("社团名称已存在");
        }
    }
}
