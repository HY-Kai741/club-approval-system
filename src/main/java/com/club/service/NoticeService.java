package com.club.service;

import com.club.util.ApiException;
import com.club.util.Security;
import com.club.dao.NoticeDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.domain.Notice;
import com.club.factory.DaoFactory;
import com.club.query.NoticeQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

public class NoticeService implements NoticeServiceInterface {
    private final NoticeDaoInterface noticeDao;
    private final TransactionManagerInterface transactions;

    public NoticeService() {
        this(DaoFactory.getInstance().getNoticeDao(), DaoFactory.getInstance().getTransactionManager());
    }

    NoticeService(NoticeDaoInterface noticeDao, TransactionManagerInterface transactions) {
        this.noticeDao = noticeDao;
        this.transactions = transactions;
    }

    @Override
    public PageResult<Notice> query(NoticeQuery query, Pagination page) {
        boolean publishedOnly = !Security.has("notice:add");
        return transactions.execute(connection -> PageResult.of(
                noticeDao.findPage(connection, query, publishedOnly, page),
                noticeDao.count(connection, query, publishedOnly), page));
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
