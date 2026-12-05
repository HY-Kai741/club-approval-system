package com.club.service;

import com.club.domain.Notice;
import com.club.query.NoticeQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

/**
 * 公告管理的业务契约。
 */
public interface NoticeServiceInterface {
    PageResult<Notice> query(NoticeQuery query, Pagination page);

    Notice find(long id);

    Notice create(String title, String content, boolean publish);

    Notice update(long id, String title, String content);

    void publish(long id);

    void delete(long id);
}
