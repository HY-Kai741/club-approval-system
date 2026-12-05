package com.club.dao;

import com.club.domain.Application;
import com.club.domain.ApplicationLock;
import com.club.query.ApplicationQuery;
import com.club.query.Pagination;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 活动申请的数据访问契约。
 */
public interface ApplicationDaoInterface {
    List<Application> findPage(Connection connection, long userId, boolean all,
                               ApplicationQuery query, Pagination page) throws SQLException;

    long count(Connection connection, long userId, boolean all, ApplicationQuery query)
            throws SQLException;

    Application find(long id);

    Application find(Connection connection, long id) throws SQLException;

    ApplicationLock lock(Connection connection, long id) throws SQLException;

    long insert(String no, String title, long clubId, long typeId, long applicantId,
                String location, String startTime, String endTime, int expectedPeople,
                BigDecimal budget, String content, String status);

    int update(long id, String title, long clubId, long typeId, String location,
               String startTime, String endTime, int expectedPeople,
               BigDecimal budget, String content);

    int updateStatus(long id, String status, boolean stampSubmitted);

    int updateStatus(Connection connection, long id, String status) throws SQLException;

    int delete(long id);

    List<Application> pendingForApprover(long userId, String stage, String keyword);

    boolean applicationNoExists(String no);
}
