package com.club.dao;

import com.club.domain.Notice;
import com.club.query.NoticeQuery;
import com.club.query.Pagination;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 公告的数据访问契约。
 */
public interface NoticeDaoInterface {
    List<Notice> findPage(Connection connection, NoticeQuery query, boolean publishedOnly,
                          Pagination page) throws SQLException;

    long count(Connection connection, NoticeQuery query, boolean publishedOnly) throws SQLException;

    Notice find(long id);

    long insert(String title, String content, long publisherId, int status);

    int update(long id, String title, String content);

    int publish(long id);

    int delete(long id);
}
