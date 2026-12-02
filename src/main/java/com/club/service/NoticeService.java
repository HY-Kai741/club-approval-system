package com.club.service;

import com.club.model.Notice;
import com.club.model.PageResult;

/**
 * 公告管理的业务契约。
 */
public interface NoticeService {
    PageResult<Notice> list(String keyword, Integer status, int page, int size);

    Notice find(long id);

    Notice create(String title, String content, boolean publish);

    Notice update(long id, String title, String content);

    void publish(long id);

    void delete(long id);
}
