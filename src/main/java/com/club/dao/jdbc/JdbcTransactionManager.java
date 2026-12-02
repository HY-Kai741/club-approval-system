package com.club.dao.jdbc;

import com.club.common.Db;
import com.club.dao.TransactionManager;

public final class JdbcTransactionManager implements TransactionManager {
    @Override
    public <T> T execute(TransactionWork<T> work) {
        return Db.transaction(work::execute);
    }
}
