package com.club.service;

import com.club.util.ApiException;
import com.club.dao.ActivityRecordDaoInterface;
import com.club.dao.TransactionManagerInterface;
import com.club.domain.ActivityRecord;
import com.club.factory.DaoFactory;
import com.club.query.ActivityQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

public class ActivityService implements ActivityServiceInterface {
    private final ActivityRecordDaoInterface activityRecordDao;
    private final TransactionManagerInterface transactions;

    public ActivityService() {
        this(DaoFactory.getInstance().getActivityRecordDao(), DaoFactory.getInstance().getTransactionManager());
    }

    ActivityService(ActivityRecordDaoInterface activityRecordDao, TransactionManagerInterface transactions) {
        this.activityRecordDao = activityRecordDao;
        this.transactions = transactions;
    }

    @Override
    public PageResult<ActivityRecord> query(ActivityQuery query, Pagination page) {
        return transactions.execute(connection -> PageResult.of(
                activityRecordDao.findPage(connection, query, page),
                activityRecordDao.count(connection, query), page));
    }

    @Override
    public ActivityRecord update(long id, String actualStartTime, String actualEndTime, String summary) {
        if (activityRecordDao.find(id) == null) {
            throw ApiException.notFound("活动档案不存在");
        }
        activityRecordDao.update(id, actualStartTime, actualEndTime, summary);
        return activityRecordDao.find(id);
    }
}
