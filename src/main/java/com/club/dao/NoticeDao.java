package com.club.dao;

import com.club.model.Notice;

import java.util.List;

/**
 * 公告的数据访问契约。
 */
public interface NoticeDao {
    List<Notice> list(String keyword, Integer status, boolean publishedOnly, int page, int size);

    long count(String keyword, Integer status, boolean publishedOnly);

    Notice find(long id);

    long insert(String title, String content, long publisherId, int status);

    int update(long id, String title, String content);

    int publish(long id);

    int delete(long id);
}
