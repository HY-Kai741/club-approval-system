package com.club.service;

import com.club.domain.Application;
import com.club.query.ApplicationQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 活动申请查询、草稿和状态流转的业务契约。
 */
public interface ApplicationServiceInterface {
    PageResult<Application> query(ApplicationQuery query, Pagination page);

    Map<String, Object> detail(long id);

    Application create(String title, long clubId, long typeId, String location,
                       String startTime, String endTime, int expectedPeople,
                       BigDecimal budget, String content, boolean submit);

    Application update(long id, String title, long clubId, long typeId, String location,
                       String startTime, String endTime, int expectedPeople,
                       BigDecimal budget, String content);

    void submit(long id);

    void cancel(long id);

    void delete(long id);
}
