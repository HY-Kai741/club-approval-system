package com.club.service.impl;

import com.club.common.ApiException;
import com.club.common.Security;
import com.club.dao.NoticeDao;
import com.club.model.Notice;
import com.club.model.PageResult;
import com.club.service.NoticeService;

public class NoticeServiceImpl implements NoticeService {
    private final NoticeDao noticeDao;

    public NoticeServiceImpl(NoticeDao noticeDao) {
        this.noticeDao = noticeDao;
    }

    @Override
    public PageResult<Notice> list(String keyword, Integer status, int page, int size) {
        boolean publishedOnly = !Security.has("notice:add");
        return new PageResult<>(noticeDao.list(keyword, status, publishedOnly, page, size),
                noticeDao.count(keyword, status, publishedOnly), page, size);
    }

    @Override
    public Notice find(long id) {
        Notice notice = noticeDao.find(id);
        if (notice == null) {
            throw ApiException.notFound("公告不存在");
        }
        if (notice.status() == 0 && !Security.has("notice:add")) {
            throw ApiException.notFound("公告不存在");
        }
        return notice;
    }

    @Override
    public Notice create(String title, String content, boolean publish) {
        validate(title, content);
        long id = noticeDao.insert(title.trim(), content.trim(), Security.user().id(), publish ? 1 : 0);
        return noticeDao.find(id);
    }

    @Override
    public Notice update(long id, String title, String content) {
        find(id);
        validate(title, content);
        noticeDao.update(id, title.trim(), content.trim());
        return noticeDao.find(id);
    }

    @Override
    public void publish(long id) {
        find(id);
        noticeDao.publish(id);
    }

    @Override
    public void delete(long id) {
        find(id);
        noticeDao.delete(id);
    }

    private void validate(String title, String content) {
        if (title == null || title.isBlank()) {
            throw ApiException.badRequest("公告标题不能为空");
        }
        if (content == null || content.isBlank()) {
            throw ApiException.badRequest("公告内容不能为空");
        }
    }
}
